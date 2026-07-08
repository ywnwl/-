<template>
  <div class="workspace-page">
    <MetricCards :items="metrics" />
    <section class="workspace-panel">
      <div class="panel-head">
        <h2>管理快捷入口</h2>
      </div>
      <div class="admin-shortcuts">
        <router-link to="/admin/users">用户审批</router-link>
        <router-link to="/admin/departments">科室维护</router-link>
        <router-link to="/admin/schedules">排班维护</router-link>
        <router-link to="/admin/medicines">药品库存</router-link>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import MetricCards from '@/components/MetricCards.vue'
import { adminApi } from '@/api/admin'
import { loadData } from '@/api/utils'

const dashboard = ref({ users: 4, doctors: 1, patients: 1, pharmacists: 1, appointments: 0, medicines: 6 })
const metrics = computed(() => [
  { label: '用户数', value: dashboard.value.users ?? 0, hint: '含所有身份' },
  { label: '医生数', value: dashboard.value.doctors ?? 0, hint: '可维护排班' },
  { label: '患者数', value: dashboard.value.patients ?? 0, hint: '注册患者' },
  { label: '药品数', value: dashboard.value.medicines ?? 0, hint: '库存目录' }
])

onMounted(async () => {
  dashboard.value = await loadData(adminApi.dashboard, dashboard.value)
})
</script>
