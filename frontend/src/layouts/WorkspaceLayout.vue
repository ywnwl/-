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
          <span>{{ auth.user?.realName || auth.user?.username }}</span>
          <el-button @click="logout">退出</el-button>
        </div>
      </header>
      <router-view />
    </section>
  </div>
</template>

<script setup>
import { computed } from 'vue'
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

function logout() {
  auth.logout()
  router.push('/')
}
</script>
