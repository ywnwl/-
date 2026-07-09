# Outpatient Workflow Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a complete outpatient workflow across patient, doctor, pharmacist, and admin roles with clear status transitions, role dashboards, read-only identifiers, and guarded business actions.

**Architecture:** Keep the existing Spring Boot + Vue 3 structure. Add small backend DTO records for workflow views and dashboard summaries instead of exposing more raw entity graphs. Add a frontend status utility module so appointment, order, and prescription states render consistently across pages.

**Tech Stack:** Java 21, Spring Boot 4.1, Spring Data JPA, H2 test profile, MySQL runtime profile, Vue 3, Vite 6, Element Plus, Pinia, Vitest.

## Global Constraints

- Scope is outpatient workflow only; do not add inpatient, lab, imaging, insurance, SMS, or third-party integrations.
- Do not allow doctors to type patient IDs or medical-record IDs for prescriptions.
- One medical record can have only one prescription; keep the existing database unique constraint on `prescriptions.record_id`.
- After a prescription is created, doctors can still update diagnosis and advice.
- Pharmacists cannot approve unpaid prescriptions, cannot dispense unapproved prescriptions, cannot dispense twice, and cannot dispense when stock is insufficient.
- Use existing `ApiResponse.ok(data)` and `ApiResponse.fail(message)` response shape.
- Use existing Vue pages, `workspace-page`, `workspace-panel`, `MetricCards`, and Element Plus; do not add a new UI framework.
- Before each commit, verify that `.env`, `node_modules`, `dist`, `target`, logs, real database passwords, and API keys are not staged.

---

## File Structure

Create:

- `frontend/src/utils/status.js`: shared state label, tag type, and action helpers.
- `frontend/src/utils/status.test.js`: Vitest coverage for state mappings.
- `backend/src/main/java/com/hospital/hospitalmanagement/patient/PatientDashboardSummary.java`
- `backend/src/main/java/com/hospital/hospitalmanagement/patient/PatientAppointmentView.java`
- `backend/src/main/java/com/hospital/hospitalmanagement/patient/PatientOrderView.java`
- `backend/src/main/java/com/hospital/hospitalmanagement/patient/PatientPrescriptionView.java`
- `backend/src/main/java/com/hospital/hospitalmanagement/doctor/DoctorDashboardSummary.java`
- `backend/src/main/java/com/hospital/hospitalmanagement/pharmacist/PharmacistPrescriptionView.java`
- `backend/src/main/java/com/hospital/hospitalmanagement/admin/AdminDashboardSummary.java`

Modify:

- `backend/src/main/java/com/hospital/hospitalmanagement/patient/PatientController.java`: return patient summaries and patient-focused view DTOs.
- `backend/src/main/java/com/hospital/hospitalmanagement/doctor/DoctorController.java`: return richer dashboard numbers and keep appointment view fields stable.
- `backend/src/main/java/com/hospital/hospitalmanagement/prescription/PharmacistPrescriptionService.java`: enforce approve/dispense status and stock rules.
- `backend/src/main/java/com/hospital/hospitalmanagement/pharmacist/PharmacistController.java`: return pharmacist prescription views and low-stock dashboard counts.
- `backend/src/main/java/com/hospital/hospitalmanagement/admin/AdminDashboardController.java`: return admin workflow summary.
- `backend/src/test/java/com/hospital/hospitalmanagement/api/DocumentedApiFlowTest.java`: extend documented workflow and status guards.
- `frontend/src/views/patient/PatientDashboardView.vue`
- `frontend/src/views/patient/PatientAppointmentsView.vue`
- `frontend/src/views/patient/PatientOrdersView.vue`
- `frontend/src/views/patient/PatientPrescriptionsView.vue`
- `frontend/src/views/doctor/DoctorDashboardView.vue`
- `frontend/src/views/doctor/DoctorAppointmentsView.vue`
- `frontend/src/views/pharmacist/PharmacistDashboardView.vue`
- `frontend/src/views/pharmacist/PharmacistPrescriptionsView.vue`
- `frontend/src/views/admin/AdminDashboardView.vue`
- `frontend/src/views/doctor/doctor-workflow.contract.test.js`
- `README.md`

---

### Task 1: Shared Frontend Status Helpers

**Files:**
- Create: `frontend/src/utils/status.js`
- Create: `frontend/src/utils/status.test.js`

**Interfaces:**
- Produces: `appointmentStatusMeta(status: string): { label: string, type: string }`
- Produces: `orderStatusMeta(status: string): { label: string, type: string }`
- Produces: `orderTypeMeta(type: string): { label: string, type: string }`
- Produces: `prescriptionStatusMeta(status: string): { label: string, type: string }`
- Produces: `canPayOrder(order: { status: string }): boolean`
- Produces: `canCancelAppointment(appointment: { status: string }): boolean`
- Produces: `canApprovePrescription(prescription: { status: string }): boolean`
- Produces: `canDispensePrescription(prescription: { status: string }): boolean`

- [ ] **Step 1: Write the failing test**

Create `frontend/src/utils/status.test.js`:

```js
import { describe, expect, it } from 'vitest'
import {
  appointmentStatusMeta,
  canApprovePrescription,
  canCancelAppointment,
  canDispensePrescription,
  canPayOrder,
  orderStatusMeta,
  orderTypeMeta,
  prescriptionStatusMeta
} from './status'

describe('workflow status helpers', () => {
  it('maps appointment statuses to readable labels and tag types', () => {
    expect(appointmentStatusMeta('PENDING_PAYMENT')).toEqual({ label: '待缴费', type: 'warning' })
    expect(appointmentStatusMeta('PAID')).toEqual({ label: '待接诊', type: 'primary' })
    expect(appointmentStatusMeta('COMPLETED')).toEqual({ label: '已完成', type: 'success' })
    expect(appointmentStatusMeta('CANCELLED')).toEqual({ label: '已取消', type: 'info' })
    expect(appointmentStatusMeta('UNKNOWN')).toEqual({ label: 'UNKNOWN', type: 'info' })
  })

  it('maps order and prescription statuses consistently', () => {
    expect(orderStatusMeta('UNPAID')).toEqual({ label: '待支付', type: 'warning' })
    expect(orderStatusMeta('PAID')).toEqual({ label: '已支付', type: 'success' })
    expect(orderTypeMeta('REGISTRATION')).toEqual({ label: '挂号费', type: 'primary' })
    expect(orderTypeMeta('PRESCRIPTION')).toEqual({ label: '处方费', type: 'success' })
    expect(prescriptionStatusMeta('PAID')).toEqual({ label: '待审核', type: 'warning' })
    expect(prescriptionStatusMeta('APPROVED')).toEqual({ label: '待发药', type: 'primary' })
    expect(prescriptionStatusMeta('DISPENSED')).toEqual({ label: '已发药', type: 'success' })
  })

  it('exposes allowed actions from states', () => {
    expect(canPayOrder({ status: 'UNPAID' })).toBe(true)
    expect(canPayOrder({ status: 'PAID' })).toBe(false)
    expect(canCancelAppointment({ status: 'PENDING_PAYMENT' })).toBe(true)
    expect(canCancelAppointment({ status: 'COMPLETED' })).toBe(false)
    expect(canApprovePrescription({ status: 'PAID' })).toBe(true)
    expect(canApprovePrescription({ status: 'PENDING_PAYMENT' })).toBe(false)
    expect(canDispensePrescription({ status: 'APPROVED' })).toBe(true)
    expect(canDispensePrescription({ status: 'DISPENSED' })).toBe(false)
  })
})
```

- [ ] **Step 2: Run the test to verify it fails**

Run: `npm run frontend:test -- status.test.js`

Expected: FAIL because `frontend/src/utils/status.js` does not exist.

- [ ] **Step 3: Implement the status helpers**

Create `frontend/src/utils/status.js`:

```js
const fallbackMeta = (status) => ({ label: status || '-', type: 'info' })

const appointmentStatuses = {
  PENDING_PAYMENT: { label: '待缴费', type: 'warning' },
  PAID: { label: '待接诊', type: 'primary' },
  COMPLETED: { label: '已完成', type: 'success' },
  CANCELLED: { label: '已取消', type: 'info' }
}

const orderStatuses = {
  UNPAID: { label: '待支付', type: 'warning' },
  PAID: { label: '已支付', type: 'success' },
  CANCELLED: { label: '已取消', type: 'info' }
}

const orderTypes = {
  REGISTRATION: { label: '挂号费', type: 'primary' },
  PRESCRIPTION: { label: '处方费', type: 'success' }
}

const prescriptionStatuses = {
  PENDING_PAYMENT: { label: '待支付', type: 'warning' },
  PAID: { label: '待审核', type: 'warning' },
  APPROVED: { label: '待发药', type: 'primary' },
  DISPENSED: { label: '已发药', type: 'success' },
  REJECTED: { label: '已驳回', type: 'danger' }
}

export function appointmentStatusMeta(status) {
  return appointmentStatuses[status] || fallbackMeta(status)
}

export function orderStatusMeta(status) {
  return orderStatuses[status] || fallbackMeta(status)
}

export function orderTypeMeta(type) {
  return orderTypes[type] || fallbackMeta(type)
}

export function prescriptionStatusMeta(status) {
  return prescriptionStatuses[status] || fallbackMeta(status)
}

export function canPayOrder(order) {
  return order?.status === 'UNPAID'
}

export function canCancelAppointment(appointment) {
  return appointment?.status === 'PENDING_PAYMENT'
}

export function canApprovePrescription(prescription) {
  return prescription?.status === 'PAID'
}

export function canDispensePrescription(prescription) {
  return prescription?.status === 'APPROVED'
}
```

- [ ] **Step 4: Run the test to verify it passes**

Run: `npm run frontend:test -- status.test.js`

Expected: PASS for `frontend/src/utils/status.test.js`.

- [ ] **Step 5: Commit**

```bash
git add frontend/src/utils/status.js frontend/src/utils/status.test.js
git commit -m "feat: add workflow status helpers"
```

---

### Task 2: Backend Patient Workflow Views

**Files:**
- Create: `backend/src/main/java/com/hospital/hospitalmanagement/patient/PatientDashboardSummary.java`
- Create: `backend/src/main/java/com/hospital/hospitalmanagement/patient/PatientAppointmentView.java`
- Create: `backend/src/main/java/com/hospital/hospitalmanagement/patient/PatientOrderView.java`
- Create: `backend/src/main/java/com/hospital/hospitalmanagement/patient/PatientPrescriptionView.java`
- Modify: `backend/src/main/java/com/hospital/hospitalmanagement/patient/PatientController.java`
- Modify: `backend/src/test/java/com/hospital/hospitalmanagement/api/DocumentedApiFlowTest.java`

**Interfaces:**
- Produces: `GET /api/patient/dashboard -> ApiResponse<PatientDashboardSummary>`
- Produces: `GET /api/patient/appointments -> ApiResponse<List<PatientAppointmentView>>`
- Produces: `GET /api/patient/orders -> ApiResponse<List<PatientOrderView>>`
- Produces: `GET /api/patient/prescriptions -> ApiResponse<List<PatientPrescriptionView>>`
- Consumes: existing repositories already injected into `PatientController`.

- [ ] **Step 1: Write the failing backend assertions**

In `DocumentedApiFlowTest.documentedPatientDoctorPharmacistWorkflowWorksThroughHttpEndpoints`, immediately after the registration order is created and before paying it, add:

```java
mockMvc.perform(get("/api/patient/dashboard").header("Authorization", bearer(patientToken)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.success").value(true))
        .andExpect(jsonPath("$.data.pendingRegistrationPayments").value(1))
        .andExpect(jsonPath("$.data.pendingAppointments").value(0));

mockMvc.perform(get("/api/patient/appointments").header("Authorization", bearer(patientToken)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data[0].appointmentId").value(appointmentId))
        .andExpect(jsonPath("$.data[0].patientId").value(data.patient.getId()))
        .andExpect(jsonPath("$.data[0].medicalCardNo").value(data.patient.getMedicalCardNo()))
        .andExpect(jsonPath("$.data[0].nextAction").value("PAY_REGISTRATION"));

mockMvc.perform(get("/api/patient/orders").header("Authorization", bearer(patientToken)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data[0].orderType").value("REGISTRATION"))
        .andExpect(jsonPath("$.data[0].payable").value(true));
```

After the prescription order is paid and before pharmacist approval, add:

```java
mockMvc.perform(get("/api/patient/dashboard").header("Authorization", bearer(patientToken)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.pendingPrescriptionPayments").value(0))
        .andExpect(jsonPath("$.data.pendingPickupPrescriptions").value(1));

mockMvc.perform(get("/api/patient/prescriptions").header("Authorization", bearer(patientToken)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data[0].prescriptionId").value(prescriptionId))
        .andExpect(jsonPath("$.data[0].appointmentId").value(appointmentId))
        .andExpect(jsonPath("$.data[0].doctorName").isString())
        .andExpect(jsonPath("$.data[0].diagnosis").isString());
```

- [ ] **Step 2: Run the backend test to verify it fails**

Run: `cmd /c mvnw.cmd -f backend\pom.xml -Dtest=DocumentedApiFlowTest test`

Expected: FAIL because `/api/patient/dashboard` does not exist and list responses still return raw entities without `appointmentId`, `nextAction`, and `payable`.

- [ ] **Step 3: Add patient DTO records**

Create `PatientDashboardSummary.java`:

```java
package com.hospital.hospitalmanagement.patient;

public record PatientDashboardSummary(
        long appointments,
        long pendingRegistrationPayments,
        long pendingAppointments,
        long completedAppointments,
        long pendingPrescriptionPayments,
        long pendingPickupPrescriptions
) {
}
```

Create `PatientAppointmentView.java`:

```java
package com.hospital.hospitalmanagement.patient;

import com.hospital.hospitalmanagement.appointment.AppointmentStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record PatientAppointmentView(
        Long appointmentId,
        String appointmentNo,
        AppointmentStatus status,
        String nextAction,
        Long patientId,
        String medicalCardNo,
        Long doctorId,
        String doctorName,
        String departmentName,
        LocalDate workDate,
        String timeSlot,
        String symptomDesc,
        LocalDateTime createdAt
) {
}
```

Create `PatientOrderView.java`:

```java
package com.hospital.hospitalmanagement.patient;

import com.hospital.hospitalmanagement.order.OrderStatus;
import com.hospital.hospitalmanagement.order.OrderType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PatientOrderView(
        Long orderId,
        String orderNo,
        OrderType orderType,
        OrderStatus status,
        BigDecimal amount,
        Long relatedId,
        boolean payable,
        LocalDateTime createdAt
) {
}
```

Create `PatientPrescriptionView.java`:

```java
package com.hospital.hospitalmanagement.patient;

import com.hospital.hospitalmanagement.prescription.PrescriptionStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PatientPrescriptionView(
        Long prescriptionId,
        Long appointmentId,
        Long medicalRecordId,
        String doctorName,
        String diagnosis,
        String advice,
        PrescriptionStatus status,
        BigDecimal totalAmount,
        LocalDateTime createdAt
) {
}
```

- [ ] **Step 4: Implement patient controller mapping methods**

In `PatientController`, add imports for `AppointmentStatus`, `OrderStatus`, `OrderType`, `PrescriptionStatus`, and `java.util.Optional` when needed. Replace patient list endpoints with view mapping and add dashboard:

```java
@GetMapping("/dashboard")
public ApiResponse<PatientDashboardSummary> dashboard(@RequestHeader("Authorization") String authorization) {
    Patient patient = patientRepository.findByUserId(CurrentUser.userId(authorization)).orElseThrow();
    List<Appointment> appointments = appointmentRepository.findByPatientId(patient.getId());
    List<Order> orders = orderRepository.findByPatientId(patient.getId());
    List<Prescription> prescriptions = prescriptionRepository.findByPatientId(patient.getId());
    long pendingRegistrationPayments = orders.stream()
            .filter(order -> order.getOrderType() == OrderType.REGISTRATION && order.getStatus() == OrderStatus.UNPAID)
            .count();
    long pendingPrescriptionPayments = orders.stream()
            .filter(order -> order.getOrderType() == OrderType.PRESCRIPTION && order.getStatus() == OrderStatus.UNPAID)
            .count();
    long pendingPickupPrescriptions = prescriptions.stream()
            .filter(prescription -> prescription.getStatus() == PrescriptionStatus.APPROVED)
            .count();
    return ApiResponse.ok(new PatientDashboardSummary(
            appointments.size(),
            pendingRegistrationPayments,
            appointments.stream().filter(appointment -> appointment.getStatus() == AppointmentStatus.PAID).count(),
            appointments.stream().filter(appointment -> appointment.getStatus() == AppointmentStatus.COMPLETED).count(),
            pendingPrescriptionPayments,
            pendingPickupPrescriptions
    ));
}
```

Change appointments:

```java
@GetMapping("/appointments")
public ApiResponse<List<PatientAppointmentView>> appointments(@RequestHeader("Authorization") String authorization) {
    Patient patient = patientRepository.findByUserId(CurrentUser.userId(authorization)).orElseThrow();
    return ApiResponse.ok(appointmentRepository.findByPatientId(patient.getId()).stream()
            .map(this::patientAppointmentView)
            .toList());
}

private PatientAppointmentView patientAppointmentView(Appointment appointment) {
    String nextAction = switch (appointment.getStatus()) {
        case PENDING_PAYMENT -> "PAY_REGISTRATION";
        case PAID -> "WAIT_FOR_DOCTOR";
        case COMPLETED -> "VIEW_RECORDS";
        case CANCELLED -> "NONE";
    };
    return new PatientAppointmentView(
            appointment.getId(),
            appointment.getAppointmentNo(),
            appointment.getStatus(),
            nextAction,
            appointment.getPatient().getId(),
            appointment.getPatient().getMedicalCardNo(),
            appointment.getDoctor().getId(),
            appointment.getDoctor().getUser().getRealName(),
            appointment.getDoctor().getDepartment() == null ? null : appointment.getDoctor().getDepartment().getName(),
            appointment.getSchedule().getWorkDate(),
            appointment.getSchedule().getTimeSlot(),
            appointment.getSymptomDesc(),
            appointment.getCreatedAt()
    );
}
```

Change orders:

```java
@GetMapping("/orders")
public ApiResponse<List<PatientOrderView>> orders(@RequestHeader("Authorization") String authorization) {
    Patient patient = patientRepository.findByUserId(CurrentUser.userId(authorization)).orElseThrow();
    return ApiResponse.ok(orderRepository.findByPatientId(patient.getId()).stream()
            .map(order -> new PatientOrderView(
                    order.getId(),
                    order.getOrderNo(),
                    order.getOrderType(),
                    order.getStatus(),
                    order.getAmount(),
                    order.getRelatedId(),
                    order.getStatus() == OrderStatus.UNPAID,
                    order.getCreatedAt()
            ))
            .toList());
}
```

Change prescriptions:

```java
@GetMapping("/prescriptions")
public ApiResponse<List<PatientPrescriptionView>> prescriptions(@RequestHeader("Authorization") String authorization) {
    Patient patient = patientRepository.findByUserId(CurrentUser.userId(authorization)).orElseThrow();
    return ApiResponse.ok(prescriptionRepository.findByPatientId(patient.getId()).stream()
            .map(prescription -> new PatientPrescriptionView(
                    prescription.getId(),
                    prescription.getRecord().getAppointment().getId(),
                    prescription.getRecord().getId(),
                    prescription.getDoctor().getUser().getRealName(),
                    prescription.getRecord().getDiagnosis(),
                    prescription.getRecord().getAdvice(),
                    prescription.getStatus(),
                    prescription.getTotalAmount(),
                    prescription.getCreatedAt()
            ))
            .toList());
}
```

- [ ] **Step 5: Run the backend test to verify it passes**

Run: `cmd /c mvnw.cmd -f backend\pom.xml -Dtest=DocumentedApiFlowTest test`

Expected: PASS.

- [ ] **Step 6: Commit**

```bash
git add backend/src/main/java/com/hospital/hospitalmanagement/patient backend/src/test/java/com/hospital/hospitalmanagement/api/DocumentedApiFlowTest.java
git commit -m "feat: add patient workflow views"
```

---

### Task 3: Patient Frontend Workflow Pages

**Files:**
- Modify: `frontend/src/views/patient/PatientDashboardView.vue`
- Modify: `frontend/src/views/patient/PatientAppointmentsView.vue`
- Modify: `frontend/src/views/patient/PatientOrdersView.vue`
- Modify: `frontend/src/views/patient/PatientPrescriptionsView.vue`
- Modify: `frontend/src/api/patient.js`
- Create or modify: `frontend/src/views/patient/patient-workflow.contract.test.js`

**Interfaces:**
- Consumes: Task 1 status helpers.
- Consumes: Task 2 patient backend view fields.
- Produces: patient pages with status tags, next action buttons, filters, and readable identifiers.

- [ ] **Step 1: Write the failing frontend contract test**

Create `frontend/src/views/patient/patient-workflow.contract.test.js`:

```js
import { describe, expect, it } from 'vitest'
import { readFileSync } from 'node:fs'
import { dirname, resolve } from 'node:path'
import { fileURLToPath } from 'node:url'

const currentDir = dirname(fileURLToPath(import.meta.url))

function readView(name) {
  return readFileSync(resolve(currentDir, name), 'utf8')
}

describe('patient workflow pages', () => {
  it('uses dashboard summary and appointment next actions', () => {
    expect(readView('PatientDashboardView.vue')).toContain('patientApi.dashboard')
    expect(readView('PatientDashboardView.vue')).toContain('pendingRegistrationPayments')
    expect(readView('PatientAppointmentsView.vue')).toContain('appointmentStatusMeta')
    expect(readView('PatientAppointmentsView.vue')).toContain('nextAction')
    expect(readView('PatientAppointmentsView.vue')).toContain('PAY_REGISTRATION')
  })

  it('renders order and prescription status through shared helpers', () => {
    expect(readView('PatientOrdersView.vue')).toContain('orderStatusMeta')
    expect(readView('PatientOrdersView.vue')).toContain('canPayOrder')
    expect(readView('PatientPrescriptionsView.vue')).toContain('prescriptionStatusMeta')
    expect(readView('PatientPrescriptionsView.vue')).toContain('diagnosis')
    expect(readView('PatientPrescriptionsView.vue')).toContain('medicalRecordId')
  })
})
```

- [ ] **Step 2: Run the frontend test to verify it fails**

Run: `npm run frontend:test -- patient-workflow.contract.test.js`

Expected: FAIL because patient pages do not yet import shared helpers or dashboard summary.

- [ ] **Step 3: Add patient dashboard API**

Modify `frontend/src/api/patient.js` so `patientApi` contains:

```js
dashboard: () => api.get('/patient/dashboard'),
```

- [ ] **Step 4: Update patient dashboard**

In `PatientDashboardView.vue`, load `patientApi.dashboard` and use these metric keys:

```js
const dashboard = ref({
  appointments: 0,
  pendingRegistrationPayments: 0,
  pendingAppointments: 0,
  completedAppointments: 0,
  pendingPrescriptionPayments: 0,
  pendingPickupPrescriptions: 0
})

const metrics = computed(() => [
  { label: '待缴挂号费', value: dashboard.value.pendingRegistrationPayments ?? 0, hint: '需要先支付后接诊' },
  { label: '待接诊预约', value: dashboard.value.pendingAppointments ?? 0, hint: '医生可接诊的预约' },
  { label: '待缴处方费', value: dashboard.value.pendingPrescriptionPayments ?? 0, hint: '支付后进入药房审核' },
  { label: '待取药', value: dashboard.value.pendingPickupPrescriptions ?? 0, hint: '药师审核后可取药' }
])
```

On mount:

```js
dashboard.value = await loadData(patientApi.dashboard, dashboard.value)
appointments.value = await loadData(patientApi.appointments, [])
```

- [ ] **Step 5: Update patient appointments**

In `PatientAppointmentsView.vue`:

```js
import { appointmentStatusMeta, canCancelAppointment } from '@/utils/status'
```

Add `statusFilter`, `keyword`, and `filteredAppointments`:

```js
const statusFilter = ref('')
const keyword = ref('')
const filteredAppointments = computed(() => appointments.value.filter((item) => {
  const statusMatched = !statusFilter.value || item.status === statusFilter.value
  const text = `${item.appointmentNo || ''} ${item.doctorName || ''} ${item.departmentName || ''} ${item.medicalCardNo || ''}`
  return statusMatched && text.toLowerCase().includes(keyword.value.trim().toLowerCase())
}))
```

Render status:

```vue
<el-tag :type="appointmentStatusMeta(row.status).type">{{ appointmentStatusMeta(row.status).label }}</el-tag>
```

Render next action:

```vue
<el-button v-if="row.nextAction === 'PAY_REGISTRATION'" type="primary" text @click="$router.push('/patient/orders')">去缴费</el-button>
<el-button v-if="row.nextAction === 'VIEW_RECORDS'" text @click="$router.push('/patient/records')">查看病历</el-button>
<el-button v-if="canCancelAppointment(row)" type="danger" text @click="cancel(row.id || row.appointmentId)">取消预约</el-button>
```

- [ ] **Step 6: Update patient orders and prescriptions**

In `PatientOrdersView.vue`, import:

```js
import { canPayOrder, orderStatusMeta, orderTypeMeta } from '@/utils/status'
```

Use `order.orderId` when paying:

```js
await patientApi.payOrder(row.orderId || row.id)
```

In `PatientPrescriptionsView.vue`, import:

```js
import { prescriptionStatusMeta } from '@/utils/status'
```

Show fields `prescriptionId`, `appointmentId`, `medicalRecordId`, `doctorName`, `diagnosis`, `advice`, `totalAmount`, and status tag.

- [ ] **Step 7: Run frontend tests and build**

Run: `npm run frontend:test -- patient-workflow.contract.test.js`

Expected: PASS.

Run: `npm run frontend:build`

Expected: exit 0.

- [ ] **Step 8: Commit**

```bash
git add frontend/src/api/patient.js frontend/src/views/patient frontend/src/utils/status.js frontend/src/utils/status.test.js
git commit -m "feat: improve patient outpatient workflow"
```

---

### Task 4: Doctor Dashboard And Filtered Reception

**Files:**
- Create: `backend/src/main/java/com/hospital/hospitalmanagement/doctor/DoctorDashboardSummary.java`
- Modify: `backend/src/main/java/com/hospital/hospitalmanagement/doctor/DoctorController.java`
- Modify: `backend/src/test/java/com/hospital/hospitalmanagement/api/DocumentedApiFlowTest.java`
- Modify: `frontend/src/views/doctor/DoctorDashboardView.vue`
- Modify: `frontend/src/views/doctor/DoctorAppointmentsView.vue`
- Modify: `frontend/src/views/doctor/doctor-workflow.contract.test.js`

**Interfaces:**
- Produces: `GET /api/doctor/dashboard -> ApiResponse<DoctorDashboardSummary>`
- Consumes: existing `DoctorAppointmentView` fields.
- Produces: frontend filters by status and keyword.

- [ ] **Step 1: Write failing backend assertions**

In `DocumentedApiFlowTest`, after the registration order is paid and before diagnosis, add:

```java
mockMvc.perform(get("/api/doctor/dashboard").header("Authorization", bearer(doctorToken)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.paidAppointments").value(1))
        .andExpect(jsonPath("$.data.completedAppointments").value(0))
        .andExpect(jsonPath("$.data.prescribableAppointments").value(0));
```

After diagnosis and before prescription, add:

```java
mockMvc.perform(get("/api/doctor/dashboard").header("Authorization", bearer(doctorToken)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.completedAppointments").value(1))
        .andExpect(jsonPath("$.data.prescribableAppointments").value(1));
```

After prescription, add:

```java
mockMvc.perform(get("/api/doctor/dashboard").header("Authorization", bearer(doctorToken)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.prescribableAppointments").value(0))
        .andExpect(jsonPath("$.data.prescribedAppointments").value(1));
```

- [ ] **Step 2: Run backend test to verify it fails**

Run: `cmd /c mvnw.cmd -f backend\pom.xml -Dtest=DocumentedApiFlowTest test`

Expected: FAIL because doctor dashboard currently returns only `appointments`.

- [ ] **Step 3: Add doctor dashboard summary**

Create `DoctorDashboardSummary.java`:

```java
package com.hospital.hospitalmanagement.doctor;

public record DoctorDashboardSummary(
        long appointments,
        long paidAppointments,
        long completedAppointments,
        long records,
        long prescribableAppointments,
        long prescribedAppointments
) {
}
```

Modify `DoctorController.dashboard`:

```java
@GetMapping("/dashboard")
public ApiResponse<DoctorDashboardSummary> dashboard(@RequestHeader("Authorization") String authorization) {
    Doctor doctor = doctorRepository.findByUserId(CurrentUser.userId(authorization)).orElseThrow();
    List<Appointment> appointments = appointmentRepository.findByDoctorId(doctor.getId());
    List<MedicalRecord> records = medicalRecordRepository.findByDoctorId(doctor.getId());
    long prescribedAppointments = appointments.stream()
            .filter(appointment -> medicalRecordRepository.findByAppointmentId(appointment.getId())
                    .flatMap(record -> prescriptionRepository.findByRecordId(record.getId()))
                    .isPresent())
            .count();
    long prescribableAppointments = appointments.stream()
            .filter(appointment -> appointmentView(appointment).canPrescribe())
            .count();
    return ApiResponse.ok(new DoctorDashboardSummary(
            appointments.size(),
            appointments.stream().filter(appointment -> appointment.getStatus() == AppointmentStatus.PAID).count(),
            appointments.stream().filter(appointment -> appointment.getStatus() == AppointmentStatus.COMPLETED).count(),
            records.size(),
            prescribableAppointments,
            prescribedAppointments
    ));
}
```

- [ ] **Step 4: Extend frontend doctor contract test**

In `doctor-workflow.contract.test.js`, add assertions:

```js
expect(source).toContain('statusFilter')
expect(source).toContain('keyword')
expect(source).toContain('filteredAppointments')
expect(source).toContain('appointmentStatusMeta')
```

Add a second source read for `DoctorDashboardView.vue` and assert:

```js
expect(dashboardSource).toContain('prescribableAppointments')
expect(dashboardSource).toContain('prescribedAppointments')
```

- [ ] **Step 5: Run frontend contract test to verify it fails**

Run: `npm run frontend:test -- doctor-workflow.contract.test.js`

Expected: FAIL because filters and summary fields are not implemented.

- [ ] **Step 6: Update doctor pages**

In `DoctorDashboardView.vue`, use dashboard keys:

```js
const dashboard = ref({
  appointments: 0,
  paidAppointments: 0,
  completedAppointments: 0,
  records: 0,
  prescribableAppointments: 0,
  prescribedAppointments: 0
})
```

Metrics:

```js
const metrics = computed(() => [
  { label: '待接诊', value: dashboard.value.paidAppointments ?? 0, hint: '已缴挂号费' },
  { label: '已诊断', value: dashboard.value.completedAppointments ?? 0, hint: '可查看或修改医嘱' },
  { label: '可开方', value: dashboard.value.prescribableAppointments ?? 0, hint: '已诊断且未开方' },
  { label: '已开方', value: dashboard.value.prescribedAppointments ?? 0, hint: '不能重复开方' }
])
```

In `DoctorAppointmentsView.vue`, import:

```js
import { appointmentStatusMeta } from '@/utils/status'
```

Add:

```js
const statusFilter = ref('')
const keyword = ref('')
const filteredAppointments = computed(() => appointments.value.filter((item) => {
  const statusMatched = !statusFilter.value || item.status === statusFilter.value
  const text = `${item.appointmentNo || ''} ${item.patient?.id || ''} ${item.patient?.medicalCardNo || ''} ${item.patient?.user?.realName || ''}`
  return statusMatched && text.toLowerCase().includes(keyword.value.trim().toLowerCase())
}))
```

Change table data to `filteredAppointments` and render status with:

```vue
<el-tag :type="appointmentStatusMeta(row.status).type">{{ appointmentStatusMeta(row.status).label }}</el-tag>
```

- [ ] **Step 7: Run tests**

Run: `cmd /c mvnw.cmd -f backend\pom.xml -Dtest=DocumentedApiFlowTest test`

Expected: PASS.

Run: `npm run frontend:test -- doctor-workflow.contract.test.js`

Expected: PASS.

- [ ] **Step 8: Commit**

```bash
git add backend/src/main/java/com/hospital/hospitalmanagement/doctor backend/src/test/java/com/hospital/hospitalmanagement/api/DocumentedApiFlowTest.java frontend/src/views/doctor
git commit -m "feat: improve doctor reception workflow"
```

---

### Task 5: Pharmacist Status Guards And Views

**Files:**
- Create: `backend/src/main/java/com/hospital/hospitalmanagement/pharmacist/PharmacistPrescriptionView.java`
- Modify: `backend/src/main/java/com/hospital/hospitalmanagement/prescription/PharmacistPrescriptionService.java`
- Modify: `backend/src/main/java/com/hospital/hospitalmanagement/pharmacist/PharmacistController.java`
- Modify: `backend/src/test/java/com/hospital/hospitalmanagement/api/DocumentedApiFlowTest.java`
- Modify: `frontend/src/views/pharmacist/PharmacistDashboardView.vue`
- Modify: `frontend/src/views/pharmacist/PharmacistPrescriptionsView.vue`
- Create: `frontend/src/views/pharmacist/pharmacist-workflow.contract.test.js`

**Interfaces:**
- Produces: pharmacist list entries with patient, doctor, diagnosis, item count, and stock status.
- Enforces: approve only `PAID`, dispense only `APPROVED`, no duplicate dispensing, no dispensing with insufficient stock.

- [ ] **Step 1: Write failing backend status guard assertions**

In `DocumentedApiFlowTest`, before approving the paid prescription, add:

```java
mockMvc.perform(post("/api/pharmacist/prescriptions/{id}/dispense", prescriptionId).header("Authorization", bearer(pharmacistToken)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.success").value(false));
```

After dispensing, add:

```java
mockMvc.perform(post("/api/pharmacist/prescriptions/{id}/approve", prescriptionId).header("Authorization", bearer(pharmacistToken)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.success").value(false));
mockMvc.perform(post("/api/pharmacist/prescriptions/{id}/dispense", prescriptionId).header("Authorization", bearer(pharmacistToken)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.success").value(false));
```

- [ ] **Step 2: Run backend test to verify it fails**

Run: `cmd /c mvnw.cmd -f backend\pom.xml -Dtest=DocumentedApiFlowTest test`

Expected: FAIL if service currently allows invalid approve or duplicate dispense states.

- [ ] **Step 3: Add service guards**

In `PharmacistPrescriptionService.approve`, add:

```java
if (prescription.getStatus() != PrescriptionStatus.PAID) {
    throw new BusinessException("只有已支付处方可以审核");
}
```

In `PharmacistPrescriptionService.dispense`, add:

```java
if (prescription.getStatus() != PrescriptionStatus.APPROVED) {
    throw new BusinessException("只有已审核处方可以发药");
}
```

Before reducing stock in `dispense`, check each item:

```java
for (PrescriptionItem item : itemRepository.findByPrescriptionId(prescription.getId())) {
    if (item.getMedicine().getStock() < item.getQuantity()) {
        throw new BusinessException("药品库存不足：" + item.getMedicine().getName());
    }
}
```

Then do the existing stock deduction loop.

- [ ] **Step 4: Add pharmacist prescription view**

Create `PharmacistPrescriptionView.java`:

```java
package com.hospital.hospitalmanagement.pharmacist;

import com.hospital.hospitalmanagement.prescription.PrescriptionStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PharmacistPrescriptionView(
        Long prescriptionId,
        Long patientId,
        String patientName,
        String medicalCardNo,
        String doctorName,
        String diagnosis,
        PrescriptionStatus status,
        BigDecimal totalAmount,
        long itemCount,
        boolean dispensable,
        LocalDateTime createdAt
) {
}
```

In `PharmacistController.prescriptions`, map results to this record. `dispensable` is true only when status is `APPROVED`.

- [ ] **Step 5: Write failing frontend pharmacist contract**

Create `frontend/src/views/pharmacist/pharmacist-workflow.contract.test.js`:

```js
import { describe, expect, it } from 'vitest'
import { readFileSync } from 'node:fs'
import { dirname, resolve } from 'node:path'
import { fileURLToPath } from 'node:url'

const currentDir = dirname(fileURLToPath(import.meta.url))

describe('pharmacist workflow pages', () => {
  it('uses prescription status helpers and shows clinical context', () => {
    const source = readFileSync(resolve(currentDir, 'PharmacistPrescriptionsView.vue'), 'utf8')

    expect(source).toContain('prescriptionStatusMeta')
    expect(source).toContain('canApprovePrescription')
    expect(source).toContain('canDispensePrescription')
    expect(source).toContain('medicalCardNo')
    expect(source).toContain('diagnosis')
  })
})
```

- [ ] **Step 6: Update pharmacist frontend**

In `PharmacistPrescriptionsView.vue`, import:

```js
import { canApprovePrescription, canDispensePrescription, prescriptionStatusMeta } from '@/utils/status'
```

Show patient ID, patient name, `medicalCardNo`, doctor name, diagnosis, amount, and status tag. Use buttons:

```vue
<el-button v-if="canApprovePrescription(row)" type="primary" text @click="approve(row.prescriptionId || row.id)">审核</el-button>
<el-button v-if="canDispensePrescription(row)" type="success" text @click="dispense(row.prescriptionId || row.id)">发药</el-button>
```

In `PharmacistDashboardView.vue`, metrics should include `pendingReview`, `paid`, `dispensed`, and `lowStockMedicines`.

- [ ] **Step 7: Run tests**

Run: `cmd /c mvnw.cmd -f backend\pom.xml -Dtest=DocumentedApiFlowTest test`

Expected: PASS.

Run: `npm run frontend:test -- pharmacist-workflow.contract.test.js`

Expected: PASS.

- [ ] **Step 8: Commit**

```bash
git add backend/src/main/java/com/hospital/hospitalmanagement/pharmacist backend/src/main/java/com/hospital/hospitalmanagement/prescription/PharmacistPrescriptionService.java backend/src/test/java/com/hospital/hospitalmanagement/api/DocumentedApiFlowTest.java frontend/src/views/pharmacist
git commit -m "feat: strengthen pharmacist workflow"
```

---

### Task 6: Admin Operational Summary

**Files:**
- Create: `backend/src/main/java/com/hospital/hospitalmanagement/admin/AdminDashboardSummary.java`
- Modify: `backend/src/main/java/com/hospital/hospitalmanagement/admin/AdminDashboardController.java`
- Modify: `backend/src/test/java/com/hospital/hospitalmanagement/api/DocumentedApiFlowTest.java`
- Modify: `frontend/src/views/admin/AdminDashboardView.vue`

**Interfaces:**
- Produces: `GET /api/admin/dashboard -> ApiResponse<AdminDashboardSummary>` with user, appointment, order, prescription, and low-stock counts.

- [ ] **Step 1: Write failing backend dashboard assertions**

In `DocumentedApiFlowTest.documentedAdminManagementEndpointsPersistRealRecords`, replace the simple admin dashboard assertion with:

```java
mockMvc.perform(get("/api/admin/dashboard"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.success").value(true))
        .andExpect(jsonPath("$.data.users").isNumber())
        .andExpect(jsonPath("$.data.pendingUsers").isNumber())
        .andExpect(jsonPath("$.data.appointments").isNumber())
        .andExpect(jsonPath("$.data.unpaidOrders").isNumber())
        .andExpect(jsonPath("$.data.lowStockMedicines").isNumber());
```

- [ ] **Step 2: Run backend test to verify it fails**

Run: `cmd /c mvnw.cmd -f backend\pom.xml -Dtest=DocumentedApiFlowTest test`

Expected: FAIL if current dashboard lacks the new fields.

- [ ] **Step 3: Add admin summary record**

Create `AdminDashboardSummary.java`:

```java
package com.hospital.hospitalmanagement.admin;

public record AdminDashboardSummary(
        long users,
        long pendingUsers,
        long doctors,
        long patients,
        long pharmacists,
        long appointments,
        long paidAppointments,
        long completedAppointments,
        long unpaidOrders,
        long paidPrescriptions,
        long dispensedPrescriptions,
        long medicines,
        long lowStockMedicines
) {
}
```

- [ ] **Step 4: Update admin dashboard controller**

Inject repositories needed by `AdminDashboardController`: `UserRepository`, `DoctorRepository`, `PatientRepository`, `PharmacistRepository`, `AppointmentRepository`, `OrderRepository`, `PrescriptionRepository`, and `MedicineRepository`.

Return:

```java
return ApiResponse.ok(new AdminDashboardSummary(
        userRepository.count(),
        userRepository.findByStatus(UserStatus.PENDING).size(),
        doctorRepository.count(),
        patientRepository.count(),
        pharmacistRepository.count(),
        appointmentRepository.count(),
        appointmentRepository.findAll().stream().filter(item -> item.getStatus() == AppointmentStatus.PAID).count(),
        appointmentRepository.findAll().stream().filter(item -> item.getStatus() == AppointmentStatus.COMPLETED).count(),
        orderRepository.findAll().stream().filter(item -> item.getStatus() == OrderStatus.UNPAID).count(),
        prescriptionRepository.findAll().stream().filter(item -> item.getStatus() == PrescriptionStatus.PAID).count(),
        prescriptionRepository.findAll().stream().filter(item -> item.getStatus() == PrescriptionStatus.DISPENSED).count(),
        medicineRepository.count(),
        medicineRepository.findAll().stream().filter(item -> item.getStock() != null && item.getStock() <= 20).count()
));
```

- [ ] **Step 5: Update admin dashboard frontend**

In `AdminDashboardView.vue`, include metrics for:

```js
{ label: '待审核用户', value: dashboard.value.pendingUsers ?? 0, hint: '医生/药师注册后需审核' }
{ label: '待接诊预约', value: dashboard.value.paidAppointments ?? 0, hint: '已缴费未完成诊断' }
{ label: '未支付订单', value: dashboard.value.unpaidOrders ?? 0, hint: '挂号费和处方费' }
{ label: '低库存药品', value: dashboard.value.lowStockMedicines ?? 0, hint: '库存不高于 20' }
```

- [ ] **Step 6: Run backend and frontend build**

Run: `cmd /c mvnw.cmd -f backend\pom.xml -Dtest=DocumentedApiFlowTest test`

Expected: PASS.

Run: `npm run frontend:build`

Expected: exit 0.

- [ ] **Step 7: Commit**

```bash
git add backend/src/main/java/com/hospital/hospitalmanagement/admin backend/src/test/java/com/hospital/hospitalmanagement/api/DocumentedApiFlowTest.java frontend/src/views/admin/AdminDashboardView.vue
git commit -m "feat: add admin operational summary"
```

---

### Task 7: Documentation, Full Verification, And Push

**Files:**
- Modify: `README.md`

**Interfaces:**
- Consumes: all previous task outputs.
- Produces: documented demo flow and a clean pushed branch.

- [ ] **Step 1: Update README workflow section**

In `README.md`, update the core workflow section to explicitly include:

```markdown
## 演示门诊闭环

1. 患者登录，预约挂号，进入订单页支付挂号费。
2. 医生登录，在接诊列表筛选“待接诊”，填写诊断和医嘱。
3. 医生基于该次就诊开具一次处方；系统展示患者 ID、就诊卡号、预约 ID、病历 ID，且不允许重复开方。
4. 患者登录，支付处方订单。
5. 药师登录，审核已支付处方，再执行发药；库存不足、未审核、已发药都会被系统拦截。
6. 管理员登录，查看用户、预约、订单、处方和低库存药品摘要。
```

- [ ] **Step 2: Run sensitive file checks before staging**

Run: `git status --short --branch`

Expected: only intended source, test, doc files are modified.

Run:

```powershell
rg -n --hidden --glob '!**/.git/**' --glob '!**/node_modules/**' --glob '!**/target/**' --glob '!**/dist/**' "(api[_-]?key|secret|token|password\s*=|DB_PASSWORD|OPENAI|sk-)" .
```

Expected: only code field names, documentation placeholders, test profile empty password, and environment variable documentation appear. No real API key or database password appears.

Run: `rg --files --hidden -g ".env*" -g "!**/.git/**"`

Expected: no output.

- [ ] **Step 3: Run full backend tests**

Run: `cmd /c mvnw.cmd -f backend\pom.xml test`

Expected: BUILD SUCCESS.

- [ ] **Step 4: Run frontend tests**

Run: `npm run frontend:test`

Expected: all Vitest files pass.

- [ ] **Step 5: Run frontend build**

Run: `npm run frontend:build`

Expected: Vite exits 0. A chunk-size warning is acceptable.

- [ ] **Step 6: Commit final docs**

```bash
git add README.md
git commit -m "docs: update outpatient workflow demo"
```

- [ ] **Step 7: Push only after reviewing staged files**

Run: `git status --short --branch`

Expected: branch is ahead of `origin/master` with a clean working tree.

Run: `git push origin master`

Expected: GitHub remote updates successfully.

---

## Self-Review

- Spec coverage: Patient dashboard/actions are covered by Tasks 2 and 3. Doctor reception and prescription constraints are covered by Task 4 plus the existing duplicate-prescription work. Pharmacist review/dispense and stock rules are covered by Task 5. Admin operational summary is covered by Task 6. Documentation and full verification are covered by Task 7.
- Placeholder scan: Each task has concrete files, interfaces, commands, expected outcomes, and code snippets; no unresolved markers remain.
- Type consistency: DTO field names match frontend assertions: `appointmentId`, `patientId`, `medicalCardNo`, `nextAction`, `orderId`, `payable`, `prescriptionId`, `medicalRecordId`, `diagnosis`, `prescribableAppointments`, `prescribedAppointments`, and `lowStockMedicines`.
