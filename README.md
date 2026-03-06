# Student Performance Agent with MCP Toolbox

This repository demonstrates how to build an AI-powered agent application using the **MCP Toolbox Java SDK**. 

The project consists of two main components:
1.  **Data Generator (`datagen`)**: A Python script to populate a BigQuery dataset with synthetic student performance data.
2.  **Performance Analyzer (`performance-analyzer`)**: A Spring Boot application that uses the MCP Toolbox to chat with the data.

## 1. Data Generator (Python)

Before running the agent, you need to populate the database.

### Prerequisites
*   Google Cloud SDK installed and authenticated (`gcloud auth login`)
*   A Google Cloud Project

### Setup and Run
1.  Navigate to the `datagen` directory:
    ```bash
    cd datagen
    ```
2.  (Optional) Create a virtual environment:
    ```bash
    python3 -m venv .venv
    source .venv/bin/activate
    ```
3.  Install dependencies:
    ```bash
    pip install -r requirements.txt
    ```
4.  Run the generator:
    ```bash
    python3 load_data.py
    ```
    This creates a `students` dataset and `performance` table in BigQuery, and adds all the records to it.

## 2. Performance Analyzer (Java)

The core application is a Java Spring Boot service that exposes a chat interface. It uses the **MCP Toolbox Java SDK** to securely map natural language questions to SQL queries defined in `tools.yaml`.

### Prerequisites
*   **Java 17+**
*   **Maven**
*   **Vertex AI API** enabled in your Google Cloud Project.

### Deploying MCP Toolbox Java SDK on Cloud Run

Follow all the steps in the documentation. Including the authentication part. This is critical.

```
https://googleapis.github.io/genai-toolbox/how-to/deploy_toolbox/
```

Once the toolbox is deployed onto Cloud Run, you will get the URL of the deployed toolbox. It will look something like this:

```
https://toolbox-<projectId>.<region>.run.app/mcp
```

Replce the `mcp.toolbox.base-url` property in `application.properties` with the URL you get from the deployment. Ensure you end it with `/mcp`.

### Configuration
1.  Navigate to the analyzer directory:
    ```bash
    cd performance-analyzer
    ```

2.  Open `src/main/resources/application.properties` and ensure `spring.cloud.gcp.project-id` matches your project ID (or let it default to the `GOOGLE_CLOUD_PROJECT` environment variable).

### Running the Application
1.  Build and run using Maven:
    ```bash
    mvn spring-boot:run
    ```
2.  Once started, open your browser to **http://localhost:8080**.

### Deploying to Cloud Run

Deploy the application to Cloud Run directly from source:

1.  Make sure you are in the analyzer directory:
    ```bash
    cd performance-analyzer
    ```

2.  Run the deploy command (replace `[YOUR_PROJECT_ID]` with your actual project ID):
    ```bash
    gcloud run deploy student-performance-analyzer \
      --source . \
      --region us-central1 \
      --allow-unauthenticated \
      --project [YOUR_PROJECT_ID]
    ```

### Features & Suggested Queries
The agent can answer questions by dynamically executing SQL based on your intent. Try asking:

*   *"What is the average exam score?"* (Uses `calculate_average_score`)
*   *"List the top 5 students."* (Uses `get_top_students`)
*   *"How does parental involvement impact scores?"* (Uses `analyze_parental_involvement`)
*   *"Count students by learning disabilities."* (Uses `count_students_by_category`)

The mapping between these questions and the SQL logic is defined in `src/main/resources/tools.yaml`.
