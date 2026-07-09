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
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </nav>

    <main class="portal-main">
      <section class="hero-grid">
        <div class="carousel-panel">
          <el-carousel v-if="banners.length" height="520px" indicator-position="outside" arrow="always">
            <el-carousel-item v-for="banner in banners" :key="banner.id || banner.title">
              <article class="hero-slide" :style="{ backgroundImage: `url(${banner.imageUrl || heroImage})` }">
                <div class="hero-copy">
                  <p class="eyebrow">Medical Service</p>
                  <h1>{{ banner.title }}</h1>
                  <p>{{ banner.content }}</p>
                  <div class="hero-actions">
                    <el-button
                      v-for="(service, index) in heroActions"
                      :key="service.title"
                      :type="index === 0 ? 'primary' : undefined"
                      :icon="serviceIcon(service.icon)"
                      @click="$router.push(service.path)"
                    >
                      {{ service.title }}
                    </el-button>
                  </div>
                </div>
              </article>
            </el-carousel-item>
          </el-carousel>
          <article v-else class="hero-slide hero-empty" :style="{ backgroundImage: `url(${heroImage})` }">
            <div class="hero-copy">
              <p class="eyebrow">Medical Service</p>
              <h1>暂无轮播内容</h1>
              <p>请在后台“新闻公告”中新增类型为“首页轮播”的启用内容。</p>
            </div>
          </article>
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
                  <router-link :to="`/news/${item.id}`">{{ item.title }}</router-link>
                  <time>{{ formatDate(item.publishedAt) }}</time>
                </li>
                <li v-if="news.length === 0" class="empty-list-item">暂无新闻</li>
              </ul>
            </el-tab-pane>
            <el-tab-pane label="通知公告" name="notice">
              <ul class="compact-list">
                <li v-for="item in notices" :key="item.id || item.title">
                  <router-link :to="`/news/${item.id}`">{{ item.title }}</router-link>
                  <time>{{ formatDate(item.publishedAt) }}</time>
                </li>
                <li v-if="notices.length === 0" class="empty-list-item">暂无公告</li>
              </ul>
            </el-tab-pane>
          </el-tabs>
        </aside>
      </section>

      <section class="quick-band">
        <button v-for="service in services" :key="service.title" class="service-tile" type="button" @click="$router.push(service.path)">
          <el-icon><component :is="serviceIcon(service.icon)" /></el-icon>
          <span>{{ service.title }}</span>
          <small>{{ service.description }}</small>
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
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowDown, Calendar, Document, FirstAidKit, OfficeBuilding, Tickets } from '@element-plus/icons-vue'
import heroImage from '@/assets/hospital-hero.png'
import { getBanners, getDepartments, getDoctors, getNews, getNotices, getServices } from '@/api/home'

const router = useRouter()
const banners = ref([])
const news = ref([])
const notices = ref([])
const departments = ref([])
const doctors = ref([])
const services = ref([])
const heroActions = computed(() => services.value.filter((service) => service.featured).slice(0, 2))
const iconMap = {
  Calendar,
  Document,
  FirstAidKit,
  OfficeBuilding,
  Tickets
}

function serviceIcon(icon) {
  return iconMap[icon] || Calendar
}

function handleIdentity(role) {
  router.push({ path: '/login', query: { role } })
}

function formatDate(value) {
  return value ? String(value).slice(5, 10) : '--'
}

onMounted(async () => {
  banners.value = await getBanners()
  news.value = await getNews()
  notices.value = await getNotices()
  services.value = await getServices()
  departments.value = await getDepartments([])
  doctors.value = await getDoctors([])
})
</script>
