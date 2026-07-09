# Task 5 Report: Pharmacist Status Guards And Views

## Scope

- Added backend pharmacist workflow assertions in `DocumentedApiFlowTest`.
- Added pharmacist prescriptions frontend contract test.
- Implemented pharmacist list view DTO and dashboard metrics.
- Updated pharmacist dashboard and prescriptions views to use the flattened API shape and shared prescription status helpers.

## RED

### Backend

1. Added new assertions for:
   - pharmacist dashboard keys: `pendingReview`, `paid`, `dispensed`, `lowStockMedicines`
   - pharmacist prescription row fields: `prescriptionId`, `patientId`, `patientName`, `medicalCardNo`, `doctorName`, `diagnosis`, `status`, `totalAmount`, `itemCount`, `dispensable`
   - invalid transitions: dispense before approval, approve after dispense, duplicate dispense
2. Ran:

```bash
cmd /c mvnw.cmd -f backend\pom.xml -Dtest=DocumentedApiFlowTest test
```

3. Observed failure before controller changes:
   - `No value at JSON path "$.data.pendingReview"`
   - root cause: `/api/pharmacist/dashboard` still returned only `prescriptions` and `medicines`

Note: the newly added invalid state transition assertions were already green on the first run, which confirmed existing service guards were in place before this task.

### Frontend

1. Added `frontend/src/views/pharmacist/pharmacist-workflow.contract.test.js`.
2. Ran:

```bash
npm run frontend:test -- pharmacist-workflow.contract.test.js
```

3. Observed failure before view changes:
   - expected source to contain `prescriptionStatusMeta`
   - current view still rendered raw entity fields and unconditional action buttons

## GREEN

### Backend changes

- Created `PharmacistPrescriptionView` with the exact fields from the brief.
- Updated `PharmacistController.prescriptions` to return pharmacist-focused rows.
- Updated `PharmacistController.dashboard` to return:
  - `pendingReview`
  - `paid`
  - `approved`
  - `dispensed`
  - `lowStockMedicines`
  - plus existing aggregate keys `prescriptions` and `medicines`

### Frontend changes

- `PharmacistPrescriptionsView.vue`
  - imports `prescriptionStatusMeta`, `canApprovePrescription`, `canDispensePrescription`
  - renders patient/card/doctor/diagnosis/amount/item count/status/dispensable
  - shows guarded approve and dispense actions from shared helpers
- `PharmacistDashboardView.vue`
  - consumes `pendingReview`, `paid`, `dispensed`, `lowStockMedicines`
  - shows pharmacist-focused prescription rows from the new DTO

### Verification

Ran backend:

```bash
cmd /c mvnw.cmd -f backend\pom.xml -Dtest=DocumentedApiFlowTest test
```

Result:
- PASS
- `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0`

Ran frontend:

```bash
npm run frontend:test -- pharmacist-workflow.contract.test.js
```

Result:
- PASS
- `Test Files 1 passed`
- `Tests 1 passed`

## Concerns

1. The brief’s frontend command `npm run frontend:test -- pharmacist-workflow.contract.test.js` only works from the repo root, not from `frontend/`. I used the root script for the recorded evidence.
2. `paid` and `pendingReview` currently resolve to the same count (`PAID` prescriptions) to satisfy the required dashboard keys without widening the API contract beyond this task. If product semantics later distinguish those metrics, the dashboard key definitions should be tightened with an explicit rule.
3. Backend focused verification still emits existing Mockito/JDK dynamic-agent warnings, but the test run is green.
