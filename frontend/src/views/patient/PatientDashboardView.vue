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
        <el-table-column label="科室" min-width="120">
          <template #default="{ row }">{{ row.doctor?.department?.name || row.departmentName || '-' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="appointmentStatusMeta(row.status).type">
              {{ appointmentStatusMeta(row.status).label }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="appointments.length === 0" description="暂无预约记录" />
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import MetricCards from '@/components/MetricCards.vue'
import { patientApi } from '@/api/patient'
import { loadData } from '@/api/utils'
import { appointmentStatusMeta } from '@/utils/status'

const dashboard = ref({
  appointments: 0,
  pendingRegistrationPayments: 0,
  pendingAppointments: 0,
  completedAppointments: 0,
  pendingPrescriptionPayments: 0,
  pendingPickupPrescriptions: 0
})
const appointments = ref([])
const metrics = computed(() => [
  { label: '待缴挂号费', value: dashboard.value.pendingRegistrationPayments ?? 0, hint: '缴费后进入待接诊' },
  { label: '待接诊预约', value: dashboard.value.pendingAppointments ?? 0, hint: '医生可接诊处理' },
  { label: '待缴处方费', value: dashboard.value.pendingPrescriptionPayments ?? 0, hint: '缴费后药师审核' },
  { label: '待取药处方', value: dashboard.value.pendingPickupPrescriptions ?? 0, hint: '审核通过后可取药' }
])

onMounted(async () => {
  dashboard.value = await loadData(patientApi.dashboard, dashboard.value)
  appointments.value = await loadData(patientApi.appointments, [])
})
</script>