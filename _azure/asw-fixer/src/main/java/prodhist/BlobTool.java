package prodhist;

import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.models.BlobItem;
import com.azure.storage.blob.models.ListBlobsOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.util.Optional;

import static prodhist.PatternTools.*;

public class BlobTool {

    static Logger logger = LoggerFactory.getLogger("blob-tool");

    public static String createConnectionString(String accountName, String accountKey) {
        return String.format(
                "DefaultEndpointsProtocol=https;" +
                        "AccountName=%s;" +
                        "AccountKey=%s;" +
                        "EndpointSuffix=core.windows.net", accountName, accountKey);
    }


    static void saveJsonAsBlob(BlobContainerClient container, String path, String json, boolean dryRun) {
        logger.info(":: saveJsonAsBlob path = {}, len = {}", path, json.getBytes().length);
        if (dryRun) return;
        BlobClient metaBlobClient = container.getBlobClient(path);
        metaBlobClient.upload(
                new ByteArrayInputStream(json.getBytes()),
                json.getBytes().length, true);

    }

    static void renameBlob(
            BlobContainerClient container,
            String prefix, String sourceNameOnly, String targetNameOnly, boolean dryRun) {

        String fullSourceName = prefix + sourceNameOnly;
        String fullTargetName = prefix + targetNameOnly;

        logger.info(":: >> rename blob from {} to {}", fullSourceName, fullTargetName);

        if (dryRun) {
            return;
        }

        BlobClient sourceBlobClient = container.getBlobClient(fullSourceName);

        BlobClient target = container.getBlobClient(fullTargetName);

        logger.info(":: copy..");

        target.beginCopy(sourceBlobClient.getBlobUrl(), null).waitForCompletion();

        logger.info(":: delete source...");

        sourceBlobClient.delete();

        logger.info(":: >> Done");

    }
}
