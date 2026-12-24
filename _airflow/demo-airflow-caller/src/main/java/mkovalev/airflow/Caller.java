package mkovalev.airflow;

import com.fasterxml.jackson.databind.ObjectMapper;
import mkovalev.airflow.entities.Creds;
import mkovalev.airflow.entities.DagRunsResponce;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.classic.methods.HttpUriRequestBase;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.HttpHeaders;
import org.apache.hc.core5.http.HttpStatus;
import org.apache.hc.core5.http.ParseException;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class Caller {


    static Logger logger = LoggerFactory.getLogger("caller");

    public void configureHeaders(HttpUriRequestBase httpPost, Creds creds) {
        // TODO:
    }

    public String apiPrefix() {
        return null;
    }

    public void go(Creds creds) {

        logger.info("{}", creds.url());

        String dagId = "asset_consumes_1";

        try (CloseableHttpClient httpclient = HttpClients.createDefault()) {

            String dagRunsUrl = creds.url() + apiPrefix() + dagId + "/dagRuns";

            logger.info("{}", dagRunsUrl);

            // TODO: Register Session:
            HttpGet listDagRuns = new HttpGet(dagRunsUrl);
            configureHeaders(listDagRuns, creds);
            listDagRuns.addHeader(HttpHeaders.ACCEPT,        "application/json");
            listDagRuns.setEntity(new StringEntity(""));

            try (CloseableHttpResponse response = httpclient.execute(listDagRuns)) {
                logger.info("code     = {}", response.getCode());
                if (response.getCode() != HttpStatus.SC_OK) {
                    logger.warn("responce = {}", response.getReasonPhrase());
                    return;
                }
                HttpEntity entity = response.getEntity();
                if (entity == null || entity.getContentLength() == 0) {
                    logger.warn("responce = null");
                } else {
                    String json = EntityUtils.toString(entity);
                    logger.info("responce = {}", json);
                    ObjectMapper mapper = new ObjectMapper();
                    DagRunsResponce dagRunsResponce = mapper.readValue(json, DagRunsResponce.class);
                    logger.info("Dag runs = {}", dagRunsResponce.dagRuns.size());
                }
            }

        } catch (IOException | ParseException e) {
            logger.error("Error {}", e.getMessage());
        }

    }

}
