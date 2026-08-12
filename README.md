# Crash analysis and monitoring using Docker, Grafana, Loki, and Promtail

## Overview

This project demonstrates how to build a Spring Boot REST API, run it inside a Docker container, intentionally trigger a JVM `OutOfMemoryError`, and monitor the application using **Grafana**, **Loki**, and **Promtail**.

The goal is to simulate a production crash scenario and identify the exact root cause of the failure using centralized log monitoring.

## Architecture

```text
Client
   |
   v
Spring Boot REST API
   |
   v
Docker Container (crashdemo-container)
   |
   v
Promtail (collects Docker logs)
   |
   v
Loki (stores logs)
   |
   v
Grafana (visualizes and queries logs)
```

## Technologies used

* Java 17
* Spring Boot
* Maven
* Docker
* Docker Compose
* Grafana
* Loki
* Promtail

## Project structure

```text
crashdemo/
├── src/
│   ├── main/
│   │   ├── java/
│   │   └── resources/
│   │       ├── application.properties
│   │       └── logback-spring.xml
├── monitoring/
│   ├── loki-config.yml
│   └── promtail-config.yml
├── Dockerfile
├── docker-compose.yml
├── pom.xml
└── README.md
```

## API endpoint

### Trigger crash

```http
GET /api/crash
```

This endpoint intentionally exhausts JVM memory and throws:

```text
java.lang.OutOfMemoryError: Java heap space
```

## Build the application

Generate the executable JAR:

```bash
mvn clean package
```

## Build the Docker image

```bash
docker build -t crashdemo-app .
```

## Run the application

```bash
docker run -d --name crashdemo-container -p 8080:8080 --restart always crashdemo-app
```

## Start the monitoring stack

```bash
docker compose up -d
```

This starts:

* crashdemo-container
* grafana
* loki
* promtail

## Access Grafana

URL:

```text
http://localhost:3000
```

Default credentials:

```text
Username: admin
Password: admin
```

## Configure Loki data source

In Grafana:

* Connections
* Add data source
* Select **Loki**
* URL:

```text
http://loki:3100
```

Click **Save & Test**.

## View application logs

Open **Explore** in Grafana and run:

```logql
{container="crashdemo-container"}
```

To filter the crash:

```logql
{container="crashdemo-container"} |= "OutOfMemoryError"
```

## Crash analysis

The logs identify the exact root cause.

### Exception

```text
java.lang.OutOfMemoryError: Java heap space
```

### Service

```text
CrashService.crashApplication
```

### Controller

```text
CrashController.crash
```

### Line number

```text
CrashService.java:17
```

Grafana displays the complete stack trace, allowing quick root cause analysis.

## Verify container restart

Check Docker restart count:

```bash
docker inspect crashdemo-container --format="{{.RestartCount}}"
```

Example:

```text
2
```

This confirms that Docker automatically restarted the container after the crash.

## Monitoring implementation

I integrated **Grafana, Loki, and Promtail** as the monitoring solution.

### Promtail

* Collects logs from Docker containers.
* Adds container labels.
* Sends logs to Loki.

### Loki

* Stores and indexes logs.
* Enables LogQL queries.

### Grafana

* Visualizes logs.
* Filters logs by container.
* Displays stack traces and exceptions.

## What I learned

* Docker images vs containers.
* JVM memory configuration (`-Xmx`, `-Xms`).
* Heap dump generation.
* Automatic container restart using `--restart always`.
* Centralized logging with Grafana and Loki.
* Log filtering using LogQL.
* Root cause analysis using stack traces.
* Monitoring Dockerized Spring Boot applications.

## Outcome

I successfully:

* Created a crashing REST API.
* Containerized the application.
* Triggered `OutOfMemoryError`.
* Generated a heap dump.
* Collected logs with Promtail.
* Stored logs in Loki.
* Visualized logs in Grafana.
* Identified the exact class, method, and line number responsible for the crash.
* Verified automatic container restart using Docker restart count.
