package mkovalev.airflow.entities;

import java.util.Map;

public record Creds(String url, Map<String, String> props) {
}
