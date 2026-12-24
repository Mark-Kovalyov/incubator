package mkovalev.airflow;

import com.fasterxml.jackson.databind.ObjectMapper;
import mkovalev.airflow.entities.Creds;
import mkovalev.airflow.entities.DagRunParams;
import mkovalev.airflow.entities.DagRunsResponce;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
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
import java.util.Map;
import java.util.Properties;



public class AirflowClient {

    static final Logger logger = LoggerFactory.getLogger("AirflowClient");

    private final Creds creds;
    private CloseableHttpClient httpclient;

    public AirflowClient(Creds creds) {
        this.creds = creds;
        this.httpclient = HttpClients.createDefault();
    }

    public void runDag(String dagId, DagRunParams dagRunParams) {
        String dagRunsUrl = creds.url() + "/api/v2/dags/" + dagId + "/dagRuns";

        HttpPost listDagRuns = new HttpPost(dagRunsUrl);

    }

    public DagRunsResponce listDagRuns(String dagId) throws Exception {

        String dagRunsUrl = creds.url() + "/api/v2/dags/" + dagId + "/dagRuns";

        HttpGet listDagRuns = new HttpGet(dagRunsUrl);

        String user = creds.props().get("AIRFLOW_USER");
        String pwd = creds.props().get("AIRFLOW_PASSWORD");
        listDagRuns.addHeader(HttpHeaders.AUTHORIZATION, "Basic " + Base64.getEncoder().encodeToString((user + ":" + pwd).getBytes(StandardCharsets.UTF_8)));

        listDagRuns.addHeader(HttpHeaders.ACCEPT, "application/json");
        listDagRuns.setEntity(new StringEntity(""));

        CloseableHttpResponse response = httpclient.execute(listDagRuns);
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


        return null;


    }

    public static void main(String[] args) throws Exception {


        Creds creds = new Creds(
                "https://airflow.example.com",
                Map.of(
                        "AIRFLOW_USER", System.getenv("AIRFLOW_USER"),
                        "AIRFLOW_PASSWORD", System.getenv("AIRFLOW_PASSWORD")
                )
        );


        AirflowClient client = new AirflowClient(creds);
        DagRunsResponce response = client.listDagRuns("demo");

        if (!response.dagRuns.isEmpty()) {
            response.dagRuns.get(0).state = "success";

        }

    }

}
