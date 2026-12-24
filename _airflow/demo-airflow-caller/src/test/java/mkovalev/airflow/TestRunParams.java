package mkovalev.airflow;

import com.fasterxml.jackson.databind.ObjectMapper;
import mkovalev.airflow.entities.DagRunParams;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TestRunParams {


    @Test
    void test() throws Exception {
        String json = """    
                {
                    "labels": {
                        "monitoring": "etl"
                    },
                    "ETL_TOOLS_ARTIFACT_VERSION": "1.3.1985",
                    "TASKS": [
                        "check_for_files_in_source",
                        "preliminary_checks",
                        "migrate_dag_tables",
                        "combined_etl_steps",
                        "move_malformed_files",
                        "create_errors_in_staging_log",
                        "put_files_to_archive"
                    ],
                    "RUN_LOG_ENABLED": true,
                    "CONF_PARAM_OVERRIDES": "",
                    "spark_conf_migrate_dag_tables_num_workers": 12,
                    "spark_conf_migrate_dag_tables_worker_node_type_id": "Standard_DS14_v2",
                    "spark_conf_migrate_dag_tables_driver_node_type_id": "Standard_DS3_v2",
                    "spark_conf_migrate_dag_tables_databricks_runtime_version": "15.4.x-scala2.12",
                    "spark_conf_migrate_dag_tables_data_security_mode": "SINGLE_USER",
                    "spark_conf_migrate_dag_tables_additional_spark_conf": "spark.driver.extraJavaOptions: -Xss4m, spark.executor.extraJavaOptions: -Xss4m, spark.sql.shuffle.partitions: 4000",
                    "migrate_dag_tables_timeout": 300,
                    "spark_conf_combined_etl_steps_num_workers": 0,
                    "spark_conf_combined_etl_steps_worker_node_type_id": "Standard_DS3_v2",
                    "spark_conf_combined_etl_steps_driver_node_type_id": "Standard_D8s_v3",
                    "spark_conf_combined_etl_steps_databricks_runtime_version": "15.4.x-scala2.12",
                    "spark_conf_combined_etl_steps_data_security_mode": "SINGLE_USER",
                    "spark_conf_combined_etl_steps_additional_spark_conf": "",
                    "combined_etl_steps_timeout": 600
                }
                """;
        DagRunParams drp = new DagRunParams();
        drp.labels = Map.of("monitoring", "etl");
        drp.etlToolsArtifactVersion = "1.3.1985";
        drp.tasks = List.of(
                "check_for_files_in_source",
                "preliminary_checks",
                "migrate_dag_tables",
                "combined_etl_steps",
                "move_malformed_files",
                "create_errors_in_staging_log",
                "put_files_to_archive"
        );
        drp.runLogEnabled = true;
        drp.confParamOverrides = "";
        drp.sparkConfMigrateDagTablesNumWorkers = 12;
        drp.sparkConfMigrateDagTablesWorkerNodeTypeId = "Standard_DS14_v2";
        drp.sparkConfMigrateDagTablesDriverNodeTypeId = "Standard_DS3_v2";
        drp.sparkConfMigrateDagTablesDatabricksRuntimeVersion = "15.4.x-scala2.12";
        drp.sparkConfMigrateDagTablesDataSecurityMode = "SINGLE_USER";
        drp.sparkConfMigrateDagTablesAdditionalSparkConf = "spark.driver.extraJavaOptions: -Xss4m, spark.executor.extraJavaOptions: -Xss4m, spark.sql.shuffle.partitions: 4000";
        drp.migrateDagTablesTimeout = 300;
        drp.sparkConfCombinedEtlStepsNumWorkers = 0;
        drp.sparkConfCombinedEtlStepsWorkerNodeTypeId = "Standard_DS3_v2";
        drp.sparkConfCombinedEtlStepsDriverNodeTypeId = "Standard_D8s_v3";
        drp.sparkConfCombinedEtlStepsDatabricksRuntimeVersion = "15.4.x-scala2.12";
        drp.sparkConfCombinedEtlStepsDataSecurityMode = "SINGLE_USER";
        drp.sparkConfCombinedEtlStepsAdditionalSparkConf = "";
        drp.combinedEtlStepsTimeout = 600;

        DagRunParams parsed = new ObjectMapper().readValue(json, DagRunParams.class);

        assertEquals(drp, parsed);
    }
}
