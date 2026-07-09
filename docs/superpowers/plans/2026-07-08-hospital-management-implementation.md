# Hospital Management System Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a Vue 3 + Spring Boot + MySQL hospital information management MVP with a hospital portal homepage and patient, doctor, pharmacist, and admin workflows.

**Architecture:** Use a monorepo with `backend/` for Spring Boot REST APIs and `frontend/` for the Vue application. The backend owns authentication, role checks, business workflows, JPA entities, seed data, and MySQL persistence; the frontend owns routing, role-specific layouts, forms, tables, and the confirmed homepage carousel design.

**Tech Stack:** Java 21, Spring Boot 4.1.0, Spring MVC, Spring Data JPA, MySQL, H2 for backend tests, Vue 3, Vite, Element Plus, Pinia, Vue Router, Axios.

## Global Constraints

- Project type: course/graduation design project version, not a production hospital system.
- Repository structure: `backend/` for Spring Boot, `frontend/` for Vue, `docs/sql/` for database scripts and seed data.
- Roles: `ADMIN`, `DOCTOR`, `PHARMACIST`, `PATIENT`.
- Registration rules: patients self-register and become active immediately; doctors and pharmacists self-register with `PENDING` status; administrators are created by an existing administrator.
- Appointment scheduling: keep simplified doctor schedules with date, morning/afternoon slot, total quota, available quota, and status.
- Payment: system order payment status is recorded in the project database; no third-party online payment integration is included.
- Out of scope: inpatient management, lab report upload, procurement, supplier/batch/return management, insurance settlement, complex automatic scheduling, multi-hospital permission model.
- UI direction: formal hospital portal homepage with a large carousel, top hospital info bar, identity login dropdown, bottom news/notice/quick-service strip, and role-specific workspaces.
- Existing workspace caveat: the root currently contains an uncommitted Spring Boot scaffold. Task 1 must move it into `backend/` without discarding user changes.

---

## File Structure

Create or modify these areas:

- `backend/pom.xml`: backend dependencies and build configuration.
- `backend/src/main/java/com/hospital/hospitalmanagement/`: Spring Boot application code.
- `backend/src/main/resources/application.properties`: default MySQL-oriented local configuration.
- `backend/src/test/resources/application-test.properties`: H2 test configuration.
- `backend/src/test/java/com/hospital/hospitalmanagement/`: focused service and controller tests.
- `frontend/package.json`: Vue/Vite scripts and dependencies.
- `frontend/src/`: Vue routes, stores, API clients, layouts, pages, and styles.
- `docs/sql/schema.sql`: MySQL table DDL matching JPA entities.
- `docs/sql/seed.sql`: initial data.

Backend package layout:

- `common/`: API response wrappers, exceptions, ID generation, simple security helpers.
- `auth/`: login, registration, current-user handling.
- `user/`: user entity, roles, statuses, user service.
- `department/`, `doctor/`, `pharmacist/`, `patient/`: profile and reference data.
- `schedule/`: simplified doctor schedules.
- `appointment/`: appointment creation, cancellation, payment-linked status changes.
- `order/`: registration and prescription payment orders.
- `record/`: medical records.
- `prescription/`: prescription, items, review, dispensing.
- `medicine/`: medicines and inventory logs.
- `news/`: banners, news, notices.
- `admin/`: admin dashboard and management endpoints.

Frontend structure:

- `src/api/`: Axios client and per-domain API modules.
- `src/stores/auth.js`: auth state and role routing.
- `src/router/index.js`: public and role-protected routes.
- `src/layouts/`: public homepage layout and role workspace layout.
- `src/views/public/`: homepage, login, registrations, doctors, departments, news.
- `src/views/patient/`, `src/views/doctor/`, `src/views/pharmacist/`, `src/views/admin/`: role pages.
- `src/styles/`: global tokens and page styling.

---

### Task 1: Monorepo Restructure And Backend Baseline

**Files:**
- Move: `pom.xml` -> `backend/pom.xml`
- Move: `src/` -> `backend/src/`
- Keep: `mvnw`, `mvnw.cmd`, `.mvn/` at repository root so commands can still run with `-f backend/pom.xml`
- Create: `backend/src/test/resources/application-test.properties`
- Modify: `backend/pom.xml`
- Modify: `backend/src/test/java/com/hospital/hospitalmanagement/HospitalManagementApplicationTests.java`

**Interfaces:**
- Produces backend Maven project runnable with `.\mvnw.cmd -f backend\pom.xml test`.
- Produces test profile `test` using in-memory H2.

- [ ] **Step 1: Move the existing Spring Boot scaffold into `backend/`**

Run:

```powershell
New-Item -ItemType Directory -Force -Path backend
Move-Item -LiteralPath pom.xml -Destination backend\pom.xml
Move-Item -LiteralPath src -Destination backend\src
```

Expected: `backend/pom.xml` and `backend/src/main/java/com/hospital/hospitalmanagement/HospitalManagementApplication.java` exist.

- [ ] **Step 2: Update backend dependencies**

Edit `backend/pom.xml` so the `<dependencies>` section contains these additional dependencies while keeping existing JPA, Web MVC, MySQL, Lombok, and test dependencies:

```xml
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
```

Expected: H2 is available for tests, and request DTO validation can use Jakarta validation annotations.

- [ ] **Step 3: Create backend test configuration**

Create `backend/src/test/resources/application-test.properties`:

```properties
spring.datasource.url=jdbc:h2:mem:hospital_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=false
spring.sql.init.mode=never
```

- [ ] **Step 4: Activate the test profile**

Edit `backend/src/test/java/com/hospital/hospitalmanagement/HospitalManagementApplicationTests.java`:

```java
package com.hospital.hospitalmanagement;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class HospitalManagementApplicationTests {

    @Test
    void contextLoads() {
    }
}
```

- [ ] **Step 5: Verify backend baseline**

Run:

```powershell
.\mvnw.cmd -f backend\pom.xml test
```

Expected: build succeeds and `HospitalManagementApplicationTests.contextLoads` passes.

- [ ] **Step 6: Commit**

```powershell
git add backend .mvn mvnw mvnw.cmd .gitattributes
git commit -m "chore: organize backend project"
```

---

### Task 2: Backend Common Types, Entities, And Repositories

**Files:**
- Create: `backend/src/main/java/com/hospital/hospitalmanagement/common/ApiResponse.java`
- Create: `backend/src/main/java/com/hospital/hospitalmanagement/common/BusinessException.java`
- Create: `backend/src/main/java/com/hospital/hospitalmanagement/common/GlobalExceptionHandler.java`
- Create: `backend/src/main/java/com/hospital/hospitalmanagement/user/*.java`
- Create: entity, enum, and repository classes under `department/`, `doctor/`, `pharmacist/`, `patient/`, `schedule/`, `appointment/`, `order/`, `record/`, `prescription/`, `medicine/`, `news/`
- Test: `backend/src/test/java/com/hospital/hospitalmanagement/user/UserRepositoryTest.java`

**Interfaces:**
- Produces `ApiResponse<T>` with static methods `ok(T data)` and `fail(String message)`.
- Produces JPA repositories for all domain entities.
- Produces enums: `Role`, `UserStatus`, `CommonStatus`, `ScheduleStatus`, `AppointmentStatus`, `OrderType`, `OrderStatus`, `PrescriptionStatus`, `NewsType`.

- [ ] **Step 1: Write repository smoke test**

Create `backend/src/test/java/com/hospital/hospitalmanagement/user/UserRepositoryTest.java`:

```java
package com.hospital.hospitalmanagement.user;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void savesAndFindsUserByUsername() {
        User user = new User();
        user.setUsername("patient01");
        user.setPassword("123456");
        user.setRealName("张三");
        user.setPhone("13800000001");
        user.setRole(Role.PATIENT);
        user.setStatus(UserStatus.ACTIVE);

        userRepository.save(user);

        assertThat(userRepository.findByUsername("patient01")).isPresent();
    }
}
```

- [ ] **Step 2: Run test and verify it fails**

Run:

```powershell
.\mvnw.cmd -f backend\pom.xml -Dtest=UserRepositoryTest test
```

Expected: FAIL because `User`, `Role`, `UserStatus`, and `UserRepository` do not exist.

- [ ] **Step 3: Implement common API response**

Create `backend/src/main/java/com/hospital/hospitalmanagement/common/ApiResponse.java`:

```java
package com.hospital.hospitalmanagement.common;

public record ApiResponse<T>(boolean success, String message, T data) {
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, "success", data);
    }

    public static <T> ApiResponse<T> fail(String message) {
        return new ApiResponse<>(false, message, null);
    }
}
```

- [ ] **Step 4: Implement user entity and repository**

Create:

```java
// backend/src/main/java/com/hospital/hospitalmanagement/user/Role.java
package com.hospital.hospitalmanagement.user;

public enum Role {
    ADMIN, DOCTOR, PHARMACIST, PATIENT
}
```

```java
// backend/src/main/java/com/hospital/hospitalmanagement/user/UserStatus.java
package com.hospital.hospitalmanagement.user;

public enum UserStatus {
    PENDING, ACTIVE, DISABLED
}
```

```java
// backend/src/main/java/com/hospital/hospitalmanagement/user/User.java
package com.hospital.hospitalmanagement.user;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 50)
    private String username;
    @Column(nullable = false)
    private String password;
    @Column(nullable = false, length = 50)
    private String realName;
    @Column(length = 20)
    private String phone;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserStatus status;
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public UserStatus getStatus() { return status; }
    public void setStatus(UserStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
```

```java
// backend/src/main/java/com/hospital/hospitalmanagement/user/UserRepository.java
package com.hospital.hospitalmanagement.user;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
}
```

- [ ] **Step 5: Implement remaining entities and repositories**

Create the remaining JPA entities with fields exactly matching the design spec. Use `@ManyToOne(fetch = FetchType.LAZY)` for foreign-key relationships and store enum status fields using `@Enumerated(EnumType.STRING)`. Each entity gets a `JpaRepository<Entity, Long>` interface in the same package.

Required entity names:

```text
Department, Doctor, Pharmacist, Patient, DoctorSchedule, Appointment,
Order, MedicalRecord, Prescription, PrescriptionItem, Medicine,
InventoryLog, News
```

Required repository names:

```text
DepartmentRepository, DoctorRepository, PharmacistRepository,
PatientRepository, DoctorScheduleRepository, AppointmentRepository,
OrderRepository, MedicalRecordRepository, PrescriptionRepository,
PrescriptionItemRepository, MedicineRepository, InventoryLogRepository,
NewsRepository
```

- [ ] **Step 6: Run repository test**

Run:

```powershell
.\mvnw.cmd -f backend\pom.xml -Dtest=UserRepositoryTest test
```

Expected: PASS.

- [ ] **Step 7: Commit**

```powershell
git add backend/src/main/java backend/src/test/java
git commit -m "feat: add backend domain model"
```

---

### Task 3: Authentication And Registration APIs

**Files:**
- Create: `backend/src/main/java/com/hospital/hospitalmanagement/auth/AuthController.java`
- Create: `backend/src/main/java/com/hospital/hospitalmanagement/auth/AuthService.java`
- Create: `backend/src/main/java/com/hospital/hospitalmanagement/auth/LoginRequest.java`
- Create: `backend/src/main/java/com/hospital/hospitalmanagement/auth/RegisterPatientRequest.java`
- Create: `backend/src/main/java/com/hospital/hospitalmanagement/auth/RegisterStaffRequest.java`
- Create: `backend/src/main/java/com/hospital/hospitalmanagement/auth/AuthResponse.java`
- Test: `backend/src/test/java/com/hospital/hospitalmanagement/auth/AuthServiceTest.java`

**Interfaces:**
- `AuthService.login(LoginRequest request): AuthResponse`
- `AuthService.registerPatient(RegisterPatientRequest request): Long`
- `AuthService.registerDoctor(RegisterStaffRequest request): Long`
- `AuthService.registerPharmacist(RegisterStaffRequest request): Long`
- Token format for MVP: `userId:ROLE:username`; it is intentionally simple for the graduation project.

- [ ] **Step 1: Write auth service test**

Create `AuthServiceTest` with tests:

```java
@Test
void patientRegistrationCreatesActivePatientUser() { ... }

@Test
void doctorRegistrationCreatesPendingDoctorUser() { ... }

@Test
void loginRejectsWrongRole() { ... }
```

Each test should save or register a user and assert `UserStatus.ACTIVE` for patients, `UserStatus.PENDING` for doctors and pharmacists, and `BusinessException` when login role differs from the stored role.

- [ ] **Step 2: Implement DTOs**

Use Java records:

```java
public record LoginRequest(String username, String password, Role role) {}
public record RegisterPatientRequest(String username, String password, String realName, String phone, String gender, Integer age, String idCard, String address) {}
public record RegisterStaffRequest(String username, String password, String realName, String phone, Long departmentId, String title, String specialty, String employeeNo) {}
public record AuthResponse(String token, Long userId, String username, String realName, Role role) {}
```

- [ ] **Step 3: Implement `AuthService`**

Rules:

- Reject duplicate usernames.
- Patient registration creates `users.status = ACTIVE` and a `patients` row.
- Doctor registration creates `users.status = PENDING` and a `doctors` row.
- Pharmacist registration creates `users.status = PENDING` and a `pharmacists` row.
- Login accepts only active users and requires selected role to match stored role.

- [ ] **Step 4: Implement `AuthController`**

Endpoints:

```text
POST /api/auth/login
POST /api/auth/register/patient
POST /api/auth/register/doctor
POST /api/auth/register/pharmacist
GET /api/auth/me
POST /api/auth/logout
```

Return `ApiResponse` from every endpoint.

- [ ] **Step 5: Run auth tests**

Run:

```powershell
.\mvnw.cmd -f backend\pom.xml -Dtest=AuthServiceTest test
```

Expected: PASS.

- [ ] **Step 6: Commit**

```powershell
git add backend/src/main/java backend/src/test/java
git commit -m "feat: add auth and registration APIs"
```

---

### Task 4: Admin Reference Data APIs And Seed Data

**Files:**
- Create: admin controllers and services for users, departments, doctors, pharmacists, patients, schedules, medicines, news.
- Create: `backend/src/main/java/com/hospital/hospitalmanagement/bootstrap/DataSeeder.java`
- Create: `docs/sql/schema.sql`
- Create: `docs/sql/seed.sql`
- Test: `backend/src/test/java/com/hospital/hospitalmanagement/admin/AdminUserServiceTest.java`

**Interfaces:**
- `AdminUserService.approveUser(Long userId): void`
- CRUD endpoints under `/api/admin/*`.
- Seed initial users: admin/admin123, patient/patient123, doctor/doctor123, pharmacist/pharmacist123.

- [ ] **Step 1: Write admin approval test**

Test that a pending doctor becomes active after `approveUser`.

- [ ] **Step 2: Implement admin services and controllers**

Each admin controller returns `ApiResponse` and supports list/create/update/delete for its resource. Hard-delete is acceptable for this project except users should be disabled by setting `status = DISABLED`.

- [ ] **Step 3: Add data seeder**

`DataSeeder` should implement `CommandLineRunner`, skip seeding if `UserRepository.count() > 0`, and create:

- one active admin
- one active patient
- one active doctor with department
- one active pharmacist
- three departments
- six medicines
- three schedules
- banners, news, and notices

- [ ] **Step 4: Add SQL scripts**

`docs/sql/schema.sql` mirrors the JPA tables.

`docs/sql/seed.sql` inserts the same initial records as `DataSeeder` for users who prefer direct MySQL initialization.

- [ ] **Step 5: Run tests**

Run:

```powershell
.\mvnw.cmd -f backend\pom.xml test
```

Expected: PASS.

- [ ] **Step 6: Commit**

```powershell
git add backend docs/sql
git commit -m "feat: add admin data management"
```

---

### Task 5: Appointment, Order, Diagnosis, Prescription, And Dispensing Workflows

**Files:**
- Create or modify services/controllers under `appointment/`, `order/`, `record/`, `prescription/`, `medicine/`
- Test: `backend/src/test/java/com/hospital/hospitalmanagement/workflow/HospitalWorkflowServiceTest.java`

**Interfaces:**
- `AppointmentService.createAppointment(Long patientUserId, CreateAppointmentRequest request): Appointment`
- `AppointmentService.cancelAppointment(Long patientUserId, Long appointmentId): void`
- `OrderService.payOrder(Long patientUserId, Long orderId): Order`
- `DiagnosisService.diagnose(Long doctorUserId, Long appointmentId, DiagnoseRequest request): MedicalRecord`
- `PrescriptionService.createPrescription(Long doctorUserId, CreatePrescriptionRequest request): Prescription`
- `PharmacistPrescriptionService.approve(Long pharmacistUserId, Long prescriptionId): Prescription`
- `PharmacistPrescriptionService.reject(Long pharmacistUserId, Long prescriptionId): Prescription`
- `PharmacistPrescriptionService.dispense(Long pharmacistUserId, Long prescriptionId): Prescription`

- [ ] **Step 1: Write full workflow test**

The test creates workflow data, then verifies:

1. patient books a schedule and `availableQuota` decreases.
2. registration order is created as `UNPAID`.
3. paying registration order changes appointment to `PAID`.
4. doctor diagnoses appointment and appointment becomes `COMPLETED`.
5. doctor creates prescription and prescription order is created.
6. patient pays prescription order and prescription becomes `PAID`.
7. pharmacist approves and dispenses prescription.
8. medicine stock decreases and inventory log is written.

- [ ] **Step 2: Implement appointment and order services**

Rules:

- Cannot book a stopped schedule.
- Cannot book when `availableQuota <= 0`.
- Create appointment number as `APT` + current timestamp + patient id.
- Create registration order using the doctor's `consultationFee`.
- Payment records are completed by setting `OrderStatus.PAID` and `paidAt`.

- [ ] **Step 3: Implement diagnosis and prescription services**

Rules:

- Doctors can only diagnose their own appointments.
- Diagnosis requires appointment status `PAID`.
- Diagnosis creates one `MedicalRecord` and marks appointment `COMPLETED`.
- Prescription total equals sum of item amounts.
- Prescription starts `PENDING_PAYMENT`; its related order starts `UNPAID`.

- [ ] **Step 4: Implement pharmacist prescription services**

Rules:

- Only paid prescriptions can be approved.
- Reject moves prescription to `REJECTED`.
- Dispense requires `APPROVED`.
- Dispense checks stock for every item before changing any stock.
- Dispense writes one `InventoryLog` per medicine and sets status `DISPENSED`.

- [ ] **Step 5: Add controllers**

Implement endpoints from the spec under:

```text
/api/patient/*
/api/doctor/*
/api/pharmacist/*
```

- [ ] **Step 6: Run workflow test**

Run:

```powershell
.\mvnw.cmd -f backend\pom.xml -Dtest=HospitalWorkflowServiceTest test
```

Expected: PASS.

- [ ] **Step 7: Commit**

```powershell
git add backend/src/main/java backend/src/test/java
git commit -m "feat: implement hospital workflow APIs"
```

---

### Task 6: Frontend Scaffold, Routing, Auth Store, And API Client

**Files:**
- Create: `frontend/package.json`
- Create: `frontend/index.html`
- Create: `frontend/vite.config.js`
- Create: `frontend/src/main.js`
- Create: `frontend/src/router/index.js`
- Create: `frontend/src/stores/auth.js`
- Create: `frontend/src/api/client.js`
- Create: `frontend/src/styles/global.css`

**Interfaces:**
- `authStore.login(payload)` posts to `/api/auth/login`, stores token and user.
- Router protects `/patient`, `/doctor`, `/pharmacist`, `/admin` by role.

- [ ] **Step 1: Create Vue project files**

`frontend/package.json`:

```json
{
  "scripts": {
    "dev": "vite --host 0.0.0.0",
    "build": "vite build",
    "preview": "vite preview --host 0.0.0.0"
  },
  "dependencies": {
    "@element-plus/icons-vue": "^2.3.1",
    "axios": "^1.7.9",
    "element-plus": "^2.9.3",
    "pinia": "^2.3.0",
    "vue": "^3.5.13",
    "vue-router": "^4.5.0"
  },
  "devDependencies": {
    "@vitejs/plugin-vue": "^5.2.1",
    "vite": "^6.0.7"
  }
}
```

- [ ] **Step 2: Implement Axios client**

`frontend/src/api/client.js`:

```js
import axios from 'axios'

export const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api',
  timeout: 10000
})

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('hospital_token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})
```

- [ ] **Step 3: Implement auth store and router guards**

`authStore` stores `token`, `user`, `role`, and exposes `login`, `logout`, and `targetPathForRole(role)`.

Role redirects:

```js
const roleHome = {
  PATIENT: '/patient/dashboard',
  DOCTOR: '/doctor/dashboard',
  PHARMACIST: '/pharmacist/dashboard',
  ADMIN: '/admin/dashboard'
}
```

- [ ] **Step 4: Install frontend dependencies**

Run:

```powershell
cd frontend
npm install
npm run build
```

Expected: build succeeds.

- [ ] **Step 5: Commit**

```powershell
git add frontend
git commit -m "feat: scaffold vue frontend"
```

---

### Task 7: Public Homepage, Login, And Registration UI

**Files:**
- Create: `frontend/src/views/public/HomeView.vue`
- Create: `frontend/src/views/public/LoginView.vue`
- Create: `frontend/src/views/public/RegisterPatientView.vue`
- Create: `frontend/src/views/public/RegisterDoctorView.vue`
- Create: `frontend/src/views/public/RegisterPharmacistView.vue`
- Create: `frontend/src/views/public/DepartmentsView.vue`
- Create: `frontend/src/views/public/DoctorsView.vue`
- Create: `frontend/src/views/public/NewsView.vue`
- Create: `frontend/src/api/auth.js`
- Create: `frontend/src/api/home.js`

**Interfaces:**
- Public pages use `/api/home/*`.
- Registration pages use `/api/auth/register/*`.
- Login page supports identity dropdown and role select.

- [ ] **Step 1: Implement the confirmed homepage layout**

Use the approved design:

- top hospital info bar
- brand and main navigation
- right identity login dropdown
- large carousel visual
- bottom strip for news, notices, and quick services

The homepage should remain usable even when backend data fails by showing local fallback banners, news, and notices.

- [ ] **Step 2: Implement login page**

Fields:

- username
- password
- role select: patient, doctor, pharmacist, admin

On success, route to role dashboard.

- [ ] **Step 3: Implement registration pages**

Patient registration:

- username, password, real name, phone, gender, age, id card, address

Doctor registration:

- username, password, real name, phone, department, title, specialty

Pharmacist registration:

- username, password, real name, phone, employee number, title

- [ ] **Step 4: Build frontend**

Run:

```powershell
cd frontend
npm run build
```

Expected: build succeeds.

- [ ] **Step 5: Commit**

```powershell
git add frontend/src
git commit -m "feat: add public hospital portal UI"
```

---

### Task 8: Role Workspaces And End-To-End UI Flow

**Files:**
- Create: `frontend/src/layouts/WorkspaceLayout.vue`
- Create pages under `frontend/src/views/patient/`
- Create pages under `frontend/src/views/doctor/`
- Create pages under `frontend/src/views/pharmacist/`
- Create pages under `frontend/src/views/admin/`
- Create API modules: `patient.js`, `doctor.js`, `pharmacist.js`, `admin.js`

**Interfaces:**
- Patient flow: appointment -> order pay -> record/prescription view.
- Doctor flow: appointment list -> diagnosis -> prescription.
- Pharmacist flow: prescription review -> approve/reject -> dispense.
- Admin flow: maintain users, departments, schedules, medicines, news, statistics.

- [ ] **Step 1: Implement shared workspace layout**

Layout has:

- left sidebar
- top user bar
- logout button
- route outlet

- [ ] **Step 2: Implement patient pages**

Pages:

```text
dashboard, appointment booking, appointments, orders, records, prescriptions, profile
```

- [ ] **Step 3: Implement doctor pages**

Pages:

```text
dashboard, appointments, diagnosis form, records, medicines
```

- [ ] **Step 4: Implement pharmacist pages**

Pages:

```text
dashboard, prescription review, dispensing, medicines
```

- [ ] **Step 5: Implement admin pages**

Pages:

```text
dashboard, users and approvals, departments, doctors, pharmacists, patients, schedules, medicines, news, statistics
```

- [ ] **Step 6: Build frontend**

Run:

```powershell
cd frontend
npm run build
```

Expected: build succeeds.

- [ ] **Step 7: Commit**

```powershell
git add frontend/src
git commit -m "feat: add role workspace UI"
```

---

### Task 9: Full Verification And Local Run Documentation

**Files:**
- Create: `README.md`
- Modify: `backend/src/main/resources/application.properties`
- Verify: backend tests and frontend build.

**Interfaces:**
- User can run backend and frontend locally using documented commands.

- [ ] **Step 1: Configure backend local properties**

`backend/src/main/resources/application.properties` should include:

```properties
spring.application.name=hospital-management
spring.datasource.url=jdbc:mysql://localhost:3306/hospital_management?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:}
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
server.port=8080
```

- [ ] **Step 2: Create README**

README must document:

- prerequisites: Java 21, Node.js, MySQL
- create database command: `CREATE DATABASE hospital_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;`
- backend run: `.\mvnw.cmd -f backend\pom.xml spring-boot:run`
- frontend install/build/dev: `npm install`, `npm run dev`
- initial accounts
- core business flow

- [ ] **Step 3: Run backend tests**

Run:

```powershell
.\mvnw.cmd -f backend\pom.xml test
```

Expected: PASS.

- [ ] **Step 4: Run frontend build**

Run:

```powershell
cd frontend
npm run build
```

Expected: PASS.

- [ ] **Step 5: Start dev servers**

Run backend:

```powershell
.\mvnw.cmd -f backend\pom.xml spring-boot:run
```

Run frontend in another shell:

```powershell
cd frontend
npm run dev
```

Expected:

- backend on `http://localhost:8080`
- frontend on Vite's printed local URL

- [ ] **Step 6: Commit**

```powershell
git add README.md backend frontend docs/sql
git commit -m "docs: add run instructions and verify app"
```

---

## Self-Review

Spec coverage:

- Homepage, role login, and registration are covered by Tasks 6 and 7.
- Patient, doctor, pharmacist, and admin pages are covered by Task 8.
- Database entities, SQL, seed data, and repositories are covered by Tasks 2 and 4.
- Appointment payment, diagnosis, prescription payment, pharmacist review, dispensing, and inventory deduction are covered by Task 5.
- Testing requirements are covered by Tasks 1, 2, 3, 4, 5, and 9.
- Out-of-scope items remain excluded from all tasks.

Placeholder scan:

- No task uses placeholder markers or vague future-work language as an implementation requirement.
- Broad CRUD sections are intentionally grouped because each admin resource follows the same explicit REST shape from the design spec.

Type consistency:

- Role and status enum names match the design spec.
- Service method names in Tasks 3 and 5 are the names later frontend tasks should target through controllers.
- Route paths match the confirmed design document.


