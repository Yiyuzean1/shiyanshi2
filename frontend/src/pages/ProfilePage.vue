<template>
  <div class="grid">
    <div class="page-card">
      <h3 class="page-title">个人信息</h3>
      <el-form :model="profile" label-width="90">
        <el-form-item label="学号/工号"><el-input v-model="profile.accountNo" disabled /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="profile.username" disabled /></el-form-item>
        <el-form-item label="学科"><el-input v-model="profile.subject" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="profile.phone" /></el-form-item>
        <el-form-item label="地址"><el-input v-model="profile.address" /></el-form-item>
        <el-form-item label="性别">
          <el-select v-model="profile.gender" style="width: 100%">
            <el-option label="男" value="男" />
            <el-option label="女" value="女" />
          </el-select>
        </el-form-item>
        <el-form-item label="生日"><el-date-picker v-model="profile.birthday" type="date" style="width: 100%" value-format="YYYY-MM-DD" /></el-form-item>
        <el-form-item label="头像">
          <div class="avatar-uploader">
            <el-avatar :size="72" :src="avatarPreview">{{ profile.username?.slice(0, 1) || 'U' }}</el-avatar>
            <div class="avatar-actions">
              <el-upload :show-file-list="false" :auto-upload="false" accept="image/*" :on-change="onAvatarChange">
                <el-button :loading="avatarUploading">上传头像</el-button>
              </el-upload>
              <div class="muted mini">支持 JPG/PNG/WEBP/GIF/BMP，单文件不超过 10MB</div>
            </div>
          </div>
        </el-form-item>
        <el-button type="primary" @click="save">保存</el-button>
      </el-form>
    </div>

    <div class="page-card">
      <h3 class="page-title">修改密码</h3>
      <el-form :model="pwd" label-width="90">
        <el-form-item label="旧密码"><el-input v-model="pwd.oldPassword" show-password type="password" /></el-form-item>
        <el-form-item label="新密码"><el-input v-model="pwd.newPassword" show-password type="password" /></el-form-item>
        <el-button type="primary" @click="changePwd">修改密码</el-button>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../api'
import type { UserProfile } from '../types'
import { useAuthStore } from '../stores/auth'
import { resolveFileUrl } from '../utils/file-url'

const profile = reactive<Partial<UserProfile>>({})
const pwd = reactive({ oldPassword: '', newPassword: '' })
const auth = useAuthStore()
const avatarUploading = ref(false)
const avatarPreview = computed(() => resolveFileUrl(profile.avatarUrl))

async function load() {
  Object.assign(profile, await api.me())
  auth.setAvatarUrl(profile.avatarUrl || '')
}

async function save() {
  try {
    await api.updateMe({
      subject: profile.subject,
      phone: profile.phone,
      address: profile.address,
      gender: profile.gender,
      birthday: profile.birthday,
      avatarUrl: profile.avatarUrl
    })
    auth.setAvatarUrl(profile.avatarUrl || '')
    ElMessage.success('资料已更新')
    await load()
  } catch (e: any) {
    ElMessage.error(e.message || '保存失败')
  }
}

async function changePwd() {
  try {
    await api.changePassword(pwd)
    ElMessage.success('密码已修改')
    pwd.oldPassword = ''
    pwd.newPassword = ''
  } catch (e: any) {
    ElMessage.error(e.message || '修改失败')
  }
}

async function onAvatarChange(uploadFile: any) {
  const raw = uploadFile.raw as File | undefined
  if (!raw) return
  avatarUploading.value = true
  try {
    const result = await api.upload(raw)
    profile.avatarUrl = result.url
    auth.setAvatarUrl(result.url)
    ElMessage.success('头像上传成功，请点击“保存”完成更新')
  } catch (e: any) {
    ElMessage.error(e.message || '头像上传失败')
  } finally {
    avatarUploading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

@media (max-width: 900px) {
  .grid {
    grid-template-columns: 1fr;
  }
}

.avatar-uploader {
  display: flex;
  align-items: center;
  gap: 14px;
}

.avatar-actions {
  display: grid;
  gap: 8px;
}
</style>
