<template>
  <div class="workspace-page">
    <section class="workspace-panel">
      <div class="panel-head">
        <h2>处方审核</h2>
        <el-select v-model="status" class="status-filter" @change="refresh">
          <el-option label="全部" value="" />
          <el-option label="已支付" value="PAID" />
          <el-option label="已审核" value="APPROVED" />
          <el-option label="已发药" value="DISPENSED" />
        </el-select>
      </div>
      <el-table :data="prescriptions" stripe>
        <el-table-column prop="prescriptionId" label="处方号" width="110" />
        <el-table-column prop="patientId" label="患者ID" width="100" />
        <el-table-column prop="patientName" label="患者" min-width="120" />
        <el-table-column prop="medicalCardNo" label="就诊卡号" min-width="140" />
        <el-table-column prop="doctorName" label="医生" min-width="120" />
        <el-table-column prop="diagnosis" label="诊断" min-width="180" show-overflow-tooltip />
        <el-table-column prop="itemCount" label="项目数" width="100" />
        <el-table-column prop="totalAmount" label="金额" width="110" />
        <el-table-column label="状态" width="150">
          <template #default="{ row }">
            <el-tag :type="prescriptionStatusMeta(row.status).type">{{ prescriptionStatusMeta(row.status).label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="可发药" width="100">
          <template #default="{ row }">{{ row.dispensable ? '是' : '否' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220">
          <template #default="{ row }">
            <el-button v-if="canApprovePrescription(row)" type="primary" text @click="approve(row.prescriptionId || row.id)">审核</el-button>
            <el-button v-if="canApprovePrescription(row)" text type="danger" @click="reject(row.prescriptionId || row.id)">驳回</el-button>
            <el-button v-if="canDispensePrescription(row)" type="success" text @click="dispense(row.prescriptionId || row.id)">发药</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="prescriptions.length === 0" description="暂无处方记录" />
    </section>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { pharmacistApi } from '@/api/pharmacist'
import { loadData } from '@/api/utils'
import { canApprovePrescription, canDispensePrescription, prescriptionStatusMeta } from '@/utils/status'

const status = ref('')
const prescriptions = ref([])

async function refresh() {
  prescriptions.value = await loadData(() => pharmacistApi.prescriptions(status.value || undefined), [])
}

async function action(request, successText) {
  try {
    const response = await request()
    ElMessage.success(response.success ? successText : response.message)
    await refresh()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

const approve = (id) => action(() => pharmacistApi.approve(id), '审核通过')
const reject = (id) => action(() => pharmacistApi.reject(id), '已驳回')
const dispense = (id) => action(() => pharmacistApi.dispense(id), '已发药')

onMounted(refresh)
</script>
