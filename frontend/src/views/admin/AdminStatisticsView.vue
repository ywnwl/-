<template>
  <div class="workspace-page">
    <MetricCards :items="metrics" />
    <section class="chart-grid">
      <DonutChart title="订单类型占比" :segments="orderTypeSegments" />
      <DonutChart title="支付状态占比" :segments="paymentStatusSegments" />
      <LineTrendChart title="订单指标折线对比" :points="orderTrendPoints" />
    </section>
    <section class="workspace-panel interactive-panel">
      <div class="panel-head"><h2>订单统计</h2></div>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="挂号订单">{{ stats.registrationOrders || 0 }}</el-descriptions-item>
        <el-descriptions-item label="处方订单">{{ stats.prescriptionOrders || 0 }}</el-descriptions-item>
        <el-descriptions-item label="已支付">{{ stats.paidOrders || 0 }}</el-descriptions-item>
        <el-descriptions-item label="未支付">{{ stats.unpaidOrders || 0 }}</el-descriptions-item>
      </el-descriptions>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import DonutChart from '@/components/DonutChart.vue'
import LineTrendChart from '@/components/LineTrendChart.vue'
import MetricCards from '@/components/MetricCards.vue'
import { adminApi } from '@/api/admin'
import { loadData } from '@/api/utils'

const stats = ref({ registrationOrders: 0, prescriptionOrders: 0, paidOrders: 0, unpaidOrders: 0 })
const metrics = computed(() => [
  { label: '挂号订单', value: stats.value.registrationOrders || 0, hint: '门诊预约缴费', icon: 'Document' },
  { label: '处方订单', value: stats.value.prescriptionOrders || 0, hint: '药品缴费', icon: 'FirstAidKit' },
  { label: '已支付', value: stats.value.paidOrders || 0, hint: '缴费完成', icon: 'CircleCheck' },
  { label: '未支付', value: stats.value.unpaidOrders || 0, hint: '待处理订单', icon: 'Clock' }
])
const orderTypeSegments = computed(() => [
  { label: '挂号订单', value: stats.value.registrationOrders || 0, color: '#006d77' },
  { label: '处方订单', value: stats.value.prescriptionOrders || 0, color: '#b4232a' }
])
const paymentStatusSegments = computed(() => [
  { label: '已支付', value: stats.value.paidOrders || 0, color: '#2f855a' },
  { label: '未支付', value: stats.value.unpaidOrders || 0, color: '#d97706' }
])
const orderTrendPoints = computed(() => [
  { label: '挂号', value: stats.value.registrationOrders || 0 },
  { label: '处方', value: stats.value.prescriptionOrders || 0 },
  { label: '已支付', value: stats.value.paidOrders || 0 },
  { label: '未支付', value: stats.value.unpaidOrders || 0 }
])

onMounted(async () => {
  stats.value = await loadData(adminApi.statistics, stats.value)
})
</script>
