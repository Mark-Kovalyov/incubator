package mkovalev.airflow;

import mkovalev.airflow.entities.Creds;
import mkovalev.airflow.v3.CallerV3;

import java.util.Map;
import java.util.Properties;

public class Main {

    public static void main(String[] args) {

        Caller caller = new CallerV3();

        caller.go(new Creds(
                "http://127.0.0.1:8080",
                Map.of("AIRFLOW_JWT_TOKEN", System.getenv("AIRFLOW_JWT_TOKEN"))
        ));
    }

}
