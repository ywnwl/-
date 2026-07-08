<template>
  <main class="portal-subpage">
    <router-link class="back-link" to="/">返回首页</router-link>
    <section class="subpage-head">
      <p class="eyebrow">News</p>
      <h1>新闻公告</h1>
      <p>医院动态、门诊调整和业务通知集中查看。</p>
    </section>
    <section class="news-board">
      <article v-for="item in items" :key="item.id || item.title" class="news-row">
        <time>{{ formatDate(item.publishedAt) }}</time>
        <div>
          <strong>{{ item.title }}</strong>
          <p>{{ item.content || '请关注医院门诊服务安排。' }}</p>
        </div>
      </article>
    </section>
  </main>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getNews, getNotices } from '@/api/home'

const fallback = [
  { id: 1, title: '医院门诊综合服务平台试运行', publishedAt: '2026-07-08' },
  { id: 2, title: '暑期门诊排班调整公告', publishedAt: '2026-07-05' },
  { id: 3, title: '实名制就诊信息填写提示', publishedAt: '2026-07-02' }
]
const items = ref(fallback)

function formatDate(value) {
  return value ? String(value).slice(0, 10) : '--'
}

onMounted(async () => {
  const [news, notices] = await Promise.all([getNews([]), getNotices([])])
  items.value = [...news, ...notices]
  if (items.value.length === 0) items.value = fallback
})
</script>
