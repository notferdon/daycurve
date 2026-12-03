# Contributing to Daycurve

This guide covers how to set up, run, test, and deploy Daycurve locally and on Azure.

## 1. Prerequisites

Install the following:

- Java 17 (JDK)
- Docker (recommended for local MySQL) or a local MySQL 8.x instance
- Git

Maven is included through the project wrapper (`./mvnw`), so you don’t need to install it separately.

## 2. Set Up the Local Database

Start a MySQL 8 container with Docker:

```bash
docker run -d \
  --name daycurve-mysql \
  -p 127.0.0.1:3306:3306 \
  -e MYSQL_ROOT_PASSWORD=choose-a-password \
  -e MYSQL_DATABASE=daycurve \
  mysql:8
```

To start the container again later:

```bash
docker start daycurve-mysql
```

If port 3306 is already occupied, use `127.0.0.1:3308:3306` instead and set `DEV_DB_URL` to `jdbc:mysql://127.0.0.1:3308/daycurve`.

## 3. Configure the Environment

The application uses environment variables for database connections and Spring profile selection.

| Variable                 | Profile   | Default or local value                     | Description                                      |
|--------------------------|-----------|--------------------------------------------|--------------------------------------------------|
| `SPRING_PROFILES_ACTIVE` | Dev / Prod| `dev`                                      | Selects profile-specific settings and schema behavior |
| `DEV_DB_URL`             | Dev       | `jdbc:mysql://localhost:3306/daycurve`     | Local MySQL JDBC URL                             |
| `DEV_DB_USER`            | Dev       | `root`                                     | Local database username                          |
| `DEV_DB_PASSWORD`        | Dev       | *(empty)*                                  | Local database password                          |
| `DB_URL`                 | Prod      | *(required)*                               | Azure MySQL JDBC URL                             |
| `DB_USER`                | Prod      | *(required)*                               | Remote database username                         |
| `DB_PASSWORD`            | Prod      | *(required)*                               | Remote database password                         |

### Create a Local `.env` File

Create a `.env` file in the project root. This file is ignored by Git.

```bash
export SPRING_PROFILES_ACTIVE=dev
export DEV_DB_URL='jdbc:mysql://localhost:3306/daycurve'
export DEV_DB_USER='root'
export DEV_DB_PASSWORD='choose-a-password'
```

**Security note:** Never commit `.env` files, connection strings, or production credentials to Git.

## 4. Run the Application

Load your environment variables and start the app with the Maven wrapper:

```bash
source ./.env
./mvnw spring-boot:run
```

Open http://localhost:8080 in your browser.

> **Warning:** With the `dev` profile, Spring SQL initialization runs `schema.sql` and `data.sql` at startup, dropping and recreating the application tables. Use only a disposable local database. To preserve an already initialized local database, start with `SPRING_SQL_INIT_MODE=never ./mvnw spring-boot:run`. Never point the dev profile at production.

### Default Seed Accounts

The seed script (`src/main/resources/data.sql`) creates two demo accounts:

- **editor** — full editing access
- **viewer** — read-only access

See [README.md](README.md) for access instructions. Passwords are stored as BCrypt hashes.

## 5. Run the Tests

Run the test suite with:

```bash
./mvnw verify
```

The automated tests do not require an external database. Repository and MySQL integration tests are not included.

| Test suite              | Main coverage                                                                 |
|-------------------------|-------------------------------------------------------------------------------|
| `ForecastCalculatorTest`| Workload distribution, rounding, team overload, and competency totals         |
| `PlanValidatorTest`     | Input validation, date limits, and required fields                            |
| `DeleteAndOwnershipTest`| Deletions, parent ownership, and invalid-save handling                        |
| `TaskControllerTest`    | Form submissions, redirects, error handling, and 404 views                    |
| `SessionGateTest`       | Authentication, session states, and viewer/editor access rules                |

## 6. Project Architecture

The codebase uses a standard layered architecture:

```
src/main/java/dk/daycurve/
  ├── calculator/   Forecasting algorithms and calculations
  ├── model/        Domain entities and value objects
  ├── repository/   Data access using Spring JdbcTemplate
  ├── service/      Business logic, validation, and transactions
  └── web/          Controllers, forms, session interceptors, and errors

src/main/resources/
  ├── templates/    Thymeleaf templates
  ├── schema.sql    Database table definitions
  └── data.sql      Initial data and roles
```

## 7. Branching & CI/CD Workflow

For future contributions, create a feature branch from `main`, run the tests and open a pull request. CI runs on pull requests and pushes to non-main branches. CD runs on pushes to `main` or manual dispatch, builds and tests the JAR, and deploys only when Azure configuration is present.

## 8. Deploy to Azure

### Database: Azure Database for MySQL Flexible Server

- Create a MySQL Flexible Server and a database named `daycurve`.
- Enable public-network connectivity with firewall rules restricted to the App Service outbound IP addresses. Temporarily allowlist the IP used for database initialization; remove that temporary rule afterward.
- Run `schema.sql` followed by `data.sql` once against a fresh, empty Daycurve database. **Caution:** `schema.sql` drops existing application tables.

### Application: Linux App Service

- Create a Linux App Service using the Java 17 (Java SE) runtime.
- Under Configuration > General Settings, enable **HTTPS Only**. Production session cookies require HTTPS.
- Add these application settings:
  - `SPRING_PROFILES_ACTIVE`: `prod`
  - `DB_URL`: `jdbc:mysql://SERVER.mysql.database.azure.com:3306/daycurve?sslMode=REQUIRED` (replace SERVER)
  - `DB_USER`: Your Azure database username
  - `DB_PASSWORD`: Your Azure database password

Set the production profile before deploying the JAR. Production SQL initialization is disabled to preserve stored data across restarts.

### GitHub Actions

Configure the final repository under Settings > Secrets and variables > Actions:

- Repository variable `AZURE_WEBAPP_NAME`: the App Service name.
- Repository secret `AZURE_WEBAPP_PUBLISH_PROFILE`: the App Service publish profile XML. Enable SCM basic authentication for publish-profile deployment if required.

Do not commit the publish profile or database credentials. Run the CD workflow from Actions, or push to `main`. Confirm that both the test and deploy jobs succeed. Open the HTTPS application URL, verify demo login and check that database records persist after an application restart.
