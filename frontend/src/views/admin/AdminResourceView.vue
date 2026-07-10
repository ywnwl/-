<template>
  <div class="workspace-page">
    <section class="workspace-panel interactive-panel">
      <div class="panel-head">
        <h2>{{ title }}</h2>
        <el-button type="primary" @click="openCreate">新增</el-button>
      </div>
      <el-table :data="rows" stripe>
        <el-table-column v-for="column in columns" :key="column.prop" :label="column.label" :min-width="column.minWidth || 120">
          <template #default="{ row }">{{ displayValue(row, column.prop) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button text type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button text type="danger" @click="remove(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="rows.length === 0" description="暂无数据" />
    </section>

    <el-dialog v-model="dialogVisible" :title="editingId ? `编辑${title}` : `新增${title}`" width="720px">
      <el-form label-position="top">
        <div class="form-grid">
          <el-form-item v-for="field in fields" :key="field.path" :label="field.label">
            <el-input v-if="field.type === 'text'" v-model="form[field.path]" />
            <el-input v-else-if="field.type === 'textarea'" v-model="form[field.path]" type="textarea" :rows="4" />
            <el-input-number v-else-if="field.type === 'number'" v-model="form[field.path]" :min="field.min ?? 0" class="full-width" />
            <el-date-picker v-else-if="field.type === 'date'" v-model="form[field.path]" value-format="YYYY-MM-DD" class="full-width" />
            <el-select v-else v-model="form[field.path]" class="full-width">
              <el-option v-for="option in optionsFor(field)" :key="option.value" :label="option.label" :value="option.value" />
            </el-select>
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi } from '@/api/admin'
import { loadData } from '@/api/utils'

const route = useRoute()
const rows = ref([])
const users = ref([])
const departments = ref([])
const doctors = ref([])
const dialogVisible = ref(false)
const editingId = ref(null)
const form = reactive({})
const resource = computed(() => route.meta.resource)
const title = computed(() => route.meta.title)

const columnsMap = {
  departments: [
    { prop: 'id', label: '资料ID', minWidth: 90 },
    { prop: 'name', label: '名称' },
    { prop: 'location', label: '位置' },
    { prop: 'status', label: '状态' }
  ],
  doctors: [
    { prop: 'id', label: '资料ID', minWidth: 90 },
    { prop: 'user.id', label: '账号ID', minWidth: 90 },
    { prop: 'user.realName', label: '姓名' },
    { prop: 'department.name', label: '科室' },
    { prop: 'title', label: '职称' },
    { prop: 'specialty', label: '专长', minWidth: 180 }
  ],
  pharmacists: [
    { prop: 'id', label: '资料ID', minWidth: 90 },
    { prop: 'user.id', label: '账号ID', minWidth: 90 },
    { prop: 'user.realName', label: '姓名' },
    { prop: 'employeeNo', label: '工号' },
    { prop: 'title', label: '职称' }
  ],
  patients: [
    { prop: 'id', label: '资料ID', minWidth: 90 },
    { prop: 'user.id', label: '账号ID', minWidth: 90 },
    { prop: 'user.realName', label: '姓名' },
    { prop: 'gender', label: '性别' },
    { prop: 'age', label: '年龄' },
    { prop: 'medicalCardNo', label: '就诊卡号' }
  ],
  schedules: [
    { prop: 'id', label: '资料ID', minWidth: 90 },
    { prop: 'doctor.user.realName', label: '医生' },
    { prop: 'doctor.id', label: '医生ID', minWidth: 90 },
    { prop: 'workDate', label: '日期' },
    { prop: 'timeSlot', label: '时段' },
    { prop: 'availableQuota', label: '剩余号源' },
    { prop: 'status', label: '状态' }
  ],
  medicines: [
    { prop: 'id', label: '资料ID', minWidth: 90 },
    { prop: 'name', label: '药品' },
    { prop: 'specification', label: '规格' },
    { prop: 'price', label: '单价' },
    { prop: 'stock', label: '库存' },
    { prop: 'status', label: '状态' }
  ]
}

const fieldsMap = {
  departments: [
    { path: 'name', label: '名称', type: 'text' },
    { path: 'location', label: '位置', type: 'text' },
    { path: 'status', label: '状态', type: 'status' },
    { path: 'description', label: '介绍', type: 'textarea' }
  ],
  doctors: [
    { path: 'user.id', label: '关联医生账号', type: 'doctorUser' },
    { path: 'department.id', label: '所属科室', type: 'department' },
    { path: 'title', label: '职称', type: 'text' },
    { path: 'specialty', label: '专长', type: 'text' },
    { path: 'consultationFee', label: '挂号费', type: 'number', min: 0 },
    { path: 'introduction', label: '简介', type: 'textarea' }
  ],
  pharmacists: [
    { path: 'user.id', label: '关联药师账号', type: 'pharmacistUser' },
    { path: 'employeeNo', label: '工号', type: 'text' },
    { path: 'title', label: '职称', type: 'text' }
  ],
  patients: [
    { path: 'user.id', label: '关联患者账号', type: 'patientUser' },
    { path: 'gender', label: '性别', type: 'gender' },
    { path: 'age', label: '年龄', type: 'number', min: 0 },
    { path: 'idCard', label: '身份证号', type: 'text' },
    { path: 'medicalCardNo', label: '就诊卡号', type: 'text' },
    { path: 'address', label: '住址', type: 'text' }
  ],
  schedules: [
    { path: 'doctor.id', label: '医生', type: 'doctor' },
    { path: 'workDate', label: '日期', type: 'date' },
    { path: 'timeSlot', label: '时段', type: 'timeSlot' },
    { path: 'totalQuota', label: '总号源', type: 'number', min: 1 },
    { path: 'availableQuota', label: '剩余号源', type: 'number', min: 0 },
    { path: 'status', label: '状态', type: 'scheduleStatus' }
  ],
  medicines: [
    { path: 'name', label: '药品名称', type: 'text' },
    { path: 'specification', label: '规格', type: 'text' },
    { path: 'manufacturer', label: '生产厂家', type: 'text' },
    { path: 'unit', label: '单位', type: 'text' },
    { path: 'price', label: '单价', type: 'number', min: 0 },
    { path: 'stock', label: '库存', type: 'number', min: 0 },
    { path: 'status', label: '状态', type: 'status' }
  ]
}

const columns = computed(() => columnsMap[resource.value] || [{ prop: 'id', label: 'ID' }])
const fields = computed(() => fieldsMap[resource.value] || [])

function displayValue(row, path) {
  const value = getPath(row, path)
  return value === undefined || value === null || value === '' ? '-' : value
}

function getPath(source, path) {
  return path.split('.').reduce((current, key) => current?.[key], source)
}

function setPath(target, path, value) {
  const parts = path.split('.')
  let current = target
  parts.slice(0, -1).forEach((part) => {
    current[part] ||= {}
    current = current[part]
  })
  current[parts.at(-1)] = value
}

function optionsFor(field) {
  const activeUsers = (role) => users.value
    .filter((user) => user.role === role)
    .map((user) => ({ label: `${user.realName || user.username}（${user.username}）`, value: user.id }))
  const maps = {
    status: [
      { label: '启用', value: 'ACTIVE' },
      { label: '停用', value: 'DISABLED' }
    ],
    scheduleStatus: [
      { label: '可预约', value: 'AVAILABLE' },
      { label: '停诊', value: 'CLOSED' }
    ],
    timeSlot: [
      { label: '上午', value: '上午' },
      { label: '下午', value: '下午' }
    ],
    gender: [
      { label: '男', value: '男' },
      { label: '女', value: '女' }
    ],
    department: departments.value.map((department) => ({ label: department.name, value: department.id })),
    doctor: doctors.value.map((doctor) => ({ label: doctor.user?.realName || `医生 ${doctor.id}`, value: doctor.id })),
    doctorUser: activeUsers('DOCTOR'),
    pharmacistUser: activeUsers('PHARMACIST'),
    patientUser: activeUsers('PATIENT')
  }
  return maps[field.type] || []
}

function resetForm(row = null) {
  Object.keys(form).forEach((key) => delete form[key])
  fields.value.forEach((field) => {
    form[field.path] = row ? getPath(row, field.path) : defaultValue(field)
  })
}

function defaultValue(field) {
  if (field.type === 'number') return field.min ?? 0
  if (field.type === 'status') return 'ACTIVE'
  if (field.type === 'scheduleStatus') return 'AVAILABLE'
  if (field.type === 'timeSlot') return '上午'
  if (field.type === 'gender') return '男'
  if (field.type === 'date') return new Date().toISOString().slice(0, 10)
  return ''
}

function buildPayload() {
  const payload = {}
  fields.value.forEach((field) => setPath(payload, field.path, form[field.path]))
  return payload
}

async function loadLookups() {
  const [userRows, departmentRows, doctorRows] = await Promise.all([
    loadData(adminApi.users.list, []),
    loadData(adminApi.departments.list, []),
    loadData(adminApi.doctors.list, [])
  ])
  users.value = userRows
  departments.value = departmentRows
  doctors.value = doctorRows
}

async function refresh() {
  await loadLookups()
  rows.value = await loadData(adminApi[resource.value].list, [])
}

function openCreate() {
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

function openEdit(row) {
  editingId.value = row.id
  resetForm(row)
  dialogVisible.value = true
}

async function save() {
  try {
    const payload = buildPayload()
    const response = editingId.value
      ? await adminApi[resource.value].update(editingId.value, { ...payload, id: editingId.value })
      : await adminApi[resource.value].create(payload)
    ElMessage.success(response.success ? '已保存' : response.message)
    dialogVisible.value = false
    await refresh()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function remove(id) {
  try {
    await ElMessageBox.confirm('确定删除这条记录吗？', '删除确认', { type: 'warning' })
    const response = await adminApi[resource.value].remove(id)
    ElMessage.success(response.success ? '已删除' : response.message)
    await refresh()
  } catch (err) {
    if (err !== 'cancel') ElMessage.error(err.message || '删除失败')
  }
}

watch(() => route.fullPath, refresh)
onMounted(refresh)
</script>
