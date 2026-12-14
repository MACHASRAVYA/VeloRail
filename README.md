# VeloRail – Smart Railway Reservation System
## One-Day Java Full Stack MVP Development Plan

### 1. Project Overview

**VeloRail** is a Java Full Stack web application designed to simplify railway reservation operations through a collection of smart booking features.

The project demonstrates the complete development lifecycle of a full-stack application, including frontend development, Spring Boot REST API implementation, database integration, testing, Docker containerization, and cloud deployment.

The application is developed as an academic Minimum Viable Product (MVP) to demonstrate practical Java Full Stack development skills.

### 2. Training Objectives

The project covers the following Java Full Stack training requirements:

- Develop a complete frontend and backend application.
- Design and implement RESTful APIs using Spring Boot.
- Connect the backend to a MySQL database.
- Implement frontend functionality using HTML, CSS, and JavaScript.
- Integrate frontend components with backend APIs.
- Perform API testing and end-to-end validation.
- Understand Docker and Docker Compose fundamentals.
- Deploy frontend and backend services to cloud platforms.
- Review the deployment and verify application functionality.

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
| Development Environment | VS Code / Eclipse |
| Testing | Postman / Browser |
 
### 4. Functional Requirements

**A. Train Management**
- Add and manage train information.
- View available trains.
- Search trains using source and destination stations.

**B. Individual Ticket Booking**
- Book a seat on a selected train.
- Allocate available seats.
- Maintain booking information.
- Cancel existing bookings.

**C. Waiting List Management**
- Place passengers on a waiting list when seats are unavailable.
- Maintain FIFO (First In, First Out) waiting-list order.
- Promote the next eligible passenger when a confirmed booking is cancelled.

**D. Group Booking**
- Book tickets for multiple passengers in a single request.
- Generate a unique group booking code.
- Maintain passenger details.
- Calculate equal fare distribution.
- Apply group booking discounts.
- Track simulated payment status.

**E. Smart Seat Exchange**
- Allow passengers to request a seat exchange with another booking.
- Support mutual acceptance or rejection.
- Swap seats only after both parties accept the request.
- Prevent conflicting seat assignments.

**F. Payment Simulation**
- Demonstrate payment status updates.
- Support a simulated successful payment operation.
- Maintain payment status against bookings.

### 5. System Architecture

The application follows a three-layer architecture:

1. **Presentation Layer:** HTML, CSS, and JavaScript provide the user interface and communicate with backend APIs.
2. **Application Layer:** Spring Boot handles business logic, REST endpoints, booking operations, group reservations, and seat exchanges.
3. **Data Layer:** MySQL stores train, passenger, booking, group booking, exchange, and payment information.

**Application workflow:**

Frontend → REST API → Spring Boot Services → JPA / Hibernate → MySQL Database

### 6. Development Environment Requirements

Install the following before starting development:

- Java Development Kit (JDK) 17 or later.
- Apache Maven 3.9 or later.
- MySQL Server 8 or later.
- Docker Desktop.
- Git.
- GitHub account.
- VS Code or Eclipse IDE.
- Postman (recommended for API testing).

### 7. Running the Application Locally

#### Option A: Run Without Docker

**Step 1 – Start MySQL**

Start the MySQL server and create the database:

```sql
CREATE DATABASE velorail;
```

**Step 2 – Configure Database Connection**

Open:

`backend/src/main/resources/application.properties`

The default configuration uses:

- Host: `localhost`
- Port: `3306`
- Database: `velorail`
- Username: `root`
- Password: `root`

Update the configuration if your local MySQL credentials are different.

The application can also use environment variables:

`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, and `DB_PASSWORD`.

**Step 3 – Start the Backend**

Open a terminal in the project root:

```bash
cd backend
mvn spring-boot:run
```

The backend should start at:

`http://localhost:8080`

**Step 4 – Start the Frontend**

Open `frontend/index.html` in a browser.

If browser security restrictions prevent API communication, use VS Code Live Server to serve the frontend.

**Step 5 – Verify Backend Health**

Open:

`http://localhost:8080/api/health`

A successful response confirms that the backend is running.

#### Option B: Run Using Docker

Open a terminal in the project root and execute:

```bash
docker compose up --build
```

Docker Compose builds and starts the services defined in the project's `docker-compose.yml`.

Verify the backend using:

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

**Sample API requests**

Individual booking:

```json
{
  "trainId": 1,
  "passengerName": "Asha",
  "amount": 500
}
```

Group booking:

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

Seat exchange:

```json
{
  "requesterBookingId": 1,
  "targetBookingId": 2
}
```

Example train search:

```http
GET /api/trains/search?source=Chennai&destination=Bengaluru
```

### 9. Team Responsibilities

The project work is divided into three primary development areas.

**Member 1 – Core Backend and Railway Management**

Responsibilities:
- Create the Train and Booking entities.
- Develop repository and service layers.
- Implement RailwayService.
- Develop train management and booking REST APIs.
- Implement seat allocation.
- Handle booking cancellation.
- Implement FIFO waiting-list management.
- Promote eligible waiting-list passengers after cancellation.

**Expected Deliverables:** Working train search, individual booking, seat allocation, cancellation, and waiting-list APIs.

**Member 2 – Group Booking and Payment Management**

Responsibilities:
- Develop GroupService.
- Implement group booking REST APIs.
- Reuse the core RailwayService booking functionality.
- Generate unique group booking codes.
- Maintain group passenger information.
- Calculate equal fare distribution.
- Implement group booking discounts.
- Manage simulated payment status.

**Expected Deliverables:** Working group booking, fare calculation, discount, and payment simulation features.

**Member 3 – Smart Passenger Features**

Responsibilities:
- Develop SeatExchange entity and ExchangeService.
- Implement seat exchange REST APIs.
- Reuse the existing Booking entity.
- Create seat exchange requests.
- Implement mutual acceptance and rejection.
- Perform seat swaps after successful approval.
- Coordinate with Member 1 to test waiting-list interactions.

**Expected Deliverables:** Working seat exchange request, response, and seat swap functionality.

**Shared Responsibilities – All Members**

- Frontend and backend integration.
- API testing and debugging.
- GitHub repository management.
- Docker configuration.
- Cloud deployment.
- End-to-end testing.
- README documentation.
- Final presentation and project demonstration.

### 10. One-Day Development Schedule

| Time | Activity | Responsibility |
|---|---|---|
| Hour 1 | Clone repository, install tools, configure MySQL, start application | All |
| Hours 2–3 | Develop and verify train and booking APIs; prepare frontend interfaces | Members 1, 2, 3 |
| Hours 3–5 | Implement group booking and seat exchange; test waiting-list functionality | Members 1, 2, 3 |
| Hours 5–7 | Integrate frontend with backend and conduct end-to-end testing | All |
| Hour 8 | Docker build, deployment, smoke testing, and screenshots | All |

*Note: Some activities can run in parallel. The team should agree on shared entity definitions and API contracts before integrating independently developed modules.*

### 11. Cloud Deployment Process

**Step 1 – Push the Project to GitHub**

- Create or use a GitHub repository.
- Commit the complete project structure.
- Push the latest frontend and backend changes.

**Step 2 – Provision a Managed MySQL Database**

- Create a cloud-hosted MySQL database.
- Collect the database hostname, port, database name, username, and password.
- Configure SSL settings if required by the provider.

**Step 3 – Deploy the Backend**

- Deploy the Spring Boot application as a Docker-based web service.
- Configure the backend build context and Dockerfile.
- Set the required environment variables:

```text
DB_HOST
DB_PORT
DB_NAME
DB_USERNAME
DB_PASSWORD
PORT
```

If using Railway, database connection variables can be referenced from its MySQL service, such as `MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE`, `MYSQLUSER`, and `MYSQLPASSWORD`.

**Step 4 – Deploy the Frontend**

- Deploy the `frontend` directory as a static website.
- Use a static hosting provider such as Vercel or an equivalent service.

**Step 5 – Connect Frontend and Backend**

Update the API base URL in `frontend/app.js`:

```javascript
const API_BASE_URL = "https://YOUR-BACKEND-HOST/api";
```

Redeploy the frontend after updating the backend URL.

**Step 6 – Configure CORS**

Replace development-only wildcard CORS settings with the exact deployed frontend origin.

**Step 7 – Perform Deployment Verification**

Test the following workflows using the public application:

1. Backend health check.
2. Add a train.
3. Search for trains.
4. Create an individual booking.
5. Create a group booking.
6. Test cancellation and waiting-list promotion.
7. Create and respond to a seat exchange request.
8. Verify payment simulation.

### 12. Testing and Validation

The following checks should be completed before the final demonstration:

- Verify that the frontend loads correctly.
- Confirm that frontend API requests reach the backend.
- Validate database connectivity.
- Test successful and unsuccessful booking scenarios.
- Check seat allocation and duplicate-seat prevention.
- Verify cancellation and FIFO waiting-list promotion.
- Test group fare calculation and discount application.
- Test exchange acceptance, rejection, and seat swapping.
- Verify simulated payment status.
- Test the deployed application using its public URL.

### 13. Project Limitations and Future Enhancements

**Current MVP Limitations**

- The application is an academic demonstration, not an official railway booking platform.
- It does not connect to Indian Railways or access live train inventory.
- Payment processing is simulated; no real money is collected.
- The compressed MVP does not implement production-grade user authentication and authorization.
- Seat availability is simplified and is not specific to journey dates, coaches, or real railway inventory.
- Production-grade transaction locking, audit logging, and security controls are not included unless separately implemented.

**Future Enhancements**

- Secure authentication using JWT and role-based access control.
- Date-specific train and seat inventory.
- Real payment gateway integration with server-side verification.
- Advanced seat allocation and reservation management.
- Transaction-safe booking and waiting-list operations.
- Email and SMS notifications.
- Administrative analytics and reporting.
- Improved input validation, audit logs, and privacy controls.

### 14. Conclusion

VeloRail demonstrates the practical application of Java Full Stack development concepts through a railway reservation use case. The project combines frontend development, Spring Boot REST APIs, MySQL database integration, business logic implementation, Docker fundamentals, and cloud deployment.

By dividing the work into core railway management, group booking and payments, and smart passenger features, the team can develop and integrate multiple modules efficiently.

The final MVP provides a practical demonstration of the end-to-end software development lifecycle, from initial setup and implementation to testing, deployment, and presentation.
