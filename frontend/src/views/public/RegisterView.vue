<template>
  <main class="auth-shell">
    <router-link class="back-link" to="/login">返回登录</router-link>
    <section class="form-panel register-choice-panel">
      <p class="eyebrow">Register</p>
      <h1>选择注册入口</h1>
      <p class="register-choice-intro">请选择你的身份类型，进入对应注册表单。</p>

      <div class="register-choice-grid">
        <router-link
          v-for="entry in entries"
          :key="entry.path"
          class="register-choice-card"
          :to="entry.path"
        >
          <el-icon><component :is="entry.icon" /></el-icon>
          <span>{{ entry.title }}</span>
          <small>{{ entry.description }}</small>
        </router-link>
      </div>
    </section>
  </main>
</template>

<script setup>
import { FirstAidKit, OfficeBuilding, User } from '@element-plus/icons-vue'

const entries = [
  {
    title: '患者注册',
    description: '填写就诊人基础信息，注册后可登录预约挂号。',
    path: '/register/patient',
    icon: User
  },
  {
    title: '医生注册',
    description: '提交科室、职称和工号信息，等待管理员审核。',
    path: '/register/doctor',
    icon: OfficeBuilding
  },
  {
    title: '药师注册',
    description: '提交药师工号和职称信息，等待管理员审核。',
    path: '/register/pharmacist',
    icon: FirstAidKit
  }
]
</script>
