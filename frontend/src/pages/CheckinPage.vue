<template>
  <div class="grid">
    <div class="page-card">
      <h3 class="page-title">签到操作</h3>
      <el-form inline>
        <el-form-item label="可签到预约">
          <el-select v-model="selectedReservationId" style="width: 260px">
            <el-option
              v-for="item in approvedReservations"
              :key="item.id"
              :label="`#${item.id} ${item.reservationDate} ${item.startSlot}:00-${item.endSlot}:00`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="genCode">签到并生成二维码</el-button>
        </el-form-item>
      </el-form>

      <div v-if="qrData" class="qr-box">
        <img :src="`data:image/png;base64,${qrData.qrBase64}`" alt="二维码" width="220" height="220" loading="lazy" />
        <p class="muted">有效期至：{{ formatDateTimeDisplay(qrData.expireAt) }}</p>
        <p class="muted">扫码后会自动签到，并展示签到信息页面</p>
        <el-link :href="qrData.qrLink" target="_blank">打开扫码页面（测试）</el-link>
      </div>
    </div>

    <div class="page-card">
      <h3 class="page-title">签到记录</h3>
      <el-form inline>
        <el-form-item label="预约ID">
          <el-input-number v-model="query.reservationId" :min="1" controls-position="right" />
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker
            v-model="query.startTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="开始时间"
          />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker
            v-model="query.endTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="结束时间"
          />
        </el-form-item>
        <el-form-item><el-button @click="loadRecords">筛选</el-button></el-form-item>
      </el-form>
      <el-table :data="records">
        <el-table-column prop="reservationName" label="预约名称" min-width="260">
          <template #default="{ row }">
            {{ row.reservationName || `预约#${row.reservationId}` }}
          </template>
        </el-table-column>
        <el-table-column prop="studentName" label="学生姓名" min-width="120">
          <template #default="{ row }">
            {{ row.studentName || `学生#${row.studentId}` }}
          </template>
        </el-table-column>
        <el-table-column prop="checkinTime" label="签到时间">
          <template #default="{ row }">
            {{ formatDateTimeDisplay(row.checkinTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="checkinMethod" label="方式">
          <template #default="{ row }">
            {{ checkinMethodText(row.checkinMethod) }}
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" />
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button link type="primary" @click="openRecordQr(row)">查看信息二维码</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>

  <el-dialog v-model="qrDialogVisible" title="签到信息二维码" width="420px">
    <div v-if="recordQr" class="qr-box">
      <img :src="`data:image/png;base64,${recordQr.qrBase64}`" alt="签到信息二维码" width="220" height="220" loading="lazy" />
      <p class="muted">扫码可查看该条签到信息详情</p>
      <el-link :href="recordQr.link" target="_blank">打开详情页面（测试）</el-link>
    </div>
  </el-dialog>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../api'
import type { CheckinRecordItem, CheckinRecordQrResult, CheckinTokenResult, Reservation } from '../types'
import { useAuthStore } from '../stores/auth'
import { checkinMethodText } from '../utils/enum-labels'
import { formatDateTimeDisplay } from '../utils/date-format'

const auth = useAuthStore()
const reservations = ref<Reservation[]>([])
const selectedReservationId = ref<number>()
const qrData = ref<CheckinTokenResult>()
const recordQr = ref<CheckinRecordQrResult>()
const qrDialogVisible = ref(false)
const records = ref<CheckinRecordItem[]>([])
const query = ref<{ reservationId?: number; startTime?: string; endTime?: string }>({})

const approvedReservations = computed(() => reservations.value.filter((x) => x.status === 'APPROVED'))

async function load() {
  if (auth.role === 'STUDENT') {
    reservations.value = await api.myReservations()
  }
  await loadRecords()
}

async function loadRecords() {
  records.value = await api.checkinRecords(query.value)
}

async function genCode() {
  if (!selectedReservationId.value) {
    ElMessage.warning('请选择预约')
    return
  }
  try {
    const tokenData = await api.createCheckinToken(selectedReservationId.value)
    await api.confirmCheckin(tokenData.token)
    qrData.value = tokenData
    ElMessage.success('签到成功，二维码已生成（扫码可查看签到信息）')
    await loadRecords()
  } catch (e: any) {
    ElMessage.error(e.message || '生成失败')
  }
}

async function openRecordQr(row: CheckinRecordItem) {
  try {
    recordQr.value = await api.checkinRecordQr(row.id)
    qrDialogVisible.value = true
  } catch (e: any) {
    ElMessage.error(e.message || '获取二维码失败')
  }
}

onMounted(load)
</script>

<style scoped>
.grid {
  display: grid;
  gap: 16px;
  grid-template-columns: 420px 1fr;
}

.qr-box {
  border-radius: 16px;
  margin-top: 14px;
  padding: 14px;
  background: #f7faf8;
  text-align: center;
}

.qr-box img {
  width: 220px;
  height: 220px;
}

@media (max-width: 960px) {
  .grid {
    grid-template-columns: 1fr;
  }
}
</style>
