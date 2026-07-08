<template>
  <div class="workspace-page">
    <MetricCards :items="metrics" />
    <section class="workspace-panel">
      <div class="panel-head">
        <h2>待处理处方</h2>
        <el-button type="primary" @click="$router.push('/pharmacist/prescriptions')">进入审核</el-button>
      </div>
      <el-table :data="prescriptions" stripe>
        <el-table-column prop="id" label="处方号" width="110" />
        <el-table-column prop="totalAmount" label="金额" width="120" />
        <el-table-column prop="status" label="状态" min-width="150" />
      </el-table>
      <el-empty v-if="prescriptions.length === 0" description="暂无待处理处方" />
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import MetricCards from '@/components/MetricCards.vue'
import { pharmacistApi } from '@/api/pharmacist'
import { loadData } from '@/api/utils'

const dashboard = ref({ pendingReview: 0, paid: 0, dispensed: 0 })
const prescriptions = ref([])
const metrics = computed(() => [
  { label: '待审核', value: dashboard.value.pendingReview ?? 0, hint: '已缴费处方' },
  { label: '待发药', value: dashboard.value.paid ?? 0, hint: '审核后可发药' },
  { label: '已发药', value: dashboard.value.dispensed ?? 0, hint: '库存已扣减' }
])

onMounted(async () => {
  dashboard.value = await loadData(pharmacistApi.dashboard, dashboard.value)
  prescriptions.value = await loadData(() => pharmacistApi.prescriptions(), [])
})
</script>
