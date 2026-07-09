<template>
  <div class="workspace-page">
    <section class="workspace-panel">
      <div class="panel-head"><h2>缴费订单</h2></div>
      <el-table :data="orders" stripe>
        <el-table-column prop="orderId" label="订单ID" width="110" />
        <el-table-column prop="appointmentId" label="预约ID" width="110" />
        <el-table-column label="类型" width="130">
          <template #default="{ row }">
            <el-tag :type="orderTypeMeta(row.orderType).type">{{ orderTypeMeta(row.orderType).label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="payable" label="待支付金额" width="120" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="orderStatusMeta(row.status).type">{{ orderStatusMeta(row.status).label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button v-if="canPayOrder(row)" type="primary" text @click="pay(row)">支付</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="orders.length === 0" description="暂无缴费订单" />
    </section>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { patientApi } from '@/api/patient'
import { loadData } from '@/api/utils'
import { canPayOrder, orderStatusMeta, orderTypeMeta } from '@/utils/status'

const orders = ref([])

async function refresh() {
  orders.value = await loadData(patientApi.orders, [])
}

async function pay(row) {
  try {
    const response = await patientApi.payOrder(row.orderId || row.id)
    ElMessage.success(response.success ? '支付成功' : response.message)
    await refresh()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

onMounted(refresh)
</script>
