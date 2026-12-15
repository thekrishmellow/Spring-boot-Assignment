# DevConnect API — Lab 01

- **Group:** Group B
- **Roll Number:** `25BCS10208`
- **Stack:** Java 17+, Spring Boot 4.1.2, Spring Web MVC, Spring Data JPA, Hibernate ORM, Jakarta Validation, PostgreSQL

---

## 1. Database & Local Setup

1. Create the PostgreSQL database and user (run via `psql`):
   ```sql
   CREATE DATABASE "devconnectB";
   CREATE USER devconnect_b WITH PASSWORD 'your_password';
   GRANT ALL PRIVILEGES ON DATABASE "devconnectB" TO devconnect_b;
   \c "devconnectB"
   GRANT ALL ON SCHEMA public TO devconnect_b;
   ```
2. Set environment variables (never commit real passwords):
   ```bash
   export DB_URL=jdbc:postgresql://localhost:5432/devconnectB
   export DB_USERNAME=devconnect_b
   export DB_PASSWORD=your_password
   ```
3. Start the application:
   ```bash
   ./mvnw spring-boot:run
   ```
   Hibernate (`spring.jpa.hibernate.ddl-auto=update`) automatically manages the schema for `developers`, `skills`, `developer_skills`, `projects`, `project_skills`, and `project_members`.

---

## 2. API Endpoints

### Health & Status
| Method | Endpoint | Description | Success Status |
|---|---|---|---|
| `GET` | `/health` | Basic liveness check | `200 OK` |
| `GET` | `/api/v1/status` | Service status metadata | `200 OK` |

### Developer Module (`/api/v1/developers`)
| Method | Endpoint | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/v1/developers` | Create a new developer | `201 Created`, `400`, `409` |
| `GET` | `/api/v1/developers` | List all developers | `200 OK` |
| `GET` | `/api/v1/developers/{id}` | Retrieve developer by ID | `200 OK`, `404` |
| `GET` | `/api/v1/developers/search?skill={skill}` | Case-insensitive search by skill | `200 OK`, `400` |
| `PUT` | `/api/v1/developers/{id}` | Full replacement of developer profile | `200 OK`, `400`, `404`, `409` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update of developer profile | `200 OK`, `400`, `404`, `409` |

### Project Module (`/api/v1/projects`)
| Method | Endpoint | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/v1/projects` | Create a new project | `201 Created`, `400`, `404`, `409` |
| `GET` | `/api/v1/projects` | List all projects | `200 OK` |
| `GET` | `/api/v1/projects/{id}` | Retrieve project by ID | `200 OK`, `404` |
| `GET` | `/api/v1/projects/search?skill={skill}` | Case-insensitive search by skill | `200 OK`, `400` |
| `GET` | `/api/v1/projects/developer/{developerId}` | List projects owned/joined by developer | `200 OK`, `404` |
| `PUT` | `/api/v1/projects/{id}` | Full replacement of project | `200 OK`, `400`, `404`, `409` |
| `PATCH` | `/api/v1/projects/{id}` | Partial update of project | `200 OK`, `400`, `404`, `409` |

---

## 3. DTO Contracts & Update Semantics

### Developer DTOs
- **`CreateDeveloperRequestDTO`** (`POST`): `name` (required), `email` (required, unique), `phoneNumber` (required, unique), `bio` (required), `city`, `skills` (`List<String>`), `linkedInUrl` (unique if provided), `gitHubUrl` (also accepts `githubUrl`, unique if provided), `yearsOfExperience` (`0`–`60`).
- **`UpdateDeveloperRequestDTO`** (`PUT`): Replaces all mutable fields above. `id` and `createdAt` remain server-controlled and unchanged; `skills` replaces the existing skill list (`null` or `[]` clears skills).
- **`PatchDeveloperRequestDTO`** (`PATCH`): All fields optional. Omitted fields and explicit JSON `null` values leave the existing persisted value unchanged. Non-null required strings (`name`, `email`, `phoneNumber`, `bio`) must not be blank. If `skills` is non-null, it replaces the developer's skill list; if `null`, skills remain unchanged.
- **`DeveloperResponseDTO`**: `id`, `name`, `email`, `phoneNumber`, `bio`, `city`, `skills`, `linkedinUrl`, `githubUrl`, `yearsOfExperience`, `createdAt`, `updatedAt`.
- **`DeveloperListResponseDTO`**: `count`, `developers` (`List<DeveloperResponseDTO>`).

### Project DTOs
- **`CreateProjectRequestDTO`** (`POST`): `title` (required), `description` (required), `status` (`OPEN`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`; defaults to `OPEN`), `ownerId` (required, resolved against `DeveloperRepository`), `skills` (`List<String>`).
- **`UpdateProjectRequestDTO`** (`PUT`): Replaces `title`, `description`, `status` (required), `ownerId` (required), and `skills` (`null` or `[]` clears skills). `id` and `createdAt` remain unchanged.
- **`PatchProjectRequestDTO`** (`PATCH`): All fields optional. Omitted fields and explicit JSON `null` values leave existing values unchanged. Non-null `skills` replaces the project's skills; `null` leaves skills unchanged.
- **`DeveloperSummaryDTO`**: Bounded owner summary (`id`, `name`, `email`) — no nested entity graphs.
- **`ProjectResponseDTO`**: `id`, `title`, `description`, `status`, `owner` (`DeveloperSummaryDTO`), `skills`, `createdAt`, `updatedAt`.
- **`ProjectListResponseDTO`**: `count`, `projects` (`List<ProjectResponseDTO>`).

---

## 4. Verification Performed

- **Live PostgreSQL Verification**:
  - Verified application startup and `./mvnw clean test` against PostgreSQL 15 (`devconnectB` / `devconnect_b`) and schema creation across all 6 tables.
  - Verified Developer & Project `POST`, `GET` (all, by ID), `PUT` (full update preserving `createdAt`), and `PATCH` (confirming omitted fields and explicit `null` values leave existing fields unchanged).
  - Verified case-insensitive skill searches for matching and non-matching skills, projects-by-developer lookup (`GET /api/v1/projects/developer/{developerId}`), unknown IDs (`404 Not Found`), invalid inputs (`400 Bad Request`), and duplicate conflicts (`409 Conflict`).
  - Verified persistence across application restart and confirmed all JSON responses adhere to the DTO contracts with no recursive entity serialization.
- **Postman collection**: Included at `DevConnect_Lab01.postman_collection.json`.
