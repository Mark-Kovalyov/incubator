# SKILLS.md

# Java Apache Airflow REST API Client

## 1. Project Overview

Develop a Java application that communicates with multiple Apache Airflow instances through their REST APIs.

The application must support:
- Connecting to multiple Airflow instances.
- Authentication using username and password.
- Executing DAGs.
- Checking DAG run status.
- Monitoring existing DAG runs.
- Running operations against multiple instances concurrently.

## 2. Technology Stack

- Java 21+
- Maven
- Apache HttpClient 5
- Jackson for JSON processing
- SLF4J + Logback for logging
- JUnit 5 for testing
- YAML configuration (SnakeYAML)

Avoid Spring Framework.

Prefer standard Java APIs and lightweight dependencies.

## 3. Architecture

Use the following logical components:

```text
Application
    |
    v
AirflowController
    |
    +---- AirflowInstanceManager
    |         |
    |         +---- AirflowInstance 1
    |         +---- AirflowInstance 2
    |         +---- AirflowInstance N
    |
    +---- AirflowClient
              |
              +---- Authentication
              +---- REST API
              +---- JSON Processing
```

### AirflowController

Responsible for coordinating operations across multiple Airflow instances.

### AirflowInstanceManager

Responsible for:
- Loading instance configuration.
- Maintaining configured instances.
- Creating Airflow clients.
- Managing concurrent execution.

### AirflowClient

Responsible for communication with one Airflow instance.

Each client must maintain its own authentication state.

### Authentication

Implement username/password authentication.

Requirements