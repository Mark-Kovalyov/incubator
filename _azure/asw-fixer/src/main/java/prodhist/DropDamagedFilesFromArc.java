package prodhist;

import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import com.azure.storage.blob.models.BlobItem;
import com.azure.storage.blob.models.ListBlobsOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import prodhist.entities.MetaFile;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static prodhist.BlobTool.createConnectionString;
import static prodhist.PatternTools.*;

public class DropDamagedFilesFromArc {

    static Logger logger = LoggerFactory.getLogger("prod-hist");

    public static void main(String[] args) {

        boolean dryRun = false;

        BlobServiceClient serviceClient =
                new BlobServiceClientBuilder()
                        .connectionString(createConnectionString("",""))
                        .buildClient();

        BlobContainerClient cont = serviceClient.getBlobContainerClient("archive");

        List<BlobItem> listBlobs = new ArrayList<>();

        cont.listBlobs(new ListBlobsOptions().setPrefix("etl/X").setMaxResultsPerPage(5000), null).forEach(listBlobs::add);
        logger.info(":: [1] Collected {}", listBlobs.size());

        int cnt = 0;

        for (BlobItem blobItem : listBlobs) {
            String fullBlobName = blobItem.getName();
            if (PatternTools.startsWithDailyDimProdVer(fullBlobName) && fullBlobName.endsWith(".gz")) {
                String blobFileNameOnly = extractFilenameOnly(fullBlobName);
                if (!isPatternMatched(blobFileNameOnly)) {
                    if (dryRun) {
                        logger.info(":: [1] Dry run mode: would delete blob {}", fullBlobName);
                    } else {
                        logger.warn(":: [1] Blob {} does not match the expected pattern", fullBlobName);
                        BlobClient target = cont.getBlobClient(fullBlobName);
                        boolean result = target.deleteIfExists();
                        logger.info(":: [1] Deleted blob {}: {}", fullBlobName, result ? "success" : "not found");
                        cnt++;
                    }
                }
            }
        }

        logger.info(":: [1] Total damaged files found: {}", cnt);
    }

}
