<template>
  <div class="workspace-page">
    <section class="workspace-panel">
      <div class="panel-head">
        <h2>{{ title }}</h2>
        <el-button type="primary" @click="dialogVisible = true">新增</el-button>
      </div>
      <el-table :data="rows" stripe>
        <el-table-column v-for="column in columns" :key="column.prop" :prop="column.prop" :label="column.label" :min-width="column.minWidth || 120" />
        <el-table-column label="操作" width="130">
          <template #default="{ row }">
            <el-button text type="danger" @click="remove(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog v-model="dialogVisible" :title="`新增${title}`" width="640px">
      <el-alert title="按后端实体字段填写 JSON，适合课程演示快速录入数据。" type="info" show-icon :closable="false" />
      <el-input v-model="jsonText" type="textarea" :rows="10" />
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="create">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { adminApi } from '@/api/admin'
import { loadData } from '@/api/utils'

const route = useRoute()
const rows = ref([])
const dialogVisible = ref(false)
const jsonText = ref('{}')
const resource = computed(() => route.meta.resource)
const title = computed(() => route.meta.title)
const columnMap = {
  departments: [{ prop: 'name', label: '名称' }, { prop: 'location', label: '位置' }, { prop: 'status', label: '状态' }],
  doctors: [{ prop: 'id', label: 'ID' }, { prop: 'title', label: '职称' }, { prop: 'specialty', label: '专长', minWidth: 180 }],
  pharmacists: [{ prop: 'id', label: 'ID' }, { prop: 'employeeNo', label: '工号' }, { prop: 'title', label: '职称' }],
  patients: [{ prop: 'id', label: 'ID' }, { prop: 'gender', label: '性别' }, { prop: 'age', label: '年龄' }, { prop: 'medicalCardNo', label: '就诊卡' }],
  schedules: [{ prop: 'workDate', label: '日期' }, { prop: 'period', label: '时段' }, { prop: 'availableQuota', label: '剩余号源' }, { prop: 'status', label: '状态' }],
  medicines: [{ prop: 'name', label: '药品' }, { prop: 'specification', label: '规格' }, { prop: 'price', label: '单价' }, { prop: 'stock', label: '库存' }],
  news: [{ prop: 'title', label: '标题', minWidth: 220 }, { prop: 'type', label: '类型' }, { prop: 'status', label: '状态' }]
}
const sampleMap = {
  departments: { name: '神经内科', description: '神经系统疾病诊疗', location: '门诊楼三层', status: 'ACTIVE' },
  medicines: { name: '示例药品', specification: '10mg*24片', unit: '盒', price: 12.5, stock: 100, status: 'ACTIVE' },
  news: { title: '门诊通知', content: '请关注门诊安排', type: 'NOTICE', status: 'ACTIVE' }
}
const columns = computed(() => columnMap[resource.value] || [{ prop: 'id', label: 'ID' }])

async function refresh() {
  rows.value = await loadData(adminApi[resource.value].list, [])
  jsonText.value = JSON.stringify(sampleMap[resource.value] || {}, null, 2)
}

async function create() {
  try {
    const payload = JSON.parse(jsonText.value)
    const response = await adminApi[resource.value].create(payload)
    ElMessage.success(response.success ? '已保存' : response.message)
    dialogVisible.value = false
    await refresh()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function remove(id) {
  try {
    const response = await adminApi[resource.value].remove(id)
    ElMessage.success(response.success ? '已删除' : response.message)
    await refresh()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

watch(() => route.fullPath, refresh)
onMounted(refresh)
</script>
