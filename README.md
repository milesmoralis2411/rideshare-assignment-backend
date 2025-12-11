# Ride Sharing System Backend

A RESTful backend application for a ride-sharing platform developed using Java Spring Boot and MongoDB. This system manages the complete lifecycle of a ride, from user registration to ride completion, and includes advanced search and analytics capabilities.

## Features

### Core Features
*   **User Management**: Registration and Login with JWT Authentication.
*   **Role-Based Access**: Separate functional flows for Passengers and Drivers.
*   **Ride Lifecycle**:
    *   **Request**: Passengers can request rides with location and fare details.
    *   **Accept**: Drivers can accept pending ride requests.
    *   **Complete**: Drivers mark rides as completed.

### Advanced Search & Filtering
*   **Keyword Search**: Find rides by pickup or drop location (Regex-based).
*   **Filters**: Filter rides by distance range, date range, and status.
*   **Sorting**: Sort rides by fare (Ascending/Descending).
*   **User History**: View ride history for specific users or drivers.
*   **Pagination**: Advanced search with pagination support.

### Analytics
*   **Driver Earnings**: Calculate total earnings for specific drivers.
*   **Usage Stats**: Aggregated view of rides per day.
*   **Status Overview**: Breakdown of rides by status (Requested, Accepted, Completed).

## Technology Stack

*   **Language**: Java 17+
*   **Framework**: Spring Boot 3.3.x
*   **Database**: MongoDB (Atlas)
*   **Security**: Spring Security, JWT (JSON Web Tokens)
*   **Build Tool**: Maven

## System Requirements

*   Java Development Kit (JDK) 17 or higher
*   Maven
*   MongoDB Cluster (Atlas or Local)

## Configuration

1.  Open `src/main/resources/application.properties`.
2.  Update the MongoDB URI with your credentials:
    ```properties
    spring.data.mongodb.uri=mongodb+srv://<username>:<password>@<cluster>.mongodb.net/rideshare?retryWrites=true&w=majority
    ```
3.  Ensure port `8080` is available.

## API Documentation

### Authentication
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Register a new user (`ROLE_USER` or `ROLE_DRIVER`) |
| `POST` | `/api/auth/login` | Authenticate and receive JWT Token |

### Ride Management
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/rides` | Create a new ride request |
| `POST` | `/api/rides/accept/{id}` | Accept a ride (Driver only) |
| `POST` | `/api/rides/complete/{id}` | Complete a ride |

### Search & Filters
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/rides/search?text={keyword}` | Search by location |
| `GET` | `/api/rides/filter-distance?min={x}&max={y}` | Filter by distance (km) |
| `GET` | `/api/rides/filter-date-range?start={date}&end={date}` | Filter by date range |
| `GET` | `/api/rides/sort?order={asc/desc}` | Sort by fare |
| `GET` | `/api/rides/advanced-search` | Multi-criteria search with pagination |

### Analytics
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/analytics/driver/{id}/earnings` | Get total driver earnings |
| `GET` | `/api/analytics/rides-per-day` | Group rides by date |
| `GET` | `/api/analytics/status-summary` | Count rides by status |

## How to Run

1.  Clone the repository.
2.  Build the project:
    ```bash
    mvn clean install
    ```
3.  Run the application:
    ```bash
    mvn spring-boot:run
    ```
    Or run `RideSharingApplication.java` from your IDE.

## Testing

Use **Postman** to test the endpoints.
*   Add `Content-Type: application/json` to headers.
*   For protected routes, add `Authorization: Bearer <your_token>`.
