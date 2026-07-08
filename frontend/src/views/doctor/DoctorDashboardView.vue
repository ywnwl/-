<template>
  <div class="workspace-page">
    <MetricCards :items="metrics" />
    <section class="workspace-panel">
      <div class="panel-head">
        <h2>今日接诊</h2>
        <el-button type="primary" @click="$router.push('/doctor/appointments')">进入接诊</el-button>
      </div>
      <el-table :data="appointments" stripe>
        <el-table-column prop="appointmentNo" label="预约号" min-width="150" />
        <el-table-column label="患者" min-width="120">
          <template #default="{ row }">{{ row.patient?.user?.realName || row.patientName || '-' }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120" />
      </el-table>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import MetricCards from '@/components/MetricCards.vue'
import { doctorApi } from '@/api/doctor'
import { loadData } from '@/api/utils'

const appointments = ref([{ id: 1, appointmentNo: 'APT20260708001', patientName: '张三', status: 'PAID' }])
const dashboard = ref({ todayAppointments: 1, pendingDiagnosis: 1, records: 0 })
const metrics = computed(() => [
  { label: '今日预约', value: dashboard.value.todayAppointments ?? appointments.value.length, hint: '已支付可接诊' },
  { label: '待诊断', value: dashboard.value.pendingDiagnosis ?? 0, hint: '需填写病历' },
  { label: '病历数', value: dashboard.value.records ?? 0, hint: '历史诊疗记录' }
])

onMounted(async () => {
  dashboard.value = await loadData(doctorApi.dashboard, dashboard.value)
  appointments.value = await loadData(doctorApi.appointments, appointments.value)
})
</script>
