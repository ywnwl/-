<template>
  <main class="auth-shell">
    <router-link class="back-link" to="/">返回首页</router-link>
    <section class="form-panel">
      <p class="eyebrow">Patient Register</p>
      <h1>患者注册</h1>
      <el-form label-position="top" @submit.prevent="submit">
        <div class="form-grid">
          <el-form-item label="账号"><el-input v-model="form.username" /></el-form-item>
          <el-form-item label="密码"><el-input v-model="form.password" type="password" show-password /></el-form-item>
          <el-form-item label="姓名"><el-input v-model="form.realName" /></el-form-item>
          <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
          <el-form-item label="性别">
            <el-select v-model="form.gender" class="full-width">
              <el-option label="男" value="男" />
              <el-option label="女" value="女" />
            </el-select>
          </el-form-item>
          <el-form-item label="年龄"><el-input-number v-model="form.age" :min="0" :max="120" class="full-width" /></el-form-item>
          <el-form-item label="身份证号"><el-input v-model="form.idCard" /></el-form-item>
          <el-form-item label="住址"><el-input v-model="form.address" /></el-form-item>
        </div>
        <el-alert v-if="message" :title="message" :type="success ? 'success' : 'error'" show-icon :closable="false" />
        <el-button type="primary" native-type="submit" :loading="loading">提交注册</el-button>
      </el-form>
    </section>
  </main>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { registerPatient } from '@/api/auth'

const loading = ref(false)
const success = ref(false)
const message = ref('')
const form = reactive({
  username: '',
  password: '',
  realName: '',
  phone: '',
  gender: '男',
  age: 18,
  idCard: '',
  address: ''
})

async function submit() {
  loading.value = true
  message.value = ''
  try {
    const response = await registerPatient(form)
    success.value = response.success
    message.value = response.success ? '注册成功，请返回登录。' : response.message
  } catch (err) {
    success.value = false
    message.value = err.message
  } finally {
    loading.value = false
  }
}
</script>
