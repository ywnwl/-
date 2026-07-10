import { describe, expect, it } from 'vitest'
import { readFileSync } from 'node:fs'
import { dirname, resolve } from 'node:path'
import { fileURLToPath } from 'node:url'

const currentDir = dirname(fileURLToPath(import.meta.url))
const rootDir = resolve(currentDir, '..')

function readSource(path) {
  return readFileSync(resolve(rootDir, path), 'utf8')
}

describe('metric card visualization', () => {
  it('renders optional visual icons for statistics cards', () => {
    const source = readSource('components/MetricCards.vue')

    expect(source).toContain('item.icon')
    expect(source).toContain('metric-icon')
    expect(source).toContain('@element-plus/icons-vue')
  })

  it('admin dashboard and statistics provide icons for every metric', () => {
    const dashboard = readSource('views/admin/AdminDashboardView.vue')
    const statistics = readSource('views/admin/AdminStatisticsView.vue')

    expect(dashboard.match(/icon:/g)).toHaveLength(4)
    expect(statistics.match(/icon:/g)).toHaveLength(4)
  })
})
