package prodhist;

import com.azure.storage.blob.models.ListBlobsOptions;
import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import com.azure.storage.blob.models.BlobItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import prodhist.entities.MetaFile;


import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static prodhist.PatternTools.*;

public class ProdHist {

    static int allBlobs       = 0;

    static int renamedDataFiles = 0;

    static boolean dryRun = true;

    static Logger logger = LoggerFactory.getLogger("prod-hist");


    public static Map<String, MetaFile> traverseAndFixFilesOnly(BlobContainerClient blobContainerClient) {
        logger.info(":: [1] Begin traverseAndFixFilesOnly");
        logger.info(":: [1] Collecting list blobs from container = {}", blobContainerClient.getBlobContainerName());

        // Single listing pass with max page size (5000) instead of listing twice

        List<BlobItem> listBlobs = new ArrayList<>();

        // Assumed the prefix is "etl/PROD" covers all custom templates like "etl/PROD_V2", "etl/PROD_V3", etc.
        blobContainerClient.listBlobs(new ListBlobsOptions().setPrefix("etl/PROD").setMaxResultsPerPage(5000), null).forEach(listBlobs::add);
        logger.info(":: [1] Collected {}", listBlobs.size());

        Map<String, MetaFile> metaFilesMap = new LinkedHashMap<>();

        for(BlobItem blobItem : listBlobs) {
            String fullBlobName = blobItem.getName();
            logger.info(":: [1] Processing blob = {}", fullBlobName);
            if (PatternTools.startsWithDailyDimProdVer(fullBlobName) && fullBlobName.endsWith(".gz")) {
                String prefix = extractPrefixOnly(fullBlobName);
                String blobFileNameOnly = extractFilenameOnly(fullBlobName);
                String metafileName = fromDataFileToMetaFileName(blobFileNameOnly);
                String key = prefix + fromDataFileToMetaFileName(blobFileNameOnly);
                if (!isPatternMatched(blobFileNameOnly)) {
                    logger.info(":: [1.1] prefix           = {}", prefix);
                    logger.info(":: [1.1] blobFileNameOnly = {}", blobFileNameOnly);
                    logger.info(":: [1.1] metafileName     = {}", metafileName);
                    logger.info(":: [1.1] key              = {}", key);
                    logger.info(":: [1.1] blob has bad pattern : {}", fullBlobName);
                    if (metaFilesMap.containsKey(key)) {
                        logger.info(":: [2] Meta file already exists in memory. Updading by key = {}", key);
                        MetaFile oldMetaFile = metaFilesMap.get(key);
                        MetaFile newMetaFile = MetaFileUtils.replaceFileName(oldMetaFile, blobFileNameOnly, PatternTools.fixName(blobFileNameOnly));
                        metaFilesMap.put(key, newMetaFile);
                    } else {
                        logger.info(":: [3] Create new MetaFile object from blob storage, by key = {}", key);
                        BlobClient blobClient = blobContainerClient.getBlobClient(prefix + metafileName);
                        String json = blobClient.downloadContent().toString();
                        MetaFile oldMetaFile = MetaFileUtils.parseMetaFile(json);
                        MetaFile newMetaFile = MetaFileUtils.replaceFileName(oldMetaFile, blobFileNameOnly, PatternTools.fixName(blobFileNameOnly));
                        metaFilesMap.put(key, newMetaFile);
                    }
                    logger.info(":: [4] Found incorrect names: {}", blobItem.getName());
                    logger.info(":: [5] prefix = {} blobFileNameOnly = {}", prefix, blobFileNameOnly);

                    BlobTool.renameBlob(
                            blobContainerClient,
                            prefix,
                            blobFileNameOnly, PatternTools.fixName(blobFileNameOnly),
                            dryRun
                    );
                    renamedDataFiles++;
                }
                allBlobs++;
            }
        }

        logger.info("End");
        return metaFilesMap;
    }

    public static void fixMetaFilesOnly(BlobContainerClient blobContainerClient, Map<String, MetaFile> metaFiles) {
        logger.info("Begin of fixMetaFilesOnly");
        for (Map.Entry<String, MetaFile> entry : metaFiles.entrySet()) {
            String key = entry.getKey();
            MetaFile metaFile = entry.getValue();
            BlobTool.saveJsonAsBlob(blobContainerClient, key, MetaFileUtils.serializeMetaFile(metaFile), dryRun);
        }
        logger.info("End");
    }


    public static void main(String[] args) {

        dryRun = true;

        BlobServiceClient serviceClient =
                new BlobServiceClientBuilder()
                        .connectionString(BlobTool.createConnectionString("",""))
                        .buildClient();

        BlobContainerClient cont = serviceClient.getBlobContainerClient("etl-source");

        Map<String, MetaFile> metaFilesMap = traverseAndFixFilesOnly(cont);

        fixMetaFilesOnly(cont, metaFilesMap);

        logger.info(":: There are {} allBlobs files in the container", allBlobs);
        logger.info(":: There are {} renamed data files in the container", renamedDataFiles);
        logger.info(":: There are {} changed meta files", metaFilesMap.size());

    }




}
