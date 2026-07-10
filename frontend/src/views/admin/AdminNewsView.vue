<template>
  <div class="workspace-page">
    <section class="workspace-panel interactive-panel">
      <div class="panel-head">
        <h2>新闻公告</h2>
        <el-button type="primary" @click="openCreate">新增新闻</el-button>
      </div>
      <el-table :data="rows" stripe>
        <el-table-column prop="title" label="标题" min-width="220" />
        <el-table-column prop="type" label="类型" width="120" />
        <el-table-column prop="status" label="状态" width="120" />
        <el-table-column label="发布时间" min-width="170">
          <template #default="{ row }">{{ formatDateTime(row.publishedAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button text type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button text type="danger" @click="remove(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑新闻公告' : '新增新闻公告'" width="720px">
      <el-form label-position="top">
        <div class="form-grid">
          <el-form-item label="标题">
            <el-input v-model="form.title" />
          </el-form-item>
          <el-form-item label="类型">
            <el-select v-model="form.type" class="full-width">
              <el-option label="新闻" value="NEWS" />
              <el-option label="公告" value="NOTICE" />
              <el-option label="首页轮播" value="BANNER" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="form.status" class="full-width">
              <el-option label="启用" value="ACTIVE" />
              <el-option label="停用" value="DISABLED" />
            </el-select>
          </el-form-item>
          <el-form-item label="发布时间">
            <el-date-picker v-model="form.publishedAt" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" class="full-width" />
          </el-form-item>
        </div>
        <el-form-item label="图片地址">
          <el-input v-model="form.imageUrl" placeholder="可选，首页轮播可填写图片 URL" />
        </el-form-item>
        <el-form-item label="跳转地址">
          <el-input v-model="form.linkUrl" placeholder="可选" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="7" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi } from '@/api/admin'
import { loadData } from '@/api/utils'

const rows = ref([])
const dialogVisible = ref(false)
const editingId = ref(null)
const form = reactive({
  title: '',
  content: '',
  type: 'NEWS',
  imageUrl: '',
  linkUrl: '',
  status: 'ACTIVE',
  publishedAt: ''
})

function nowValue() {
  return new Date().toISOString().slice(0, 19)
}

function resetForm() {
  Object.assign(form, {
    title: '',
    content: '',
    type: 'NEWS',
    imageUrl: '',
    linkUrl: '',
    status: 'ACTIVE',
    publishedAt: nowValue()
  })
}

function openCreate() {
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

function openEdit(row) {
  editingId.value = row.id
  Object.assign(form, {
    title: row.title || '',
    content: row.content || '',
    type: row.type || 'NEWS',
    imageUrl: row.imageUrl || '',
    linkUrl: row.linkUrl || '',
    status: row.status || 'ACTIVE',
    publishedAt: row.publishedAt ? String(row.publishedAt).slice(0, 19) : nowValue()
  })
  dialogVisible.value = true
}

function formatDateTime(value) {
  return value ? String(value).replace('T', ' ').slice(0, 16) : '--'
}

async function refresh() {
  rows.value = await loadData(adminApi.news.list, [])
}

async function save() {
  if (!form.title.trim()) {
    ElMessage.error('请填写标题')
    return
  }
  if (!form.content.trim()) {
    ElMessage.error('请填写内容')
    return
  }
  try {
    const payload = { ...form }
    const response = editingId.value
      ? await adminApi.news.update(editingId.value, payload)
      : await adminApi.news.create(payload)
    ElMessage.success(response.success ? '已保存' : response.message)
    dialogVisible.value = false
    await refresh()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function remove(id) {
  try {
    await ElMessageBox.confirm('确定删除这条新闻公告吗？', '删除确认', { type: 'warning' })
    const response = await adminApi.news.remove(id)
    ElMessage.success(response.success ? '已删除' : response.message)
    await refresh()
  } catch (err) {
    if (err !== 'cancel') ElMessage.error(err.message || '删除失败')
  }
}

onMounted(refresh)
</script>
