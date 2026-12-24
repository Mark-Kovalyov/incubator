package mkovalev.airflow.entities;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

public class DagRunsResponce {

    @JsonProperty("dag_runs")
    public List<DagRun> dagRuns;

    @JsonProperty("total_entries")
    public Long totalEntries;

    @JsonProperty("total_entries_limit")
    public Long totalEntriesLimit;

    @JsonProperty("next_cursor")
    public String nextCursor;

    @JsonProperty("previous_cursor")
    public String previousCursor;

    public static class DagRun {
        @JsonProperty("dag_run_id")
        public String dagRunId;

        @JsonProperty("dag_id")
        public String dagId;

        @JsonProperty("logical_date")
        public String logicalDate;

        @JsonProperty("queued_at")
        public String queuedAt;

        @JsonProperty("start_date")
        public String startDate;

        @JsonProperty("end_date")
        public String endDate;

        @JsonProperty("duration")
        public Double duration;

        @JsonProperty("data_interval_start")
        public String dataIntervalStart;

        @JsonProperty("data_interval_end")
        public String dataIntervalEnd;

        @JsonProperty("run_after")
        public String runAfter;

        @JsonProperty("last_scheduling_decision")
        public String lastSchedulingDecision;

        @JsonProperty("run_type")
        public String runType;

        @JsonProperty("state")
        public String state;

        @JsonProperty("triggered_by")
        public String triggeredBy;

        @JsonProperty("triggering_user_name")
        public String triggeringUserName;

        @JsonProperty("conf")
        public Map<String, Object> conf;

        @JsonProperty("note")
        public String note;

        @JsonProperty("dag_versions")
        public List<DagVersion> dagVersions;

        @JsonProperty("bundle_version")
        public String bundleVersion;

        @JsonProperty("dag_display_name")
        public String dagDisplayName;

        @JsonProperty("partition_key")
        public String partitionKey;

        @JsonProperty("partition_date")
        public String partitionDate;

        @JsonProperty("team_name")
        public String teamName;
    }

    public static class DagVersion {
        @JsonProperty("id")
        public String id;

        @JsonProperty("version_number")
        public Integer versionNumber;

        @JsonProperty("dag_id")
        public String dagId;

        @JsonProperty("bundle_name")
        public String bundleName;

        @JsonProperty("bundle_version")
        public String bundleVersion;

        @JsonProperty("created_at")
        public String createdAt;

        @JsonProperty("dag_display_name")
        public String dagDisplayName;

        @JsonProperty("bundle_url")
        public String bundleUrl;
    }
}
