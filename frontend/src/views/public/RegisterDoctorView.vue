<template>
  <main class="auth-shell">
    <router-link class="back-link" to="/">返回首页</router-link>
    <section class="form-panel">
      <p class="eyebrow">Doctor Register</p>
      <h1>医生注册</h1>
      <el-form label-position="top" @submit.prevent="submit">
        <div class="form-grid">
          <el-form-item label="账号"><el-input v-model="form.username" /></el-form-item>
          <el-form-item label="密码"><el-input v-model="form.password" type="password" show-password /></el-form-item>
          <el-form-item label="姓名"><el-input v-model="form.realName" /></el-form-item>
          <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
          <el-form-item label="科室">
            <el-select v-model="form.departmentId" class="full-width">
              <el-option v-for="department in departments" :key="department.id" :label="department.name" :value="department.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="职称"><el-input v-model="form.title" /></el-form-item>
          <el-form-item label="专长"><el-input v-model="form.specialty" /></el-form-item>
          <el-form-item label="工号"><el-input v-model="form.employeeNo" /></el-form-item>
        </div>
        <el-alert v-if="message" :title="message" :type="success ? 'success' : 'error'" show-icon :closable="false" />
        <el-button type="primary" native-type="submit" :loading="loading">提交审核</el-button>
      </el-form>
    </section>
  </main>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { registerDoctor } from '@/api/auth'
import { getDepartments } from '@/api/home'

const fallbackDepartments = [{ id: 1, name: '心血管内科' }, { id: 2, name: '呼吸与危重症医学科' }]
const departments = ref(fallbackDepartments)
const loading = ref(false)
const success = ref(false)
const message = ref('')
const form = reactive({
  username: '',
  password: '',
  realName: '',
  phone: '',
  departmentId: 1,
  title: '',
  specialty: '',
  employeeNo: ''
})

async function submit() {
  loading.value = true
  message.value = ''
  try {
    const response = await registerDoctor(form)
    success.value = response.success
    message.value = response.success ? '申请已提交，请等待管理员审核。' : response.message
  } catch (err) {
    success.value = false
    message.value = err.message
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  departments.value = await getDepartments(fallbackDepartments)
  form.departmentId = departments.value[0]?.id || 1
})
</script>
