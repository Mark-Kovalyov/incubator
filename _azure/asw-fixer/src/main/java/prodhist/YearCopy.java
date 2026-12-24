package prodhist;

import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.models.BlobItem;
import com.azure.storage.blob.models.ListBlobsOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

import static prodhist.BlobTool.createConnectionString;

public class YearCopy {

    static Logger logger = LoggerFactory.getLogger("year-copy");

    static String wtccn = createConnectionString(

    static String wtchk = createConnectionString(

    public static void main(String[] args) {
        BlobServiceClient serviceClient =
                new BlobServiceClientBuilder()
                        .connectionString(wtccn)
                        .buildClient();



        BlobContainerClient archiveContainer = serviceClient.getBlobContainerClient("archive");
        BlobContainerClient sourceCont = serviceClient.getBlobContainerClient("etl-source");

        List<BlobItem> listBlobs = new ArrayList<>();

        String yearLabel = "etl/UDA_V2/2023";

        archiveContainer.listBlobs(new ListBlobsOptions()
                .setPrefix(yearLabel)
                .setMaxResultsPerPage(5000), null)
                .forEach(listBlobs::add);

        logger.info(":: [1] Collected {} blobs with prefix {}", listBlobs.size(), yearLabel);

        int cnt = 0;

        for(BlobItem blobItem : listBlobs) {
            String fullBlobName = blobItem.getName();
            if (fullBlobName.startsWith(yearLabel)) {
                if (fullBlobName.endsWith(".gz") || fullBlobName.endsWith(".json")) {
                    logger.info(":: [1] Found blob: {}", fullBlobName);
                    cnt++;
                    BlobClient sourceBlob = archiveContainer.getBlobClient(fullBlobName);
                    BlobClient targetBlob = sourceCont.getBlobClient(fullBlobName);
                    targetBlob.beginCopy(sourceBlob.getBlobUrl(), null).waitForCompletion();
                    logger.info(":: [1] Copied blob to source: {}", fullBlobName);
                }
            }
        }

        logger.info(":: [1] Found {} blobs", cnt);



    }

}
