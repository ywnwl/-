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
              <el-option v-for="schedule in schedules" :key="schedule.id" :label="`${schedule.workDate || date} ${schedule.period || '上午'} 剩余 ${schedule.availableQuota ?? '-'}`" :value="schedule.id" />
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

const departments = ref([{ id: 1, name: '心血管内科' }])
const doctors = ref([{ id: 1, user: { realName: '李明' }, title: '主任医师' }])
const schedules = ref([{ id: 1, workDate: '2026-07-09', period: '上午', availableQuota: 12 }])
const selectedDepartment = ref(1)
const selectedDoctor = ref(1)
const date = ref('2026-07-09')
const loading = ref(false)
const success = ref(false)
const message = ref('')
const form = reactive({ scheduleId: 1, symptomDesc: '' })

async function loadDoctors() {
  doctors.value = await loadData(() => patientApi.doctors(selectedDepartment.value), doctors.value)
  selectedDoctor.value = doctors.value[0]?.id
  await loadSchedules()
}

async function loadSchedules() {
  if (!selectedDoctor.value || !date.value) return
  schedules.value = await loadData(() => patientApi.schedules(selectedDoctor.value, date.value), schedules.value)
  form.scheduleId = schedules.value[0]?.id
}

async function book() {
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
  departments.value = await loadData(patientApi.departments, departments.value)
  selectedDepartment.value = departments.value[0]?.id
  await loadDoctors()
})
</script>
