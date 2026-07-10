import { describe, expect, it } from 'vitest'
import { readFileSync } from 'node:fs'
import { fileURLToPath } from 'node:url'
import { dirname, resolve } from 'node:path'

const currentDir = dirname(fileURLToPath(import.meta.url))

function readView(name) {
  return readFileSync(resolve(currentDir, name), 'utf8')
}

describe('public news detail navigation', () => {
  it('offers separate links back to the news list and the site home page', () => {
    const source = readView('NewsDetailView.vue')

    expect(source).toContain('detail-nav')
    expect(source).toContain('to="/news"')
    expect(source).toContain('返回新闻公告')
    expect(source).toContain('to="/"')
    expect(source).toContain('返回网站首页')
  })
})
