<template>
  <div class="layout-shell">
    <a class="skip-link" href="#main-content">跳转到主内容</a>
    <aside class="sider">
      <div class="brand-card">
        <div class="logo-dot" aria-hidden="true"></div>
        <div class="brand-text">
          <div class="brand-title">Lab Booking</div>
          <div class="brand-subtitle">清透学院派 · 预约平台</div>
        </div>
      </div>

      <div class="role-panel">
        <el-avatar :size="40" :src="avatarResolved">{{ auth.username?.slice(0, 1).toUpperCase() }}</el-avatar>
        <div class="role-meta">
          <div class="name">{{ auth.username || '未命名用户' }}</div>
          <div class="muted mini">{{ roleLabel }} · {{ auth.accountNo || '-' }}</div>
        </div>
      </div>

      <el-scrollbar class="menu-scroll">
        <el-menu :default-active="activePath" router class="menu">
          <el-menu-item-group title="个人服务">
            <el-menu-item index="/profile">个人中心</el-menu-item>
            <el-menu-item index="/notifications">消息通知</el-menu-item>
          </el-menu-item-group>

          <el-menu-item-group title="预约与流程">
            <el-menu-item index="/equipments">设备查询</el-menu-item>
            <el-menu-item v-if="role === 'STUDENT' || role === 'TEACHER'" index="/reservations/create">在线预约</el-menu-item>
            <el-menu-item v-if="role === 'STUDENT' || role === 'TEACHER'" index="/reservations/mine">预约管理</el-menu-item>
            <el-menu-item index="/checkin">签到管理</el-menu-item>
            <el-menu-item index="/repairs">报修管理</el-menu-item>
            <el-menu-item v-if="role !== 'STUDENT'" index="/approvals">审核看板</el-menu-item>
            <el-menu-item v-if="role !== 'STUDENT'" index="/maintenances">保养记录</el-menu-item>
          </el-menu-item-group>

          <el-menu-item-group v-if="role !== 'STUDENT'" title="管理与统计">
            <el-menu-item index="/dashboard">数据统计</el-menu-item>
            <el-menu-item v-if="role !== 'STUDENT'" index="/admin/resources">实验室/设备</el-menu-item>
            <el-menu-item v-if="role === 'ADMIN'" index="/admin/users">用户管理</el-menu-item>
          </el-menu-item-group>
        </el-menu>
      </el-scrollbar>
    </aside>
    <main id="main-content" class="content" tabindex="-1">
      <header class="topbar page-card">
        <div class="head-main">
          <div class="muted mono">高校实验室设备预约管理系统</div>
          <h1 class="content-title">{{ pageTitle }}</h1>
          <div class="muted">{{ pageSubtitle }}</div>
        </div>
        <div class="head-side">
          <div class="date-chip">{{ today }}</div>
          <div class="profile-wrap">
            <div class="profile-text">
              <div>{{ auth.username }}（{{ auth.accountNo || '-' }}）</div>
              <div class="muted mini">{{ roleLabel }}</div>
            </div>
            <el-button link type="primary" @click="onLogout">退出登录</el-button>
          </div>
        </div>
      </header>
      <section class="view-wrap app-page">
        <router-view />
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'
import { api } from '../api'
import { resolveFileUrl } from '../utils/file-url'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const activePath = computed(() => route.path)
const role = computed(() => auth.role)
const avatarResolved = computed(() => resolveFileUrl(auth.avatarUrl))
const today = computed(() => new Intl.DateTimeFormat('zh-CN', {
  year: 'numeric',
  month: 'long',
  day: 'numeric',
  weekday: 'long'
}).format(new Date()))
const roleLabel = computed(() => {
  if (auth.role === 'STUDENT') return '学生端'
  if (auth.role === 'TEACHER') return '教师端'
  if (auth.role === 'ADMIN') return '管理员端'
  return ''
})
const pageTitle = computed(() => {
  const path = route.path
  if (path.startsWith('/dashboard')) return '数据总览'
  if (path.startsWith('/profile')) return '个人中心'
  if (path.startsWith('/equipments')) return '设备查询'
  if (path.startsWith('/reservations/create')) return '创建预约'
  if (path.startsWith('/reservations/mine')) return '预约管理'
  if (path.startsWith('/approvals')) return '审核看板'
  if (path.startsWith('/checkin')) return '签到管理'
  if (path.startsWith('/repairs')) return '报修管理'
  if (path.startsWith('/maintenances')) return '保养记录'
  if (path.startsWith('/notifications')) return '消息通知'
  if (path.startsWith('/admin/resources')) return '实验室与设备'
  if (path.startsWith('/admin/users')) return '用户管理'
  return '系统工作台'
})
const pageSubtitle = computed(() => {
  if (role.value === 'STUDENT') return '聚焦设备预约、签到与报修处理'
  if (role.value === 'TEACHER') return '聚焦学科资源管理、预约审核与教学安排'
  if (role.value === 'ADMIN') return '聚焦全局治理、流程监管与统计分析'
  return ''
})

async function onLogout() {
  try {
    if (auth.refreshToken) {
      await api.logout(auth.refreshToken)
    }
  } catch {
  } finally {
    auth.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  }
}

async function loadAvatar() {
  if (!auth.isLogin) return
  try {
    const profile = await api.me()
    auth.setAvatarUrl(profile.avatarUrl || '')
  } catch {
  }
}

onMounted(loadAvatar)
</script>

<style scoped>
.layout-shell {
  display: grid;
  grid-template-columns: 300px 1fr;
  min-height: 100vh;
  gap: 0;
}

.sider {
  padding: 18px 14px;
  border-right: 1px solid #d7e4ef;
  background:
    linear-gradient(180deg, rgba(252, 254, 255, 0.98), rgba(245, 250, 255, 0.98)),
    radial-gradient(circle at 84% 16%, rgba(173, 211, 236, 0.33), transparent 40%);
  overflow: hidden;
}

.brand-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-radius: 14px;
  border: 1px solid #dce8f1;
  background: linear-gradient(140deg, #fff, #f2f8fd);
}

.logo-dot {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  background:
    radial-gradient(circle at 30% 30%, #8fd2ef, transparent 45%),
    linear-gradient(145deg, #2f7ea6, #3b9d8a);
}

.brand-text {
  min-width: 0;
}

.brand-title {
  font-size: 18px;
  font-weight: 700;
  color: #1a354a;
  letter-spacing: 0.02em;
}

.brand-subtitle {
  margin-top: 2px;
  color: #5f7c93;
  font-size: 12px;
}

.role-panel {
  margin-top: 14px;
  display: flex;
  gap: 10px;
  align-items: center;
  padding: 12px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.76);
  border: 1px solid #dce8f1;
}

.role-meta {
  min-width: 0;
}

.name {
  color: #19364b;
  font-weight: 600;
  font-size: 14px;
}

.menu {
  border: none;
  background: transparent;
}

.menu-scroll {
  margin-top: 12px;
  height: calc(100vh - 190px);
}

:deep(.el-menu-item-group__title) {
  padding: 14px 14px 6px !important;
  font-size: 12px;
  font-weight: 700;
  color: #6a859b;
  letter-spacing: 0.03em;
}

:deep(.el-menu-item) {
  margin: 3px 6px;
  border-radius: 10px;
}

:deep(.el-menu-item.is-active) {
  font-weight: 700;
  background: linear-gradient(110deg, #e7f2fb, #e9f6f2);
  border: 1px solid #d4e7f6;
}

.content {
  padding: 18px 18px 22px;
  overflow-x: hidden;
}

.topbar {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 18px;
  padding: 18px 22px;
}

.head-main {
  min-width: 0;
}

.mono {
  font-size: 12px;
  letter-spacing: 0.06em;
}

.content-title {
  margin: 6px 0;
  font-size: clamp(24px, 2.3vw, 32px);
  line-height: 1.2;
  color: #163147;
  text-wrap: balance;
}

.head-side {
  display: grid;
  gap: 8px;
  justify-items: end;
}

.date-chip {
  padding: 7px 12px;
  border-radius: 999px;
  border: 1px solid #d6e7f3;
  background: linear-gradient(120deg, #f2f8fd, #ecf7f3);
  color: #3c5f79;
  font-size: 12px;
  font-weight: 600;
}

.profile-wrap {
  display: flex;
  align-items: flex-end;
  gap: 12px;
  text-align: right;
}

.profile-text {
  line-height: 1.45;
}

.mini {
  font-size: 12px;
}

.view-wrap {
  min-height: 0;
}

@media (max-width: 960px) {
  .layout-shell {
    grid-template-columns: 1fr;
  }
  .sider {
    border-right: none;
    border-bottom: 1px solid #d8e5ef;
  }

  .menu-scroll {
    height: auto;
    max-height: 360px;
  }

  .topbar {
    flex-direction: column;
    gap: 12px;
  }

  .head-side {
    justify-items: start;
  }

  .profile-wrap {
    text-align: left;
  }
}
</style>
