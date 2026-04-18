<template>
  <div class="reservation-page app-page">
    <div class="page-headline">
      <div>
        <h2 class="page-title">预约创建</h2>
        <p class="page-subtitle">按照学校十二课时选择时间段。学生仅预约设备，教师可预约实验室或设备资源。</p>
      </div>
      <el-tag class="pastel-tag" effect="dark">{{ reservationTypeLabel }}</el-tag>
    </div>

    <div class="reserve-grid">
      <InfoCard title="预约申请" subtitle="按课时选择，系统会自动进行冲突预检。">
        <div class="period-board" role="group" aria-label="课时预览">
          <button
            v-for="p in periods"
            :key="p.value"
            type="button"
            class="period-cell"
            :class="{
              selected: p.value === form.startSlot,
              inrange: p.value >= form.startSlot && p.value < form.endSlot,
              disabled: p.value === 12
            }"
            @click="selectStartSlot(p.value)"
          >
            <span class="idx">第{{ p.value }}节</span>
            <span class="time">{{ p.label }}</span>
          </button>
        </div>

        <div class="selected-range">
          当前选择：{{ periodRangeLabel }}
        </div>

        <el-form :model="form" label-width="105" class="reserve-form">
          <el-form-item label="预约类型">
            <el-radio-group v-model="form.reservationType">
              <el-radio v-if="canReserveLab" label="LAB">实验室</el-radio>
              <el-radio label="EQUIPMENT">设备单台</el-radio>
              <el-radio label="EQUIPMENT_SET">设备套组</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="日期">
            <el-date-picker v-model="form.reservationDate" type="date" style="width: 240px" value-format="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item label="开始课时">
            <el-select v-model="form.startSlot" style="width: 250px">
              <el-option v-for="p in startSlotOptions" :key="p.value" :label="`第${p.value}节 (${p.label})`" :value="p.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="结束课时">
            <el-select v-model="form.endSlot" style="width: 250px">
              <el-option v-for="s in endSlotOptions" :key="s" :label="`第${s}节结束`" :value="s" />
            </el-select>
          </el-form-item>

          <el-form-item label="设备" v-if="form.reservationType === 'EQUIPMENT'">
            <el-select v-model="form.equipmentIds" multiple filterable style="width: min(100%, 580px)">
              <el-option v-for="eq in equipments" :key="eq.id" :label="`${eq.name} [${eq.code}]`" :value="eq.id" />
            </el-select>
          </el-form-item>

          <el-form-item label="设备套组" v-if="form.reservationType === 'EQUIPMENT_SET'">
            <el-select v-model="form.equipmentSetId" style="width: min(100%, 420px)">
              <el-option v-for="set in equipmentSets" :key="set.id" :label="`${set.name}（${set.subject || '未分学科'}）`" :value="set.id" />
            </el-select>
          </el-form-item>

          <el-form-item label="用途说明">
            <el-input v-model="form.reason" type="textarea" :rows="3" placeholder="请输入预约用途说明…" />
          </el-form-item>
        </el-form>

        <div class="action-row">
          <el-button v-if="form.reservationType === 'LAB'" @click="loadAvailability">查看实验室占用</el-button>
          <el-button @click="checkConflict">冲突预检</el-button>
          <el-button type="primary" @click="submit">提交预约</el-button>
        </div>
        <el-alert
          v-if="conflictMsg"
          :type="hasConflict ? 'error' : 'success'"
          class="result-alert"
          :closable="false"
          :title="conflictMsg"
        />
      </InfoCard>

      <InfoCard title="实验室占用看板" subtitle="教师预约实验室无需审核，选空闲实验室后可直接提交。">
        <template v-if="form.reservationType !== 'LAB'">
          <EmptyState
            icon="◌"
            title="当前为设备预约"
            description="切换预约类型为“实验室”后，可查看指定课时的占用看板。"
          />
        </template>
        <template v-else>
          <el-alert type="info" :closable="false" class="tips">
            可先点击“查看实验室占用”刷新状态，再选择空闲实验室。
          </el-alert>
          <el-table :data="labAvailability" height="420">
            <el-table-column prop="labName" label="实验室" min-width="180" />
            <el-table-column prop="subject" label="学科" width="140" />
            <el-table-column prop="location" label="位置" width="140" />
            <el-table-column label="状态" width="120">
              <template #default="{ row }">
                <el-tag :type="row.occupied ? 'danger' : 'success'">{{ row.occupied ? '已占用' : '空闲' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="占用人" width="120">
              <template #default="{ row }">{{ row.reserverName || '-' }}</template>
            </el-table-column>
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button link type="primary" :disabled="row.occupied" @click="selectLab(row.labId)">选择</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="selected-lab" v-if="form.labId">已选择实验室：{{ selectedLabText }}</div>
          <EmptyState
            v-if="!labAvailability.length"
            icon="□"
            title="尚未查询占用"
            description="请选择日期与课时后点击“查看实验室占用”。"
          />
        </template>
      </InfoCard>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../api'
import type { Equipment, EquipmentSet, LabAvailability } from '../types'
import { useAuthStore } from '../stores/auth'
import InfoCard from '../components/ui/InfoCard.vue'
import EmptyState from '../components/ui/EmptyState.vue'

const auth = useAuthStore()
const canReserveLab = computed(() => auth.role !== 'STUDENT')
const periods = [
  { value: 1, label: '08:00-08:45' },
  { value: 2, label: '08:55-09:40' },
  { value: 3, label: '10:05-10:50' },
  { value: 4, label: '11:00-11:45' },
  { value: 5, label: '13:20-14:05' },
  { value: 6, label: '14:10-14:55' },
  { value: 7, label: '15:15-16:00' },
  { value: 8, label: '16:05-16:50' },
  { value: 9, label: '18:00-18:45' },
  { value: 10, label: '18:55-19:40' },
  { value: 11, label: '19:50-20:35' },
  { value: 12, label: '20:40-21:25' }
]

const equipments = ref<Equipment[]>([])
const equipmentSets = ref<EquipmentSet[]>([])
const labAvailability = ref<LabAvailability[]>([])
const conflictMsg = ref('')
const hasConflict = ref(false)

const form = reactive({
  reservationType: canReserveLab.value ? 'LAB' : 'EQUIPMENT',
  reservationDate: '',
  startSlot: 1,
  endSlot: 2,
  labId: undefined as number | undefined,
  equipmentSetId: undefined as number | undefined,
  equipmentIds: [] as number[],
  reason: ''
})

const reservationTypeLabel = computed(() => {
  if (form.reservationType === 'LAB') return '实验室预约'
  if (form.reservationType === 'EQUIPMENT') return '设备单台预约'
  return '设备套组预约'
})
const selectedLabText = computed(() => {
  if (!form.labId) return '-'
  const selected = labAvailability.value.find((x) => x.labId === form.labId)
  if (!selected) return `实验室#${form.labId}`
  return `${selected.labName}（${selected.location}）`
})
const startSlotOptions = computed(() => periods.slice(0, periods.length - 1))
const endSlotOptions = computed(() => {
  const values: number[] = []
  for (let i = form.startSlot + 1; i <= 12; i++) values.push(i)
  return values
})
const periodRangeLabel = computed(() => `第 ${form.startSlot} 节（${periods[form.startSlot - 1]?.label}）至第 ${form.endSlot} 节结束（${periods[form.endSlot - 1]?.label}）`)

watch(
  () => form.startSlot,
  (v) => {
    if (form.endSlot <= v) form.endSlot = Math.min(12, v + 1)
  }
)
watch(
  () => form.reservationType,
  (type) => {
    hasConflict.value = false
    conflictMsg.value = ''
    if (type !== 'LAB') form.labId = undefined
    if (type !== 'EQUIPMENT') form.equipmentIds = []
    if (type !== 'EQUIPMENT_SET') form.equipmentSetId = undefined
  }
)

const payload = computed(() => ({
  reservationType: form.reservationType,
  reservationDate: form.reservationDate,
  startSlot: form.startSlot,
  endSlot: form.endSlot,
  labId: form.reservationType === 'LAB' ? form.labId : undefined,
  equipmentSetId: form.reservationType === 'EQUIPMENT_SET' ? form.equipmentSetId : undefined,
  equipmentIds: form.reservationType === 'EQUIPMENT' ? form.equipmentIds : [],
  reason: form.reason
}))

function selectLab(labId: number) {
  form.labId = labId
  ElMessage.success('已选择空闲实验室')
}
function selectStartSlot(slot: number) {
  if (slot === 12) return
  form.startSlot = slot
}

async function loadAvailability() {
  if (!form.reservationDate) {
    ElMessage.warning('请先选择日期')
    return
  }
  try {
    labAvailability.value = await api.labAvailability({
      date: form.reservationDate,
      startSlot: form.startSlot,
      endSlot: form.endSlot
    })
  } catch (e: any) {
    ElMessage.error(e.message || '查询占用失败')
  }
}

async function checkConflict() {
  try {
    const result = await api.checkReservationConflict(payload.value)
    hasConflict.value = !!result.conflict
    conflictMsg.value = result.message
    if (result.conflict) ElMessage.warning('存在冲突，请调整预约时段或资源')
    else ElMessage.success('当前可预约')
  } catch (e: any) {
    ElMessage.error(e.message || '预检失败')
  }
}

async function submit() {
  try {
    if (form.reservationType === 'LAB' && !form.labId) {
      ElMessage.warning('请先从右侧空闲实验室列表中选择实验室')
      return
    }
    const result = await api.checkReservationConflict(payload.value)
    hasConflict.value = !!result.conflict
    conflictMsg.value = result.message
    if (result.conflict) {
      ElMessage.error(result.message)
      return
    }
    await api.createReservation(payload.value)
    ElMessage.success('预约创建成功')
  } catch (e: any) {
    ElMessage.error(e.message || '预约失败')
  }
}

onMounted(async () => {
  equipments.value = await api.equipments()
  equipmentSets.value = await api.equipmentSets()
})
</script>

<style scoped>
.reservation-page {
  display: grid;
  gap: 16px;
}

.reserve-grid {
  display: grid;
  grid-template-columns: 1.2fr 1fr;
  gap: 16px;
}

.period-board {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
}

.period-cell {
  appearance: none;
  border: 1px solid #dae8f4;
  border-radius: 12px;
  background: #f8fbff;
  text-align: left;
  padding: 10px 12px;
  cursor: pointer;
  display: grid;
  gap: 4px;
  transition:
    border-color 0.2s ease,
    transform 0.2s ease,
    box-shadow 0.2s ease,
    background-color 0.2s ease;
}

.period-cell:hover {
  transform: translateY(-1px);
  border-color: #9fc6e0;
  box-shadow: 0 8px 18px rgba(49, 90, 131, 0.1);
}

.period-cell.selected {
  border-color: #68a8cf;
  background: linear-gradient(130deg, #e9f5ff, #edf8f4);
}

.period-cell.inrange {
  background: linear-gradient(130deg, #f1f8ff, #f1faf6);
}

.period-cell.disabled {
  cursor: not-allowed;
  opacity: 0.66;
}

.idx {
  font-size: 13px;
  color: #234158;
  font-weight: 600;
}

.time {
  font-size: 12px;
  color: #6b8599;
}

.selected-range {
  margin: 12px 0 10px;
  padding: 10px 12px;
  border: 1px solid #d6e8f4;
  border-radius: 12px;
  background: #f3f9fe;
  color: #345871;
  font-size: 13px;
}

.reserve-form {
  margin-top: 8px;
}

.result-alert {
  margin-top: 14px;
}

.tips {
  margin-bottom: 10px;
}

.selected-lab {
  margin-top: 10px;
  font-weight: 600;
  color: #2c5f77;
}

@media (max-width: 1080px) {
  .reserve-grid {
    grid-template-columns: 1fr;
  }

  .period-board {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>
