package mkovalev.airflow;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import mkovalev.airflow.entities.DagRunsResponce;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class TestDagRunsResponce {

    @Test
    void roundTripsDagRuns() throws Exception {
        String json = """
                {
                  "dag_runs": [{
                    "dag_run_id": "manual__2026-11-25T22:21:44.215774+00:00",
                    "dag_id": "asset_consumes_1",
                    "logical_date": "2026-11-25T22:21:42Z",
                    "queued_at": "2026-11-25T22:21:44.228912Z",
                    "start_date": "2026-11-25T22:21:45.508746Z",
                    "end_date": "2026-11-25T22:21:56.888418Z",
                    "duration": 11.379672,
                    "data_interval_start": "2026-11-25T22:21:42Z",
                    "data_interval_end": "2026-11-25T22:21:42Z",
                    "run_after": "2026-11-25T22:21:44.215774Z",
                    "last_scheduling_decision": "2026-11-25T22:21:56.886689Z",
                    "run_type": "manual",
                    "state": "success",
                    "triggered_by": "ui",
                    "triggering_user_name": "admin",
                    "conf": {"nested": {"enabled": true}, "items": [1, "two"]},
                    "note": null,
                    "dag_versions": [{
                      "id": "01a214b6-45a9-7a2d-b9f3-7e032866d3e9",
                      "version_number": 1,
                      "dag_id": "asset_consumes_1",
                      "bundle_name": "example_dags",
                      "bundle_version": null,
                      "created_at": "2026-11-25T21:56:59.433028Z",
                      "dag_display_name": "asset_consumes_1",
                      "bundle_url": null
                    }],
                    "bundle_version": null,
                    "dag_display_name": "asset_consumes_1",
                    "partition_key": null,
                    "partition_date": null,
                    "team_name": null
                  }],
                  "total_entries": 2,
                  "total_entries_limit": null,
                  "next_cursor": null,
                  "previous_cursor": null
                }
                """;
        ObjectMapper mapper = new ObjectMapper();
        DagRunsResponce response = mapper.readValue(json, DagRunsResponce.class);

        assertEquals(2L, response.totalEntries);
        assertEquals("asset_consumes_1", response.dagRuns.get(0).dagId);
        assertEquals(11.379672, response.dagRuns.get(0).duration);
        assertEquals(1, response.dagRuns.get(0).dagVersions.get(0).versionNumber);
        assertNull(response.dagRuns.get(0).note);
        assertNull(response.totalEntriesLimit);
        JsonNode original = mapper.readTree(json);
        assertEquals(original, mapper.readTree(mapper.writeValueAsString(response)));
    }

    @Test
    void handlesNullableRunValuesAndPagination() throws Exception {
        String json = """
                {"dag_runs": [{"duration": null, "start_date": null, "dag_versions": [],
                               "conf": {}}], "total_entries": 1, "total_entries_limit": 10,
                 "next_cursor": "next", "previous_cursor": "previous"}
                """;
        DagRunsResponce response = new ObjectMapper().readValue(json, DagRunsResponce.class);

        assertNull(response.dagRuns.get(0).duration);
        assertNull(response.dagRuns.get(0).startDate);
        assertEquals(0, response.dagRuns.get(0).dagVersions.size());
        assertEquals(10L, response.totalEntriesLimit);
        assertEquals("next", response.nextCursor);
        assertEquals("previous", response.previousCursor);
    }
}
