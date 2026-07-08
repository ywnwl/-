<template>
  <div class="workspace-page">
    <section class="workspace-panel">
      <div class="panel-head">
        <h2>预约挂号</h2>
      </div>
      <el-form label-position="top" @submit.prevent="book">
        <div class="form-grid">
          <el-form-item label="科室">
            <el-select v-model="selectedDepartment" class="full-width" @change="loadDoctors">
              <el-option v-for="department in departments" :key="department.id" :label="department.name" :value="department.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="医生">
            <el-select v-model="selectedDoctor" class="full-width" @change="loadSchedules">
              <el-option v-for="doctor in doctors" :key="doctor.id" :label="`${doctor.user?.realName || '医生'} ${doctor.title || ''}`" :value="doctor.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="日期">
            <el-date-picker v-model="date" value-format="YYYY-MM-DD" class="full-width" @change="loadSchedules" />
          </el-form-item>
          <el-form-item label="排班">
            <el-select v-model="form.scheduleId" class="full-width">
              <el-option v-for="schedule in schedules" :key="schedule.id" :label="`${schedule.workDate || date} ${schedule.timeSlot || '上午'} 剩余 ${schedule.availableQuota ?? '-'}`" :value="schedule.id" />
            </el-select>
          </el-form-item>
        </div>
        <el-form-item label="症状描述">
          <el-input v-model="form.symptomDesc" type="textarea" :rows="4" />
        </el-form-item>
        <el-alert v-if="message" :title="message" :type="success ? 'success' : 'error'" show-icon :closable="false" />
        <el-button type="primary" native-type="submit" :loading="loading">提交预约</el-button>
      </el-form>
    </section>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { patientApi } from '@/api/patient'
import { loadData } from '@/api/utils'

const departments = ref([])
const doctors = ref([])
const schedules = ref([])
const selectedDepartment = ref(null)
const selectedDoctor = ref(null)
const date = ref(new Date().toISOString().slice(0, 10))
const loading = ref(false)
const success = ref(false)
const message = ref('')
const form = reactive({ scheduleId: null, symptomDesc: '' })

async function loadDoctors() {
  doctors.value = await loadData(() => patientApi.doctors(selectedDepartment.value), [])
  selectedDoctor.value = doctors.value[0]?.id
  await loadSchedules()
}

async function loadSchedules() {
  if (!selectedDoctor.value || !date.value) return
  schedules.value = await loadData(() => patientApi.schedules(selectedDoctor.value, date.value), [])
  form.scheduleId = schedules.value[0]?.id
}

async function book() {
  if (!form.scheduleId) {
    success.value = false
    message.value = '请选择可预约排班'
    return
  }
  loading.value = true
  message.value = ''
  try {
    const response = await patientApi.createAppointment(form)
    success.value = response.success
    message.value = response.success ? '预约成功，请到订单页面完成缴费。' : response.message
  } catch (err) {
    success.value = false
    message.value = err.message
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  departments.value = await loadData(patientApi.departments, [])
  selectedDepartment.value = departments.value[0]?.id
  await loadDoctors()
})
</script>
