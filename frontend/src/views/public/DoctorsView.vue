<template>
  <main class="portal-subpage">
    <router-link class="back-link" to="/">返回首页</router-link>
    <section class="subpage-head">
      <p class="eyebrow">Experts</p>
      <h1>专家介绍</h1>
      <p>查看医生职称、科室与擅长方向。</p>
    </section>
    <section class="doctor-grid">
      <article v-for="doctor in doctors" :key="doctor.id || doctor.user?.realName" class="doctor-card">
        <div class="avatar">{{ (doctor.user?.realName || '医').slice(0, 1) }}</div>
        <div>
          <strong>{{ doctor.user?.realName || '专家医生' }}</strong>
          <span>{{ doctor.title || '主任医师' }} · {{ doctor.department?.name || '临床科室' }}</span>
          <p>{{ doctor.specialty || doctor.introduction || '擅长常见病诊疗与慢病管理。' }}</p>
        </div>
        <el-button type="primary" @click="$router.push('/login?role=PATIENT')">预约挂号</el-button>
      </article>
    </section>
  </main>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getDoctors } from '@/api/home'

const fallback = [
  { id: 1, user: { realName: '李明' }, title: '主任医师', department: { name: '心血管内科' }, specialty: '高血压、冠心病、心律失常' },
  { id: 2, user: { realName: '周宁' }, title: '副主任医师', department: { name: '呼吸与危重症医学科' }, specialty: '慢阻肺、哮喘、肺部感染' },
  { id: 3, user: { realName: '王璐' }, title: '主治医师', department: { name: '消化内科' }, specialty: '胃肠疾病、肝胆胰疾病' }
]
const doctors = ref(fallback)
onMounted(async () => {
  doctors.value = await getDoctors(fallback)
})
</script>
