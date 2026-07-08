import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore, targetPathForRole } from '@/stores/auth'
import HomeView from '@/views/public/HomeView.vue'
import LoginView from '@/views/public/LoginView.vue'
import RegisterPatientView from '@/views/public/RegisterPatientView.vue'
import RegisterDoctorView from '@/views/public/RegisterDoctorView.vue'
import RegisterPharmacistView from '@/views/public/RegisterPharmacistView.vue'
import DepartmentsView from '@/views/public/DepartmentsView.vue'
import DoctorsView from '@/views/public/DoctorsView.vue'
import NewsView from '@/views/public/NewsView.vue'
import PlaceholderView from '@/views/public/PlaceholderView.vue'

const protectedRoutes = [
  { path: '/patient/dashboard', role: 'PATIENT', title: '患者中心' },
  { path: '/doctor/dashboard', role: 'DOCTOR', title: '医生工作台' },
  { path: '/pharmacist/dashboard', role: 'PHARMACIST', title: '药师工作台' },
  { path: '/admin/dashboard', role: 'ADMIN', title: '管理后台' }
]

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'home', component: HomeView },
    { path: '/login', name: 'login', component: LoginView },
    { path: '/departments', name: 'departments', component: DepartmentsView },
    { path: '/doctors', name: 'doctors', component: DoctorsView },
    { path: '/news', name: 'news', component: NewsView },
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
    ...protectedRoutes.map((route) => ({
      path: route.path,
      component: PlaceholderView,
      meta: { requiresAuth: true, role: route.role, title: route.title }
    })),
    { path: '/:pathMatch(.*)*', redirect: '/' }
  ]
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (!to.meta.requiresAuth) return true
  if (!auth.token || !auth.user) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.meta.role && auth.role !== to.meta.role) {
    return targetPathForRole(auth.role)
  }
  return true
})

export default router
