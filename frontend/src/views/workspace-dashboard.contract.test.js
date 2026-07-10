import { describe, expect, it } from 'vitest'
import { readFileSync } from 'node:fs'
import { dirname, resolve } from 'node:path'
import { fileURLToPath } from 'node:url'

const currentDir = dirname(fileURLToPath(import.meta.url))
const srcDir = resolve(currentDir, '..')

const dashboardViews = [
  'views/patient/PatientDashboardView.vue',
  'views/doctor/DoctorDashboardView.vue',
  'views/pharmacist/PharmacistDashboardView.vue',
  'views/admin/AdminDashboardView.vue'
]

function readSource(path) {
  return readFileSync(resolve(srcDir, path), 'utf8')
}

describe('workspace dashboard visual experience', () => {
  it('uses the shared visual hero on every role dashboard', () => {
    for (const path of dashboardViews) {
      const source = readSource(path)

      expect(source, path).toContain('DashboardHero')
      expect(source, path).toContain('heroStats')
      expect(source, path).toContain('primaryValue')
    }
  })

  it('renders a focused dashboard hero without a large user information card', () => {
    const source = readSource('components/DashboardHero.vue')

    expect(source).toContain('workspace-hero')
    expect(source).toContain('hero-ring')
    expect(source).not.toContain('profile-avatar')
    expect(source).not.toContain('handleAvatarChange')
  })

  it('keeps user actions in a compact top-right avatar menu', () => {
    const source = readSource('layouts/WorkspaceLayout.vue')

    expect(source).toContain('topbar-user-menu')
    expect(source).toContain('topbar-avatar')
    expect(source).toContain('trigger="hover"')
    expect(source).toContain('更换头像')
    expect(source).toContain('个人信息')
    expect(source).toContain('退出登录')
    expect(source).toContain('handleAvatarChange')
    expect(source).not.toContain('<el-button @click="logout">退出</el-button>')
  })

  it('adds icons to non-admin dashboard metric cards', () => {
    for (const path of dashboardViews.slice(0, 3)) {
      const source = readSource(path)

      expect(source.match(/icon:/g), path).toHaveLength(4)
    }
  })

  it('fills the patient homepage with guided actions and care reminders', () => {
    const source = readSource('views/patient/PatientDashboardView.vue')

    expect(source).toContain('patient-home-grid')
    expect(source).toContain('care-steps')
    expect(source).toContain('patient-quick-actions')
    expect(source).toContain('就诊提醒')
    expect(source).toContain('预约挂号')
  })

  it('uses role-facing homepage copy instead of developer-facing system wording', () => {
    const roleCopy = {
      'views/patient/PatientDashboardView.vue': ['我的就诊安排', '医生接诊前', '药师审方后'],
      'views/doctor/DoctorDashboardView.vue': ['今日接诊安排', '门诊节奏', '已完成诊断'],
      'views/pharmacist/PharmacistDashboardView.vue': ['今日药房任务', '审方', '发药'],
      'views/admin/AdminDashboardView.vue': ['院内运营看板', '管理工作', '药品库存']
    }
    const forbiddenPhrases = ['后台事项', '处理环节', '关键事项', '减少重复开方风险', '集中查看', '需要你处理', '放在前面']

    for (const [path, expectedPhrases] of Object.entries(roleCopy)) {
      const source = readSource(path)

      for (const phrase of expectedPhrases) {
        expect(source, `${path} should contain ${phrase}`).toContain(phrase)
      }
      for (const phrase of forbiddenPhrases) {
        expect(source, `${path} should not contain ${phrase}`).not.toContain(phrase)
      }
    }
  })

  it('keeps placeholder copy understandable for signed-in users', () => {
    const source = readSource('views/public/PlaceholderView.vue')

    expect(source).toContain('页面建设中')
    expect(source).toContain('请从导航进入已开放页面')
    expect(source).not.toContain('功能页面')
    expect(source).not.toContain('下一阶段')
    expect(source).not.toContain('业务操作')
  })
})
