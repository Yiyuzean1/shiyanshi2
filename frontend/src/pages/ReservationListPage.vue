<template>
  <div class="page-card">
    <h3 class="page-title">我的预约</h3>
    <el-table :data="list" stripe>
      <el-table-column prop="id" label="预约ID" width="90" />
      <el-table-column prop="reservationType" label="类型" width="150">
        <template #default="{ row }">
          {{ reservationTypeText(row.reservationType) }}
        </template>
      </el-table-column>
      <el-table-column prop="labName" label="实验室" />
      <el-table-column label="时段" width="180">
        <template #default="{ row }">
          {{ row.reservationDate }} {{ row.startSlot }}:00-{{ row.endSlot }}:00
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="130">
        <template #default="{ row }"><el-tag class="pastel-tag">{{ reservationStatusText(row.status) }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="reason" label="用途" />
      <el-table-column label="操作" width="130">
        <template #default="{ row }">
          <el-button link type="danger" @click="cancel(row.id)">取消</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../api'
import type { Reservation } from '../types'
import { reservationStatusText, reservationTypeText } from '../utils/enum-labels'

const list = ref<Reservation[]>([])

async function load() {
  list.value = await api.myReservations()
}

async function cancel(id: number) {
  try {
    await api.cancelReservation(id)
    ElMessage.success('已取消')
    await load()
  } catch (e: any) {
    ElMessage.error(e.message || '取消失败')
  }
}

onMounted(load)
</script>
