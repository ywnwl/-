<template>
  <main class="portal-subpage">
    <router-link class="back-link" to="/">返回首页</router-link>
    <section class="subpage-head">
      <p class="eyebrow">News</p>
      <h1>新闻公告</h1>
      <p>这里展示后台发布并启用的真实新闻和通知公告。</p>
    </section>
    <section v-if="items.length" class="news-board">
      <router-link v-for="item in items" :key="item.id" :to="`/news/${item.id}`" class="news-row">
        <time>{{ formatDate(item.publishedAt) }}</time>
        <div>
          <strong>{{ item.title }}</strong>
          <p>{{ item.content }}</p>
        </div>
      </router-link>
    </section>
    <el-empty v-else description="暂无新闻公告，请在后台新闻公告中发布内容" />
  </main>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getNews, getNotices } from '@/api/home'

const items = ref([])

function formatDate(value) {
  return value ? String(value).slice(0, 10) : '--'
}

onMounted(async () => {
  const [news, notices] = await Promise.all([getNews(), getNotices()])
  items.value = [...news, ...notices].sort((a, b) => String(b.publishedAt || '').localeCompare(String(a.publishedAt || '')))
})
</script>
