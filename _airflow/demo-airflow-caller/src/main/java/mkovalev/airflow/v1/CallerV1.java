package mkovalev.airflow.v1;

import mkovalev.airflow.Caller;
import mkovalev.airflow.entities.Creds;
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
import java.util.List;
import java.util.Map;
import java.util.Properties;

public class CallerV1 extends Caller {



    @Override
    public void configureHeaders(HttpUriRequestBase httpPost, Creds creds) {
        String user = creds.props().get("AIRFLOW_USER");
        String pwd = creds.props().get("AIRFLOW_PASSWORD");
        httpPost.addHeader(HttpHeaders.AUTHORIZATION, "Basic " + Base64.getEncoder().encodeToString((user + ":" + pwd).getBytes(StandardCharsets.UTF_8)));
    }

    @Override
    public String apiPrefix() {
        return "";
    }

    public static void main(String[] args) {
        String host = System.getenv("AIRFLOW_HOST");
        String pwd = System.getenv("AIRFLOW_PASSWORD");
        List<Creds> credsList = List.of(
                new Creds(
                        host,
                        Map.of(
                                "AIRFLOW_USER", System.getenv("AIRFLOW_USER"),
                                "AIRFLOW_PASSWORD", System.getenv("AIRFLOW_PASSWORD"))
                        )
        );
        for (Creds creds : credsList) {
            dagRuns(creds);
        }

    }

    public static void dagRuns(Creds creds) {



    }


}
