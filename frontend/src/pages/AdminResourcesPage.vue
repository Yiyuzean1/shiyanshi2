<template>
  <div class="resource-page app-page">
    <div class="page-headline">
      <div>
        <h2 class="page-title">实验室与设备资源管理</h2>
        <p class="page-subtitle">统一维护实验室、设备与设备套组，支持学科资源精细化管理。</p>
      </div>
      <el-tag class="pastel-tag" effect="dark">资源治理面板</el-tag>
    </div>

    <section class="page-card">
      <el-tabs v-model="active" class="resource-tabs">
        <el-tab-pane label="实验室" name="lab">
          <div class="tab-grid">
            <InfoCard title="新增实验室" subtitle="建议填写规范名称与位置，便于课时占用查询。">
              <el-form :model="labForm" label-position="top">
                <el-form-item label="实验室名称">
                  <el-input v-model="labForm.name" placeholder="例如：信息工程实验室 A101…" />
                </el-form-item>
                <el-form-item label="位置">
                  <el-input v-model="labForm.location" placeholder="例如：第一教学楼 3 层…" />
                </el-form-item>
                <el-form-item label="容量">
                  <el-input-number v-model="labForm.capacity" :min="1" :max="300" style="width: 220px" />
                </el-form-item>
                <el-button type="primary" @click="saveLab">保存实验室</el-button>
              </el-form>
            </InfoCard>

            <InfoCard title="实验室列表" subtitle="按当前学科权限显示可管理实验室。">
              <template v-if="labs.length">
                <el-table :data="labs">
                  <el-table-column prop="id" label="ID" width="70" />
                  <el-table-column prop="name" label="名称" min-width="180" />
                  <el-table-column prop="location" label="位置" min-width="180" />
                  <el-table-column prop="capacity" label="容量" width="100" />
                  <el-table-column prop="subject" label="学科" min-width="120" />
                </el-table>
              </template>
              <EmptyState
                v-else
                icon="◇"
                title="暂无实验室数据"
                description="请先在左侧录入实验室基础信息。"
              />
            </InfoCard>
          </div>
        </el-tab-pane>

        <el-tab-pane label="设备" name="equipment">
          <div class="tab-grid">
            <InfoCard title="新增设备" subtitle="设备编码建议与资产编号一致，便于追踪。">
              <el-form :model="equipmentForm" label-position="top">
                <el-form-item label="设备名称">
                  <el-input v-model="equipmentForm.name" placeholder="例如：数字示波器…" />
                </el-form-item>
                <el-form-item label="设备编码">
                  <el-input v-model="equipmentForm.code" placeholder="例如：EQ-2026-001…" />
                </el-form-item>
                <el-form-item label="归属实验室">
                  <el-select v-model="equipmentForm.labId" placeholder="请选择实验室" style="width: 100%">
                    <el-option v-for="lab in labs" :key="lab.id" :label="lab.name" :value="lab.id" />
                  </el-select>
                </el-form-item>
                <el-form-item label="设备图片">
                  <div class="image-uploader">
                    <el-image
                      v-if="equipmentForm.imageUrl"
                      :src="resolveFileUrl(equipmentForm.imageUrl)"
                      fit="cover"
                      class="thumb"
                      :preview-src-list="[resolveFileUrl(equipmentForm.imageUrl)]"
                    />
                    <div v-else class="thumb thumb-empty">暂无图片</div>
                    <div class="uploader-actions">
                      <el-upload :show-file-list="false" :auto-upload="false" accept="image/*" :on-change="onEquipmentImageChange">
                        <el-button :loading="equipmentImageUploading">上传图片</el-button>
                      </el-upload>
                      <el-button v-if="equipmentForm.imageUrl" link type="danger" @click="equipmentForm.imageUrl = ''">清除</el-button>
                    </div>
                  </div>
                </el-form-item>
                <el-button type="primary" @click="saveEquipment">保存设备</el-button>
              </el-form>
            </InfoCard>

            <InfoCard title="设备列表" subtitle="可直接在列表中调整设备状态。">
              <template v-if="equipments.length">
                <el-table :data="equipments">
                  <el-table-column prop="id" label="ID" width="70" />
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
                  <el-table-column prop="name" label="名称" min-width="160" />
                  <el-table-column prop="code" label="编码" min-width="130" />
                  <el-table-column label="归属实验室" min-width="150">
                    <template #default="{ row }">
                      {{ labNameById(row.labId) }}
                    </template>
                  </el-table-column>
                  <el-table-column prop="status" label="状态" width="160">
                    <template #default="{ row }">
                      <el-select :model-value="row.status" size="small" @change="(v:string)=>updateEqStatus(row.id,v)" style="width: 130px">
                        <el-option label="可用" value="AVAILABLE" />
                        <el-option label="使用中" value="IN_USE" />
                        <el-option label="维修中" value="MAINTAINING" />
                        <el-option label="故障" value="BROKEN" />
                      </el-select>
                    </template>
                  </el-table-column>
                </el-table>
              </template>
              <EmptyState
                v-else
                icon="◎"
                title="暂无设备数据"
                description="请先录入设备并绑定实验室。"
              />
            </InfoCard>
          </div>
        </el-tab-pane>

        <el-tab-pane label="设备套组" name="set">
          <div class="tab-grid">
            <InfoCard title="新增设备套组" subtitle="用于支持“设备套组预约”场景。">
              <el-form :model="setForm" label-position="top">
                <el-form-item label="套组名称">
                  <el-input v-model="setForm.name" placeholder="例如：嵌入式开发套组…" />
                </el-form-item>
                <el-form-item label="归属实验室">
                  <el-select v-model="setForm.labId" style="width: 100%">
                    <el-option v-for="lab in labs" :key="lab.id" :label="lab.name" :value="lab.id" />
                  </el-select>
                </el-form-item>
                <el-form-item label="包含设备">
                  <el-select v-model="setForm.equipmentIds" multiple filterable style="width: 100%">
                    <el-option v-for="eq in equipments" :key="eq.id" :label="`${eq.name}(${eq.code})`" :value="eq.id" />
                  </el-select>
                </el-form-item>
                <el-form-item label="说明">
                  <el-input v-model="setForm.description" type="textarea" :rows="3" placeholder="请输入套组适用课程或用途…" />
                </el-form-item>
                <el-button type="primary" @click="saveSet">保存套组</el-button>
              </el-form>
            </InfoCard>

            <InfoCard title="设备套组列表" subtitle="展示套组规模与状态。">
              <template v-if="sets.length">
                <el-table :data="sets">
                  <el-table-column prop="id" label="ID" width="70" />
                  <el-table-column prop="name" label="套组名称" min-width="160" />
                  <el-table-column label="归属实验室" min-width="150">
                    <template #default="{ row }">
                      {{ labNameById(row.labId) }}
                    </template>
                  </el-table-column>
                  <el-table-column label="设备数" width="100">
                    <template #default="{ row }">{{ row.equipmentIds?.length || 0 }}</template>
                  </el-table-column>
                  <el-table-column prop="status" label="状态" width="120">
                    <template #default="{ row }">
                      <el-tag class="pastel-tag">{{ equipmentStatusText(row.status) }}</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="description" label="说明" min-width="200" />
                </el-table>
              </template>
              <EmptyState
                v-else
                icon="◍"
                title="暂无套组数据"
                description="请先创建一个设备套组，便于教师快速预约实验课程资源。"
              />
            </InfoCard>
          </div>
        </el-tab-pane>
      </el-tabs>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../api'
import type { Equipment, EquipmentSet, Lab } from '../types'
import InfoCard from '../components/ui/InfoCard.vue'
import EmptyState from '../components/ui/EmptyState.vue'
import { equipmentStatusText } from '../utils/enum-labels'
import { resolveFileUrl } from '../utils/file-url'

const active = ref('lab')
const labs = ref<Lab[]>([])
const equipments = ref<Equipment[]>([])
const sets = ref<EquipmentSet[]>([])
const equipmentImageUploading = ref(false)

const labForm = reactive<Partial<Lab>>({ name: '', location: '', capacity: 40, status: 'AVAILABLE' })
const equipmentForm = reactive<Partial<Equipment>>({
  name: '',
  code: '',
  labId: undefined,
  status: 'AVAILABLE',
  type: 'SINGLE',
  isSet: false,
  imageUrl: ''
})
const setForm = reactive<Partial<EquipmentSet>>({
  name: '',
  labId: undefined,
  status: 'AVAILABLE',
  description: '',
  equipmentIds: []
})

async function load() {
  labs.value = await api.labs()
  equipments.value = await api.equipments()
  sets.value = await api.equipmentSets()
}

async function saveLab() {
  try {
    await api.saveLab(labForm)
    ElMessage.success('实验室已保存')
    labForm.name = ''
    labForm.location = ''
    await load()
  } catch (e: any) {
    ElMessage.error(e.message || '保存失败')
  }
}

async function saveEquipment() {
  try {
    await api.saveEquipment(equipmentForm)
    ElMessage.success('设备已保存')
    equipmentForm.name = ''
    equipmentForm.code = ''
    equipmentForm.imageUrl = ''
    await load()
  } catch (e: any) {
    ElMessage.error(e.message || '保存失败')
  }
}

async function onEquipmentImageChange(uploadFile: any) {
  const raw = uploadFile.raw as File | undefined
  if (!raw) return
  equipmentImageUploading.value = true
  try {
    const result = await api.upload(raw)
    equipmentForm.imageUrl = result.url
    ElMessage.success('设备图片上传成功')
  } catch (e: any) {
    ElMessage.error(e.message || '图片上传失败')
  } finally {
    equipmentImageUploading.value = false
  }
}

async function updateEqStatus(id: number, status: string) {
  try {
    await api.updateEquipmentStatus(id, status)
    ElMessage.success('设备状态已更新')
    await load()
  } catch (e: any) {
    ElMessage.error(e.message || '更新失败')
  }
}

async function saveSet() {
  try {
    await api.saveEquipmentSet(setForm)
    ElMessage.success('设备套组已保存')
    setForm.name = ''
    setForm.labId = undefined
    setForm.equipmentIds = []
    setForm.description = ''
    await load()
  } catch (e: any) {
    ElMessage.error(e.message || '保存失败')
  }
}

function labNameById(labId?: number) {
  if (!labId) return '-'
  const lab = labs.value.find((x) => x.id === labId)
  return lab ? `${lab.name}（${lab.location}）` : `实验室#${labId}`
}

onMounted(load)
</script>

<style scoped>
.resource-page {
  display: grid;
  gap: 16px;
}

.resource-tabs {
  margin-top: 2px;
}

.tab-grid {
  display: grid;
  grid-template-columns: minmax(280px, 420px) 1fr;
  gap: 14px;
  align-items: start;
}

.image-uploader {
  display: flex;
  align-items: center;
  gap: 12px;
}

.uploader-actions {
  display: grid;
  gap: 6px;
}

.thumb {
  width: 72px;
  height: 72px;
  border-radius: 12px;
  border: 1px solid #d9e6f2;
}

.thumb-empty {
  display: grid;
  place-items: center;
  color: #7d90a2;
  font-size: 12px;
  background: #f5f9fc;
}

.table-thumb {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  border: 1px solid #d9e6f2;
}

@media (max-width: 1180px) {
  .tab-grid {
    grid-template-columns: 1fr;
  }
}
</style>
