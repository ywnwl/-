<template>
  <div class="workspace-page">
    <section class="workspace-panel">
      <div class="panel-head"><h2>我的处方</h2></div>
      <el-table :data="prescriptions" stripe>
        <el-table-column prop="prescriptionId" label="处方ID" width="110" />
        <el-table-column prop="appointmentId" label="预约ID" width="110" />
        <el-table-column prop="medicalRecordId" label="病历ID" width="110" />
        <el-table-column label="医生" min-width="120">
          <template #default="{ row }">{{ row.doctor?.user?.realName || row.doctorName || '-' }}</template>
        </el-table-column>
        <el-table-column prop="diagnosis" label="诊断" min-width="180" show-overflow-tooltip />
        <el-table-column prop="advice" label="医嘱" min-width="220" show-overflow-tooltip />
        <el-table-column prop="totalAmount" label="金额" width="120" />
        <el-table-column label="状态" min-width="150">
          <template #default="{ row }">
            <el-tag :type="prescriptionStatusMeta(row.status).type">{{ prescriptionStatusMeta(row.status).label }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="prescriptions.length === 0" description="暂无处方记录" />
    </section>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { patientApi } from '@/api/patient'
import { loadData } from '@/api/utils'
import { prescriptionStatusMeta } from '@/utils/status'

const prescriptions = ref([])
onMounted(async () => {
  prescriptions.value = await loadData(patientApi.prescriptions, [])
})
</script>
