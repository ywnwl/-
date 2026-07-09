<template>
  <div class="workspace-page">
    <section class="workspace-panel">
      <div class="panel-head"><h2>接诊列表</h2></div>
      <el-table :data="appointments" stripe>
        <el-table-column prop="appointmentNo" label="预约号" min-width="150" />
        <el-table-column label="患者" min-width="120">
          <template #default="{ row }">{{ row.patient?.user?.realName || row.patientName || '-' }}</template>
        </el-table-column>
        <el-table-column prop="symptomDesc" label="症状描述" min-width="180" />
        <el-table-column prop="status" label="状态" width="120" />
        <el-table-column label="操作" width="220">
          <template #default="{ row }">
            <el-button type="primary" text @click="openDiagnose(row)">诊断</el-button>
            <el-button text :disabled="row.status !== 'COMPLETED'" @click="openPrescription(row)">开处方</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="appointments.length === 0" description="暂无接诊记录" />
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
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { doctorApi } from '@/api/doctor'
import { loadData } from '@/api/utils'

const appointments = ref([])
const medicines = ref([])
const currentAppointment = ref(null)
const diagnoseVisible = ref(false)
const prescriptionVisible = ref(false)
const diagnoseForm = reactive({ chiefComplaint: '', diagnosis: '', advice: '' })
const prescription = reactive({
  items: [{ medicineId: 1, quantity: 1, usageText: '口服', dosage: '每日一次' }]
})

function openDiagnose(row) {
  currentAppointment.value = row
  diagnoseForm.chiefComplaint = row.symptomDesc || ''
  diagnoseForm.diagnosis = ''
  diagnoseForm.advice = ''
  diagnoseVisible.value = true
}

function openPrescription(row) {
  if (row.status !== 'COMPLETED') {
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
    ElMessage.success(response.success ? '诊断已保存' : response.message)
    diagnoseVisible.value = false
    await refresh()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function submitPrescription() {
  try {
    const response = await doctorApi.prescribe(currentAppointment.value.id, prescription)
    ElMessage.success(response.success ? '处方已创建' : response.message)
    prescriptionVisible.value = false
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
