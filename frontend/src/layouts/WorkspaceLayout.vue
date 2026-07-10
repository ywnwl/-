<template>
  <div class="workspace-shell">
    <aside class="workspace-sidebar">
      <router-link class="workspace-brand" to="/">
        <span class="brand-mark">十</span>
        <span>
          <strong>智慧医院</strong>
          <small>{{ roleName }}工作台</small>
        </span>
      </router-link>
      <nav class="workspace-menu">
        <router-link v-for="item in menu" :key="item.path" :to="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </router-link>
      </nav>
    </aside>
    <section class="workspace-main">
      <header class="workspace-topbar">
        <div>
          <p class="eyebrow">Workspace</p>
          <strong>{{ route.meta.title || roleName }}</strong>
        </div>
        <div class="topbar-actions">
          <el-dropdown class="topbar-user-menu" trigger="hover" @command="handleUserCommand">
            <button class="topbar-avatar" type="button" aria-label="用户菜单">
              <img v-if="avatarUrl" :src="avatarUrl" :alt="`${displayName}头像`" />
              <span v-else>{{ initials }}</span>
            </button>
            <template #dropdown>
              <el-dropdown-menu>
                <div class="topbar-user-summary">
                  <strong>{{ displayName }}</strong>
                  <span>{{ roleName }}账号</span>
                </div>
                <el-dropdown-item command="avatar">更换头像</el-dropdown-item>
                <el-dropdown-item v-if="profilePath" command="profile">个人信息</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <input ref="avatarInput" class="topbar-avatar-input" type="file" accept="image/*" @change="handleAvatarChange" />
        </div>
      </header>
      <router-view />
    </section>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Calendar, Document, FirstAidKit, HomeFilled, List, Money, OfficeBuilding, Tickets, User, UserFilled } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const roleNameMap = {
  PATIENT: '患者',
  DOCTOR: '医生',
  PHARMACIST: '药师',
  ADMIN: '管理员'
}
const menus = {
  PATIENT: [
    { label: '首页', path: '/patient/dashboard', icon: HomeFilled },
    { label: '预约挂号', path: '/patient/booking', icon: Calendar },
    { label: '我的预约', path: '/patient/appointments', icon: Tickets },
    { label: '缴费订单', path: '/patient/orders', icon: Money },
    { label: '病历记录', path: '/patient/records', icon: Document },
    { label: '处方', path: '/patient/prescriptions', icon: FirstAidKit },
    { label: '个人信息', path: '/patient/profile', icon: User }
  ],
  DOCTOR: [
    { label: '首页', path: '/doctor/dashboard', icon: HomeFilled },
    { label: '接诊列表', path: '/doctor/appointments', icon: Tickets },
    { label: '病历记录', path: '/doctor/records', icon: Document },
    { label: '药品目录', path: '/doctor/medicines', icon: FirstAidKit }
  ],
  PHARMACIST: [
    { label: '首页', path: '/pharmacist/dashboard', icon: HomeFilled },
    { label: '处方审核', path: '/pharmacist/prescriptions', icon: List },
    { label: '药品库存', path: '/pharmacist/medicines', icon: FirstAidKit }
  ],
  ADMIN: [
    { label: '首页', path: '/admin/dashboard', icon: HomeFilled },
    { label: '用户审批', path: '/admin/users', icon: UserFilled },
    { label: '科室管理', path: '/admin/departments', icon: OfficeBuilding },
    { label: '医生管理', path: '/admin/doctors', icon: User },
    { label: '药师管理', path: '/admin/pharmacists', icon: FirstAidKit },
    { label: '患者管理', path: '/admin/patients', icon: User },
    { label: '排班管理', path: '/admin/schedules', icon: Calendar },
    { label: '药品管理', path: '/admin/medicines', icon: FirstAidKit },
    { label: '新闻公告', path: '/admin/news', icon: Document },
    { label: '订单统计', path: '/admin/statistics', icon: Money }
  ]
}

const roleName = computed(() => roleNameMap[auth.role] || '医院')
const menu = computed(() => menus[auth.role] || [])
const displayName = computed(() => auth.user?.realName || auth.user?.username || '用户')
const initials = computed(() => String(displayName.value).trim().slice(0, 2).toUpperCase() || '医')
const avatarInput = ref(null)
const localAvatar = ref('')
const avatarStorageKey = computed(() => `hospital_avatar_${auth.user?.userId || auth.user?.id || auth.user?.username || 'guest'}`)
const avatarUrl = computed(() => localAvatar.value || auth.user?.avatarUrl || auth.user?.avatar || '')
const profilePath = computed(() => menu.value.find((item) => item.label === '个人信息')?.path || '')

watch(avatarStorageKey, (key) => {
  localAvatar.value = localStorage.getItem(key) || ''
}, { immediate: true })

function handleUserCommand(command) {
  if (command === 'avatar') {
    avatarInput.value?.click()
    return
  }
  if (command === 'profile' && profilePath.value) {
    router.push(profilePath.value)
    return
  }
  if (command === 'logout') {
    logout()
  }
}

function handleAvatarChange(event) {
  const file = event.target.files?.[0]
  if (!file) return
  const reader = new FileReader()
  reader.onload = () => {
    const result = String(reader.result || '')
    localAvatar.value = result
    localStorage.setItem(avatarStorageKey.value, result)
  }
  reader.readAsDataURL(file)
  event.target.value = ''
}

function logout() {
  auth.logout()
  router.push('/')
}
</script>
