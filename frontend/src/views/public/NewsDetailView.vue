<template>
  <main class="portal-subpage">
    <nav class="detail-nav" aria-label="新闻详情导航">
      <router-link class="back-link" to="/news">返回新闻公告</router-link>
      <router-link class="back-link home-link" to="/">返回网站首页</router-link>
    </nav>
    <section v-if="item" class="news-detail">
      <p class="eyebrow">{{ typeLabel }}</p>
      <h1>{{ item.title }}</h1>
      <time>{{ formatDate(item.publishedAt) }}</time>
      <img v-if="item.imageUrl" :src="item.imageUrl" :alt="item.title" />
      <p class="news-content">{{ item.content }}</p>
    </section>
    <el-empty v-else description="新闻不存在或已下线" />
  </main>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { getNewsDetail } from '@/api/home'

const route = useRoute()
const item = ref(null)
const typeLabel = computed(() => {
  if (item.value?.type === 'NOTICE') return 'Notice'
  if (item.value?.type === 'BANNER') return 'Banner'
  return 'News'
})

function formatDate(value) {
  return value ? String(value).slice(0, 10) : '--'
}

onMounted(async () => {
  try {
    const response = await getNewsDetail(route.params.id)
    item.value = response.success ? response.data : null
  } catch {
    item.value = null
  }
})
</script>
