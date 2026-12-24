#!/bin/bash

curl -H "Authorization: Bearer $AIRFLOW_API_TOKEN" \
     -H "Accept: application/json" \
     http://127.0.0.1:8080/api/v2/dags/asset_consumes_1/dagRuns
