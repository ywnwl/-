<template>
  <div class="workspace-page">
    <section class="workspace-panel">
      <div class="panel-head"><h2>我的处方</h2></div>
      <el-table :data="prescriptions" stripe>
        <el-table-column prop="id" label="处方号" width="110" />
        <el-table-column label="医生" min-width="120">
          <template #default="{ row }">{{ row.doctor?.user?.realName || '-' }}</template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="金额" width="120" />
        <el-table-column prop="status" label="状态" min-width="150" />
      </el-table>
      <el-empty v-if="prescriptions.length === 0" description="暂无处方记录" />
    </section>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { patientApi } from '@/api/patient'
import { loadData } from '@/api/utils'

const prescriptions = ref([])
onMounted(async () => {
  prescriptions.value = await loadData(patientApi.prescriptions, [])
})
</script>
