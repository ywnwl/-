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

const dashboard = ref({
  pendingUsers: 0,
  paidAppointments: 0,
  unpaidOrders: 0,
  lowStockMedicines: 0
})

const metrics = computed(() => [
  { label: '待审核用户', value: dashboard.value.pendingUsers ?? 0, hint: '医生/药师注册后需审核' },
  { label: '待接诊预约', value: dashboard.value.paidAppointments ?? 0, hint: '已缴费未完成诊断' },
  { label: '未支付订单', value: dashboard.value.unpaidOrders ?? 0, hint: '挂号费和处方费' },
  { label: '低库存药品', value: dashboard.value.lowStockMedicines ?? 0, hint: '库存不高于 20' }
])

onMounted(async () => {
  dashboard.value = await loadData(adminApi.dashboard, dashboard.value)
})
</script>
