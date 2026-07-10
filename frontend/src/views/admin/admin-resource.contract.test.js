import { describe, expect, it } from 'vitest'
import { readFileSync } from 'node:fs'
import { dirname, resolve } from 'node:path'
import { fileURLToPath } from 'node:url'

const currentDir = dirname(fileURLToPath(import.meta.url))

function readView(name) {
  return readFileSync(resolve(currentDir, name), 'utf8')
}

describe('admin resource identity columns', () => {
  it('shows database and account identifiers for people resources', () => {
    const source = readView('AdminResourceView.vue')

    expect(source).toContain("{ prop: 'id', label: '资料ID'")
    expect(source).toContain("{ prop: 'user.id', label: '账号ID'")
    expect(source).toContain("{ prop: 'medicalCardNo', label: '就诊卡号'")
    expect(source).toContain("{ prop: 'employeeNo', label: '工号'")
  })

  it('shows user ids in the user approval table', () => {
    const source = readView('AdminUsersView.vue')

    expect(source).toContain('prop="id"')
    expect(source).toContain('label="用户ID"')
  })

  it('surfaces pending doctor and pharmacist approvals on the admin dashboard', () => {
    const source = readView('AdminDashboardView.vue')

    expect(source).toContain('adminApi.users.list')
    expect(source).toContain('pendingApprovals')
    expect(source).toContain('pendingApprovalCount')
    expect(source).toContain('待审核提醒')
    expect(source).toContain('to="/admin/users"')
  })

  it('keeps pending approval users at the top of the user approval table', () => {
    const source = readView('AdminUsersView.vue')

    expect(source).toContain('sortedUsers')
    expect(source).toContain('pendingFirst')
    expect(source).toContain(':data="sortedUsers"')
  })
})
