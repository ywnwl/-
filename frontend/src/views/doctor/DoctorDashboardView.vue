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
        <el-table-column label="患者ID" width="100">
          <template #default="{ row }">{{ row.patient?.id || '-' }}</template>
        </el-table-column>
        <el-table-column label="就诊卡号" min-width="130">
          <template #default="{ row }">{{ row.patient?.medicalCardNo || '-' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="appointmentStatusMeta(row.status).type">{{ appointmentStatusMeta(row.status).label }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="appointments.length === 0" description="暂无接诊记录" />
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import MetricCards from '@/components/MetricCards.vue'
import { doctorApi } from '@/api/doctor'
import { loadData } from '@/api/utils'
import { appointmentStatusMeta } from '@/utils/status'

const appointments = ref([])
const dashboard = ref({
  appointments: 0,
  paidAppointments: 0,
  completedAppointments: 0,
  records: 0,
  prescribableAppointments: 0,
  prescribedAppointments: 0
})
const metrics = computed(() => [
  { label: '待接诊', value: dashboard.value.paidAppointments ?? 0, hint: '已缴挂号费' },
  { label: '已诊断', value: dashboard.value.completedAppointments ?? 0, hint: '可查看或修改医嘱' },
  { label: '可开方', value: dashboard.value.prescribableAppointments ?? 0, hint: '已诊断且未开方' },
  { label: '已开方', value: dashboard.value.prescribedAppointments ?? 0, hint: '不能重复开方' }
])

onMounted(async () => {
  dashboard.value = await loadData(doctorApi.dashboard, dashboard.value)
  appointments.value = await loadData(doctorApi.appointments, [])
})
</script>
