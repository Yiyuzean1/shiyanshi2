<template>
  <div class="page-card">
    <h3 class="page-title">用户管理</h3>
    <el-form inline>
      <el-form-item label="角色">
        <el-select v-model="role" clearable style="width: 160px">
          <el-option label="学生" value="STUDENT" />
          <el-option label="教师" value="TEACHER" />
          <el-option label="管理员" value="ADMIN" />
        </el-select>
      </el-form-item>
      <el-form-item><el-button @click="load">查询</el-button></el-form-item>
    </el-form>
    <el-table :data="list">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="accountNo" label="学号/工号" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="role" label="角色" width="120">
        <template #default="{ row }">{{ roleText(row.role) }}</template>
      </el-table-column>
      <el-table-column prop="enabled" label="启用" width="120">
        <template #default="{ row }">
          <el-switch :model-value="row.enabled" @change="(v:boolean)=>updateStatus(row.id,v)" />
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../api'
import { roleText } from '../utils/enum-labels'

const list = ref<any[]>([])
const role = ref<string>()

async function load() {
  list.value = await api.adminUsers(role.value)
}

async function updateStatus(id: number, enabled: boolean) {
  try {
    await api.updateUserStatus(id, enabled)
    ElMessage.success('状态已更新')
    await load()
  } catch (e: any) {
    ElMessage.error(e.message || '更新失败')
  }
}

onMounted(load)
</script>
