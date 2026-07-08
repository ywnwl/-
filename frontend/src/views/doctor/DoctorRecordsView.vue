<template>
  <div class="workspace-page">
    <section class="workspace-panel">
      <div class="panel-head"><h2>病历记录</h2></div>
      <el-table :data="records" stripe>
        <el-table-column label="患者" min-width="120">
          <template #default="{ row }">{{ row.patient?.user?.realName || '-' }}</template>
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
import { doctorApi } from '@/api/doctor'
import { loadData } from '@/api/utils'

const records = ref([{ id: 1, chiefComplaint: '胸闷', diagnosis: '冠心病待排', advice: '完善检查' }])
onMounted(async () => {
  records.value = await loadData(doctorApi.records, records.value)
})
</script>
