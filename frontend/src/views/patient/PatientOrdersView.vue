<template>
  <div class="workspace-page">
    <section class="workspace-panel">
      <div class="panel-head"><h2>缴费订单</h2></div>
      <el-table :data="orders" stripe>
        <el-table-column prop="orderNo" label="订单号" min-width="160" />
        <el-table-column prop="orderType" label="类型" width="130" />
        <el-table-column prop="amount" label="金额" width="120" />
        <el-table-column prop="status" label="状态" width="120" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button v-if="row.status === 'UNPAID'" type="primary" text @click="pay(row.id)">支付</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { patientApi } from '@/api/patient'
import { loadData } from '@/api/utils'

const orders = ref([{ id: 1, orderNo: 'ORD20260708001', orderType: 'REGISTRATION', amount: 50, status: 'UNPAID' }])

async function refresh() {
  orders.value = await loadData(patientApi.orders, orders.value)
}

async function pay(id) {
  try {
    const response = await patientApi.payOrder(id)
    ElMessage.success(response.success ? '支付成功' : response.message)
    await refresh()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

onMounted(refresh)
</script>
