import { describe, expect, it } from 'vitest'
import { readFileSync } from 'node:fs'
import { dirname, resolve } from 'node:path'
import { fileURLToPath } from 'node:url'

const currentDir = dirname(fileURLToPath(import.meta.url))
const srcDir = resolve(currentDir, '../..')

function readSource(path) {
  return readFileSync(resolve(srcDir, path), 'utf8')
}

describe('admin statistics charts', () => {
  it('renders pie charts and a line chart from backend statistics', () => {
    const source = readSource('views/admin/AdminStatisticsView.vue')

    expect(source).toContain('DonutChart')
    expect(source).toContain('LineTrendChart')
    expect(source).toContain('orderTypeSegments')
    expect(source).toContain('paymentStatusSegments')
    expect(source).toContain('orderTrendPoints')
    expect(source).toContain('stats.value.registrationOrders')
    expect(source).toContain('stats.value.prescriptionOrders')
    expect(source).toContain('stats.value.paidOrders')
    expect(source).toContain('stats.value.unpaidOrders')
  })

  it('uses lightweight svg chart components without adding chart dependencies', () => {
    const donut = readSource('components/DonutChart.vue')
    const line = readSource('components/LineTrendChart.vue')

    expect(donut).toContain('<svg')
    expect(donut).toContain('stroke-dasharray')
    expect(line).toContain('<svg')
    expect(line).toContain('<polyline')
  })

  it('keeps the line chart card the same footprint as donut chart cards', () => {
    const line = readSource('components/LineTrendChart.vue')
    const css = readSource('styles/global.css')

    expect(line).not.toContain('chart-card-wide')
    expect(line).toContain('viewBox="0 0 260 150"')
    expect(css).toContain('grid-template-columns: repeat(3, minmax(0, 1fr))')
    expect(css).toContain('min-height: 180px')
  })
})
