<template>
  <div class="page-card">
    <h3 class="page-title">设备查询</h3>
    <el-form inline>
      <el-form-item label="实验室">
        <el-select v-model="query.labId" clearable style="width: 180px" @change="loadEquipments">
          <el-option v-for="lab in labs" :key="lab.id" :label="lab.name" :value="lab.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="关键字">
        <el-input v-model="query.keyword" placeholder="设备名/编码" clearable @change="loadEquipments" />
      </el-form-item>
      <el-form-item>
        <el-button @click="loadEquipments">查询</el-button>
      </el-form-item>
    </el-form>
    <el-table :data="equipments" stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column label="图片" width="96">
        <template #default="{ row }">
          <el-image
            v-if="row.imageUrl"
            :src="resolveFileUrl(row.imageUrl)"
            fit="cover"
            class="thumb"
            :preview-src-list="[resolveFileUrl(row.imageUrl)]"
          />
          <span v-else class="muted mini">无</span>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="设备名称" />
      <el-table-column prop="code" label="编码" />
      <el-table-column prop="type" label="类型" width="120">
        <template #default="{ row }">
          <el-tag class="pastel-tag">{{ equipmentTypeText(row.type) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="130">
        <template #default="{ row }">
          <el-tag class="pastel-tag">{{ equipmentStatusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="setName" label="套件名" />
    </el-table>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { api } from '../api'
import type { Equipment, Lab } from '../types'
import { equipmentStatusText, equipmentTypeText } from '../utils/enum-labels'
import { resolveFileUrl } from '../utils/file-url'

const labs = ref<Lab[]>([])
const equipments = ref<Equipment[]>([])
const query = reactive<{ labId?: number; keyword?: string }>({})

async function loadLabs() {
  labs.value = await api.labs()
}

async function loadEquipments() {
  equipments.value = await api.equipments(query)
}

onMounted(async () => {
  await loadLabs()
  await loadEquipments()
})
</script>

<style scoped>
.thumb {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  border: 1px solid #d9e6f2;
}
</style>
