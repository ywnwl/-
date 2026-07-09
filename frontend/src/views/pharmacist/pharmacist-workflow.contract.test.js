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
