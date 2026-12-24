package mkovalev.airflow.v3;

import mkovalev.airflow.Caller;
import mkovalev.airflow.entities.Creds;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.classic.methods.HttpUriRequestBase;
import org.apache.hc.core5.http.HttpHeaders;

public class CallerV3 extends Caller {

    @Override
    public String apiPrefix() {
        return "/api/v2/dags/";
    }

    @Override
    public void configureHeaders(HttpUriRequestBase httpPost, Creds creds) {
        httpPost.addHeader(
                HttpHeaders.AUTHORIZATION,
                "Bearer " + creds.props().get("AIRFLOW_API_TOKEN"));
    }
}
