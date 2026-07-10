<template>
  <section class="workspace-hero">
    <div class="workspace-hero-copy">
      <p class="eyebrow">{{ roleLabel }}</p>
      <h1>{{ title }}</h1>
      <p>{{ subtitle }}</p>
    </div>
    <div class="hero-visual">
      <div class="hero-ring" :style="{ '--hero-progress': progress }">
        <strong>{{ primaryValue }}</strong>
        <span>{{ primaryLabel }}</span>
      </div>
      <div class="hero-stat-list">
        <div v-for="item in stats" :key="item.label" class="hero-stat-pill">
          <span>{{ item.label }}</span>
          <strong>{{ item.value }}</strong>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
defineProps({
  user: {
    type: Object,
    default: () => ({})
  },
  roleLabel: {
    type: String,
    default: '工作台'
  },
  title: {
    type: String,
    required: true
  },
  subtitle: {
    type: String,
    default: ''
  },
  primaryLabel: {
    type: String,
    default: '今日重点'
  },
  primaryValue: {
    type: [Number, String],
    default: 0
  },
  progress: {
    type: Number,
    default: 68
  },
  stats: {
    type: Array,
    default: () => []
  }
})
</script>
