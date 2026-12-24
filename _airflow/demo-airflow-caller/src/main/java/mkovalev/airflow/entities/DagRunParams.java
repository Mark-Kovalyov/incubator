package mkovalev.airflow.entities;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public class DagRunParams {

    @JsonProperty("labels")
    public Map<String, String> labels;

    @JsonProperty("ETL_TOOLS_ARTIFACT_VERSION")
    public String etlToolsArtifactVersion;

    @JsonProperty("TASKS")
    public List<String> tasks;

    @JsonProperty("RUN_LOG_ENABLED")
    public boolean runLogEnabled;

    @JsonProperty("CONF_PARAM_OVERRIDES")
    public String confParamOverrides;

    // -------------------- Migrate

    @JsonProperty("spark_conf_migrate_dag_tables_num_workers")
    public int sparkConfMigrateDagTablesNumWorkers;

    @JsonProperty("spark_conf_migrate_dag_tables_worker_node_type_id")
    public String sparkConfMigrateDagTablesWorkerNodeTypeId;

    @JsonProperty("spark_conf_migrate_dag_tables_driver_node_type_id")
    public String sparkConfMigrateDagTablesDriverNodeTypeId;

    @JsonProperty("spark_conf_migrate_dag_tables_databricks_runtime_version")
    public String sparkConfMigrateDagTablesDatabricksRuntimeVersion;

    @JsonProperty("spark_conf_migrate_dag_tables_data_security_mode")
    public String sparkConfMigrateDagTablesDataSecurityMode;

    @JsonProperty("spark_conf_migrate_dag_tables_additional_spark_conf")
    public String sparkConfMigrateDagTablesAdditionalSparkConf;

    @JsonProperty("migrate_dag_tables_timeout")
    public int migrateDagTablesTimeout;

    // -------------------- Combined ETL Steps

    @JsonProperty("spark_conf_combined_etl_steps_num_workers")
    public int sparkConfCombinedEtlStepsNumWorkers;

    @JsonProperty("spark_conf_combined_etl_steps_worker_node_type_id")
    public String sparkConfCombinedEtlStepsWorkerNodeTypeId;

    @JsonProperty("spark_conf_combined_etl_steps_driver_node_type_id")
    public String sparkConfCombinedEtlStepsDriverNodeTypeId;

    @JsonProperty("spark_conf_combined_etl_steps_databricks_runtime_version")
    public String sparkConfCombinedEtlStepsDatabricksRuntimeVersion;

    @JsonProperty("spark_conf_combined_etl_steps_data_security_mode")
    public String sparkConfCombinedEtlStepsDataSecurityMode;

    @JsonProperty("spark_conf_combined_etl_steps_additional_spark_conf")
    public String sparkConfCombinedEtlStepsAdditionalSparkConf;

    @JsonProperty("combined_etl_steps_timeout")
    public int combinedEtlStepsTimeout;

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof DagRunParams that)) {
            return false;
        }
        return runLogEnabled == that.runLogEnabled
                && sparkConfMigrateDagTablesNumWorkers == that.sparkConfMigrateDagTablesNumWorkers
                && migrateDagTablesTimeout == that.migrateDagTablesTimeout
                && sparkConfCombinedEtlStepsNumWorkers == that.sparkConfCombinedEtlStepsNumWorkers
                && combinedEtlStepsTimeout == that.combinedEtlStepsTimeout
                && Objects.equals(labels, that.labels)
                && Objects.equals(etlToolsArtifactVersion, that.etlToolsArtifactVersion)
                && Objects.equals(tasks, that.tasks)
                && Objects.equals(confParamOverrides, that.confParamOverrides)
                && Objects.equals(sparkConfMigrateDagTablesWorkerNodeTypeId, that.sparkConfMigrateDagTablesWorkerNodeTypeId)
                && Objects.equals(sparkConfMigrateDagTablesDriverNodeTypeId, that.sparkConfMigrateDagTablesDriverNodeTypeId)
                && Objects.equals(sparkConfMigrateDagTablesDatabricksRuntimeVersion, that.sparkConfMigrateDagTablesDatabricksRuntimeVersion)
                && Objects.equals(sparkConfMigrateDagTablesDataSecurityMode, that.sparkConfMigrateDagTablesDataSecurityMode)
                && Objects.equals(sparkConfMigrateDagTablesAdditionalSparkConf, that.sparkConfMigrateDagTablesAdditionalSparkConf)
                && Objects.equals(sparkConfCombinedEtlStepsWorkerNodeTypeId, that.sparkConfCombinedEtlStepsWorkerNodeTypeId)
                && Objects.equals(sparkConfCombinedEtlStepsDriverNodeTypeId, that.sparkConfCombinedEtlStepsDriverNodeTypeId)
                && Objects.equals(sparkConfCombinedEtlStepsDatabricksRuntimeVersion, that.sparkConfCombinedEtlStepsDatabricksRuntimeVersion)
                && Objects.equals(sparkConfCombinedEtlStepsDataSecurityMode, that.sparkConfCombinedEtlStepsDataSecurityMode)
                && Objects.equals(sparkConfCombinedEtlStepsAdditionalSparkConf, that.sparkConfCombinedEtlStepsAdditionalSparkConf);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                labels,
                etlToolsArtifactVersion,
                tasks,
                runLogEnabled,
                confParamOverrides,
                sparkConfMigrateDagTablesNumWorkers,
                sparkConfMigrateDagTablesWorkerNodeTypeId,
                sparkConfMigrateDagTablesDriverNodeTypeId,
                sparkConfMigrateDagTablesDatabricksRuntimeVersion,
                sparkConfMigrateDagTablesDataSecurityMode,
                sparkConfMigrateDagTablesAdditionalSparkConf,
                migrateDagTablesTimeout,
                sparkConfCombinedEtlStepsNumWorkers,
                sparkConfCombinedEtlStepsWorkerNodeTypeId,
                sparkConfCombinedEtlStepsDriverNodeTypeId,
                sparkConfCombinedEtlStepsDatabricksRuntimeVersion,
                sparkConfCombinedEtlStepsDataSecurityMode,
                sparkConfCombinedEtlStepsAdditionalSparkConf,
                combinedEtlStepsTimeout
        );
    }

}
