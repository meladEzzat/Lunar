# 🚀 Rocket Monitoring System

A high-performance, **Event-Driven Architecture (EDA)** microservice built with **Java 21** and **Spring Boot 3**. This system ingests real-time telemetry from multiple rockets, processes state changes in strict sequence, and provides a RESTful dashboard API.

## 🏗️ Architecture Overview
This project implements a **CQRS (Command Query Responsibility Segregation)** pattern to handle high-concurrency rocket telemetry:

1. **Command Layer**: Ingests raw JSON messages via `/messages`. It ensures **At-Least-Once** delivery by persisting events to an **H2 Event Store** with unique constraints to prevent duplicates.
2. **Projector (EDA)**: An internal event listener that reconstructs the rocket's state. It handles **Out-of-Order** messages by enforcing a strict sequence logic ($expected = last + 1$).
3. **Query Layer**: Provides a highly optimized Read Model for the dashboard via `/rockets`, supporting dynamic sorting on all fields.

## 🛠️ Tech Stack
* **Java 21** & **Spring Boot 3.4**
* **Database**: [H2](https://www.h2database.com) (In-Memory/File persistent)
* **Migrations**: [Liquibase](https://www.liquibase.com)
* **Documentation**: [SpringDoc OpenAPI / Swagger](https://springdoc.org)
* **Testing**: JUnit 5, AssertJ, Mockito, and [Awaitility](http://www.awaitility.org)
* **Containerization**: [Docker](https://www.docker.com)

---

## 🚀 Getting Started

### Prerequisites
* [Docker](https://www.docker.comget-started)
* Java 21 and Maven 3.9+

### Option 1: Running with Docker from public repo
I have built and pushed a docker image of the service to dockerhub.com. 
```bash
# Run the image
docker run -d -p 8088:8088 meladbasilius/rocket-service:latest
```

### Option 2: Running with Docker
Build the image and run the container manually:
```bash
# Build the image
docker build -t rocket-service .

# Run the container
docker run -p 8088:8088 rocket-service
```


### Option 3: Running Locally
```bash
mvn clean install
mvn spring-boot:run
```
The API will be available at http://localhost:8088. and the documentation at http://localhost:8088/swagger-ui/index.html

## 🧪 Testing with the Rocket Program
Once the service is running, navigate to your provided test executable folder and run:
```bash
./rockets launch "http://localhost:8088/messages" --message-delay=500ms --concurrency-level=1
```

## 📖 API Documentation
Once the app is started, you can explore and test the endpoints via the Swagger UI:
👉 http://localhost:8088/swagger-ui/index.html

Key Endpoints

| Metode | Endpoint | Beskrivelse               |
| :--- | :--- |:--------------------------|
| `POST` | `/messages` | Ingest rocket events      |
| `GET` | `/rockets` | List all rockets          |
| `GET` | `/rockets/{id}` | Get specific rocket state |

Example Sorting Query:
GET /rockets?sort=speed&dir=desc


## 🛡️ Key Features & Challenges Handled
* **At-Least-Once Delivery:** Handled via unique database constraints on (channel, messageNumber). Duplicate messages are caught and logged gracefully using DataIntegrityViolationException.
* **Out-of-Order Messages:** The Projector logic fetches pending events from the store and only applies them if they match the next expected sequence number, preventing state corruption.
* **Strict Ordering:** Cumulative speed changes (SpeedIncreased/SpeedDecreased) are calculated accurately by ensuring no gaps in the message sequence.
* **Concurrency Control:** Implements Optimistic Locking on the projection table to handle race conditions during high-volume telemetry ingestion.


## 👨‍💻 Running Tests
The project includes a comprehensive test suite covering Unit, Integration, and E2E flows.

`mvn test
`
