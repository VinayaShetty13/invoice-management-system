# Invoice Management System

REST API for managing invoices, payments, and overdue processing built with Java 21 and Spring Boot 3.x. Uses an in-memory repository while preserving a clean layered architecture.

## Running Locally
- Prerequisites: Java 21 and Gradle 8.x available on PATH.
- Install dependencies and run tests: `gradle test`
- Start the API: `gradle bootRun` (starts on http://localhost:8080)

## Running with Docker
- Build and run: `docker-compose up --build`
- The API will be accessible at http://localhost:8080

## Example Requests
- Create invoice  
  `curl -X POST http://localhost:8080/invoices -H "Content-Type: application/json" -d '{"amount":199.99,"dueDate":"2021-09-11"}'`
- List invoices  
  `curl http://localhost:8080/invoices`
- Pay invoice  
  `curl -X POST http://localhost:8080/invoices/{id}/payments -H "Content-Type: application/json" -d '{"amount":159.99}'`
- Process overdue invoices  
  `curl -X POST http://localhost:8080/invoices/process-overdue -H "Content-Type: application/json" -d '{"lateFee":10.5,"overdueDays":10}'`

## Architecture
- `controller`: REST endpoints with validation.
- `service`: Application orchestration delegating business logic to the domain layer.
- `domain`: Invoice aggregate, status enum, and overdue processing rules. All payment and overdue validation lives here.
- `repository`: Interface plus Map-based in-memory implementation.
- `dto`: Request/response models and API error wrapper.
- `exception`: Domain and not-found exceptions with global exception handling.

## Business Rules
- New invoices start with `paidAmount` 0 and `PENDING` status.
- Payments enforce positivity, reject overpayment, and set status to `PAID` when fully covered.
- Overdue processing (pending invoices past `dueDate + overdueDays`):
  - Partially paid → mark existing invoice `PAID`, create new invoice for remaining balance + late fee, due today + overdueDays.
  - Unpaid → mark existing invoice `VOID`, create new invoice for original amount + late fee, due today + overdueDays.
  - All validations occur in the domain layer.

## Tests
- Domain-focused JUnit 5 tests cover payment success, overpayment rejection, overdue processing scenarios, and invalid conditions.

## Assumptions & Decisions
- Due dates are accepted as provided (no restriction to future dates).
- Late fees may be zero but not negative.
- Monetary values use `BigDecimal` without additional currency formatting/rounding rules beyond comparisons.
- In-memory repository keeps data for the lifetime of the application instance only.
