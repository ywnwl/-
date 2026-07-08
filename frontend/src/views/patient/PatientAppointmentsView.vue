<template>
  <div class="workspace-page">
    <section class="workspace-panel">
      <div class="panel-head"><h2>我的预约</h2></div>
      <el-table :data="appointments" stripe>
        <el-table-column prop="appointmentNo" label="预约号" min-width="150" />
        <el-table-column label="医生" min-width="120">
          <template #default="{ row }">{{ row.doctor?.user?.realName || row.doctorName || '-' }}</template>
        </el-table-column>
        <el-table-column label="科室" min-width="140">
          <template #default="{ row }">{{ row.doctor?.department?.name || '-' }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="130" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button text type="danger" @click="cancel(row.id)">取消</el-button>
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

const appointments = ref([{ id: 1, appointmentNo: 'APT20260708001', doctorName: '李明', status: 'BOOKED' }])

async function refresh() {
  appointments.value = await loadData(patientApi.appointments, appointments.value)
}

async function cancel(id) {
  try {
    const response = await patientApi.cancelAppointment(id)
    ElMessage.success(response.success ? '已取消' : response.message)
    await refresh()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

onMounted(refresh)
</script>
