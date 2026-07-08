<template>
  <div class="portal-shell">
    <header class="top-strip">
      <span>门诊时间 08:00-17:30</span>
      <span>急诊 24 小时开放</span>
      <span>服务热线 010-12345678</span>
    </header>

    <nav class="portal-nav">
      <router-link class="brand" to="/">
        <span class="brand-mark">十</span>
        <span>
          <strong>智慧医院</strong>
          <small>Hospital Information Management</small>
        </span>
      </router-link>
      <div class="nav-links">
        <router-link to="/">首页</router-link>
        <router-link to="/departments">科室导航</router-link>
        <router-link to="/doctors">专家介绍</router-link>
        <router-link to="/news">新闻公告</router-link>
      </div>
      <el-dropdown trigger="hover" @command="handleIdentity">
        <button class="identity-button" type="button">
          身份入口
          <el-icon><ArrowDown /></el-icon>
        </button>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="PATIENT">患者登录</el-dropdown-item>
            <el-dropdown-item command="DOCTOR">医生登录</el-dropdown-item>
            <el-dropdown-item command="PHARMACIST">药师登录</el-dropdown-item>
            <el-dropdown-item command="ADMIN">管理员登录</el-dropdown-item>
            <el-dropdown-item divided command="REGISTER_PATIENT">患者注册</el-dropdown-item>
            <el-dropdown-item command="REGISTER_DOCTOR">医生注册</el-dropdown-item>
            <el-dropdown-item command="REGISTER_PHARMACIST">药师注册</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </nav>

    <main class="portal-main">
      <section class="hero-grid">
        <div class="carousel-panel">
          <el-carousel height="520px" indicator-position="outside" arrow="always">
            <el-carousel-item v-for="banner in banners" :key="banner.id || banner.title">
              <article class="hero-slide" :style="{ backgroundImage: `url(${banner.imageUrl || heroImage})` }">
                <div class="hero-copy">
                  <p class="eyebrow">Medical Service</p>
                  <h1>{{ banner.title }}</h1>
                  <p>{{ banner.content }}</p>
                  <div class="hero-actions">
                    <el-button type="primary" :icon="Calendar" @click="$router.push('/login?role=PATIENT')">
                      在线挂号
                    </el-button>
                    <el-button :icon="Tickets" @click="$router.push('/register/patient')">新患者注册</el-button>
                    <el-button :icon="OfficeBuilding" @click="$router.push('/departments')">科室查询</el-button>
                  </div>
                </div>
              </article>
            </el-carousel-item>
          </el-carousel>
        </div>

        <aside class="news-window">
          <div class="window-header">
            <strong>新闻公告</strong>
            <router-link to="/news">更多</router-link>
          </div>
          <el-tabs model-value="news" stretch>
            <el-tab-pane label="医院新闻" name="news">
              <ul class="compact-list">
                <li v-for="item in news" :key="item.id || item.title">
                  <span>{{ item.title }}</span>
                  <time>{{ formatDate(item.publishedAt) }}</time>
                </li>
              </ul>
            </el-tab-pane>
            <el-tab-pane label="通知公告" name="notice">
              <ul class="compact-list">
                <li v-for="item in notices" :key="item.id || item.title">
                  <span>{{ item.title }}</span>
                  <time>{{ formatDate(item.publishedAt) }}</time>
                </li>
              </ul>
            </el-tab-pane>
          </el-tabs>
        </aside>
      </section>

      <section class="register-strip">
        <div>
          <p class="eyebrow">Register</p>
          <strong>账号注册入口</strong>
          <span>患者注册后可直接登录；医生和药师注册后需管理员审核。</span>
        </div>
        <div class="register-actions">
          <el-button type="primary" @click="$router.push('/register/patient')">患者注册</el-button>
          <el-button @click="$router.push('/register/doctor')">医生注册</el-button>
          <el-button @click="$router.push('/register/pharmacist')">药师注册</el-button>
        </div>
      </section>

      <section class="quick-band">
        <button v-for="service in services" :key="service.title" class="service-tile" type="button" @click="$router.push(service.path)">
          <el-icon><component :is="service.icon" /></el-icon>
          <span>{{ service.title }}</span>
          <small>{{ service.desc }}</small>
        </button>
      </section>

      <section class="content-grid">
        <div class="section-block">
          <div class="section-title">
            <p class="eyebrow">Departments</p>
            <h2>重点科室</h2>
          </div>
          <div class="department-grid">
            <router-link v-for="department in departments.slice(0, 6)" :key="department.id || department.name" to="/departments" class="department-item">
              <strong>{{ department.name }}</strong>
              <span>{{ department.location || '门诊楼' }}</span>
            </router-link>
          </div>
        </div>
        <div class="section-block doctor-strip">
          <div class="section-title">
            <p class="eyebrow">Experts</p>
            <h2>专家门诊</h2>
          </div>
          <div class="doctor-line" v-for="doctor in doctors.slice(0, 3)" :key="doctor.id || doctor.user?.realName">
            <div>
              <strong>{{ doctor.user?.realName || doctor.realName || '专家医生' }}</strong>
              <span>{{ doctor.title || '主任医师' }} · {{ doctor.department?.name || '临床科室' }}</span>
            </div>
            <el-button text type="primary" @click="$router.push('/login?role=PATIENT')">预约</el-button>
          </div>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowDown, Calendar, Document, FirstAidKit, OfficeBuilding, Tickets } from '@element-plus/icons-vue'
import heroImage from '@/assets/hospital-hero.png'
import { getBanners, getDepartments, getDoctors, getNews, getNotices } from '@/api/home'

const router = useRouter()
const fallbackBanners = [
  {
    id: 'local-1',
    title: '以患者为中心的智慧医疗服务',
    content: '整合挂号、诊疗、处方、药房和后台管理流程，构建清晰高效的医院信息管理平台。',
    imageUrl: heroImage
  },
  {
    id: 'local-2',
    title: '门诊业务一站式协同',
    content: '患者预约、医生诊断、药师审方发药与库存扣减形成完整闭环。',
    imageUrl: heroImage
  }
]
const fallbackNews = [
  { id: 1, title: '医院门诊综合服务平台试运行', publishedAt: '2026-07-08' },
  { id: 2, title: '慢病联合门诊优化预约流程', publishedAt: '2026-07-06' },
  { id: 3, title: '药学服务窗口延长午间值守', publishedAt: '2026-07-01' }
]
const fallbackNotices = [
  { id: 4, title: '暑期门诊排班调整公告', publishedAt: '2026-07-05' },
  { id: 5, title: '实名制就诊信息填写提示', publishedAt: '2026-07-02' },
  { id: 6, title: '药品库存盘点期间取药提醒', publishedAt: '2026-06-30' }
]
const fallbackDepartments = [
  { id: 1, name: '心血管内科', location: '门诊楼二层' },
  { id: 2, name: '呼吸与危重症医学科', location: '门诊楼三层' },
  { id: 3, name: '消化内科', location: '门诊楼二层' },
  { id: 4, name: '骨科', location: '门诊楼四层' },
  { id: 5, name: '儿科', location: '门诊楼一层' },
  { id: 6, name: '药学门诊', location: '药房服务区' }
]
const fallbackDoctors = [
  { id: 1, user: { realName: '李明' }, title: '主任医师', department: { name: '心血管内科' } },
  { id: 2, user: { realName: '周宁' }, title: '副主任医师', department: { name: '呼吸与危重症医学科' } },
  { id: 3, user: { realName: '王璐' }, title: '主治医师', department: { name: '消化内科' } }
]

const banners = ref(fallbackBanners)
const news = ref(fallbackNews)
const notices = ref(fallbackNotices)
const departments = ref(fallbackDepartments)
const doctors = ref(fallbackDoctors)
const services = [
  { title: '预约挂号', desc: '选择科室与医生', path: '/login?role=PATIENT', icon: Calendar },
  { title: '报告记录', desc: '查看就诊信息', path: '/login?role=PATIENT', icon: Document },
  { title: '药房服务', desc: '审方与发药', path: '/login?role=PHARMACIST', icon: FirstAidKit },
  { title: '缴费订单', desc: '模拟支付流程', path: '/login?role=PATIENT', icon: Tickets }
]

function handleIdentity(role) {
  const registerPaths = {
    REGISTER_PATIENT: '/register/patient',
    REGISTER_DOCTOR: '/register/doctor',
    REGISTER_PHARMACIST: '/register/pharmacist'
  }
  if (registerPaths[role]) {
    router.push(registerPaths[role])
    return
  }
  router.push({ path: '/login', query: { role } })
}

function formatDate(value) {
  return value ? String(value).slice(5, 10) : '--'
}

onMounted(async () => {
  banners.value = await getBanners(fallbackBanners)
  news.value = await getNews(fallbackNews)
  notices.value = await getNotices(fallbackNotices)
  departments.value = await getDepartments(fallbackDepartments)
  doctors.value = await getDoctors(fallbackDoctors)
})
</script>
