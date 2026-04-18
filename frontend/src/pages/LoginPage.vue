<template>
  <div class="auth-shell">
    <div class="auth-panel app-page">
      <aside class="auth-aside">
        <h1>学院实验资源预约平台</h1>
        <p>
          清透学院派视觉、统一课时预约、审核与签到闭环，面向学生、教师与管理员协同使用。
        </p>
        <div class="auth-badge-list">
          <div class="auth-badge">统一学号/工号登录 · 课时制预约</div>
          <div class="auth-badge">教师实验室直约 + 设备审批流</div>
          <div class="auth-badge">报修、签到、通知、看板一体化</div>
        </div>
      </aside>

      <section class="auth-card">
        <h2 class="auth-form-title">欢迎登录</h2>
        <p class="auth-form-subtitle">请输入学号/工号与密码，进入对应角色工作台。</p>
        <el-form :model="form" label-position="top" @submit.prevent>
          <el-form-item label="学号/工号">
            <el-input
              v-model="form.accountNo"
              name="accountNo"
              autocomplete="username"
              inputmode="numeric"
              :spellcheck="false"
              placeholder="例如 2205010301…"
            />
          </el-form-item>
          <el-form-item label="密码">
            <el-input
              v-model="form.password"
              name="password"
              autocomplete="current-password"
              type="password"
              show-password
              placeholder="请输入登录密码…"
            />
          </el-form-item>
          <el-button type="primary" style="width: 100%" :loading="loading" @click="onLogin">登录</el-button>
          <div class="auth-footer">
            <span class="muted">还没有账号？</span>
            <el-link @click="$router.push('/register')">立即注册</el-link>
          </div>
<!--          <div class="auth-help">-->
<!--            <el-alert type="info" :closable="false">-->
<!--              演示账号：2205010301（学生）/1203010001（教师）/1000000001（管理员），密码均为 123456a-->
<!--            </el-alert>-->
<!--          </div>-->
        </el-form>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { api } from '../api'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const auth = useAuthStore()

const form = reactive({
  accountNo: '',
  password: ''
})
const loading = ref(false)

async function onLogin() {
  if (loading.value) return
  loading.value = true
  try {
    const data = await api.login(form)
    auth.setAuth(data)
    ElMessage.success('登录成功')
    if (data.role === 'STUDENT' || data.role === 'TEACHER') router.push('/reservations/create')
    else router.push('/dashboard')
  } catch (e: any) {
    ElMessage.error(e.message || '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-form-subtitle {
  max-width: 420px;
}

.auth-footer {
  display: flex;
  gap: 6px;
  align-items: center;
}
</style>
