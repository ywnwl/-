<template>
  <section class="metric-grid">
    <article v-for="item in items" :key="item.label" class="metric-card">
      <div class="metric-card-head">
        <span>{{ item.label }}</span>
        <el-icon v-if="item.icon" class="metric-icon">
          <component :is="iconComponents[item.icon]" />
        </el-icon>
      </div>
      <strong>{{ item.value }}</strong>
      <small>{{ item.hint }}</small>
    </article>
  </section>
</template>

<script setup>
import {
  Box,
  Calendar,
  CircleCheck,
  Clock,
  Document,
  FirstAidKit,
  Money,
  Tickets,
  UserFilled,
  Warning
} from '@element-plus/icons-vue'

const iconComponents = {
  Box,
  Calendar,
  CircleCheck,
  Clock,
  Document,
  FirstAidKit,
  Money,
  Tickets,
  UserFilled,
  Warning
}

defineProps({
  items: {
    type: Array,
    default: () => []
  }
})
</script>
