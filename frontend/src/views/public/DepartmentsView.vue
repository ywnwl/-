<template>
  <main class="portal-subpage">
    <router-link class="back-link" to="/">返回首页</router-link>
    <section class="subpage-head">
      <p class="eyebrow">Departments</p>
      <h1>科室导航</h1>
      <p>按门诊位置和专业方向快速查找科室。</p>
    </section>
    <section class="department-grid wide">
      <article v-for="department in departments" :key="department.id || department.name" class="department-card">
        <strong>{{ department.name }}</strong>
        <span>{{ department.location || '门诊楼' }}</span>
        <p>{{ department.description || '提供常见病、多发病及专科疾病诊疗服务。' }}</p>
      </article>
    </section>
  </main>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getDepartments } from '@/api/home'

const fallback = [
  { id: 1, name: '心血管内科', location: '门诊楼二层' },
  { id: 2, name: '呼吸与危重症医学科', location: '门诊楼三层' },
  { id: 3, name: '消化内科', location: '门诊楼二层' },
  { id: 4, name: '骨科', location: '门诊楼四层' }
]
const departments = ref(fallback)
onMounted(async () => {
  departments.value = await getDepartments(fallback)
})
</script>
