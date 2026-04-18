<template>
  <div class="page-card">
    <h3 class="page-title">消息通知</h3>
    <el-timeline>
      <el-timeline-item v-for="item in list" :key="item.id" :timestamp="formatDateTimeDisplay(item.createdAt)">
        <div class="note">
          <div>
            <strong>{{ item.title }}</strong>
            <p class="muted">{{ item.content }}</p>
            <el-tag size="small" class="pastel-tag">{{ notificationTypeText(item.type) }}</el-tag>
          </div>
          <el-button v-if="!item.readFlag" link type="primary" @click="read(item.id)">标记已读</el-button>
        </div>
      </el-timeline-item>
    </el-timeline>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../api'
import type { NotificationItem } from '../types'
import { notificationTypeText } from '../utils/enum-labels'
import { formatDateTimeDisplay } from '../utils/date-format'

const list = ref<NotificationItem[]>([])

async function load() {
  list.value = await api.notifications()
}

async function read(id: number) {
  try {
    await api.readNotification(id)
    await load()
  } catch (e: any) {
    ElMessage.error(e.message || '操作失败')
  }
}

onMounted(load)
</script>

<style scoped>
.note {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
