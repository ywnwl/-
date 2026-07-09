import { createMemoryHistory, createRouter, createWebHistory } from 'vue-router'
import { useAuthStore, targetPathForRole } from '@/stores/auth'
import HomeView from '@/views/public/HomeView.vue'
import LoginView from '@/views/public/LoginView.vue'
import RegisterView from '@/views/public/RegisterView.vue'
import RegisterPatientView from '@/views/public/RegisterPatientView.vue'
import RegisterDoctorView from '@/views/public/RegisterDoctorView.vue'
import RegisterPharmacistView from '@/views/public/RegisterPharmacistView.vue'
import DepartmentsView from '@/views/public/DepartmentsView.vue'
import DoctorsView from '@/views/public/DoctorsView.vue'
import NewsView from '@/views/public/NewsView.vue'
import NewsDetailView from '@/views/public/NewsDetailView.vue'
import WorkspaceLayout from '@/layouts/WorkspaceLayout.vue'

export const routes = [
    { path: '/', name: 'home', component: HomeView },
    { path: '/login', name: 'login', component: LoginView },
    { path: '/register', name: 'register', component: RegisterView, meta: { title: '账号注册' } },
    { path: '/departments', name: 'departments', component: DepartmentsView },
    { path: '/doctors', name: 'doctors', component: DoctorsView },
    { path: '/news', name: 'news', component: NewsView },
    { path: '/news/:id', name: 'news-detail', component: NewsDetailView },
    {
      path: '/register/patient',
      name: 'register-patient',
      component: RegisterPatientView,
      meta: { title: '患者注册' }
    },
    {
      path: '/register/doctor',
      name: 'register-doctor',
      component: RegisterDoctorView,
      meta: { title: '医生注册' }
    },
    {
      path: '/register/pharmacist',
      name: 'register-pharmacist',
      component: RegisterPharmacistView,
      meta: { title: '药师注册' }
    },
    {
      path: '/patient',
      component: WorkspaceLayout,
      redirect: '/patient/dashboard',
      meta: { requiresAuth: true, role: 'PATIENT' },
      children: [
        { path: 'dashboard', component: () => import('@/views/patient/PatientDashboardView.vue'), meta: { title: '患者中心' } },
        { path: 'booking', component: () => import('@/views/patient/PatientBookingView.vue'), meta: { title: '预约挂号' } },
        { path: 'appointments/new', component: () => import('@/views/patient/PatientBookingView.vue'), meta: { title: '预约挂号' } },
        { path: 'appointments', component: () => import('@/views/patient/PatientAppointmentsView.vue'), meta: { title: '我的预约' } },
        { path: 'orders', component: () => import('@/views/patient/PatientOrdersView.vue'), meta: { title: '缴费订单' } },
        { path: 'records', component: () => import('@/views/patient/PatientRecordsView.vue'), meta: { title: '病历记录' } },
        { path: 'prescriptions', component: () => import('@/views/patient/PatientPrescriptionsView.vue'), meta: { title: '我的处方' } },
        { path: 'profile', component: () => import('@/views/patient/PatientProfileView.vue'), meta: { title: '个人信息' } }
      ]
    },
    {
      path: '/doctor',
      component: WorkspaceLayout,
      redirect: '/doctor/dashboard',
      meta: { requiresAuth: true, role: 'DOCTOR' },
      children: [
        { path: 'dashboard', component: () => import('@/views/doctor/DoctorDashboardView.vue'), meta: { title: '医生工作台' } },
        { path: 'appointments', component: () => import('@/views/doctor/DoctorAppointmentsView.vue'), meta: { title: '接诊列表' } },
        { path: 'diagnosis/:appointmentId', component: () => import('@/views/doctor/DoctorAppointmentsView.vue'), meta: { title: '诊断开方' } },
        { path: 'records', component: () => import('@/views/doctor/DoctorRecordsView.vue'), meta: { title: '病历记录' } },
        { path: 'medicines', component: () => import('@/views/doctor/DoctorMedicinesView.vue'), meta: { title: '药品目录' } }
      ]
    },
    {
      path: '/pharmacist',
      component: WorkspaceLayout,
      redirect: '/pharmacist/dashboard',
      meta: { requiresAuth: true, role: 'PHARMACIST' },
      children: [
        { path: 'dashboard', component: () => import('@/views/pharmacist/PharmacistDashboardView.vue'), meta: { title: '药师工作台' } },
        { path: 'prescriptions', component: () => import('@/views/pharmacist/PharmacistPrescriptionsView.vue'), meta: { title: '处方审核' } },
        { path: 'dispensing', component: () => import('@/views/pharmacist/PharmacistPrescriptionsView.vue'), meta: { title: '发药管理' } },
        { path: 'medicines', component: () => import('@/views/pharmacist/PharmacistMedicinesView.vue'), meta: { title: '药品库存' } }
      ]
    },
    {
      path: '/admin',
      component: WorkspaceLayout,
      redirect: '/admin/dashboard',
      meta: { requiresAuth: true, role: 'ADMIN' },
      children: [
        { path: 'dashboard', component: () => import('@/views/admin/AdminDashboardView.vue'), meta: { title: '管理后台' } },
        { path: 'users', component: () => import('@/views/admin/AdminUsersView.vue'), meta: { title: '用户审批' } },
        { path: 'departments', component: () => import('@/views/admin/AdminResourceView.vue'), meta: { title: '科室管理', resource: 'departments' } },
        { path: 'doctors', component: () => import('@/views/admin/AdminResourceView.vue'), meta: { title: '医生管理', resource: 'doctors' } },
        { path: 'pharmacists', component: () => import('@/views/admin/AdminResourceView.vue'), meta: { title: '药师管理', resource: 'pharmacists' } },
        { path: 'patients', component: () => import('@/views/admin/AdminResourceView.vue'), meta: { title: '患者管理', resource: 'patients' } },
        { path: 'schedules', component: () => import('@/views/admin/AdminResourceView.vue'), meta: { title: '排班管理', resource: 'schedules' } },
        { path: 'medicines', component: () => import('@/views/admin/AdminResourceView.vue'), meta: { title: '药品管理', resource: 'medicines' } },
        { path: 'news', component: () => import('@/views/admin/AdminNewsView.vue'), meta: { title: '新闻公告' } },
        { path: 'statistics', component: () => import('@/views/admin/AdminStatisticsView.vue'), meta: { title: '订单统计' } }
      ]
    },
    { path: '/:pathMatch(.*)*', redirect: '/' }
  ]
const router = createRouter({
  history: typeof window === 'undefined' ? createMemoryHistory() : createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  const matchedMeta = to.matched.find((record) => record.meta.requiresAuth)?.meta
  if (!matchedMeta) return true
  if (!auth.token || !auth.user) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (matchedMeta.role && auth.role !== matchedMeta.role) {
    return targetPathForRole(auth.role)
  }
  return true
})

export default router
