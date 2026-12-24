package mayton.azure;

import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import com.azure.storage.blob.models.BlobContainerProperties;
import com.azure.storage.blob.models.BlobProperties;
import org.apache.commons.codec.binary.Hex;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;

public class App {

    public static void main(String[] args) throws FileNotFoundException {

        String connStr =
                "DefaultEndpointsProtocol=https;" +
                "AccountName=demomkovalev;" +
                "AccountKey=***************************************************************************==;";

        BlobServiceClient blobServiceClient = new BlobServiceClientBuilder().connectionString(connStr).buildClient();
        String containerName = "democont";
        BlobContainerClient containerClient = null;
        try{
            containerClient = blobServiceClient.createBlobContainer(containerName);
        } catch (Exception ex) {
            containerClient = blobServiceClient.getBlobContainerClient(containerName);
        }
        BlobClient blobClient = containerClient.getBlobClient("01angelb.jpg");
        BlobProperties props = blobClient.getProperties();
        byte[] md5 = props.getContentMd5();
        String md5s = Hex.encodeHexString(md5);
        System.out.println("The MD5 sum is : " + md5s);
        System.out.println();

    }
}
