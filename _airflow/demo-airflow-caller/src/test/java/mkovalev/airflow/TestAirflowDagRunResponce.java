package mkovalev.airflow;

import com.fasterxml.jackson.databind.ObjectMapper;
import mkovalev.airflow.entities.AirflowDagRunResponce;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestAirflowDagRunResponce {

    @Test
    void roundTripsDagRunResponse() throws Exception {
        String json = """
                {
                  "conf": {},
                  "dag_id": "daily-promo-attribute",
                  "dag_run_id": "manual__2026-11-28T14:40:24.095398+00:00",
                  "data_interval_end": "2026-11-28T14:40:24.095398+00:00",
                  "data_interval_start": "2026-11-28T14:40:24.095398+00:00",
                  "end_date": null,
                  "execution_date": "2026-11-28T14:40:24.095398+00:00",
                  "external_trigger": true,
                  "last_scheduling_decision": null,
                  "logical_date": "2026-11-28T14:40:24.095398+00:00",
                  "run_type": "manual",
                  "start_date": null,
                  "state": "queued"
                }
                """;
        ObjectMapper mapper = new ObjectMapper();
        AirflowDagRunResponce response = mapper.readValue(json, AirflowDagRunResponce.class);

        assertEquals("daily-promo-attribute", response.dagId);
        assertEquals("manual__2026-11-28T14:40:24.095398+00:00", response.dagRunId);
        assertTrue(response.externalTrigger);
        assertNull(response.endDate);
        assertNull(response.startDate);
        assertNull(response.lastSchedulingDecision);
        assertEquals(mapper.readTree(json), mapper.readTree(mapper.writeValueAsString(response)));
    }

    @Test
    void handlesNestedConfAndCompletedRun() throws Exception {
        String json = """
                {
                  "conf": {"nested": {"enabled": true}, "items": [1, "two"]},
                  "dag_id": "example",
                  "dag_run_id": "scheduled__example",
                  "data_interval_end": null,
                  "data_interval_start": null,
                  "end_date": "2026-11-28T14:45:00Z",
                  "execution_date": null,
                  "external_trigger": false,
                  "last_scheduling_decision": "2026-11-28T14:45:00Z",
                  "logical_date": null,
                  "run_type": "scheduled",
                  "start_date": "2026-11-28T14:40:00Z",
                  "state": "success"
                }
                """;
        ObjectMapper mapper = new ObjectMapper();
        AirflowDagRunResponce response = mapper.readValue(json, AirflowDagRunResponce.class);

        assertEquals(Map.of("enabled", true), response.conf.get("nested"));
        assertEquals(List.of(1, "two"), response.conf.get("items"));
        assertEquals(Boolean.FALSE, response.externalTrigger);
        assertEquals("2026-11-28T14:45:00Z", response.endDate);
        assertEquals(mapper.readTree(json), mapper.readTree(mapper.writeValueAsString(response)));
    }
}
