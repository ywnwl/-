import { describe, expect, it } from 'vitest'
import { existsSync, readFileSync } from 'node:fs'
import { fileURLToPath } from 'node:url'
import { dirname, resolve } from 'node:path'

const currentDir = dirname(fileURLToPath(import.meta.url))
const registerViews = [
  'RegisterPatientView.vue',
  'RegisterDoctorView.vue',
  'RegisterPharmacistView.vue'
]

function readView(name) {
  return readFileSync(resolve(currentDir, name), 'utf8')
}

describe('registration success redirect flow', () => {
  it('uses the shared homepage redirect flow in every public registration form', () => {
    for (const viewName of registerViews) {
      const source = readView(viewName)

      expect(source, viewName).toContain('useRegistrationRedirect')
      expect(source, viewName).toContain('scheduleHomeRedirect')
      expect(source, viewName).toContain('redirecting')
      expect(source, viewName).toContain(':disabled="redirecting"')
      expect(source, viewName).toContain('3 秒后返回网站首页')
    }
  })

  it('schedules successful registrations back to the site home page after three seconds', () => {
    const helperPath = resolve(currentDir, 'registration-redirect.js')

    expect(existsSync(helperPath)).toBe(true)

    const source = readFileSync(helperPath, 'utf8')
    expect(source).toContain('HOME_REDIRECT_DELAY_MS = 3000')
    expect(source).toContain('setTimeout')
    expect(source).toContain("router.push('/')")
  })
})
