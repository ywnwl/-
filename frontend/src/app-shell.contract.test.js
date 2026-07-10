import { describe, expect, it } from 'vitest'
import { existsSync, readFileSync } from 'node:fs'
import { dirname, resolve } from 'node:path'
import { fileURLToPath } from 'node:url'

const currentDir = dirname(fileURLToPath(import.meta.url))
const frontendDir = resolve(currentDir, '..')

describe('browser tab branding', () => {
  it('uses hospital branding instead of default Vue tab assets', () => {
    const html = readFileSync(resolve(frontendDir, 'index.html'), 'utf8')

    expect(html).toContain('<title>智慧医院服务平台</title>')
    expect(html).toContain('rel="icon"')
    expect(html).toContain('/hospital-favicon.svg')
    expect(html).not.toContain('Vue')
    expect(html).not.toContain('/vite.svg')
  })

  it('provides a hospital favicon asset for the browser tab', () => {
    const faviconPath = resolve(frontendDir, 'public/hospital-favicon.svg')

    expect(existsSync(faviconPath)).toBe(true)
    expect(readFileSync(faviconPath, 'utf8')).toContain('智慧医院')
  })
})
