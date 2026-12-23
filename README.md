# PremierPredict

A cloud-based Premier League score prediction platform.

## Project Overview

PremierPredict replaces the manual management of a Premier League prediction competition with a centralised web application.

Participants can submit and manage score predictions, view match results and compete in a league standings table. 
Football fixtures and results are automatically retrieved from Football-Data.org, while a custom scoring engine calculates prediction points and gameweek bonuses.

## Application Features

- User registration, authentication and session management.
- Administrator and participant roles.
- Participant approval and membership management.
- Automatic Premier League fixture and result synchronisation.
- Prediction creation, retrieval, modification and deletion.
- Automatic prediction deadline enforcement.
- Custom prediction scoring and gameweek bonus calculation.
- Season standings and historical gameweek results.
- Responsive web interface.
- Automated testing, infrastructure provisioning and cloud deployment.

## Scoring Rules

| Prediction Type | Description | Points |
|---|---|---|
| Full Score (FS) | Both team scores predicted correctly | 3 |
| Half Score (HS) | One team score predicted correctly | 1 |
| No Score (NS) | Neither team score predicted correctly | 0 |

The participant with the most full scores in a completed gameweek receives two bonus points. If multiple participants share the highest number of full scores, each receives one bonus point. No bonus points are awarded when no full scores have been achieved.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming language |
| Spring Boot | REST API framework |
| Spring Security | Authentication and authorisation |
| Spring Data JPA | Database access |
| PostgreSQL 17 | Relational database |
| Flyway | Database schema migrations |
| React | Frontend framework |
| Vite | Frontend development and build tooling |
| Bootstrap | Responsive interface styling |
| Axios | REST API communication |
| Football-Data.org | External football data provider |
| JUnit 5 and Mockito | Automated backend testing |
| Docker | Local database environment |
| Nginx | Web server and reverse proxy |
| Terraform | Infrastructure as Code |
| GitHub Actions | Continuous integration and deployment |
| Amazon Web Services | Cloud infrastructure |

## Project Structure

```
PremierPredict/
├── backend/
├── frontend/
├── infrastructure/
│   └── terraform/
├── .github/
│   └── workflows/
├── compose.yaml
├── .env.example
├── .gitignore
├── LICENSE
└── README.md
```

## Local Development

### Prerequisites

- Java 21
- Node.js 22
- Docker and Docker Compose
- Git
- Football-Data.org API key

### Environment Configuration

Clone the repository and create a local `.env` file using `.env.example` as a template.

Configure the database credentials, Football-Data.org API key and administrator credentials.

Enable football synchronisation to retrieve live fixture and result data.

Environment files containing credentials must not be committed to the repository.

### Database

Start the local PostgreSQL database from the project root:

```
docker compose up -d
```

The database is exposed locally on port 5433. Flyway automatically creates and manages the database schema when the backend starts.

### Backend

Configure the backend run environment to load the variables defined in `.env`.

Navigate to the backend directory and start the application.

Windows:

```
mvnw.cmd spring-boot:run
```

Linux/macOS:

```
./mvnw spring-boot:run
```

The backend runs on port 8080.

### Frontend

Navigate to the frontend directory:

```
npm ci
npm run dev
```

The frontend is available at:

http://localhost:5173

Vite proxies API requests to the local Spring Boot backend.

### Administrator Account

An administrator account is automatically created during application startup when administrator credentials are configured and no administrator account already exists.

New participants must be approved by the administrator before submitting predictions.

## Testing

The backend includes unit and PostgreSQL integration tests covering registration, prediction validation, scoring, gameweek bonuses, standings and participant management.

Create a separate PostgreSQL database named `premierpredict_test` and configure the backend test environment to use it.

Disable automatic football synchronisation and administrator initialisation when executing automated tests.

Run the backend test suite using:

Windows:

```
mvnw.cmd clean verify
```

Linux/macOS:

```
./mvnw clean verify
```

Frontend validation:

```
npm ci
npm run lint
npm run build
```

Terraform validation:

```
terraform init -backend=false
terraform validate
```

## Continuous Integration and Deployment

GitHub Actions provides automated validation and deployment workflows.

The continuous integration workflow builds and tests the backend, validates the frontend and checks the Terraform configuration.

The continuous deployment workflow provisions AWS infrastructure, packages application artifacts, configures encrypted application secrets and deploys the application through AWS Systems Manager.

## Cloud Architecture

The application is deployed using the following AWS services:

- Amazon EC2 for application hosting.
- Amazon RDS for PostgreSQL database hosting.
- Amazon VPC for network isolation.
- Amazon S3 for Terraform state and deployment artifacts.
- AWS Systems Manager for remote deployment and encrypted configuration storage.
- Security groups for network access control.

Nginx serves the compiled React application and forwards API requests to the Spring Boot backend.

Cloud deployment requires appropriate AWS credentials, repository secrets, infrastructure configuration and initial S3 bucket setup.

## Licence

This project is licensed under the MIT Licence. See the LICENSE file for details.
