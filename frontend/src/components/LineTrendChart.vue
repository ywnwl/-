<template>
  <article class="chart-card">
    <div class="chart-card-head">
      <strong>{{ title }}</strong>
      <span>趋势对比</span>
    </div>
    <svg class="line-chart" viewBox="0 0 260 150" role="img" :aria-label="title">
      <line x1="24" y1="112" x2="240" y2="112" class="chart-axis" />
      <line x1="24" y1="24" x2="24" y2="112" class="chart-axis" />
      <polyline class="line-path" :points="polylinePoints" />
      <g v-for="point in plottedPoints" :key="point.label">
        <circle class="line-point" :cx="point.x" :cy="point.y" r="4" />
        <text class="line-value" :x="point.x" :y="point.y - 8" text-anchor="middle">{{ point.value }}</text>
        <text class="line-label" :x="point.x" y="136" text-anchor="middle">{{ point.label }}</text>
      </g>
    </svg>
  </article>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  title: {
    type: String,
    required: true
  },
  points: {
    type: Array,
    default: () => []
  }
})

const maxValue = computed(() => Math.max(...props.points.map((point) => Number(point.value || 0)), 1))
const plottedPoints = computed(() => {
  const count = Math.max(props.points.length - 1, 1)
  return props.points.map((point, index) => {
    const value = Number(point.value || 0)
    const x = 24 + (216 / count) * index
    const y = 112 - (value / maxValue.value) * 78
    return { ...point, value, x: Math.round(x * 10) / 10, y: Math.round(y * 10) / 10 }
  })
})
const polylinePoints = computed(() => plottedPoints.value.map((point) => `${point.x},${point.y}`).join(' '))
</script>
