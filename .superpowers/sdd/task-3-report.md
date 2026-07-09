# Task 3 Report: Patient Frontend Workflow Pages

## Scope

Implemented Task 3 directly in the main project directory under the owned frontend files:

- `frontend/src/api/patient.js`
- `frontend/src/views/patient/PatientDashboardView.vue`
- `frontend/src/views/patient/PatientAppointmentsView.vue`
- `frontend/src/views/patient/PatientOrdersView.vue`
- `frontend/src/views/patient/PatientPrescriptionsView.vue`
- `frontend/src/views/patient/patient-workflow.contract.test.js`

## TDD Evidence

### RED

Command:

```bash
npm run frontend:test -- patient-workflow.contract.test.js
```

Observed result:

- `FAIL src/views/patient/patient-workflow.contract.test.js`
- missing `patientApi.dashboard` in `PatientDashboardView.vue`
- missing `orderStatusMeta` in `PatientOrdersView.vue`

This matched the brief's expected failure mode: the patient pages had not yet adopted the shared status helpers and dashboard summary endpoint.

### GREEN

Command:

```bash
npm run frontend:test -- patient-workflow.contract.test.js
```

Observed result:

- `PASS src/views/patient/patient-workflow.contract.test.js`
- `2 tests passed`

## Implementation Summary

- Added `patientApi.dashboard()` for `/patient/dashboard`.
- Updated patient dashboard metrics to use the Task 2 summary DTO keys:
  - `pendingRegistrationPayments`
  - `pendingAppointments`
  - `pendingPrescriptionPayments`
  - `pendingPickupPrescriptions`
- Updated appointments page to use:
  - shared `appointmentStatusMeta`
  - shared `canCancelAppointment`
  - status filter and keyword filter
  - Task 2 DTO fields including `appointmentNo`, `doctorName`, `departmentName`, `medicalCardNo`, `nextAction`, `appointmentId`
- Updated orders page to use:
  - shared `orderStatusMeta`
  - shared `orderTypeMeta`
  - shared `canPayOrder`
  - Task 2 DTO fields including `orderId`, `appointmentId`, `orderType`, `payable`
- Updated prescriptions page to show:
  - `prescriptionId`
  - `appointmentId`
  - `medicalRecordId`
  - `doctorName`
  - `diagnosis`
  - `advice`
  - `totalAmount`
  - shared `prescriptionStatusMeta`

## Verification

### Focused test

```bash
npm run frontend:test -- patient-workflow.contract.test.js
```

Result: pass.

### Frontend build

```bash
npm run frontend:build
```

Result: exit 0.

Build warnings observed:

- existing Rollup warning from `@vueuse/core` pure annotations
- chunk-size warning for the main frontend bundle

These warnings did not block the build and were not introduced by this task.

### Follow-up verification for the dashboard status-tag fix

Command:

```bash
npm run frontend:test -- patient-workflow.contract.test.js
```

Observed result:

- `PASS src/views/patient/patient-workflow.contract.test.js`
- `2 tests passed`

Command:

```bash
npm run frontend:build
```

Observed result:

- exit code `0`
- build completed successfully
- existing `@vueuse/core` and chunk-size warnings remained, but did not block the build

## Files Changed

- `frontend/src/api/patient.js`
- `frontend/src/views/patient/PatientDashboardView.vue`
- `frontend/src/views/patient/PatientAppointmentsView.vue`
- `frontend/src/views/patient/PatientOrdersView.vue`
- `frontend/src/views/patient/PatientPrescriptionsView.vue`
- `frontend/src/views/patient/patient-workflow.contract.test.js`

## Self-Review

- Kept the UI within existing Element Plus `workspace-panel` and table patterns.
- Used the Task 2 DTO field names from the brief instead of older nested-only shapes.
- Kept fallbacks where existing data may still arrive with nested doctor or patient objects.
- Limited changes to the owned scope and did not touch unrelated files.

## Concerns

- The new contract test is intentionally source-based and verifies required integrations by string presence, not runtime rendering behavior.
- The frontend build still reports pre-existing bundle-size and `@vueuse/core` warnings.
