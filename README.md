# Job Portal

A hiring product with two halves that already talk to each other: a **React** app for job seekers, employers, and admins, and a **Spring Boot** API on **Java 21** that persists companies and contact messages in **MySQL**.

The backend is the part to read in an interview. It is a small surface done in the usual Spring layers, with a versioned HTTP contract, bean validation, a single exception handler, and JPA auditing. The React app is further along on purpose: routes, services, and the Axios client already call the API the rest of the domain will grow into.

**Varun Patil** · [github.com/Chillman-7](https://github.com/Chillman-7)

## Read these files first

| Question | File |
| --- | --- |
| How does a request enter the API? | `backend/src/main/java/com/eazybytes/jobportal/config/web/WebConfig.java` |
| What does a controller actually do? | `backend/.../company/controller/companyController.java` and `backend/.../contact/controller/ContactController.java` |
| Where do validation errors become JSON? | `backend/.../exception/GlobalExceptionHandler.java` |
| Who is `created_by` on a row? | `backend/.../audit/AuditorAwareImpl.java` and `backend/.../entity/BaseEntity.java` |
| How does the UI pick an API version? | `frontend/src/config/httpClient.js` |

## Stack

| | |
| --- | --- |
| Backend | Java 21, Spring Boot 4.1.1, Spring Web MVC, Spring Data JPA, Jakarta Validation, Lombok |
| API docs | springdoc OpenAPI (`/swagger-ui/index.html`) |
| Database | MySQL 8, schema and seed SQL, `ddl-auto=none` |
| Frontend | React 19, Vite 7, React Router 7, Tailwind CSS 4, Axios |

Spring Boot 4 ships the web starter as `spring-boot-starter-webmvc`. That name in `pom.xml` is the current starter, not a custom module.

## Request path

```mermaid
flowchart LR
  UI["React page"] --> Axios["Axios client<br/>Accept: application/vnd.eazyapp+json;v=1.0"]
  Axios --> MVC["DispatcherServlet<br/>prefix /api"]
  MVC --> C["Controller"]
  C --> S["Service"]
  S --> R["Spring Data repository"]
  R --> DB["MySQL"]
  C --> Advice["@RestControllerAdvice"]
```

`WebConfig` does two things every controller inherits:

- It mounts every `@RestController` in `com.eazybytes.jobportal` under `/api`.
- It versions handlers with the vendor media type `application/vnd.eazyapp+json` and a `v` parameter. Supported versions are `1.0`, `2.0`, and `3.0`. The default is `1.0`.

A company list call is therefore:

```bash
curl -s http://localhost:8080/api/companies \
  -H 'Accept: application/vnd.eazyapp+json;v=1.0'
```

The same header is set on every browser call in the Axios request interceptor. `withApiVersion('2.0')` in `httpClient.js` is how a single call opts into another version once that handler exists.

## What the server does today

| Method | Path | Behavior |
| --- | --- | --- |
| `GET` | `/api/companies` | Returns every company from `companies`. Version `1.0`. |
| `POST` | `/api/contacts` | Validates the body, maps the DTO onto a `Contact`, saves it, returns `201`. |
| `GET` | `/api/contacts?status=` | Requires a non-blank `status`. Parameter validation is handled by `GlobalExceptionHandler`. |
| `GET` | `/api/scope/request` | New bean on every request. |
| `GET` | `/api/scope/session` | Same bean for the HTTP session. |
| `GET` | `/api/scope/application` | One bean for the whole JVM. Increments a visitor count. |

OpenAPI UI: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

### Contact body

`ContactRequestDto` is a Java record. The controller takes `@Valid @RequestBody`, so a bad payload never reaches the repository.

| Field | Rule |
| --- | --- |
| `name` | Required, 5–30 characters |
| `email` | Required |
| `subject` | Required, 5–150 characters |
| `message` | Required, 5–300 characters |
| `userType` | `Job Seeker`, `Employer`, or `Other` |

```bash
curl -s -X POST http://localhost:8080/api/contacts \
  -H 'Content-Type: application/json' \
  -H 'Accept: application/vnd.eazyapp+json;v=1.0' \
  -d '{
    "name": "Varun Patil",
    "email": "varun@example.com",
    "subject": "General Inquiry",
    "message": "I would like to know more about employer onboarding.",
    "userType": "Job Seeker"
  }'
```

Field errors from `@Valid` come back as `{ "field": "message" }`. A failed method parameter (`status` missing on the GET) is the same shape, built from `HandlerMethodValidationException`. Unexpected failures become `ErrorResponseDTO`: path, status, message, and timestamp.

The contact form in `frontend/src/pages/Contact.jsx` sends this same contract, including the `userType` values the regex accepts.

## What the React app is ready to call

The UI is split by role. `ProtectedRoute` sends an anonymous visitor to `/login`, and sends a signed-in user away from a page their role cannot open.

| Area | Routes | API the service already calls |
| --- | --- | --- |
| Public | `/`, `/jobs`, `/jobs/:id`, `/companies`, `/companies/:id`, `/contact` | `GET /api/companies`, `POST /api/contacts` |
| Job seeker | `/profile`, `/applied-jobs`, `/saved-jobs` | `/api/profile`, `/api/saved-jobs`, `/api/job-applications` |
| Employer | `/post-job`, `/employer/jobs`, `/job-applicants/:jobId` | `/api/employer/jobs`, application status updates |
| Admin | `/admin`, `/admin/companies`, `/admin/employers`, `/admin/contact-messages` | `/api/admin/contacts`, user search, elevate-to-employer |
| Account | `/login`, `/register` | `POST /api/auth/login`, `POST /api/auth/register` |

Those auth, job, profile, and admin paths are the client contract in `frontend/src/config/api.js`. The controllers behind them are the next backend slice. Login stores a `jwtToken` and the role string `ROLE_JOB_SEEKER`, `ROLE_EMPLOYER`, or `ROLE_ADMIN` when the server returns them. The Axios client attaches `Authorization: Bearer` on every path that is not public, and it sends `X-XSRF-TOKEN` on writes once a CSRF cookie exists.

Companies and jobs on the home page come from `CompaniesContext` and `JobsDataContext`. Both keep a five-minute cache, ignore a second fetch while one is in flight, skip refresh while the tab is hidden, and reload when the window gains focus. Jobs are flattened from each company's `jobs` collection. The company resource today has no jobs, so the company directory is the screen that fills from MySQL. Job cards fill when a job association is added to that payload.

## Data model

`ddl-auto` is `none`. The schema you review is `backend/src/main/resources/sql/jobportal-schema.sql`, and the directory seed is `jobportal-data.sql`. Scripts run on startup (`spring.sql.init.mode=always`). `continue-on-error` lets a second boot skip duplicate company names.

`Company` and `Contact` extend `BaseEntity`, a `@MappedSuperclass` with:

- `created_at`, `created_by` — set on insert, not updated later
- `updated_at`, `updated_by` — set on update

`JobPortalApplication` turns auditing on with `@EnableJpaAuditing`. `AuditorAwareImpl` is the actor. It returns `Anonymous User` until a security context can supply the signed-in name.

Company fields match the cards in the UI: name, logo, industry, size, rating, locations, founded year, description, employee count, and website. Logos are served by the Vite app from `frontend/public/logos`.

## Spring bean scopes

`com.eazybytes.jobportal.scopes` is a small lab inside the same application, so the scope rules are executable.

- **Request** — one instance per HTTP request. A value set in one call is gone on the next.
- **Session** — one instance per HTTP session. A second call from the same session sees the same state.
- **Application** — one instance for the process. `/api/scope/application` increments a counter; `/api/scope/test` reads it.

## Run it locally

You need JDK 21, Node.js 20+, and Docker.

```bash
# MySQL. Database name matches spring.datasource.url.
cd backend
docker compose up -d

# API on http://localhost:8080
./mvnw spring-boot:run

# UI on http://localhost:5173
cd ../frontend
npm install
npm run dev
```

Local datasource defaults in `application.properties` are user `root`, password `root`, database `jobPortal`. CORS allows `http://localhost:5173` with credentials. Override the UI base URL with `VITE_API_BASE_URL` if the API is not on `http://localhost:8080/api`.

`compose.yml` keeps MySQL data in a Docker volume named `jobportal-data`.

## Layout

```text
backend/
  pom.xml
  compose.yml
  src/main/java/com/eazybytes/jobportal/
    JobPortalApplication.java
    config/web/WebConfig.java
    company/          controller, service interface, service implementation
    contact/          controller, service interface, service implementation
    dto/              ContactRequestDto, CompanyDto, ErrorResponseDTO
    entity/           Company, Contact, BaseEntity
    repository/       Spring Data JPA
    exception/        GlobalExceptionHandler
    audit/            AuditorAwareImpl
    scopes/           request, session, and application beans
  src/main/resources/sql/
frontend/
  src/pages/          public, seeker, employer, and admin screens
  src/services/       one module per API area
  src/config/         base URL, endpoint map, Axios client
  src/context/        auth, theme, companies, jobs
```

The company service implementation lives in `company.controller.service.impl`, and the interface it implements lives in `company.service`. The interface is the boundary the controller depends on.

## Points worth walking through

1. **Versioning lives in the media type, not the path.** Adding `/v2` later would fork every client. A new `@GetMapping(version = "2.0")` keeps the URL and lets old callers stay on `v=1.0`.
2. **The controller does not own SQL or validation messages.** It calls `ICompanyService` / `IContactService`. Repositories stay on the service side. `CompanyRepository` and `ContactRepository` are `JpaRepository` interfaces with no query code yet, because `findAll` and `save` are the operations in use.
3. **Input is a record, output errors are one shape.** `BeanUtils.copyProperties` copies the contact DTO onto the entity. Status defaults to `NEW` when the client omits it, matching the column default in the table.
4. **Schema is checked in, not generated.** `ddl-auto=none` means a reviewer can read `jobportal-schema.sql` and know what production would migrate.
5. **The browser and the server share one Accept header.** That is the piece that keeps the React client and the MVC version config from drifting.
6. **Role names are already the server's names.** Routes look for `ROLE_JOB_SEEKER`, `ROLE_EMPLOYER`, and `ROLE_ADMIN`, which is the shape a Spring Security `UserDetails` authority would return.
