<template>
  <main class="auth-shell">
    <router-link class="back-link" to="/">返回首页</router-link>
    <el-card class="auth-card elevated" shadow="never">
      <template #header>
        <div>
          <p class="eyebrow">Identity Login</p>
          <h1>身份登录</h1>
        </div>
      </template>
      <el-form label-position="top" @submit.prevent="handleLogin">
        <el-form-item label="账号">
          <el-input v-model="form.username" autocomplete="username" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" autocomplete="current-password" show-password />
        </el-form-item>
        <el-form-item label="身份">
          <el-select v-model="form.role" class="full-width">
            <el-option label="患者" value="PATIENT" />
            <el-option label="医生" value="DOCTOR" />
            <el-option label="药师" value="PHARMACIST" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-alert v-if="error" :title="error" type="error" show-icon :closable="false" />
        <el-button class="full-width" type="primary" native-type="submit" :loading="loading">登录</el-button>
      </el-form>
      <div class="auth-register-links">
        <span>没有账号？</span>
        <router-link v-if="registerPath" class="register-link-button" :to="registerPath">注册账号</router-link>
        <span v-else>管理员账号请联系系统管理员开通</span>
      </div>
    </el-card>
  </main>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore, targetPathForRole } from '@/stores/auth'
import { registerPathForRole } from './register-target'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const loading = ref(false)
const error = ref('')
const form = reactive({
  username: 'patient',
  password: 'patient123',
  role: 'PATIENT'
})
const registerPath = computed(() => registerPathForRole(form.role))

async function handleLogin() {
  error.value = ''
  loading.value = true
  try {
    const user = await auth.login(form)
    router.push(route.query.redirect || targetPathForRole(user.role))
  } catch (err) {
    error.value = err.message
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  if (route.query.role) {
    form.role = route.query.role
  }
})
</script>
