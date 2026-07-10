<template>
  <div class="workspace-page">
    <section class="workspace-panel">
      <div class="panel-head"><h2>个人信息</h2></div>
      <el-form label-position="top" @submit.prevent="save">
        <div class="form-grid">
          <el-form-item label="患者编号"><el-input :model-value="profile.id || '-'" disabled /></el-form-item>
          <el-form-item label="性别">
            <el-select v-model="profile.gender" class="full-width">
              <el-option label="男" value="男" />
              <el-option label="女" value="女" />
            </el-select>
          </el-form-item>
          <el-form-item label="年龄"><el-input-number v-model="profile.age" :min="0" :max="120" class="full-width" /></el-form-item>
          <el-form-item label="身份证号"><el-input v-model="profile.idCard" /></el-form-item>
          <el-form-item label="就诊卡号"><el-input v-model="profile.medicalCardNo" /></el-form-item>
          <el-form-item label="住址"><el-input v-model="profile.address" /></el-form-item>
        </div>
        <el-button type="primary" native-type="submit">保存</el-button>
      </el-form>
    </section>
  </div>
</template>

<script setup>
import { onMounted, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { patientApi } from '@/api/patient'
import { payloadOf } from '@/api/utils'

const profile = reactive({ id: '', user: {}, gender: '', age: 18, idCard: '', medicalCardNo: '', address: '' })

async function save() {
  try {
    const { id, user, ...editableProfile } = profile
    const response = await patientApi.updateProfile(editableProfile)
    ElMessage.success(response.success ? '已保存' : response.message)
  } catch (err) {
    ElMessage.error(err.message)
  }
}

onMounted(async () => {
  try {
    Object.assign(profile, payloadOf(await patientApi.profile(), profile))
  } catch {
    Object.assign(profile, { gender: '男', age: 30, medicalCardNo: 'MC20260708001', address: '北京市' })
  }
})
</script>
