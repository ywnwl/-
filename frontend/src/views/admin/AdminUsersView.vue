<template>
  <div class="workspace-page">
    <section class="workspace-panel interactive-panel">
      <div class="panel-head">
        <h2>用户审批</h2>
        <el-button type="primary" @click="dialogVisible = true">新增管理员</el-button>
      </div>
      <el-table :data="sortedUsers" stripe>
        <el-table-column prop="id" label="用户ID" width="90" />
        <el-table-column prop="username" label="账号" min-width="130" />
        <el-table-column prop="realName" label="姓名" min-width="110" />
        <el-table-column prop="role" label="身份" width="130" />
        <el-table-column prop="status" label="状态" width="130" />
        <el-table-column label="操作" width="190">
          <template #default="{ row }">
            <el-button v-if="row.status === 'PENDING'" type="primary" text @click="approve(row.id)">通过</el-button>
            <el-button text type="danger" @click="remove(row.id)">禁用</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="users.length === 0" description="暂无用户记录" />
    </section>

    <el-dialog v-model="dialogVisible" title="新增用户" width="520px">
      <el-form label-position="top">
        <div class="form-grid">
          <el-form-item label="账号"><el-input v-model="form.username" /></el-form-item>
          <el-form-item label="密码"><el-input v-model="form.password" /></el-form-item>
          <el-form-item label="姓名"><el-input v-model="form.realName" /></el-form-item>
          <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
          <el-form-item label="身份">
            <el-select v-model="form.role" class="full-width">
              <el-option label="管理员" value="ADMIN" />
              <el-option label="医生" value="DOCTOR" />
              <el-option label="药师" value="PHARMACIST" />
              <el-option label="患者" value="PATIENT" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="form.status" class="full-width">
              <el-option label="启用" value="ACTIVE" />
              <el-option label="待审核" value="PENDING" />
              <el-option label="禁用" value="DISABLED" />
            </el-select>
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="create">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '@/api/admin'
import { loadData } from '@/api/utils'

const users = ref([])
const dialogVisible = ref(false)
const form = reactive({ username: '', password: '123456', realName: '', phone: '', role: 'ADMIN', status: 'ACTIVE' })

function pendingFirst(user) {
  return user.status === 'PENDING' ? 0 : 1
}

const sortedUsers = computed(() => [...users.value].sort((left, right) => {
  const statusOrder = pendingFirst(left) - pendingFirst(right)
  if (statusOrder !== 0) return statusOrder
  return (right.id ?? 0) - (left.id ?? 0)
}))

async function refresh() {
  users.value = await loadData(adminApi.users.list, [])
}

async function run(request, text) {
  try {
    const response = await request()
    ElMessage.success(response.success ? text : response.message)
    dialogVisible.value = false
    await refresh()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

const create = () => run(() => adminApi.users.create(form), '已创建')
const approve = (id) => run(() => adminApi.users.approve(id), '已通过')
const remove = (id) => run(() => adminApi.users.remove(id), '已禁用')

onMounted(refresh)
</script>
