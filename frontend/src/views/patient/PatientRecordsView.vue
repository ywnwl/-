<template>
  <div class="workspace-page">
    <section class="workspace-panel">
      <div class="panel-head"><h2>病历记录</h2></div>
      <el-table :data="records" stripe>
        <el-table-column label="医生" min-width="120">
          <template #default="{ row }">{{ row.doctor?.user?.realName || '-' }}</template>
        </el-table-column>
        <el-table-column prop="chiefComplaint" label="主诉" min-width="180" />
        <el-table-column prop="diagnosis" label="诊断" min-width="180" />
        <el-table-column prop="advice" label="医嘱" min-width="220" />
      </el-table>
    </section>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { patientApi } from '@/api/patient'
import { loadData } from '@/api/utils'

const records = ref([{ id: 1, chiefComplaint: '胸闷三天', diagnosis: '待复查', advice: '规律作息，按时服药' }])
onMounted(async () => {
  records.value = await loadData(patientApi.records, records.value)
})
</script>
