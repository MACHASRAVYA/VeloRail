# VeloRail – Smart Railway Reservation System
## Java Full Stack Project Development Plan

### 1. Project Overview

VeloRail is a Java Full Stack web application designed to simplify railway reservation operations through smart booking features.

The project demonstrates the complete software development lifecycle, including frontend development, Spring Boot REST API implementation, database integration, testing, Docker containerization, and cloud deployment.

### 2. Training Objectives

The project covers the following Java Full Stack training requirements:

- Develop a complete frontend and backend application.
- Build RESTful APIs using Spring Boot.
- Integrate the backend with a MySQL database.
- Implement frontend functionality using HTML, CSS, and JavaScript.
- Connect frontend components with backend APIs.
- Perform API testing and end-to-end validation.
- Understand Docker and Docker Compose fundamentals.
- Deploy frontend and backend services to cloud platforms.
- Review and verify the final deployment.

### 3. Technology Stack

| Component | Technology |
|---|---|
| Programming Language | Java 17+ |
| Backend Framework | Spring Boot |
| API Architecture | REST APIs |
| Frontend | HTML, CSS, JavaScript |
| Database | MySQL 8+ |
| Build Tool | Maven 3.9+ |
| ORM | Spring Data JPA / Hibernate |
| Containerization | Docker, Docker Compose |
| Version Control | Git and GitHub |
| IDE | Eclipse / VS Code |
| API Testing | Postman |

### 4. Functional Requirements

**A. Train Management**
- Add and manage train information.
- View available trains.
- Search trains by source and destination.

**B. Individual Ticket Booking**
- Book tickets for selected trains.
- Allocate available seats.
- Maintain booking information.
- Cancel existing bookings.

**C. Waiting List Management**
- Add passengers to the waiting list when seats are unavailable.
- Maintain FIFO (First In, First Out) order.
- Promote eligible waiting-list passengers after cancellations.

**D. Group Booking**
- Book tickets for multiple passengers in one request.
- Generate a unique group booking code.
- Maintain group passenger information.
- Calculate equal fare distribution.
- Apply group booking discounts.
- Track simulated payment status.

**E. Smart Seat Exchange**
- Allow passengers to request seat exchanges.
- Support mutual acceptance or rejection.
- Perform seat swaps after both parties accept.
- Prevent conflicting seat assignments.

**F. Payment Simulation**
- Demonstrate payment status updates.
- Simulate successful payment operations.
- Maintain payment status against bookings.

### 5. System Architecture

The application follows a three-layer architecture:

1. **Presentation Layer:** HTML, CSS, and JavaScript provide the user interface.
2. **Application Layer:** Spring Boot handles REST APIs, business logic, booking operations, group reservations, and seat exchanges.
3. **Data Layer:** MySQL stores train, passenger, booking, group booking, exchange, and payment information.

**Application workflow:**

Frontend → REST API → Spring Boot Services → Spring Data JPA / Hibernate → MySQL Database

### 6. Development Environment Requirements

- Java Development Kit (JDK) 17 or later.
- Apache Maven 3.9 or later.
- MySQL Server 8 or later.
- Docker Desktop.
- Git and GitHub.
- Eclipse or VS Code.
- Postman (recommended).

### 7. Running the Application Locally

#### Option A – Without Docker

**Step 1: Start MySQL**

Start MySQL Server and create the database:

```sql
CREATE DATABASE velorail;
```

**Step 2: Configure Database Connection**

Open:

`backend/src/main/resources/application.properties`

Default configuration:

- Host: `localhost`
- Port: `3306`
- Database: `velorail`
- Username: `root`
- Password: `root`

Update the configuration if your local MySQL credentials are different.

Environment variables supported:

`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`.

**Step 3: Start the Backend**

```bash
cd backend
mvn spring-boot:run
```

**Step 4: Start the Frontend**

Open `frontend/index.html` in a browser.

If browser restrictions prevent API communication, use VS Code Live Server.

**Step 5: Verify Backend**

Open:

`http://localhost:8080/api/health`

#### Option B – Using Docker

From the project root directory, execute:

```bash
docker compose up --build
```

Verify the backend:

`http://localhost:8080/api/health`

The frontend can be served through Live Server or deployed separately as a static website.

### 8. REST API Documentation

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/health` | Check backend availability |
| POST | `/api/admin/trains` | Add a train |
| GET | `/api/trains` | Retrieve train information |
| GET | `/api/trains/search` | Search trains |
| POST | `/api/bookings` | Create an individual booking |
| GET | `/api/bookings` | Retrieve bookings |
| POST | `/api/bookings/{id}/cancel` | Cancel a booking |
| POST | `/api/groups` | Create a group booking |
| POST | `/api/exchanges` | Create a seat exchange request |
| POST | `/api/exchanges/{id}/respond` | Accept or reject an exchange |
| POST | `/api/payments/{bookingId}/demo-success` | Simulate successful payment |

**Sample individual booking request**

```json
{
  "trainId": 1,
  "passengerName": "Asha",
  "amount": 500
}
```

**Sample group booking request**

```json
{
  "trainId": 1,
  "passengerNames": [
    "Asha",
    "Ravi",
    "Meena",
    "John",
    "Kiran"
  ]
}
```

**Sample seat exchange request**

```json
{
  "requesterBookingId": 1,
  "targetBookingId": 2
}
```

**Sample train search**

```http
GET /api/trains/search?source=Chennai&destination=Bengaluru
```

### 9. Two-Member Team Responsibilities

The project is divided into two major development areas to ensure efficient implementation and integration.

**Member 1 – Core Backend and Group Booking**

Responsibilities:

- Establish the Spring Boot backend foundation.
- Develop Train and Booking entities.
- Implement repository and service layers.
- Develop RailwayService.
- Implement train management and train search APIs.
- Develop individual ticket booking functionality.
- Implement seat allocation and booking cancellation.
- Develop FIFO waiting-list management.
- Promote eligible waiting-list passengers after cancellations.
- Implement GroupService and group booking APIs.
- Generate unique group booking codes.
- Maintain group passenger information.
- Calculate equal fare distribution and group discounts.
- Implement simulated payment status.

**Expected Deliverables:** Core backend APIs, train management, individual booking, seat allocation, cancellation, waiting-list promotion, group booking, and payment simulation.

**Member 2 – Smart Reservation, Frontend and Deployment**

Responsibilities:

- Develop the frontend using HTML, CSS, and JavaScript.
- Design passenger-facing application pages.
- Implement train search and booking interfaces.
- Develop the My Bookings interface.
- Implement smart seat exchange functionality.
- Develop SeatExchange and ExchangeService components in coordination with the backend.
- Implement seat exchange request, acceptance, rejection, and seat swapping.
- Integrate frontend pages with backend REST APIs.
- Configure API base URLs and frontend-backend communication.
- Develop and integrate administrative interfaces.
- Handle frontend deployment.
- Coordinate backend and database deployment.
- Assist with Docker configuration and final integration.

**Expected Deliverables:** Complete frontend, smart reservation interface, seat exchange functionality, API integration, and deployment coordination.

**Shared Responsibilities – Both Members**

- Finalize API contracts and shared entity definitions.
- Integrate frontend and backend modules.
- Perform API testing and debugging.
- Manage the GitHub repository and code integration.
- Configure Docker and Docker Compose.
- Test database connectivity.
- Perform end-to-end testing.
- Prepare README documentation and project presentation.
- Verify the deployed application.

### 10. Development Workflow

| Phase | Activities | Responsibility |
|---|---|---|
| Phase 1: Setup | Configure Java, Maven, MySQL, IDE, and GitHub | Both |
| Phase 2: Backend Development | Implement train, booking, seat allocation, and waiting-list APIs | Member 1 |
| Phase 3: Group Booking | Implement group booking, fare calculation, discounts, and payment simulation | Member 1 |
| Phase 4: Frontend Development | Build passenger pages, booking interfaces, and admin interfaces | Member 2 |
| Phase 5: Smart Features | Implement seat exchange requests and seat swapping | Member 2 |
| Phase 6: Integration | Connect frontend with backend APIs and validate workflows | Both |
| Phase 7: Testing | Perform API testing, database validation, and end-to-end testing | Both |
| Phase 8: Deployment | Configure Docker, deploy services, and verify the public application | Both |

### 11. Cloud Deployment Process

**Step 1 – GitHub Repository**

- Push the complete project to GitHub.
- Include frontend, backend, Docker configuration, and README files.
- Verify that the latest changes are committed.

**Step 2 – Database Deployment**

- Provision a managed MySQL database.
- Obtain the database host, port, database name, username, and password.
- Configure SSL requirements where applicable.

**Step 3 – Backend Deployment**

- Deploy the Spring Boot application as a Docker-based web service.
- Configure the Dockerfile and build context.
- Set environment variables:

```text
DB_HOST
DB_PORT
DB_NAME
DB_USERNAME
DB_PASSWORD
PORT
```

If using Railway, reference the MySQL service variables such as `MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE`, `MYSQLUSER`, and `MYSQLPASSWORD`.

**Step 4 – Frontend Deployment**

- Deploy the `frontend` directory as a static website.
- Use Vercel or another static hosting provider.

**Step 5 – Frontend and Backend Integration**

Update the API base URL in `frontend/app.js`:

```javascript
const API_BASE_URL = "https://YOUR-BACKEND-HOST/api";
```

Redeploy the frontend after making the change.

**Step 6 – CORS Configuration**

Configure CORS to allow requests from the exact deployed frontend domain rather than using a wildcard in the final deployment.

**Step 7 – Deployment Verification**

Test the following operations:

1. Backend health check.
2. Train addition and train search.
3. Individual ticket booking.
4. Group booking.
5. Booking cancellation and waiting-list promotion.
6. Seat exchange request and response.
7. Simulated payment status.
8. Frontend-backend communication through the public URL.

### 12. Testing and Validation

Before the final demonstration, verify:

- Frontend pages load correctly.
- Backend APIs respond successfully.
- Database connectivity works.
- Individual booking operations work.
- Duplicate seat allocation is prevented.
- Cancellation and FIFO waiting-list promotion work.
- Group fare calculation and discounts are correct.
- Seat exchange acceptance and rejection work.
- Seat swapping does not create conflicts.
- Payment simulation updates the appropriate status.
- The deployed application works through its public URL.

### 13. Project Limitations and Future Enhancements

**Current MVP Limitations**

- VeloRail is an academic MVP, not an official railway reservation platform.
- It does not access live Indian Railways train inventory.
- Payment processing is simulated; no real money is collected.
- The MVP does not include production-grade authentication and authorization.
- Seat availability is simplified and is not specific to journey dates, coaches, or live railway inventory.
- Production-grade transaction locking, audit logging, and security controls require further implementation.

**Future Enhancements**

- Secure authentication using JWT and role-based access control.
- Date-specific train and seat inventory.
- Real payment gateway integration and server-side verification.
- Advanced seat allocation and reservation management.
- Transaction-safe booking and waiting-list operations.
- Email and SMS notifications.
- Administrative analytics and reporting.
- Improved validation, audit logs, and privacy controls.

### 14. Conclusion

VeloRail demonstrates the practical application of Java Full Stack development through a smart railway reservation use case.

The project combines frontend development, Spring Boot REST APIs, MySQL database integration, business logic implementation, Docker fundamentals, and cloud deployment.

With two members handling core backend and group booking on one side, and smart passenger features, frontend development, and deployment on the other, the project demonstrates effective teamwork and modular development.

The final MVP showcases the complete development lifecycle, from environment setup and implementation to integration, testing, deployment, and presentation.
