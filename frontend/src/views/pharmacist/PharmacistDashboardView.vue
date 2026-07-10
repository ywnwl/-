<template>
  <div class="workspace-page">
    <DashboardHero
      :user="auth.user"
      role-label="药师工作台"
      title="今日药房任务"
      subtitle="查看待审方处方、待发药清单和库存提醒，按药房窗口节奏完成审方与发药。"
      primary-label="待审方"
      :primary-value="primaryValue"
      :progress="66"
      :stats="heroStats"
    />
    <MetricCards :items="metrics" />
    <section class="workspace-panel interactive-panel">
      <div class="panel-head">
        <h2>待审方处方</h2>
        <el-button type="primary" @click="$router.push('/pharmacist/prescriptions')">进入审核</el-button>
      </div>
      <el-table :data="prescriptions" stripe>
        <el-table-column prop="prescriptionId" label="处方号" width="110" />
        <el-table-column prop="patientName" label="患者" min-width="120" />
        <el-table-column prop="doctorName" label="医生" min-width="120" />
        <el-table-column prop="diagnosis" label="诊断" min-width="180" show-overflow-tooltip />
        <el-table-column prop="totalAmount" label="金额" width="120" />
        <el-table-column prop="status" label="状态" min-width="150" />
      </el-table>
      <el-empty v-if="prescriptions.length === 0" description="暂无待审方处方" />
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import DashboardHero from '@/components/DashboardHero.vue'
import MetricCards from '@/components/MetricCards.vue'
import { pharmacistApi } from '@/api/pharmacist'
import { loadData } from '@/api/utils'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const dashboard = ref({ pendingReview: 0, paid: 0, dispensed: 0, lowStockMedicines: 0 })
const prescriptions = ref([])
const metrics = computed(() => [
  { label: '待审方', value: dashboard.value.pendingReview ?? 0, hint: '患者已缴费', icon: 'Clock' },
  { label: '待发药', value: dashboard.value.paid ?? 0, hint: '等待审方或发药', icon: 'Money' },
  { label: '已发药', value: dashboard.value.dispensed ?? 0, hint: '已完成发药', icon: 'CircleCheck' },
  { label: '低库存', value: dashboard.value.lowStockMedicines ?? 0, hint: '库存不高于 10 的药品', icon: 'Warning' }
])
const primaryValue = computed(() => dashboard.value.pendingReview ?? 0)
const heroStats = computed(() => [
  { label: '待发药', value: dashboard.value.paid ?? 0 },
  { label: '已完成', value: dashboard.value.dispensed ?? 0 },
  { label: '低库存', value: dashboard.value.lowStockMedicines ?? 0 }
])

onMounted(async () => {
  dashboard.value = await loadData(pharmacistApi.dashboard, dashboard.value)
  prescriptions.value = await loadData(() => pharmacistApi.prescriptions('PAID'), [])
})
</script>
