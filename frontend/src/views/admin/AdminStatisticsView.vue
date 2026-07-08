<template>
  <div class="workspace-page">
    <MetricCards :items="metrics" />
    <section class="workspace-panel">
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
import MetricCards from '@/components/MetricCards.vue'
import { adminApi } from '@/api/admin'
import { loadData } from '@/api/utils'

const stats = ref({ registrationOrders: 1, prescriptionOrders: 1, paidOrders: 1, unpaidOrders: 1 })
const metrics = computed(() => [
  { label: '挂号订单', value: stats.value.registrationOrders || 0, hint: '门诊预约缴费' },
  { label: '处方订单', value: stats.value.prescriptionOrders || 0, hint: '药品缴费' },
  { label: '已支付', value: stats.value.paidOrders || 0, hint: '模拟支付完成' },
  { label: '未支付', value: stats.value.unpaidOrders || 0, hint: '待处理订单' }
])

onMounted(async () => {
  stats.value = await loadData(adminApi.statistics, stats.value)
})
</script>
