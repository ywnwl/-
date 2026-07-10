import { describe, expect, it } from 'vitest'
import { readFileSync } from 'node:fs'
import { fileURLToPath } from 'node:url'
import { dirname, resolve } from 'node:path'

const currentDir = dirname(fileURLToPath(import.meta.url))

describe('doctor appointment prescription workflow', () => {
  it('does not expose patient or medical-record primary key inputs in the prescription dialog', () => {
    const source = readFileSync(resolve(currentDir, 'DoctorAppointmentsView.vue'), 'utf8')

    expect(source).not.toContain('prescription.recordId')
    expect(source).not.toContain('label="病历 ID"')
    expect(source).not.toContain('label="患者 ID"')
  })
  it('shows read-only identifiers and disables prescribing after one prescription exists', () => {
    const source = readFileSync(resolve(currentDir, 'DoctorAppointmentsView.vue'), 'utf8')

    expect(source).toContain('row.patient?.id')
    expect(source).toContain('medicalCardNo')
    expect(source).toContain('medicalRecordId')
    expect(source).toContain('prescriptionId')
    expect(source).toContain('canPrescribe')
  })
  it('supports filtered reception list and dashboard prescription summary', () => {
    const source = readFileSync(resolve(currentDir, 'DoctorAppointmentsView.vue'), 'utf8')
    const dashboardSource = readFileSync(resolve(currentDir, 'DoctorDashboardView.vue'), 'utf8')

    expect(source).toContain('statusFilter')
    expect(source).toContain('keyword')
    expect(source).toContain('filteredAppointments')
    expect(source).toContain('appointmentStatusMeta')
    expect(dashboardSource).toContain('prescribableAppointments')
    expect(dashboardSource).toContain('prescribedAppointments')
  })

  it('shows patient identifiers on the doctor dashboard list', () => {
    const dashboardSource = readFileSync(resolve(currentDir, 'DoctorDashboardView.vue'), 'utf8')

    expect(dashboardSource).toContain('row.patient?.id')
    expect(dashboardSource).toContain('row.patient?.medicalCardNo')
    expect(dashboardSource).toContain('患者ID')
    expect(dashboardSource).toContain('就诊卡号')
  })
})
