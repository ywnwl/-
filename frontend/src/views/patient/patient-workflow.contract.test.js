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

  it('does not render mojibake in patient dashboard labels', () => {
    const source = readView('PatientDashboardView.vue')

    expect(source).not.toContain('\uFFFD')
    expect(source).toContain('去挂号')
    expect(source).toContain('预约号')
    expect(source).toContain('状态')
  })

  it('shows patient-facing identifiers without exposing account ids', () => {
    const source = readView('PatientProfileView.vue')

    expect(source).toContain('profile.id')
    expect(source).toContain('患者编号')
    expect(source).toContain('就诊卡号')
    expect(source).not.toContain('profile.user?.id')
    expect(source).not.toContain('账号ID')
  })

  it('uses structured controls for maintainable patient profile fields', () => {
    const source = readView('PatientProfileView.vue')

    expect(source).toContain('<el-select v-model="profile.gender"')
    expect(source).toContain('<el-option label="男" value="男"')
    expect(source).toContain('<el-option label="女" value="女"')
    expect(source).toContain('<el-input-number v-model="profile.age"')
  })
})
