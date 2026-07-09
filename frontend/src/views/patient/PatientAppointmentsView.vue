<template>
  <div class="workspace-page">
    <section class="workspace-panel">
      <div class="panel-head">
        <h2>我的预约</h2>
        <div class="panel-actions">
          <el-select v-model="statusFilter" clearable placeholder="全部状态" class="status-filter">
            <el-option label="全部状态" value="" />
            <el-option label="待支付" value="PENDING_PAYMENT" />
            <el-option label="已支付" value="PAID" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
          <el-input v-model="keyword" clearable placeholder="搜索预约号/医生/科室/就诊卡号" class="keyword-filter" />
        </div>
      </div>
      <el-table :data="filteredAppointments" stripe>
        <el-table-column prop="appointmentNo" label="预约号" min-width="150" />
        <el-table-column label="医生" min-width="120">
          <template #default="{ row }">{{ row.doctor?.user?.realName || row.doctorName || '-' }}</template>
        </el-table-column>
        <el-table-column label="科室" min-width="140">
          <template #default="{ row }">{{ row.doctor?.department?.name || row.departmentName || '-' }}</template>
        </el-table-column>
        <el-table-column label="就诊卡号" min-width="140">
          <template #default="{ row }">{{ row.medicalCardNo || row.patient?.medicalCardNo || '-' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="130">
          <template #default="{ row }">
            <el-tag :type="appointmentStatusMeta(row.status).type">{{ appointmentStatusMeta(row.status).label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="下一步" min-width="180">
          <template #default="{ row }">
            <span v-if="row.nextAction === 'PAY_REGISTRATION'">待支付挂号费</span>
            <span v-else-if="row.nextAction === 'VIEW_RECORDS'">可查看病历</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220">
          <template #default="{ row }">
            <el-button v-if="row.nextAction === 'PAY_REGISTRATION'" type="primary" text @click="$router.push('/patient/orders')">去缴费</el-button>
            <el-button v-if="row.nextAction === 'VIEW_RECORDS'" text @click="$router.push('/patient/records')">查看病历</el-button>
            <el-button v-if="canCancelAppointment(row)" type="danger" text @click="cancel(row.id || row.appointmentId)">取消预约</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="filteredAppointments.length === 0" description="暂无预约记录" />
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { patientApi } from '@/api/patient'
import { loadData } from '@/api/utils'
import { appointmentStatusMeta, canCancelAppointment } from '@/utils/status'

const appointments = ref([])
const statusFilter = ref('')
const keyword = ref('')
const filteredAppointments = computed(() => appointments.value.filter((item) => {
  const statusMatched = !statusFilter.value || item.status === statusFilter.value
  const text = `${item.appointmentNo || ''} ${item.doctorName || ''} ${item.departmentName || ''} ${item.medicalCardNo || ''}`
  return statusMatched && text.toLowerCase().includes(keyword.value.trim().toLowerCase())
}))

async function refresh() {
  appointments.value = await loadData(patientApi.appointments, [])
}

async function cancel(id) {
  try {
    const response = await patientApi.cancelAppointment(id)
    ElMessage.success(response.success ? '预约已取消' : response.message)
    await refresh()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

onMounted(refresh)
</script>

<style scoped>
.panel-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.status-filter {
  width: 160px;
}

.keyword-filter {
  width: min(320px, 100%);
}
</style>
