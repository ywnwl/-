<template>
  <div class="workspace-page">
    <section class="workspace-panel">
      <div class="panel-head"><h2>药品目录</h2></div>
      <el-table :data="medicines" stripe>
        <el-table-column prop="name" label="药品名称" min-width="180" />
        <el-table-column prop="specification" label="规格" min-width="140" />
        <el-table-column prop="unit" label="单位" width="100" />
        <el-table-column prop="price" label="单价" width="110" />
        <el-table-column prop="stock" label="库存" width="110" />
      </el-table>
    </section>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { doctorApi } from '@/api/doctor'
import { loadData } from '@/api/utils'

const medicines = ref([{ id: 1, name: '阿司匹林肠溶片', specification: '100mg*30片', unit: '盒', price: 18, stock: 200 }])
onMounted(async () => {
  medicines.value = await loadData(doctorApi.medicines, medicines.value)
})
</script>
