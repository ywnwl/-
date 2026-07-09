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
