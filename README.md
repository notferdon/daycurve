# Daycurve

Daycurve is a project-capacity forecasting tool built with Spring Boot and Thymeleaf. It distributes estimated task workloads across Monday–Friday working days, totals daily demand, and highlights capacity bottlenecks before projects fall behind.

## Live Application

Azure App Service: https://daycurve-10af02.azurewebsites.net/

Deployed to Azure App Service through GitHub Actions. Application access and the seed forecast have been verified.

### Demo accounts

| Username | Permissions |
|---|---|
| `editor` | Create, edit and delete projects, subprojects and tasks |
| `viewer` | Read-only access |

Ask the project owner for the demo passwords. The seed script stores BCrypt hashes, not plaintext passwords.

## The Core Concept

Traditional project plans often rely on averages—for example, “70 hours over 10 working days equals 7 hours per day.” This can hide periods of overload. Daycurve forecasts demand by working day and competency to make bottlenecks easier to spot.

### Example Scenario

A two-week project runs from January 5–16, 2026 (10 working days), with a declared capacity of 8 hours per day, or 80 hours total:

- **Payment Flow**: 30 hours scheduled during Week 1 (Frontend)
- **Product Catalogue**: 40 hours scheduled across both weeks (Backend)

| Scheduled task     | Competency | Week 1 (Jan 5–9) | Week 2 (Jan 12–16) | Total |
|--------------------|------------|------------------|--------------------|-------|
| Payment Flow       | Frontend   | 6 h/day          | —                  | 30 h  |
| Product Catalogue  | Backend    | 4 h/day          | 4 h/day            | 40 h  |
| **Combined demand**| —          | **10 h/day**     | **4 h/day**        | **70 h** |
| Declared capacity  | —          | 8 h/day          | 8 h/day            | 80 h  |
| **Daily variance** | —          | **+2 h/day** (over) | **−4 h/day** (available) | **10 h total overload** |

### Why It Matters

- **Project-level overload**: Average demand is 7 h/day, below the capacity of 8 h/day. However, Week 1 exceeds capacity by 2 hours per day, creating a 10-hour planning deficit.
- **Competency bottlenecks**: If Backend capacity is 3 h/day, Week 2 has a Backend deficit: 4 h/day of demand against 3 h/day of capacity—even though overall project demand is below capacity.

## Features

- **Project hierarchy**: Create, view, edit, and delete projects, subprojects, and tasks. Parent items can be deleted only when empty.
- **On-demand totals**: Project and subproject totals are calculated when needed rather than stored redundantly.
- **Daily workload details**: View the tasks contributing to each day in the forecast table.
- **Competency-based capacity**: Set separate availability for skill areas such as Frontend, Backend, UX and Test.
- **Role-based access**: Session authentication separates editor write access from viewer read-only access.

## Scheduling & Calculation Rules

Daycurve uses the following deterministic scheduling rules:

- **Working days**: Monday through Friday. Public and bank holidays are not excluded.
- **Date ranges**: Both the start and end dates are included.
- **Remainders**: Daily task allocations are rounded down to two decimal places. Any remainder is added to the task’s final working day so the total stays exact.
- **Overload**: A day or competency is marked as overloaded only when demand exceeds capacity.
- **Hierarchy**: Every task belongs to a subproject, and every subproject belongs to a project. Child date windows must fit within their parent windows.

## Technology Stack & Prerequisites

| Layer       | Technology                  | Version | Notes                                              |
|-------------|-----------------------------|---------|----------------------------------------------------|
| Runtime     | Java (JDK)                  | 17      | LTS release                                        |
| Framework   | Spring Boot                 | 3.4.4   | Standalone web application                         |
| View engine | Thymeleaf                   | —       | Server-side rendering                              |
| Persistence | Spring JDBC (JdbcTemplate)  | —       | Direct SQL; no ORM or Hibernate                    |
| Database    | MySQL                       | 8.x     | Docker locally; Azure MySQL in production          |
| Security    | spring-security-crypto      | —       | BCrypt password hashing; custom session authentication |
| Testing     | JUnit 5, Mockito, MockMvc   | —       | Unit and web/controller tests                         |
| Build tool  | Maven / Maven Wrapper       | 3.9.6 / 3.3.2     | Run with `./mvnw`                                  |

For local database setup, environment configuration, and test instructions, see [CONTRIBUTE.md](CONTRIBUTE.md).

## Scope & Architectural Boundaries

Daycurve is designed for straightforward, forward-looking capacity forecasts. It does not include:

- **Custom calendars**: No public-holiday calendars or non-standard working weeks.
- **Task dependencies**: Tasks run concurrently within their date ranges; critical-path and Gantt dependency chains are not included.
- **Individual resource planning**: Capacity is tracked by project and competency, not by individual team member.
- **Time tracking**: Daycurve forecasts estimates; it does not record actual hours worked.
- **Self-service accounts**: Users and roles are initialized through database seed scripts (`data.sql`).
- **Advanced security controls**: Uses HTTP session cookies with `SameSite=Lax`; CSRF protection and automated login rate-limiting are not implemented.
- **Database testing**: No automated repository or MySQL integration tests. Database behaviour has been checked locally using the seed dataset.

## Documentation & Contribution

- Setup and deployment: [CONTRIBUTE.md](CONTRIBUTE.md)
- Database schema: [src/main/resources/schema.sql](src/main/resources/schema.sql)
- Seed data: [src/main/resources/data.sql](src/main/resources/data.sql)
