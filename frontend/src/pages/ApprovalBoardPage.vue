<template>
  <div class="approval-page app-page">
    <div class="page-headline">
      <div>
        <h2 class="page-title">预约审核看板</h2>
        <p class="page-subtitle">按“待初审 / 待终审 / 已完成”分列展示，提高审核扫描效率。</p>
      </div>
      <el-tag class="pastel-tag" effect="dark">Kanban Workflow</el-tag>
    </div>

    <div class="kanban">
      <section class="page-card col">
        <header class="col-head">
          <h3>待初审</h3>
          <el-tag type="warning">{{ board.pendingL1.length }}</el-tag>
        </header>
        <div v-if="board.pendingL1.length" class="ticket-list">
          <article v-for="item in board.pendingL1" :key="item.id" class="ticket">
            <div class="ticket-top">
              <strong>#{{ item.id }} {{ item.studentName }}</strong>
              <el-tag size="small" class="pastel-tag">L1</el-tag>
            </div>
            <div class="muted">{{ item.reservationDate }} · {{ periodLabel(item.startSlot, item.endSlot) }}</div>
            <div class="reason">{{ item.reason || '无用途说明' }}</div>
            <div v-if="role === 'TEACHER'" class="actions">
              <el-button size="small" type="success" @click="approve(item.id, true, 1)">通过</el-button>
              <el-button size="small" type="danger" @click="approve(item.id, false, 1)">驳回</el-button>
            </div>
          </article>
        </div>
        <EmptyState
          v-else
          icon="◇"
          title="暂无待初审预约"
          description="新的预约单进入后会自动出现在此列。"
        />
      </section>

      <section class="page-card col">
        <header class="col-head">
          <h3>待终审</h3>
          <el-tag type="danger">{{ board.pendingL2.length }}</el-tag>
        </header>
        <div v-if="board.pendingL2.length" class="ticket-list">
          <article v-for="item in board.pendingL2" :key="item.id" class="ticket">
            <div class="ticket-top">
              <strong>#{{ item.id }} {{ item.studentName }}</strong>
              <el-tag size="small" class="pastel-tag">L2</el-tag>
            </div>
            <div class="muted">{{ item.reservationDate }} · {{ periodLabel(item.startSlot, item.endSlot) }}</div>
            <div class="reason">{{ item.reason || '无用途说明' }}</div>
            <div v-if="role === 'ADMIN'" class="actions">
              <el-button size="small" type="success" @click="approve(item.id, true, 2)">通过</el-button>
              <el-button size="small" type="danger" @click="approve(item.id, false, 2)">驳回</el-button>
            </div>
          </article>
        </div>
        <EmptyState
          v-else
          icon="◎"
          title="暂无待终审预约"
          description="教师初审通过后将流转到本列。"
        />
      </section>

      <section class="page-card col">
        <header class="col-head">
          <h3>已完成</h3>
          <el-tag type="success">{{ board.done.length }}</el-tag>
        </header>
        <div v-if="board.done.length" class="ticket-list">
          <article v-for="item in board.done" :key="item.id" class="ticket done-ticket">
            <div class="ticket-top">
              <strong>#{{ item.id }} {{ item.studentName }}</strong>
              <el-tag size="small" :type="item.status === 'APPROVED' ? 'success' : 'info'">{{ reservationStatusText(item.status) }}</el-tag>
            </div>
            <div class="muted">{{ item.reservationDate }} · {{ periodLabel(item.startSlot, item.endSlot) }}</div>
            <div class="reason">{{ item.reason || '无用途说明' }}</div>
          </article>
        </div>
        <EmptyState
          v-else
          icon="◍"
          title="暂无已完成记录"
          description="通过或驳回的预约会沉淀在此列。"
        />
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../api'
import { useAuthStore } from '../stores/auth'
import type { Reservation } from '../types'
import EmptyState from '../components/ui/EmptyState.vue'
import { reservationStatusText } from '../utils/enum-labels'

const auth = useAuthStore()
const role = computed(() => auth.role)
const board = reactive<Record<string, Reservation[]>>({
  pendingL1: [],
  pendingL2: [],
  done: []
})
const periods = [
  '08:00-08:45',
  '08:55-09:40',
  '10:05-10:50',
  '11:00-11:45',
  '13:20-14:05',
  '14:10-14:55',
  '15:15-16:00',
  '16:05-16:50',
  '18:00-18:45',
  '18:55-19:40',
  '19:50-20:35',
  '20:40-21:25'
]

async function load() {
  const data = await api.reservationKanban()
  board.pendingL1 = data.pendingL1 || []
  board.pendingL2 = data.pendingL2 || []
  board.done = data.done || []
}
function periodLabel(start: number, end: number) {
  return `第${start}节(${periods[start - 1] || '-'}) 至第${end}节结束(${periods[end - 1] || '-'})`
}

async function approve(id: number, approved: boolean, level: number) {
  try {
    const { value } = await ElMessageBox.prompt('请输入审核意见（可选）', approved ? '通过确认' : '驳回确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPlaceholder: '审核意见'
    })
    if (level === 1) await api.approveL1(id, { approved, comment: value })
    else await api.approveL2(id, { approved, comment: value })
    ElMessage.success('操作成功')
    await load()
  } catch (e: any) {
    if (e !== 'cancel') ElMessage.error(e.message || '操作失败')
  }
}

onMounted(load)
</script>

<style scoped>
.approval-page {
  display: grid;
  gap: 16px;
}

.kanban {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.col {
  min-height: 560px;
  display: flex;
  flex-direction: column;
}

.col-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid #dde8f2;
}

.col-head h3 {
  margin: 0;
  font-size: 18px;
  color: #1e3a51;
}

.ticket-list {
  display: grid;
  gap: 10px;
}

.ticket {
  background: linear-gradient(150deg, #ffffff, #f6fafe);
  border-radius: 14px;
  border: 1px solid #d9e7f3;
  padding: 12px;
  transition:
    transform 0.2s ease,
    box-shadow 0.2s ease,
    border-color 0.2s ease;
}

.ticket:hover {
  transform: translateY(-1px);
  box-shadow: 0 10px 18px rgba(38, 72, 102, 0.1);
  border-color: #bcd7eb;
}

.done-ticket {
  background: linear-gradient(150deg, #ffffff, #f3faf6);
}

.ticket-top {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  align-items: center;
  margin-bottom: 6px;
}

.reason {
  margin-top: 7px;
  color: #395a71;
  line-height: 1.6;
  font-size: 13px;
  word-break: break-word;
}

.actions {
  margin-top: 9px;
}

@media (max-width: 960px) {
  .kanban {
    grid-template-columns: 1fr;
  }
}
</style>
