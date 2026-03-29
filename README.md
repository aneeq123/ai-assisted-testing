# Travel Clinic API — AI-Assisted Testing

A Spring Boot REST API for managing travel vaccination clinic records. The project includes a fully automated test suite built with the help of AI tools, covering both unit and integration testing levels.

---

## What This Project Does

The API handles basic operations for clinic management:

- Create a new clinic
- Retrieve all clinics (with pagination)
- Retrieve a clinic by ID
- Update clinic details
- Delete a clinic

It follows a standard layered architecture — controller, service, repository — with DTOs for request/response handling and global exception handling for error responses.

---

## Technologies Used

| Technology | Purpose |
|---|---|
| Java 17 | Core programming language |
| Spring Boot 3.5.0 | REST API framework |
| Spring Data JPA | Database interaction |
| H2 Database | In-memory database for testing |
| Spring Security | API security configuration |
| JUnit 5 | Writing and running automated tests |
| Mockito | Mocking dependencies in unit tests |
| MockMvc | Simulating HTTP requests in integration tests |
| JaCoCo | Code coverage reporting |
| Maven | Build and dependency management |
| ChatGPT (GPT-4o) | AI tool used to assist with test generation and analysis |

---

## Requirements

- **Java 17** — make sure Java 17 is installed. You can check with `java -version`
- **Maven** — comes bundled via the Maven wrapper (`mvnw`), no separate install needed

### IDE Setup

**Eclipse (recommended for this project):**
1. Download [Eclipse IDE for Enterprise Java Developers](https://www.eclipse.org/downloads/)
2. Install **Spring Tools 4** from the Eclipse Marketplace (`Help → Eclipse Marketplace → search "Spring Tools"`)
3. Import the project: `File → Import → Existing Maven Projects` → select this folder

**IntelliJ IDEA:**
1. Download [IntelliJ IDEA](https://www.jetbrains.com/idea/)
2. Open the project: `File → Open` → select this folder
3. IntelliJ auto-detects Maven projects, so Spring Boot support is built in

---

## Running the Tests

From the project root, run:

```bash
./mvnw test
```

On Windows:
```bash
mvnw.cmd test
```

This runs all tests and generates a JaCoCo coverage report at:
```
target/site/jacoco/index.html
```

Open that file in a browser to view the coverage report.

---

## Test Strategy — Test Pyramid

The test suite follows the **Test Pyramid** approach, where most tests are written at the unit level and fewer at the integration level.

![Testing Pyramid](docs/screenshots/testingpyramid.png)

The pyramid means:
- **Bottom layer (Unit Tests)** — fast, isolated, no Spring context loaded. Most of your tests live here.
- **Middle layer (Integration Tests)** — slower, tests how layers connect together. Fewer of these.
- **Top layer (E2E)** — not included in this project scope.

This project covers the **bottom two layers**.

---

## Unit Tests — `ClinicServiceTest`

**Location:** `src/test/java/com/aneeq/travelclinic/service/ClinicServiceTest.java`

These tests focus on the `ClinicService` class in isolation. The `ClinicRepository` is mocked using Mockito, meaning no database or Spring context is needed. This keeps the tests fast and focused purely on business logic.

| Test | What it checks |
|---|---|
| `createClinic_shouldReturnSavedClinicResponse` | Service correctly saves a clinic and returns a response DTO |
| `getClinicById_shouldReturnClinicWhenFound` | Returns the correct clinic when a valid ID is given |
| `getClinicById_shouldThrowResourceNotFoundExceptionWhenClinicMissing` | Throws `ResourceNotFoundException` when clinic doesn't exist |
| `updateClinic_shouldUpdateExistingClinic` | Updates clinic fields and returns updated response |
| `deleteClinic_shouldDeleteClinicWhenFound` | Calls repository delete when clinic exists |

The test class uses constructor injection to wire `ClinicService` with a mocked `ClinicRepository`:

```java
@BeforeEach
void setUp() {
    MockitoAnnotations.openMocks(this);
    clinicService = new ClinicService(clinicRepository);
}
```

---

## Integration Tests — `ClinicControllerIntegrationTest`

**Location:** `src/test/java/com/aneeq/travelclinic/integration/ClinicControllerIntegrationTest.java`

These tests load the full Spring Boot context and use `MockMvc` to simulate real HTTP requests to the REST API. No mocking is used here — the actual service, repository, and H2 database are all active.

| Test | What it checks |
|---|---|
| `getClinics_shouldReturnOk` | `GET /clinics` returns HTTP 200 |
| `getClinicById_shouldReturnNotFoundWhenMissing` | `GET /clinics/999` returns HTTP 404 |
| `createClinic_shouldReturnCreated` | `POST /clinics` with valid body returns HTTP 201 and correct name |

---

## AI Interaction Log

The test suite was developed with the help of **ChatGPT (GPT-4o)**. Five documented examples show how AI output was handled — accepted, modified, rejected, used to find gaps, and constrained by explicit rules.

### Example 1 — AI Output Accepted As-Is
The AI generated a working unit test for `createClinic()` using correct Mockito mocking and JUnit 5 assertions. It matched the project structure and was used without any changes.

![AI Output Accepted As-Is](docs/screenshots/1.AI%20Output%20Accepted%20As-Is.png)

---

### Example 2 — AI Output Modified
The AI generated a `getClinicById()` test but assumed the service returned a `Clinic` entity. The actual return type is `ClinicResponseDTO`, which would have caused a compilation error. The return type and assertions were corrected before use.

**Original (incorrect):**

![Original AI Output](docs/screenshots/2.AI%20Output%20Modified-RequireModficiation.png)

**Modified (final version):**

![Modified Version](docs/screenshots/2.AI%20Output%20Modified-ModifiedVersion.png)

---

### Example 3 — AI Output Rejected
When asked to generate a test for `ClinicService`, the AI used `@SpringBootTest` with `@Autowired`. This loads the entire Spring context, which is unnecessary and too slow for a unit test. The output was rejected and replaced with a proper Mockito-based unit test.

![Rejected AI Output](docs/screenshots/3.AI%20Output%20Rejected.png)

---

### Example 4 — AI-Identified Gap
The AI was asked to review the existing tests and identify missing cases. It pointed out there was no test for when a clinic ID does not exist — the negative path. A test was added to verify that `ResourceNotFoundException` is thrown in that scenario.

![Gap Identified](docs/screenshots/4.AI-Identified%20Gap%20or%20Improvement.png)

---

### Example 5 — AI Output Constrained by Explicit Rules
The AI was given an explicit instruction: do not use `@SpringBootTest`, use Mockito for mocking, and use constructor injection. This prevented the AI from generating integration-style tests where unit tests were needed, keeping the test suite aligned with the Test Pyramid.

![Constrained Output](docs/screenshots/5.AI%20Output%20Constrained%20by%20Explicit%20Rules.png)

---

## Code Coverage

Coverage was measured using **JaCoCo**. The report covers the Clinic side of the application (service and controller), which is the scope of the test suite.

![Coverage Report](docs/screenshots/CoverageReport.png)

Overall instruction coverage is **43%**. The lower coverage in the service and controller packages reflects that only Clinic-related classes are tested — the Appointment side is intentionally out of scope. Coverage here is used as evidence of test execution, not as a target metric.

To view the full interactive report, open:
```
target/site/jacoco/index.html
```
