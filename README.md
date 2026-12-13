# VeloRail – One-day Java Full Stack MVP

## Excel training requirements covered
- Build a full-stack application
- Create Spring Boot REST APIs
- Implement frontend functions
- Finalize and deploy
- Docker basics
- Frontend and backend deployment
- Review deployment

## Requirements
- Java 17+
- Maven 3.9+
- MySQL 8+
- Docker Desktop (for Docker Compose)
- Git and GitHub

## Run locally without Docker
1. Start MySQL and create database `velorail`.
2. Update `backend/src/main/resources/application.properties` only if needed. By default it uses localhost:3306, database velorail, username root and password root. You can override DB_HOST, DB_PORT, DB_NAME, DB_USERNAME and DB_PASSWORD.
3. In a terminal: `cd backend`
4. Run: `mvn spring-boot:run`
5. Open `frontend/index.html` in a browser. If browser restrictions block fetch, serve frontend with VS Code Live Server.
6. Backend health check: `http://localhost:8080/api/health`

## Run with Docker
From project root:
`docker compose up --build`
Backend: `http://localhost:8080/api/health`
Frontend can still be served using Live Server or deployed as a static site.

## API endpoints
- GET `/api/health`
- POST `/api/admin/trains`
- GET `/api/trains`
- GET `/api/trains/search?source=Chennai&destination=Bengaluru`
- POST `/api/bookings` body: `{"trainId":1,"passengerName":"Asha","amount":500}`
- GET `/api/bookings`
- POST `/api/bookings/{id}/cancel`
- POST `/api/groups` body: `{"trainId":1,"passengerNames":["Asha","Ravi","Meena","John","Kiran"]}`
- POST `/api/exchanges` body: `{"requesterBookingId":1,"targetBookingId":2}`
- POST `/api/exchanges/{id}/respond?accept=true`
- POST `/api/payments/{bookingId}/demo-success`

## Member task split
### Member 1 – Foundation
Owns Train, Booking, repositories, RailwayService and train/booking endpoints. Deliver train search, seat allocation, cancellation and FIFO waitlist promotion.
### Member 2 – Group and payment
Owns GroupService and group booking API. Reuses RailwayService.book(). Deliver group code, passenger list, equal split, group discount and simulated payment status.
### Member 3 – Smart passenger features
Owns SeatExchange, ExchangeService and exchange endpoints. Reuses Booking entity. Deliver request, mutual acceptance/rejection and seat swap. Test waiting-list promotion with Member 1.
### All members
Frontend integration, API testing, Docker, deployment, README and presentation.

## Suggested one-day schedule
- Hour 1: all members clone project, install tools, configure MySQL, run health endpoint.
- Hours 2–3: Member 1 verifies train and booking APIs; Member 2/3 prepare their UI and review shared entities.
- Hours 3–5: Member 2 completes group API; Member 3 completes exchange API and waitlist tests.
- Hours 5–7: all integrate frontend and test end-to-end workflow.
- Hours 7–8: Docker build, cloud deployment, smoke test and screenshots.

## Cloud deployment outline
1. Push the root project to GitHub.
2. Provision a managed MySQL database with a cloud provider. Record host, port, database, username, password and SSL requirements.
3. Deploy backend as a Docker web service using `backend/Dockerfile` and root directory `backend` (or use root context if provider requires it). Configure `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`, and `PORT` environment variables. In Railway, set them as references to the MySQL service's MYSQLHOST, MYSQLPORT, MYSQLDATABASE, MYSQLUSER and MYSQLPASSWORD variables. Use the provider's JDBC URL format and SSL parameters.
4. Deploy `frontend` as a static site on a static hosting service.
5. In `frontend/app.js`, replace the default API URL with your deployed backend URL, for example `https://YOUR-BACKEND-HOST/api`, then redeploy frontend.
6. For a proper final deployment, change `@CrossOrigin(origins="*")` to the exact frontend domain.
7. Verify `/api/health`, add a train, search, book, group-book and exchange using the public frontend.

## Important demo limitations
This is an academic MVP, not an Indian Railways integration. It does not access live train inventory or guarantee real-world waitlist confirmation. Payment status is simulated; no real money is collected. There is no user authentication/authorization in this compressed one-day build. Seat inventory is simplified and not journey-date/coach-specific. Do not use for real passengers or real payments. Before production use, add secure authentication, role checks, date-specific inventory, stronger transactional locking, payment gateway verification, audit logs, input validation and privacy controls.
