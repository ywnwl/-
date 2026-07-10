<template>
  <main class="portal-subpage">
    <router-link class="back-link" to="/">返回首页</router-link>
    <section class="subpage-head">
      <p class="eyebrow">Experts</p>
      <h1>专家介绍</h1>
      <p>查看医生职称、科室与擅长方向。</p>
    </section>
    <section v-if="doctors.length" class="doctor-grid">
      <article v-for="doctor in doctors" :key="doctor.id || doctor.user?.realName" class="doctor-card">
        <div class="avatar">{{ (doctor.user?.realName || '医').slice(0, 1) }}</div>
        <div>
          <strong>{{ doctor.user?.realName || '专家医生' }}</strong>
          <span>医生ID：{{ doctor.id || '-' }}</span>
          <span>{{ doctor.title || '主任医师' }} · {{ doctor.department?.name || '临床科室' }}</span>
          <p>{{ doctor.specialty || doctor.introduction || '擅长常见病诊疗与慢病管理。' }}</p>
        </div>
        <el-button type="primary" @click="$router.push('/login?role=PATIENT')">预约挂号</el-button>
      </article>
    </section>
    <el-empty v-else description="暂无医生信息" />
  </main>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getDoctors } from '@/api/home'

const doctors = ref([])
onMounted(async () => {
  doctors.value = await getDoctors([])
})
</script>
