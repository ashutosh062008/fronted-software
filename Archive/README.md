# Placement Management Portal (PMP) - Backend

Complete, production-ready Spring Boot backend for the **Placement Management Portal (PMP)**, developed strictly in accordance with the Software Requirements Specification (SRS) and the formal UML/ER diagrams (ER Diagram, Context & Level-1 DFD, 5 Detailed Use Case Diagrams, Class Diagram, State Diagram, Collaboration Diagram, Activity Diagram, and Swimlane Diagram).

---

## 1. Tech Stack & Architecture

- **Java Version:** Java 17
- **Framework:** Spring Boot 3.2.5
- **Build Tool:** Maven 3.9+ (includes Maven Wrapper `./mvnw`)
- **Persistence:** Spring Data JPA / Hibernate 6
- **Database:**
  - **H2 (Default/Local Profile):** In-memory with MySQL compatibility mode and H2 web console.
  - **MySQL Profile:** Production-grade relational database with environment variable binding.
- **Security:** Spring Security 6 with stateless JWT (HMAC-SHA256) and method-level authorization (`@PreAuthorize`).
- **Validation:** Bean Validation (`jakarta.validation`).
- **Documentation:** springdoc-openapi / Swagger UI 2.5.0.
- **CSV Processing:** Apache Commons CSV.
- **Architecture Pattern:** Layered Architecture (`Controller -> Service -> Repository -> Entity` with isolated DTOs and Mappers; entities are never leaked to external clients).

---

## 2. Prerequisites & Environment Setup

- **Java Development Kit (JDK):** Version 17 installed (`java -version`).
- **Maven:** Bundled via `./mvnw` or installed on system PATH.
- **MySQL (Optional for Production Profile):** MySQL 8.0+ running on port 3306.

---

## 3. How to Build & Run

### Quick Start with H2 Profile (Recommended for Evaluation & Testing)
The default configuration is pre-configured with the `h2` profile. The database is initialized automatically and populated by the data seeder.

```bash
# Clean, compile, and run all unit tests
./mvnw clean test

# Run the application
./mvnw spring-boot:run
```

Once running:
- **Server URL:** `http://localhost:8080`
- **Interactive Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON Spec:** `http://localhost:8080/api-docs`
- **H2 Web Console:** `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:pmpdb`
  - User: `sa`
  - Password: *(leave blank)*

### Running with MySQL Profile
Set the active profile to `mysql` and supply connection credentials via environment variables:

```bash
export DB_URL="jdbc:mysql://localhost:3306/pmp_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=Asia/Kolkata&allowPublicKeyRetrieval=true"
export DB_USERNAME="root"
export DB_PASSWORD="your_password"
export JWT_SECRET="your_custom_256_bit_secret_key_here_pmp_secure_key"

./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql
```

---

## 4. Default Seeded Accounts & Data

On application startup, the `DataSeeder` (`CommandLineRunner`) seeds the system with initial data:

| Role | Email / Username | Password | Status / Details |
|---|---|---|---|
| **ADMIN (TPO)** | `admin@pmp.edu` | `Admin@123` | Active Training & Placement Officer |
| **COMPANY (Approved)** | `techcorp@pmp.edu` | `Company@123` | **TechCorp Solutions** (IT/Software, Approved) |
| **COMPANY (Pending)** | `innovate@pmp.edu` | `Company@123` | **Innovate Labs** (AI/ML, Pending TPO Approval) |
| **STUDENT (Verified 1)** | `john.cse@pmp.edu` *(or roll `CS001`)* | `Student@123` | **John Doe** (CSE, CGPA: 8.5, Backlogs: 0, 2026 Batch, Resume attached) |
| **STUDENT (Verified 2)** | `jane.ece@pmp.edu` *(or roll `EC002`)* | `Student@123` | **Jane Smith** (ECE, CGPA: 7.8, Backlogs: 0, 2026 Batch, Resume attached) |
| **STUDENT (Verified 3)** | `bob.me@pmp.edu` *(or roll `ME003`)* | `Student@123` | **Bob Wilson** (ME, CGPA: 6.2, Backlogs: 1, 2026 Batch, Resume attached) |

### Seeded Drive (#1)
- **Posted by:** TechCorp Solutions
- **Role:** Software Development Engineer
- **Package:** 10-14 LPA, Location: Bangalore
- **Status:** `APPROVED`
- **Eligibility Criteria:** Allowed Branches = `CSE,ECE,IT`, Min CGPA = `7.0`, Max Backlogs = `0`, Batch = `2026`
- **Rounds:** Round 1 (Online Coding & Aptitude Assessment), Round 2 (Technical & HR Interview)

---

## 5. Endpoints Mapped to Diagrams and SRS Use Cases

The following table comprehensively maps every REST endpoint to the corresponding diagram and specification clause:

| # | HTTP Method | Endpoint | Role / Access | Diagram / Source of Truth Reference | SRS Requirement | Function & Description |
|---|---|---|---|---|---|---|
| **1** | `POST` | `/api/auth/register/student` | Public | Level-1 DFD (Process 1: Register User), Class Diagram: `Student.register()` | R1.1, R1.3, R1.4 | Student registration (creates user in `PENDING_VERIFICATION`). |
| **2** | `POST` | `/api/auth/register/company` | Public | Level-1 DFD (Process 1: Register User), Class Diagram: `Company.register()` | R1.2, R1.3, R1.4 | Company registration (creates user in `PENDING_APPROVAL`). |
| **3** | `POST` | `/api/auth/login` | Public | Level-0/1 DFD, Class Diagram (`login()`), Use Cases: «include» Verify login session | R2.1 | Authenticate using email OR roll number and password. Returns JWT. |
| **4** | `GET` | `/api/student/profile` | STUDENT | Class Diagram: `Student`, SRS R3 | R3.1, R3.4 | View profile, completeness percentage indicator, verification status. |
| **5** | `PUT` | `/api/student/profile` | STUDENT | Use Case: Manage student profile, Class Diagram: `Student.updateProfile()` | R3.1 | Update editable student profile fields (academic fields remain admin-only). |
| **6** | `POST` | `/api/student/profile/resume` | STUDENT | Activity Diagram, Use Case 1: «include» Attach current resume | R3.2, NFR11 | Upload/replace resume PDF (strict validation: PDF only, max 2 MB). |
| **7** | `GET` | `/api/student/drives` | STUDENT | Swimlane Diagram (Student lane), Class Diagram: `Student.viewDrives()` | R7.1 | Lists approved open drives before deadline with personalized eligibility badges. |
| **8** | `POST` | `/api/student/drives/{driveId}/apply` | STUDENT | Use Case 1 (Apply to drive), Collaboration Diagram #5 & #6, Activity Diagram, State Diagram (`apply / create application`) | R7.2, R7.3, R7.4, R7.5 | Applies to drive: verifies session, checks deadline, evaluates eligibility against criteria, attaches current resume. |
| **9** | `GET` | `/api/student/applications` | STUDENT | Collaboration Diagram #8, Use Case 1: Track application status | R7.6 | Tracks status, round results, and status history for candidate applications. |
| **10** | `PUT` | `/api/student/applications/{id}/withdraw` | STUDENT | State Diagram (`withdraw [student]`), Class Diagram: `Application.withdraw()` | R7.7, R12 | Withdraws application before interview stage (allowed from `APPLIED` and `SHORTLISTED`). |
| **11** | `GET` | `/api/student/selections` | STUDENT | Collaboration Diagram #11, Use Case 5: Confirm final selections | R9.3 | Views confirmed selections and official job offers. |
| **12** | `PUT` | `/api/student/selections/{id}/offer-response` | STUDENT | Use Case 5: «extend» Record offer response, Collaboration Diagram #11 | R9.4 | Student accepts or declines placement offer (`ACCEPTED` or `DECLINED`). |
| **13** | `GET` | `/api/company/profile` | COMPANY | Use Case 2: Manage company profile, Class Diagram: `Company` | R4.1 | Views company profile and approval status. |
| **14** | `PUT` | `/api/company/profile` | COMPANY | Use Case 2: Manage company profile | R4.1 | Updates company profile details. |
| **15** | `POST` | `/api/company/drives` | COMPANY | Use Case 2 (Post drive), Collaboration Diagram #1, Class Diagram: `Company.postDrive()` | R5.1, R5.2, R5.3 | Posts drive with criteria and rounds (sets approval status to `PENDING`). |
| **16** | `PUT` | `/api/company/drives/{id}` | COMPANY | Use Case 2: «extend» Edit drive details | R5.5 | Edits drive before deadline; resubmits `RETURNED` drives back to `PENDING`. |
| **17** | `GET` | `/api/company/drives` | COMPANY | Use Case 2, Level-1 DFD: Process 2 | R5.4, R11.3 | Lists all drives posted by the authenticated company. |
| **18** | `GET` | `/api/company/drives/{id}` | COMPANY | Class Diagram: `PlacementDrive` | R5.1 | Retrieves specific drive details, rounds, and criteria. |
| **19** | `GET` | `/api/company/drives/{id}/applicants` | COMPANY | Use Case 3: View applicants and resumes («extend» Filter applicants), Swimlane Diagram | R8.1, R8.2 | Views applicants with filters: branch, CGPA range, status, keywords. |
| **20** | `GET` | `/api/company/drives/{id}/applicants/export` | COMPANY | Use Case 3: «include» Download applicant list | R8.4 | Downloads applicant roster as CSV. |
| **21** | `PUT` | `/api/company/applications/{id}/status` | COMPANY | State Diagram: Application Lifecycle, Collaboration Diagram #7, Class Diagram: `Company.shortlistStudent()` | R8.3, R8.5 | Transitions application status (`APPLIED` -> `SHORTLISTED` -> `INTERVIEW` -> `SELECTED` / `REJECTED`). Enforces state machine. |
| **22** | `POST` | `/api/company/applications/{id}/round-results` | COMPANY | Collaboration Diagram #7, Use Case 3: Shortlist and update rounds | R8.3 | Records round outcome (`PASSED`, `FAILED`, `PENDING`) for applicant. |
| **23** | `POST` | `/api/company/drives/{id}/submit-final-list` | COMPANY | Collaboration Diagram #9, Use Case 5 | R9.1 | Submits final list of selected candidates to TPO for confirmation. |
| **24** | `GET` | `/api/company/drives/{id}/selections` | COMPANY | Level-1 DFD: Process 6 | R9.1 | Views submitted selection records for drive. |
| **25** | `GET` | `/api/admin/companies/pending` | ADMIN | Level-1 DFD (Process 1), Use Case 4 | R1.5, R6.1 | Lists company registrations awaiting approval. |
| **26** | `PUT` | `/api/admin/companies/{id}/approve` | ADMIN | Class Diagram: `Admin.approveCompany()`, Level-1 DFD: Process 3 | R1.5, R6.1 | Approves company registration (status -> `ACTIVE`). Logs in `audit_log`. |
| **27** | `PUT` | `/api/admin/companies/{id}/reject` | ADMIN | Use Case 4, Level-1 DFD: Process 3 | R1.5, R6.1 | Rejects company registration. Logs in `audit_log`. |
| **28** | `GET` | `/api/admin/students/pending` | ADMIN | Class Diagram: `Admin verifies Student` | R1.5 | Lists students awaiting TPO verification. |
| **29** | `PUT` | `/api/admin/students/{id}/verify` | ADMIN | Class Diagram: `Admin verifies Student` | R1.5 | Verifies student academic standing (status -> `ACTIVE`). Logs in `audit_log`. |
| **30** | `PUT` | `/api/admin/students/{id}/reject` | ADMIN | Class Diagram: `Admin verifies Student` | R1.5 | Rejects student verification. |
| **31** | `PUT` | `/api/admin/students/{id}/academic-details` | ADMIN | SRS R3.3 (Admin authoritative edit) | R3.3 | Updates student academic details (CGPA, backlogs, branch, year). |
| **32** | `GET` | `/api/admin/drives/pending` | ADMIN | Use Case 4: Approve company or drive | R6.1 | Lists placement drives awaiting TPO approval. |
| **33** | `PUT` | `/api/admin/drives/{id}/approve` | ADMIN | Use Case 4 («include» Check schedule clash, Record in audit log), Collaboration Diagram #3 | R6.1, R6.2 | Approves drive. Checks schedule clashes with other drives on same date. Notifies eligible students. |
| **34** | `PUT` | `/api/admin/drives/{id}/reject` | ADMIN | Use Case 4, Record in audit log | R6.1 | Rejects placement drive. Logs in `audit_log`. |
| **35** | `PUT` | `/api/admin/drives/{id}/return` | ADMIN | Use Case 4: «extend» Return with comments | R6.1 | Returns drive to company with comments for revision. Logs in `audit_log`. |
| **36** | `POST` | `/api/admin/drives/{id}/confirm-selections` | ADMIN | Use Case 5 (Confirm final selections: «include» Enforce offer limit, Mark Placed), Collaboration Diagram #10 | R9.2, R9.3, R6.3 | Verifies company final list, confirms selection, enforces offer limit $N$, marks Placed, notifies parties. |
| **37** | `PUT` | `/api/admin/selections/{id}/offer-response` | ADMIN | Use Case 5: «extend» Record offer response | R9.4 | Admin records student offer acceptance/rejection. |
| **38** | `GET` | `/api/admin/applications` | ADMIN | SRS R6.1, Use Case 4 | R6.1 | Read-only listing of all candidate applications. |
| **39** | `POST` | `/api/admin/announcements` | ADMIN | Use Case 4: Post announcement | R10.2 | Broadcasts campus recruitment notice to all students and companies. |
| **40** | `GET` | `/api/admin/reports` | ADMIN | Use Case 5: Generate reports, Class Diagram: `Admin.generateReport()` | R11.1, R9.5 | Comprehensive placement statistics (highest, avg, median package, branch/company breakdown). |
| **41** | `GET` | `/api/admin/reports/export` | ADMIN | SRS R11.2 | Exports full placement analytics as CSV. |
| **42** | `GET` | `/api/admin/audit-logs` | ADMIN | Use Case 4: «include» Record in audit log | NFR13 | Chronological immutable audit trail of admin actions. |
| **43** | `GET` | `/api/announcements` | Public / Auth | SRS R10.2 | Public/student feed of active campus placement announcements. |
| **44** | `GET` | `/api/notifications` | Authenticated | Collaboration Diagram, State Diagram (notify actions) | R10.1 | In-app notification center for authenticated user. |
| **45** | `GET` | `/api/notifications/unread-count` | Authenticated | SRS R10.1 | Unread notifications count badge. |
| **46** | `PUT` | `/api/notifications/{id}/read` | Authenticated | SRS R10.1 | Acknowledges and marks notification as read. |
| **47** | `GET` | `/api/files/resumes` | Authenticated | SRS R3.2, NFR11 | Securely streams stored candidate PDF resume from disk. |

---

## 6. Business Rules & State Machines

### 1. Application State Machine
Defined in `ApplicationStateMachineService.java`:
```mermaid
stateDiagram-v2
    [*] --> APPLIED : student applies
    APPLIED --> SHORTLISTED : company shortlists
    SHORTLISTED --> INTERVIEW : company schedules interview
    INTERVIEW --> SELECTED : company selects
    APPLIED --> REJECTED : company rejects
    SHORTLISTED --> REJECTED : company rejects
    INTERVIEW --> REJECTED : company rejects
    APPLIED --> WITHDRAWN : student withdraws
    SHORTLISTED --> WITHDRAWN : student withdraws (before interview)
    SELECTED --> [*]
    REJECTED --> [*]
    WITHDRAWN --> [*]
```
- Only valid transitions are permitted; invalid transitions throw `InvalidStateTransitionException` (HTTP 400).
- `SELECTED`, `REJECTED`, and `WITHDRAWN` are terminal states.
- Students may only withdraw before reaching the interview stage (from `APPLIED` or `SHORTLISTED`).
- Every transition is immutably recorded in `status_history` and triggers targeted notifications.

### 2. Drive Approval State Machine
- `PENDING -> APPROVED` (checks schedule clashes on `drive_date`; notifies eligible students).
- `PENDING -> REJECTED`.
- `PENDING -> RETURNED` (attaches admin comments; company can edit and resubmit back to `PENDING`).

### 3. Eligibility Verification
Before saving an application:
1. Student account must be verified (`UserStatus.ACTIVE`).
2. Resume must be uploaded and profile completeness $\ge 80\%$.
3. Application deadline must not have passed.
4. Candidate must not have already applied (guaranteed by unique constraint on `(student_id, drive_id)`).
5. All criteria evaluated:
   - Student branch in `allowed_branches`.
   - `cgpa >= min_cgpa`.
   - `active_backlogs <= max_backlogs`.
   - `grad_year == required_grad_year`.
If any criterion fails, `IneligibleStudentException` is thrown with descriptive reasons, and the application is rejected without saving.

### 4. Offer Limit Enforcement
- Parameterized by `pmp.placement.max-offers-allowed` in `application.properties` (default `1`).
- When the TPO confirms selections (`POST /api/admin/drives/{id}/confirm-selections`), the system verifies that the student does not exceed $N$ confirmed offers.
- If $N$ is reached, the transaction throws `OfferLimitExceededException` (HTTP 400) and protects institute placement guidelines.

---

## 7. Testing Suite

The project includes automated unit and integration tests covering the core domain logic:

```bash
# Execute entire test suite
./mvnw clean test
```

### Key Test Classes:
- **`EligibilityServiceTest`**: Validates full eligibility pass, branch mismatch, CGPA threshold violations, active backlogs violations, graduation year mismatch, and multi-criteria failure aggregation.
- **`ApplicationStateMachineServiceTest`**: Validates legal company progressions, rejection pathways, student withdrawal boundaries (allowed in `APPLIED`/`SHORTLISTED`; blocked in `INTERVIEW`/`SELECTED`), terminal state locks, and unauthorized role blocks.
- **`SelectionServiceTest`**: Validates successful confirmation within offer limits, enforcement of the configured limit $N=1$, and verification of relaxed policy limits ($N=2$).
- **`PlacementManagementPortalApplicationTests`**: Verifies full Spring Boot application context bootstrap, repository scanning, H2 database DDL execution, and `DataSeeder` execution.

---

## 8. Postman Collection Full Flow

Import `PMP_Postman_Collection.json` into Postman. It contains 8 organized folders with automated scripts saving session tokens, drive IDs, application IDs, and selection IDs across the entire placement flow:
1. **Admin Login** -> stores `admin_token`
2. **Company Login** -> stores `company_token`
3. **Student Login** -> stores `student_token`
4. **Company Posts Drive** -> stores `drive_id`
5. **Admin Approves Drive** -> checks clash & notifies students
6. **Student Applies** -> verifies eligibility & stores `application_id`
7. **Company Shortlists -> Records Round 1 -> Advances to Interview -> Selects**
8. **Company Submits Final List**
9. **Admin Confirms Selections** -> enforces offer limit & stores `selection_id`
10. **Student Accepts Offer** -> offer marked `ACCEPTED`
11. **Admin Views Reports & CSV Export**

