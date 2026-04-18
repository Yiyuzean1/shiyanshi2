<template>
  <div class="auth-shell">
    <div class="auth-panel app-page">
      <aside class="auth-aside">
        <h1>账号注册</h1>
        <p>
          使用学号或工号创建账号，系统会根据角色加载对应的预约与审核工作台。
        </p>
        <div class="auth-badge-list">
          <div class="auth-badge">学生：设备预约、签到、报修</div>
          <div class="auth-badge">教师：资源管理、审核、统计</div>
          <div class="auth-badge">管理员：终审、用户治理、全局看板</div>
        </div>
      </aside>

      <section class="auth-card">
        <h2 class="auth-form-title">创建账号</h2>
        <p class="auth-form-subtitle">提交后即可返回登录页，使用学号/工号登录系统。</p>
        <el-form :model="form" label-position="top" @submit.prevent>
          <el-form-item label="学号/工号">
            <el-input
              v-model="form.accountNo"
              name="accountNo"
              autocomplete="username"
              inputmode="numeric"
              :spellcheck="false"
              placeholder="输入 10-12 位数字…"
            />
          </el-form-item>
          <el-form-item label="姓名">
            <el-input v-model="form.username" name="username" autocomplete="name" placeholder="请输入真实姓名…" />
          </el-form-item>
          <el-form-item label="密码">
            <el-input
              v-model="form.password"
              name="password"
              autocomplete="new-password"
              type="password"
              show-password
              placeholder="6-20 位，包含字母和数字…"
            />
          </el-form-item>
          <el-form-item label="角色">
            <el-select v-model="form.role" style="width: 100%">
              <el-option label="学生" value="STUDENT" />
              <el-option label="教师" value="TEACHER" />
            </el-select>
          </el-form-item>
          <el-form-item label="学科（教师必填）" v-if="form.role === 'TEACHER'">
            <el-input v-model="form.subject" name="subject" placeholder="如：电子信息、计算机科学…" />
          </el-form-item>
          <el-button type="primary" style="width: 100%" :loading="loading" @click="onRegister">注册</el-button>
          <div class="auth-footer">
            <span class="muted">已有账号？</span>
            <el-link @click="$router.push('/login')">去登录</el-link>
          </div>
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

const router = useRouter()
const form = reactive({
  accountNo: '',
  username: '',
  password: '',
  role: 'STUDENT',
  subject: ''
})
const loading = ref(false)

async function onRegister() {
  if (loading.value) return
  loading.value = true
  try {
    await api.register(form)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (e: any) {
    ElMessage.error(e.message || '注册失败')
  } finally {
    loading.value = false
  }
}
</script>
