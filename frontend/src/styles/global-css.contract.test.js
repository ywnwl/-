import { describe, expect, it } from 'vitest'
import { readFileSync } from 'node:fs'
import { dirname, resolve } from 'node:path'
import { fileURLToPath } from 'node:url'

const currentDir = dirname(fileURLToPath(import.meta.url))

describe('global interactive affordances', () => {
  const css = readFileSync(resolve(currentDir, 'global.css'), 'utf8')

  it('adds motion feedback to clickable controls without animating disabled states', () => {
    expect(css).toContain('--hm-interactive-scale')
    expect(css).toContain('scale(var(--hm-interactive-scale))')
    expect(css).toContain(':not(.is-disabled):not(:disabled)')
    expect(css).toContain('prefers-reduced-motion: reduce')
  })

  it('covers common clickable surfaces across portal and workspaces', () => {
    expect(css).toContain('.el-button')
    expect(css).toContain('.service-tile')
    expect(css).toContain('.department-item')
    expect(css).toContain('.department-card')
    expect(css).toContain('.doctor-line')
    expect(css).toContain('.doctor-card')
    expect(css).toContain('.register-choice-card')
    expect(css).toContain('.workspace-menu a')
    expect(css).toContain('.admin-shortcuts a')
  })

  it('gives admin dashboard and statistics components the same floating hover affordance', () => {
    expect(css).toContain('.metric-card')
    expect(css).toContain('.chart-card')
    expect(css).toContain('.approval-reminder')
    expect(css).toContain('.workspace-panel.interactive-panel')
    expect(css).toContain('transform: translateY(-1px) scale(var(--hm-interactive-scale))')
  })

  it('uses a softer appointment button style in doctor entry areas', () => {
    expect(css).toContain('.doctor-card .el-button--primary')
    expect(css).toContain('.doctor-line .el-button--primary')
    expect(css).toContain('--el-button-bg-color: #e8f4f3')
    expect(css).toContain('--el-button-text-color: var(--hm-primary-dark)')
  })
})
