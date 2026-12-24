package prodhist;

import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.models.BlobItem;
import com.azure.storage.blob.models.ListBlobsOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class YearDropper {

    static Logger logger = LoggerFactory.getLogger("year-dropper");

    public static void main(String[] args) {
        String connectionString = BlobTool.createConnectionString(

        BlobServiceClient serviceClient =
                new BlobServiceClientBuilder()
                        .connectionString(connectionString)
                        .buildClient();

        BlobContainerClient archiveContainer = serviceClient.getBlobContainerClient("archive");

        int cnt = 0;

        for (int year = 2025; year <= 2025; year++) {
            logger.info(":: [1] Processing year: {}", year);
            String prefix = "etl/UDA_V2/" + year;
            for (BlobItem blobItem : archiveContainer.listBlobs(new ListBlobsOptions().setPrefix(prefix), null)) {
                String fullBlobName = blobItem.getName();
                if (fullBlobName.startsWith(prefix) && (fullBlobName.endsWith(".gz") || fullBlobName.endsWith(".json"))) {
                    logger.info(":: [2] Found blob: {}", fullBlobName);
                    cnt++;
                    BlobClient targetBlob = archiveContainer.getBlobClient(fullBlobName);
                    boolean result = targetBlob.deleteIfExists();
                    logger.info(":: [3] Deleted blob {}: {}", fullBlobName, result ? "success" : "not found");
                }
            }
        }

        logger.info(":: [4] Found and deleted {} blobs", cnt);
    }

}
