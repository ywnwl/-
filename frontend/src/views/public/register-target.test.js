import { describe, expect, it } from 'vitest'
import { registerPathForRole } from './register-target'

describe('registerPathForRole', () => {
  it('sends each self-registerable login identity to its matching registration form', () => {
    expect(registerPathForRole('PATIENT')).toBe('/register/patient')
    expect(registerPathForRole('DOCTOR')).toBe('/register/doctor')
    expect(registerPathForRole('PHARMACIST')).toBe('/register/pharmacist')
  })

  it('does not expose public self-registration for administrators', () => {
    expect(registerPathForRole('ADMIN')).toBe('')
    expect(registerPathForRole('UNKNOWN')).toBe('')
    expect(registerPathForRole()).toBe('')
  })
})
