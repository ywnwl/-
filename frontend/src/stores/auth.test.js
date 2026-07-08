import { describe, expect, it } from 'vitest'
import { targetPathForRole } from './auth'

describe('targetPathForRole', () => {
  it('routes each identity to its workspace dashboard', () => {
    expect(targetPathForRole('PATIENT')).toBe('/patient/dashboard')
    expect(targetPathForRole('DOCTOR')).toBe('/doctor/dashboard')
    expect(targetPathForRole('PHARMACIST')).toBe('/pharmacist/dashboard')
    expect(targetPathForRole('ADMIN')).toBe('/admin/dashboard')
  })

  it('falls back to the public home page for unknown identities', () => {
    expect(targetPathForRole('UNKNOWN')).toBe('/')
    expect(targetPathForRole()).toBe('/')
  })
})
