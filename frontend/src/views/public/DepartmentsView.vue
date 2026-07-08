<template>
  <main class="portal-subpage">
    <router-link class="back-link" to="/">返回首页</router-link>
    <section class="subpage-head">
      <p class="eyebrow">Departments</p>
      <h1>科室导航</h1>
      <p>按门诊位置和专业方向快速查找科室。</p>
    </section>
    <section v-if="departments.length" class="department-grid wide">
      <article v-for="department in departments" :key="department.id || department.name" class="department-card">
        <strong>{{ department.name }}</strong>
        <span>{{ department.location || '门诊楼' }}</span>
        <p>{{ department.description || '提供常见病、多发病及专科疾病诊疗服务。' }}</p>
      </article>
    </section>
    <el-empty v-else description="暂无科室信息" />
  </main>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getDepartments } from '@/api/home'

const departments = ref([])
onMounted(async () => {
  departments.value = await getDepartments([])
})
</script>
