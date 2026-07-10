<template>
  <div class="workspace-page">
    <DashboardHero
      :user="auth.user"
      role-label="医院管理员"
      title="院内运营看板"
      subtitle="查看账号审核、订单缴费和药品库存情况，安排今日管理工作。"
      primary-label="待审核账号"
      :primary-value="primaryValue"
      :progress="82"
      :stats="heroStats"
    />
    <MetricCards :items="metrics" />
    <section v-if="pendingApprovalCount > 0" class="workspace-panel interactive-panel approval-reminder" role="status">
      <div class="approval-reminder-copy">
        <strong>待审核提醒</strong>
        <span>当前有 {{ pendingApprovalCount }} 个医生/药师账号等待审核，请及时确认。</span>
      </div>
      <router-link class="register-link-button" to="/admin/users">去审核</router-link>
    </section>
    <section class="workspace-panel interactive-panel">
      <div class="panel-head">
        <h2>管理快捷入口</h2>
      </div>
      <div class="admin-shortcuts">
        <router-link to="/admin/users">
          <span>用户审批</span>
          <small v-if="pendingApprovalCount > 0" class="shortcut-badge">{{ pendingApprovalCount }} 待处理</small>
        </router-link>
        <router-link to="/admin/departments">科室维护</router-link>
        <router-link to="/admin/schedules">排班维护</router-link>
        <router-link to="/admin/medicines">药品库存</router-link>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import DashboardHero from '@/components/DashboardHero.vue'
import MetricCards from '@/components/MetricCards.vue'
import { adminApi } from '@/api/admin'
import { loadData } from '@/api/utils'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const dashboard = ref({
  pendingUsers: 0,
  paidAppointments: 0,
  unpaidOrders: 0,
  lowStockMedicines: 0
})
const users = ref([])

const pendingApprovals = computed(() => users.value.filter((user) =>
  user.status === 'PENDING' && ['DOCTOR', 'PHARMACIST'].includes(user.role)
))

const pendingApprovalCount = computed(() => pendingApprovals.value.length)

const metrics = computed(() => [
  { label: '待审核账号', value: pendingApprovalCount.value, hint: '医生/药师注册申请', icon: 'UserFilled' },
  { label: '待接诊预约', value: dashboard.value.paidAppointments ?? 0, hint: '已缴费待医生接诊', icon: 'Calendar' },
  { label: '未支付订单', value: dashboard.value.unpaidOrders ?? 0, hint: '挂号费和处方费', icon: 'Tickets' },
  { label: '低库存药品', value: dashboard.value.lowStockMedicines ?? 0, hint: '库存不高于 20', icon: 'Warning' }
])
const primaryValue = computed(() => pendingApprovalCount.value)
const heroStats = computed(() => [
  { label: '未支付订单', value: dashboard.value.unpaidOrders ?? 0 },
  { label: '药品库存', value: dashboard.value.lowStockMedicines ?? 0 },
  { label: '待接诊', value: dashboard.value.paidAppointments ?? 0 }
])

onMounted(async () => {
  const [summary, userRows] = await Promise.all([
    loadData(adminApi.dashboard, dashboard.value),
    loadData(adminApi.users.list, [])
  ])
  dashboard.value = summary
  users.value = userRows
})
</script>
