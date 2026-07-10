<template>
  <div class="workspace-page">
    <DashboardHero
      :user="auth.user"
      role-label="患者中心"
      title="我的就诊安排"
      subtitle="查看预约、缴费、处方和取药进度，及时了解每一步就诊安排。"
      primary-label="待我处理"
      :primary-value="primaryValue"
      :progress="72"
      :stats="heroStats"
    />
    <MetricCards :items="metrics" />
    <div class="patient-home-grid">
      <section class="workspace-panel interactive-panel">
        <div class="panel-head">
          <h2>近期预约</h2>
          <el-button type="primary" @click="$router.push('/patient/booking')">去挂号</el-button>
        </div>
        <el-table :data="appointments" stripe>
          <el-table-column label="预约号" prop="appointmentNo" min-width="150" />
          <el-table-column label="医生" min-width="110">
            <template #default="{ row }">{{ row.doctor?.user?.realName || row.doctorName || '-' }}</template>
          </el-table-column>
          <el-table-column label="科室" min-width="120">
            <template #default="{ row }">{{ row.doctor?.department?.name || row.departmentName || '-' }}</template>
          </el-table-column>
          <el-table-column label="状态" width="120">
            <template #default="{ row }">
              <el-tag :type="appointmentStatusMeta(row.status).type">
                {{ appointmentStatusMeta(row.status).label }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="appointments.length === 0" description="暂无预约记录" />
      </section>
      <section class="workspace-panel interactive-panel">
        <div class="panel-head"><h2>就诊提醒</h2></div>
        <div class="care-reminders">
          <div class="care-reminder">
            <strong>先完成支付</strong>
            <span>医生接诊前，请先完成挂号费；药师审方后，请及时处理处方费用。</span>
          </div>
          <div class="care-reminder">
            <strong>关注取药状态</strong>
            <span>处方审核通过后，待取药数量会在首页自动汇总。</span>
          </div>
          <div class="patient-quick-actions">
            <router-link class="patient-action-card" to="/patient/booking">
              <strong>预约挂号</strong>
              <small>查看科室、医生和可预约时间，选择合适号源。</small>
            </router-link>
            <router-link class="patient-action-card" to="/patient/orders">
              <strong>费用订单</strong>
              <small>处理挂号和处方相关待支付订单。</small>
            </router-link>
          </div>
        </div>
      </section>
    </div>
    <section class="workspace-panel interactive-panel">
      <div class="panel-head"><h2>就诊流程</h2></div>
      <div class="care-steps">
        <div v-for="step in careSteps" :key="step.title" class="care-step">
          <span class="care-step-index">{{ step.index }}</span>
          <div>
            <strong>{{ step.title }}</strong>
            <span>{{ step.description }}</span>
          </div>
          <el-tag :type="step.type">{{ step.status }}</el-tag>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import DashboardHero from '@/components/DashboardHero.vue'
import MetricCards from '@/components/MetricCards.vue'
import { patientApi } from '@/api/patient'
import { loadData } from '@/api/utils'
import { useAuthStore } from '@/stores/auth'
import { appointmentStatusMeta } from '@/utils/status'

const auth = useAuthStore()
const dashboard = ref({
  appointments: 0,
  pendingRegistrationPayments: 0,
  pendingAppointments: 0,
  completedAppointments: 0,
  pendingPrescriptionPayments: 0,
  pendingPickupPrescriptions: 0
})
const appointments = ref([])
const metrics = computed(() => [
  { label: '待缴挂号费', value: dashboard.value.pendingRegistrationPayments ?? 0, hint: '缴费后进入待接诊', icon: 'Tickets' },
  { label: '待接诊预约', value: dashboard.value.pendingAppointments ?? 0, hint: '等待医生接诊', icon: 'Calendar' },
  { label: '待缴处方费', value: dashboard.value.pendingPrescriptionPayments ?? 0, hint: '药师审方后支付', icon: 'Money' },
  { label: '待取药处方', value: dashboard.value.pendingPickupPrescriptions ?? 0, hint: '审核通过后可取药', icon: 'FirstAidKit' }
])
const primaryValue = computed(() =>
  (dashboard.value.pendingRegistrationPayments ?? 0) +
  (dashboard.value.pendingPrescriptionPayments ?? 0) +
  (dashboard.value.pendingPickupPrescriptions ?? 0)
)
const heroStats = computed(() => [
  { label: '全部预约', value: dashboard.value.appointments ?? 0 },
  { label: '已完成', value: dashboard.value.completedAppointments ?? 0 },
  { label: '近期记录', value: appointments.value.length }
])
const careSteps = computed(() => [
  {
    index: 1,
    title: '预约挂号',
    description: `${dashboard.value.pendingRegistrationPayments ?? 0} 个挂号订单待你支付`,
    status: dashboard.value.pendingRegistrationPayments ? '待处理' : '正常',
    type: dashboard.value.pendingRegistrationPayments ? 'warning' : 'success'
  },
  {
    index: 2,
    title: '医生接诊',
    description: `${dashboard.value.pendingAppointments ?? 0} 个预约等待医生接诊`,
    status: dashboard.value.pendingAppointments ? '进行中' : '暂无',
    type: dashboard.value.pendingAppointments ? 'primary' : 'info'
  },
  {
    index: 3,
    title: '处方取药',
    description: `${dashboard.value.pendingPickupPrescriptions ?? 0} 个处方等待取药`,
    status: dashboard.value.pendingPickupPrescriptions ? '待取药' : '完成',
    type: dashboard.value.pendingPickupPrescriptions ? 'warning' : 'success'
  }
])

onMounted(async () => {
  dashboard.value = await loadData(patientApi.dashboard, dashboard.value)
  appointments.value = await loadData(patientApi.appointments, [])
})
</script>
