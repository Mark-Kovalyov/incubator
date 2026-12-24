package mkovalev.airflow.entities;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

public class AirflowDagRunResponce {
    @JsonProperty("conf")
    public Map<String, Object> conf;

    @JsonProperty("dag_id")
    public String dagId;

    @JsonProperty("dag_run_id")
    public String dagRunId;

    @JsonProperty("data_interval_end")
    public String dataIntervalEnd;

    @JsonProperty("data_interval_start")
    public String dataIntervalStart;

    @JsonProperty("end_date")
    public String endDate;

    @JsonProperty("execution_date")
    public String executionDate;

    @JsonProperty("external_trigger")
    public Boolean externalTrigger;

    @JsonProperty("last_scheduling_decision")
    public String lastSchedulingDecision;

    @JsonProperty("logical_date")
    public String logicalDate;

    @JsonProperty("run_type")
    public String runType;

    @JsonProperty("start_date")
    public String startDate;

    @JsonProperty("state")
    public String state;
}
