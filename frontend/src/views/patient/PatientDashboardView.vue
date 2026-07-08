<template>
  <div class="workspace-page">
    <MetricCards :items="metrics" />
    <section class="workspace-panel">
      <div class="panel-head">
        <h2>近期预约</h2>
        <el-button type="primary" @click="$router.push('/patient/booking')">去挂号</el-button>
      </div>
      <el-table :data="appointments" stripe>
        <el-table-column label="预约号" prop="appointmentNo" min-width="150" />
        <el-table-column label="医生" min-width="110">
          <template #default="{ row }">{{ row.doctor?.user?.realName || row.doctorName || '-' }}</template>
        </el-table-column>
        <el-table-column label="状态" prop="status" width="120" />
      </el-table>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import MetricCards from '@/components/MetricCards.vue'
import { patientApi } from '@/api/patient'
import { loadData } from '@/api/utils'

const fallback = [{ id: 1, appointmentNo: 'APT20260708001', doctorName: '李明', status: 'PAID' }]
const appointments = ref(fallback)
const metrics = computed(() => [
  { label: '预约记录', value: appointments.value.length, hint: '含待支付与已完成' },
  { label: '待支付', value: appointments.value.filter((item) => item.status === 'BOOKED').length, hint: '需要完成模拟缴费' },
  { label: '已完成', value: appointments.value.filter((item) => item.status === 'COMPLETED').length, hint: '可查看病历处方' }
])

onMounted(async () => {
  appointments.value = await loadData(patientApi.appointments, fallback)
})
</script>
