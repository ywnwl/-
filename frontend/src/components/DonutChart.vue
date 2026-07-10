<template>
  <article class="chart-card">
    <div class="chart-card-head">
      <strong>{{ title }}</strong>
      <span>{{ total }}</span>
    </div>
    <div class="donut-chart-layout">
      <svg class="donut-chart" viewBox="0 0 42 42" role="img" :aria-label="title">
        <circle class="donut-track" cx="21" cy="21" r="15.915" />
        <circle
          v-for="segment in normalizedSegments"
          :key="segment.label"
          class="donut-segment"
          cx="21"
          cy="21"
          r="15.915"
          :stroke="segment.color"
          :stroke-dasharray="`${segment.percent} ${100 - segment.percent}`"
          :stroke-dashoffset="segment.offset"
        />
        <text x="21" y="20" text-anchor="middle" class="donut-total">{{ total }}</text>
        <text x="21" y="25" text-anchor="middle" class="donut-caption">合计</text>
      </svg>
      <div class="chart-legend">
        <div v-for="segment in normalizedSegments" :key="segment.label" class="legend-row">
          <span class="legend-dot" :style="{ backgroundColor: segment.color }"></span>
          <span>{{ segment.label }}</span>
          <strong>{{ segment.value }}</strong>
        </div>
      </div>
    </div>
  </article>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  title: {
    type: String,
    required: true
  },
  segments: {
    type: Array,
    default: () => []
  }
})

const total = computed(() => props.segments.reduce((sum, segment) => sum + Number(segment.value || 0), 0))
const normalizedSegments = computed(() => {
  let offset = 25
  const divisor = total.value || 1
  return props.segments.map((segment) => {
    const percent = total.value ? Math.round((Number(segment.value || 0) / divisor) * 1000) / 10 : 0
    const normalized = { ...segment, percent, offset }
    offset -= percent
    return normalized
  })
})
</script>
