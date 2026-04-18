<template>
  <div class="grid">
    <div class="page-card">
      <h3 class="page-title">新增保养记录</h3>
      <el-form :model="form" label-width="90">
        <el-form-item label="设备">
          <el-select v-model="form.equipmentId" style="width: 100%">
            <el-option v-for="eq in equipments" :key="eq.id" :label="`${eq.name}(${eq.code})`" :value="eq.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="保养日期">
          <el-date-picker v-model="form.maintenanceDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="下次日期">
          <el-date-picker v-model="form.nextMaintenanceDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="待处理" value="PENDING" />
            <el-option label="已完成" value="DONE" />
          </el-select>
        </el-form-item>
        <el-button type="primary" @click="submit">保存</el-button>
      </el-form>
    </div>

    <div class="page-card">
      <h3 class="page-title">保养记录列表</h3>
      <el-form inline>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable style="width: 160px" @change="load">
            <el-option label="待处理" value="PENDING" />
            <el-option label="已完成" value="DONE" />
          </el-select>
        </el-form-item>
        <el-form-item><el-button @click="load">筛选</el-button></el-form-item>
      </el-form>
      <el-table :data="list">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="equipmentName" label="设备" />
        <el-table-column prop="maintenanceDate" label="保养日期" width="120" />
        <el-table-column prop="nextMaintenanceDate" label="下次日期" width="120" />
        <el-table-column prop="maintainerName" label="维护人" width="110" />
        <el-table-column prop="status" label="状态" width="110">
          <template #default="{ row }"><el-tag class="pastel-tag">{{ maintenanceStatusText(row.status) }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="content" label="内容" min-width="180" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-select size="small" placeholder="更新状态" @change="(v:string)=>update(row.id,v)" style="width: 120px">
              <el-option label="待处理" value="PENDING" />
              <el-option label="已完成" value="DONE" />
            </el-select>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../api'
import type { Equipment, MaintenanceRecord } from '../types'
import { maintenanceStatusText } from '../utils/enum-labels'

const equipments = ref<Equipment[]>([])
const list = ref<MaintenanceRecord[]>([])
const query = reactive<{ status?: string }>({})
const form = reactive({
  equipmentId: undefined as number | undefined,
  maintenanceDate: '',
  nextMaintenanceDate: '',
  content: '',
  status: 'PENDING'
})

async function load() {
  list.value = await api.maintenanceList(query)
}

async function submit() {
  try {
    await api.createMaintenance({
      equipmentId: form.equipmentId!,
      maintenanceDate: form.maintenanceDate,
      nextMaintenanceDate: form.nextMaintenanceDate || undefined,
      content: form.content,
      status: form.status
    })
    ElMessage.success('保养记录已保存')
    form.equipmentId = undefined
    form.maintenanceDate = ''
    form.nextMaintenanceDate = ''
    form.content = ''
    await load()
  } catch (e: any) {
    ElMessage.error(e.message || '保存失败')
  }
}

async function update(id: number, status: string) {
  try {
    await api.updateMaintenanceStatus(id, status)
    ElMessage.success('状态已更新')
    await load()
  } catch (e: any) {
    ElMessage.error(e.message || '更新失败')
  }
}

onMounted(async () => {
  equipments.value = await api.equipments()
  await load()
})
</script>

<style scoped>
.grid {
  display: grid;
  grid-template-columns: 420px 1fr;
  gap: 16px;
}

@media (max-width: 960px) {
  .grid {
    grid-template-columns: 1fr;
  }
}
</style>
