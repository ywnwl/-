import { describe, expect, it } from 'vitest'
import { readFileSync } from 'node:fs'
import { fileURLToPath } from 'node:url'
import { dirname, resolve } from 'node:path'

const currentDir = dirname(fileURLToPath(import.meta.url))

function readView(name) {
  return readFileSync(resolve(currentDir, name), 'utf8')
}

describe('public auth entry points', () => {
  it('keeps registration out of the home page identity entry', () => {
    const source = readView('HomeView.vue')

    expect(source).not.toContain('REGISTER_PATIENT')
    expect(source).not.toContain('REGISTER_DOCTOR')
    expect(source).not.toContain('REGISTER_PHARMACIST')
    expect(source).not.toContain('/register/patient')
    expect(source).not.toContain('/register/doctor')
    expect(source).not.toContain('/register/pharmacist')
  })

  it('loads homepage quick actions from the backend instead of local button configuration', () => {
    const source = readView('HomeView.vue')

    expect(source).toContain('getServices')
    expect(source).not.toContain('const services = [')
  })

  it('uses one registration entry below the login form', () => {
    const source = readView('LoginView.vue')
    const registerLinks = [...source.matchAll(/:to="registerPath"/g)]

    expect(registerLinks).toHaveLength(1)
    expect(source).not.toContain('to="/register/patient"')
    expect(source).not.toContain('to="/register/doctor"')
    expect(source).not.toContain('to="/register/pharmacist"')
  })
})
