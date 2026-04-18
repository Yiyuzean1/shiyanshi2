<template>
  <div class="grid">
    <div class="page-card" v-if="role === 'STUDENT'">
      <h3 class="page-title">异常上报维修</h3>
      <el-form :model="form" label-width="90">
        <el-form-item label="设备">
          <el-select v-model="form.equipmentId" style="width: 100%">
            <el-option v-for="eq in equipments" :key="eq.id" :label="`${eq.name}(${eq.code})`" :value="eq.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="异常描述">
          <el-input v-model="form.description" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="异常图片">
          <el-upload :auto-upload="false" :on-change="onFileChange" :limit="1">
            <el-button>选择图片</el-button>
          </el-upload>
          <el-image
            v-if="previewImage"
            :src="previewImage"
            fit="cover"
            class="repair-preview"
            :preview-src-list="[previewImage]"
          />
        </el-form-item>
        <el-button type="primary" @click="submit">提交报修</el-button>
      </el-form>
    </div>

    <div class="page-card">
      <h3 class="page-title">报修单列表</h3>
      <el-table :data="repairs">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column label="设备名称" min-width="180">
          <template #default="{ row }">
            {{ equipmentNameById(row.equipmentId) }}
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="220" />
        <el-table-column label="图片" width="96">
          <template #default="{ row }">
            <el-image
              v-if="row.imageUrl"
              :src="resolveFileUrl(row.imageUrl)"
              fit="cover"
              class="table-thumb"
              :preview-src-list="[resolveFileUrl(row.imageUrl)]"
            />
            <span v-else class="muted mini">无</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="130">
          <template #default="{ row }"><el-tag class="pastel-tag">{{ repairStatusText(row.status) }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="processNote" label="处理说明" min-width="180" />
        <el-table-column label="操作" width="180" v-if="role !== 'STUDENT'">
          <template #default="{ row }">
            <el-select placeholder="更新状态" size="small" @change="(v:string)=>process(row.id, v)" style="width: 150px">
              <el-option value="PROCESSING" label="处理中" />
              <el-option value="RESOLVED" label="已修复" />
              <el-option value="CLOSED" label="已关闭" />
            </el-select>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../api'
import type { Equipment, RepairOrder } from '../types'
import { useAuthStore } from '../stores/auth'
import { repairStatusText } from '../utils/enum-labels'
import { resolveFileUrl } from '../utils/file-url'

const role = useAuthStore().role
const equipments = ref<Equipment[]>([])
const repairs = ref<RepairOrder[]>([])
const file = ref<File>()
const previewImage = ref('')
const form = reactive({ equipmentId: undefined as number | undefined, description: '' })
const equipmentMap = computed(() => {
  const map = new Map<number, string>()
  for (const eq of equipments.value) {
    map.set(eq.id, `${eq.name}（${eq.code}）`)
  }
  return map
})

async function load() {
  equipments.value = await api.equipments()
  repairs.value = await api.listRepairs()
}

function onFileChange(uploadFile: any) {
  if (previewImage.value) {
    URL.revokeObjectURL(previewImage.value)
  }
  file.value = uploadFile.raw
  if (file.value) {
    previewImage.value = URL.createObjectURL(file.value)
  } else {
    previewImage.value = ''
  }
}

async function submit() {
  try {
    let imageUrl = ''
    if (file.value) {
      const up = await api.upload(file.value)
      imageUrl = up.url
    }
    await api.createRepair({
      equipmentId: form.equipmentId!,
      description: form.description,
      imageUrl
    })
    ElMessage.success('已提交报修')
    form.description = ''
    form.equipmentId = undefined
    file.value = undefined
    if (previewImage.value) {
      URL.revokeObjectURL(previewImage.value)
    }
    previewImage.value = ''
    await load()
  } catch (e: any) {
    ElMessage.error(e.message || '提交失败')
  }
}

async function process(id: number, status: string) {
  try {
    await api.processRepair(id, { status, processNote: `状态更新为${repairStatusText(status)}` })
    ElMessage.success('处理成功')
    await load()
  } catch (e: any) {
    ElMessage.error(e.message || '处理失败')
  }
}

function equipmentNameById(id: number) {
  return equipmentMap.value.get(id) || `设备#${id}`
}

onMounted(load)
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

.repair-preview {
  margin-top: 10px;
  width: 90px;
  height: 90px;
  border-radius: 12px;
  border: 1px solid #d9e6f2;
}

.table-thumb {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  border: 1px solid #d9e6f2;
}
</style>
