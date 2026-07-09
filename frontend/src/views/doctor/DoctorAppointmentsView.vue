<template>
  <div class="workspace-page">
    <section class="workspace-panel">
      <div class="panel-head">
        <h2>接诊列表</h2>
        <div class="filters">
          <el-select v-model="statusFilter" clearable placeholder="状态筛选" class="filter-select">
            <el-option label="待缴费" value="PENDING_PAYMENT" />
            <el-option label="待接诊" value="PAID" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
          <el-input v-model="keyword" clearable placeholder="搜索预约号、患者ID、就诊卡号或姓名" class="filter-input" />
        </div>
      </div>
      <el-table :data="filteredAppointments" stripe>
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
        <el-table-column prop="symptomDesc" label="症状描述" min-width="180" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="appointmentStatusMeta(row.status).type">{{ appointmentStatusMeta(row.status).label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="处方" width="120">
          <template #default="{ row }">{{ row.prescriptionId ? `已开方 #${row.prescriptionId}` : '未开方' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="240">
          <template #default="{ row }">
            <el-button type="primary" text @click="openDiagnose(row)">{{ row.status === 'COMPLETED' ? '修改诊断' : '诊断' }}</el-button>
            <el-button text :disabled="!row.canPrescribe" @click="openPrescription(row)">{{ row.prescriptionId ? '已开方' : '开处方' }}</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="filteredAppointments.length === 0" description="暂无接诊记录" />
    </section>

    <el-dialog v-model="diagnoseVisible" title="填写诊断" width="560px">
      <el-form label-position="top">
        <el-form-item label="主诉"><el-input v-model="diagnoseForm.chiefComplaint" /></el-form-item>
        <el-form-item label="诊断"><el-input v-model="diagnoseForm.diagnosis" /></el-form-item>
        <el-form-item label="医嘱"><el-input v-model="diagnoseForm.advice" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="diagnoseVisible = false">取消</el-button>
        <el-button type="primary" @click="submitDiagnose">保存诊断</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="prescriptionVisible" title="开具处方" width="720px">
      <el-form label-position="top">
        <div class="prescription-context">
          <strong>{{ currentAppointment?.patient?.user?.realName || '-' }}</strong>
          <span>患者ID：{{ currentAppointment?.patient?.id || '-' }}</span>
          <span>就诊卡号：{{ currentAppointment?.patient?.medicalCardNo || '-' }}</span>
          <span>预约ID：{{ currentAppointment?.id || '-' }}</span>
          <span>病历ID：{{ currentAppointment?.medicalRecordId || '-' }}</span>
          <span>预约号：{{ currentAppointment?.appointmentNo || '-' }}</span>
          <span>症状：{{ currentAppointment?.symptomDesc || '-' }}</span>
        </div>
        <el-table :data="prescription.items" border>
          <el-table-column label="药品">
            <template #default="{ row }">
              <el-select v-model="row.medicineId" class="full-width">
                <el-option v-for="medicine in medicines" :key="medicine.id" :label="medicine.name" :value="medicine.id" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="数量" width="120">
            <template #default="{ row }"><el-input-number v-model="row.quantity" :min="1" /></template>
          </el-table-column>
          <el-table-column label="用法">
            <template #default="{ row }"><el-input v-model="row.usageText" /></template>
          </el-table-column>
          <el-table-column label="剂量">
            <template #default="{ row }"><el-input v-model="row.dosage" /></template>
          </el-table-column>
        </el-table>
      </el-form>
      <template #footer>
        <el-button @click="addItem">加药</el-button>
        <el-button type="primary" @click="submitPrescription">提交处方</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { doctorApi } from '@/api/doctor'
import { loadData } from '@/api/utils'
import { appointmentStatusMeta } from '@/utils/status'

const appointments = ref([])
const medicines = ref([])
const currentAppointment = ref(null)
const diagnoseVisible = ref(false)
const prescriptionVisible = ref(false)
const statusFilter = ref('')
const keyword = ref('')
const diagnoseForm = reactive({ chiefComplaint: '', diagnosis: '', advice: '' })
const prescription = reactive({
  items: [{ medicineId: 1, quantity: 1, usageText: '口服', dosage: '每日一次' }]
})
const filteredAppointments = computed(() => appointments.value.filter((item) => {
  const statusMatched = !statusFilter.value || item.status === statusFilter.value
  const text = `${item.appointmentNo || ''} ${item.patient?.id || ''} ${item.patient?.medicalCardNo || ''} ${item.patient?.user?.realName || ''}`
  return statusMatched && text.toLowerCase().includes(keyword.value.trim().toLowerCase())
}))

function openDiagnose(row) {
  currentAppointment.value = row
  diagnoseForm.chiefComplaint = row.medicalRecord?.chiefComplaint || row.symptomDesc || ''
  diagnoseForm.diagnosis = row.medicalRecord?.diagnosis || ''
  diagnoseForm.advice = row.medicalRecord?.advice || ''
  diagnoseVisible.value = true
}

function openPrescription(row) {
  if (row.prescriptionId) {
    ElMessage.warning('该次就诊已开具处方，不能重复开方')
    return
  }
  if (!row.canPrescribe) {
    ElMessage.warning('请先完成诊断，再开具处方')
    return
  }
  currentAppointment.value = row
  prescription.items.splice(0, prescription.items.length, {
    medicineId: medicines.value[0]?.id || 1,
    quantity: 1,
    usageText: '口服',
    dosage: '每日一次'
  })
  prescriptionVisible.value = true
}

function addItem() {
  prescription.items.push({ medicineId: medicines.value[0]?.id, quantity: 1, usageText: '口服', dosage: '每日一次' })
}

async function submitDiagnose() {
  try {
    const response = await doctorApi.diagnose(currentAppointment.value.id, diagnoseForm)
    if (!response.success) {
      ElMessage.error(response.message)
      return
    }
    ElMessage.success('诊断已保存')
    diagnoseVisible.value = false
    await refresh()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function submitPrescription() {
  try {
    const response = await doctorApi.prescribe(currentAppointment.value.id, prescription)
    if (!response.success) {
      ElMessage.error(response.message)
      return
    }
    ElMessage.success('处方已创建')
    prescriptionVisible.value = false
    await refresh()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function refresh() {
  appointments.value = await loadData(doctorApi.appointments, [])
}

onMounted(async () => {
  await refresh()
  medicines.value = await loadData(doctorApi.medicines, [])
  prescription.items[0].medicineId = medicines.value[0]?.id || 1
})
</script>

<style scoped>
.filters {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.filter-select {
  width: 180px;
}

.filter-input {
  width: min(320px, 100%);
}
</style>
