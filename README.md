# Westminster Smart Campus API

### RESTful Service Architecture using JAX-RS

---

## Project Overview

The **Westminster Smart Campus API** is a RESTful backend system developed using **Java, JAX-RS (Jersey), and Grizzly HTTP Server**.

It simulates a smart campus environment where:

* Rooms are managed
* Sensors are deployed within rooms
* Sensor readings are recorded and monitored

The system uses **in-memory storage (HashMap & ArrayList)** as required by the assignment.

---

### Features

| Module                | Features                                                                                    |
| --------------------- | ------------------------------------------------------------------------------------------- |
| **Room Management**   | Create room, Get all rooms, Get room by ID, Delete room (with validation)                   |
| **Sensor Management** | Register sensor, Fetch sensors, Filter sensors by type (`?type=Temperature`), Delete sensor |
| **Sensor Readings**   | Add readings, Get readings, Auto-update latest sensor value                                 |

---

### Technologies Used

| Technology          | Description               |
| ------------------- | ------------------------- |
| Java (JDK 17+/25)   | Core programming language |
| JAX-RS (Jersey)     | REST API framework        |
| Grizzly HTTP Server | Lightweight HTTP server   |
| Maven               | Build tool                |
| REST API            | Architecture style        |

---

 ### Project Structure

```
com.westminster.smartcampus
│
├── common          → API response wrapper
├── model           → Data models (Room, Sensor, Reading)
├── store           → In-memory storage
├── filter          → Logging filter
│
├── ApiGatewayController.java
├── RoomCatalogController.java
├── SensorHubController.java
├── SensorReadingsController.java
└── Main.java
```
---

#### Base URL

```
http://localhost:8080/api/v1
```
---

### API Endpoints
#### Rooms

| Method | Endpoint    | Description    |
| ------ | ----------- | -------------- |
| POST   | /rooms      | Create a room  |
| GET    | /rooms      | Get all rooms  |
| GET    | /rooms/{id} | Get room by ID |
| DELETE | /rooms/{id} | Delete room    |

#### sensors

| Method | Endpoint                  | Description     |
| ------ | ------------------------- | --------------- |
| POST   | /sensors                  | Register sensor |
| GET    | /sensors                  | Get all sensors |
| GET    | /sensors?type=Temperature | Filter sensors  |
| DELETE | /sensors/{id}             | Delete sensor   |

#### Sensor Readings

| Method | Endpoint               | Description  |
| ------ | ---------------------- | ------------ |
| POST   | /sensors/{id}/readings | Add reading  |
| GET    | /sensors/{id}/readings | Get readings |

---

### Sample Response

####  Create Room

```json
{
  "id": "R101",
  "name": "Computer Lab",
  "capacity": 50,
  "zone": "Block A"
}
```

####  Create Sensor

```json
{
  "id": "S101",
  "type": "Temperature",
  "status": "ACTIVE",
  "currentValue": 25.5,
  "roomId": "R101",
  "unit": "Celsius"
}
```

####  Add Reading

```
{
  "id": "READ1",
  "timestamp": 1713830000000,
  "value": 26.7,
  "source": "system"
}

```

---

### Response Format

#### Success

```json
{
  "status": "200 OK",
  "message": "Success",
  "data": {}
}
```

#### Error

```json
{
  "status": "409 Conflict",
  "message": "Error message",
  "data": null
}
```
---

### Validations Implemented

| Scenario              | Response Code            |
| --------------------- | ------------------------ |
| Duplicate Room ID     | 409 Conflict             |
| Duplicate Sensor ID   | 409 Conflict             |
| Invalid Room ID       | 422 Unprocessable Entity |
| Sensor in Maintenance | 403 Forbidden            |
| Resource Not Found    | 404 Not Found            |

---

#### Logging
``` API Request → GET /api/v1/rooms ```

---

### How to Run
#### Steps
```
git clone https://github.com/AathikaAjmalBasha/WestminsterSmartCampus.git
cd smart-campus
mvn clean install
```
#### Run Application
```
Open in IntelliJ IDEA
Run Main.java
```
#### Access API
```
http://localhost:8080/api/v1
```

---

## Part 1: Service Architecture & Setup

### 1.1 Project & Application Configuration

**Q:** Explain the default lifecycle of a JAX-RS Resource class.

**Answer:**
In JAX-RS, the default lifecycle of a resource class is per-request scoped, meaning a new instance of the resource class is created for each incoming HTTP request. This design ensures that resource instances are not shared across multiple threads, thereby improving thread safety and reducing the risk of unintended side effects between requests.

However, in this project, shared data such as rooms, sensors, and readings are stored in static in-memory data structures (e.g., HashMap and ArrayList). Since these structures are shared across all requests, they are not inherently thread-safe. This architectural decision requires careful handling to avoid concurrency issues such as race conditions or data inconsistency.

To mitigate these risks, the application ensures controlled access to shared collections and avoids complex concurrent modifications. While this approach is sufficient for a lightweight academic project, in a production environment, additional synchronization mechanisms or thread-safe data structures (e.g., ConcurrentHashMap) would be required to ensure data integrity under high concurrency.

---

### 1.2 Discovery Endpoint

**Q:** Why is Hypermedia (HATEOAS) important?

**Answer:**
Hypermedia, often referred to as HATEOAS (Hypermedia as the Engine of Application State), is a key principle of advanced RESTful API design where responses include navigational links to related resources. Instead of relying solely on external documentation, the API dynamically provides clients with available actions and endpoints within each response.

This approach significantly benefits client developers by making the API self-discoverable and easier to use, as clients can navigate the system without prior knowledge of all endpoint structures. It also improves flexibility, as changes to the API structure can be communicated through updated links rather than requiring clients to modify hardcoded URLs.

Compared to static documentation, hypermedia-driven APIs reduce tight coupling between client and server, enhance maintainability, and support more adaptive and scalable integrations.

---

## Part 2: Room Management

### 2.1 Room Resource Implementation

**Q:** Implications of returning IDs vs full objects?

**Answer:**
Returning only room IDs significantly reduces the size of the response payload, which helps minimize network bandwidth usage and improves performance, especially when dealing with large datasets. However, this approach increases client-side complexity, as the client must make additional API calls to retrieve full details for each room, leading to increased latency and multiple round trips.

In contrast, returning full room objects provides complete information in a single response, simplifying client-side processing and improving usability. Although this increases the response size, it reduces the number of API calls required and enhances overall efficiency for most use cases. In this implementation, full room objects are returned to prioritize simplicity, readability, and reduced client-side overhead.

---

### 2.2 Room Deletion & Safety Logic

**Q:** Is DELETE idempotent?

**Answer:**
Yes, the DELETE operation in this implementation is idempotent, as repeated execution of the same request produces a consistent result without causing unintended side effects.

When a DELETE request is sent for a room that exists and has no associated sensors, the room is successfully removed from the system. If the same DELETE request is sent again for the same room, the system returns a 404 Not Found response, indicating that the resource no longer exists. This behavior does not alter the system state further and maintains consistency.

Additionally, if a room contains active sensors, the deletion is blocked with a 409 Conflict response due to business logic constraints. Repeating the DELETE request in this case continues to return the same response, ensuring predictable and stable system behavior. Therefore, the operation adheres to the principles of idempotency in RESTful design.

---

## Part 3: Sensor Operations & Linking

### 3.1 Sensor Resource & Integrity

**Q:** What happens if the client sends a non-JSON format?

**Answer:**
The @Consumes(MediaType.APPLICATION_JSON) annotation specifies that the API endpoint only accepts requests with the Content-Type header set to application/json. If a client sends data in a different format, such as text/plain or application/xml, JAX-RS will not be able to match the request to a suitable resource method.

As a result, the framework automatically returns an HTTP 415 Unsupported Media Type response, indicating that the server cannot process the request due to an incompatible data format. This behavior ensures strict content negotiation and prevents invalid or improperly formatted data from being processed.

By enforcing JSON as the required format, the API maintains consistency, simplifies parsing logic, and reduces the risk of runtime errors caused by unexpected input structures.

---

### 3.2 Filtered Retrieval & Search

**Q:** Why use QueryParam instead of PathParam for filtering?

**Answer:**
Using @QueryParam for filtering allows the API to handle optional and flexible search criteria without altering the core resource structure. Query parameters are designed for filtering, sorting, and refining collections, making them more suitable for dynamic queries.

In contrast, embedding filter criteria within the URL path (e.g., /sensors/type/CO2) treats the filter as a fixed resource hierarchy, which reduces flexibility and complicates endpoint design when multiple filters are required. For example, combining multiple filters in the path can lead to complex and less readable URLs.

The query parameter approach is generally preferred because it supports optional parameters, improves readability, allows easy extension for multiple filters, and aligns with RESTful best practices for querying collections. It also enables better scalability and maintainability as the API evolves.

---

## Part 4: Deep Nesting with Sub-Resources

### 4.1 Sub-Resource Locator Pattern

**Q:** Benefits of Sub-Resource Locator?

**Answer:**
The Sub-Resource Locator pattern enables a clean separation of responsibilities by delegating nested resource handling to dedicated classes. Instead of managing all endpoints within a single controller, the main resource class (e.g., SensorResource) forwards requests to a specialized sub-resource class (e.g., SensorReadingResource) for handling deeper paths such as /sensors/{id}/readings.

This approach significantly improves maintainability and scalability in large APIs. By splitting functionality into smaller, focused classes, the code becomes easier to read, test, and extend. It also reduces the complexity of individual classes, preventing them from becoming overly large and difficult to manage.

In contrast, defining all nested paths within a single controller leads to tightly coupled code, increased duplication, and reduced clarity. The Sub-Resource Locator pattern promotes modular design, making it easier to manage complex resource hierarchies and support future enhancements without impacting unrelated components.

---

### 4.2 Historical Data Management

**Q:** Why update `currentValue` after adding a reading?

**Answer:**
Updating the currentValue field of the parent Sensor object upon the creation of a new reading is essential for maintaining data consistency across the API. The historical readings represent a time-series log of sensor data, while the currentValue field reflects the most recent measurement.

By synchronizing these two representations, the system ensures that clients accessing the sensor resource directly always receive the latest available data without needing to query the readings history separately. This improves performance, reduces redundant API calls, and provides a consistent and accurate view of the sensor’s state.

Without this update mechanism, there would be a risk of inconsistency between the stored readings and the sensor’s current value, leading to outdated or misleading information being presented to clients. Therefore, this side effect is critical for ensuring data integrity and real-time accuracy within the system.

---

## Part 5: Advanced Error Handling & Logging

### 5.1 Resource Conflict (409)

**Answer:**
To enforce business constraints and prevent orphaned data, the system validates whether a room contains active sensors before allowing deletion. If sensors are still assigned, the API blocks the operation and returns an HTTP 409 Conflict response with a structured JSON message explaining that the room is currently in use.

This approach ensures data integrity by preventing inconsistent states within the system. It also aligns with RESTful principles by using appropriate HTTP status codes to clearly communicate the nature of the error to the client.

#### Example:

#### DELETE /api/v1/rooms/R200

```
{
  "status": "409 Conflict",
  "message": "Room cannot be deleted. Sensors are still assigned.",
  "data": null
}
```

---

### 5.2 Dependency Validation (422)

**Q:** Why 422 instead of 404?

**Answer:**
HTTP 422 Unprocessable Entity is considered more semantically accurate because it indicates that the request is syntactically correct but contains invalid data. In this scenario, the JSON payload is well-formed, but the referenced roomId does not exist in the system.

In contrast, a 404 Not Found typically refers to a missing resource identified in the URL, not within the request body. Therefore, using 422 provides a clearer distinction between invalid input data and missing endpoints, improving API clarity and client-side error handling.

#### Example:

#### POST /api/v1/sensors

```
{
  "id": "S500",
  "type": "Temperature",
  "roomId": "INVALID"
}
```
```
{
  "status": "422 Unprocessable Entity",
  "message": "Invalid roomId: Room does not exist",
  "data": null
}
```

---

### 5.3 State Constraint (403)

**Answer:**
The API enforces a state-based constraint where sensors marked as MAINTENANCE are considered unavailable for data collection. If a client attempts to submit a new reading for such a sensor, the system rejects the request with an HTTP 403 Forbidden response.

This ensures that invalid operations are blocked based on the current state of the resource, maintaining system reliability and preventing inaccurate or misleading data from being recorded.

#### Example:

#### POST /api/v1/sensors/S101/readings

```
{
  "status": "403 Forbidden",
  "message": "Sensor is under maintenance. Cannot accept readings.",
  "data": null
}
```

---

### 5.4 Global Safety Net (500)

**Q:** Risks of exposing stack traces?

**Answer:**
Exposing raw Java stack traces to external clients poses significant security risks, as it reveals sensitive internal details about the system. These traces may include class names, file paths, method structures, and framework components, which can provide attackers with valuable insights into the application’s architecture.

Such information can be exploited to identify vulnerabilities, craft targeted attacks, or bypass security mechanisms. By implementing a global exception handler that returns a generic HTTP 500 Internal Server Error, the system prevents leakage of internal implementation details while maintaining a consistent and secure error response.

#### Example:

#### Unexpected system error occurs

```
{
  "status": "500 Internal Server Error",
  "message": "An unexpected error occurred. Please try again later.",
  "data": null
}
```

---

### 5.5 Logging Filters

**Q:** Why use filters instead of manual logging?

**Answer:**
JAX-RS filters provide a centralized mechanism for handling cross-cutting concerns such as logging, authentication, and monitoring. By implementing request and response filters, logging can be applied uniformly across all endpoints without modifying individual resource methods.

This approach improves code maintainability, reduces duplication, and ensures consistency in logging behavior. In contrast, manually adding logging statements within each method leads to repetitive code, increases the risk of inconsistencies, and makes future updates more difficult. Filters promote a cleaner and more scalable architecture by separating core business logic from auxiliary concerns.

#### Example (Console Logs):

API Request → POST /api/v1/sensors
API Response → 201 Created

---
