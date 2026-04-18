<template>
  <div class="dashboard-page app-page">
    <div class="page-headline">
      <div>
        <h2 class="page-title">数据统计与可视化</h2>
        <p class="page-subtitle">关注预约趋势、设备利用率、异常波动与审核效率，支持教务与实验室资源决策。</p>
      </div>
      <el-tag class="pastel-tag" effect="dark">近 7 日核心指标</el-tag>
    </div>

    <div class="stat-grid">
      <StatCard title="近 7 天预约总数" :value="intFormatter.format(sum(stats.reservationCounts))" :trend="trendCount(stats.reservationCounts)" note="覆盖设备与实验室预约" tone="blue" />
      <StatCard title="平均设备使用率" :value="`${numFormatter.format(avg(stats.equipmentUsageRates))}%`" :trend="trendRate(stats.equipmentUsageRates)" note="越高说明资源利用越充分" tone="green" />
      <StatCard title="异常事件总量" :value="intFormatter.format(sum(stats.exceptionCounts))" :trend="trendCount(stats.exceptionCounts)" note="含冲突与报修等异常" tone="gold" />
      <StatCard title="平均审核时长" :value="`${numFormatter.format(avg(stats.approvalAvgHours))}h`" :trend="trendHour(stats.approvalAvgHours)" note="越短表示流程效率越高" tone="red" />
    </div>

    <div class="charts">
      <InfoCard title="预约趋势" subtitle="每日预约申请量（单）">
        <div ref="chart1" class="chart"></div>
      </InfoCard>
      <InfoCard title="设备使用率" subtitle="每日平均使用率（%）">
        <div ref="chart2" class="chart"></div>
      </InfoCard>
      <InfoCard title="异常数量" subtitle="冲突、报修与异常处理事件">
        <div ref="chart3" class="chart"></div>
      </InfoCard>
      <InfoCard title="审核效率" subtitle="预约完成审核平均耗时（小时）">
        <div ref="chart4" class="chart"></div>
      </InfoCard>
    </div>
  </div>
</template>

<script setup lang="ts">
import { nextTick, onMounted, onUnmounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { api } from '../api'
import type { DashboardStats } from '../types'
import StatCard from '../components/ui/StatCard.vue'
import InfoCard from '../components/ui/InfoCard.vue'

const stats = reactive<DashboardStats>({
  dates: [],
  reservationCounts: [],
  equipmentUsageRates: [],
  exceptionCounts: [],
  approvalAvgHours: []
})
const chart1 = ref<HTMLElement>()
const chart2 = ref<HTMLElement>()
const chart3 = ref<HTMLElement>()
const chart4 = ref<HTMLElement>()
const chartInstances: echarts.ECharts[] = []
const intFormatter = new Intl.NumberFormat('zh-CN', { maximumFractionDigits: 0 })
const numFormatter = new Intl.NumberFormat('zh-CN', { maximumFractionDigits: 1 })

function sum(arr: number[]) {
  return arr.reduce((a, b) => a + b, 0)
}
function avg(arr: number[]) {
  return arr.length ? sum(arr) / arr.length : 0
}
function trendCount(arr: number[]) {
  if (arr.length < 2) return '暂无趋势'
  const diff = arr[arr.length - 1] - arr[arr.length - 2]
  if (diff === 0) return '较昨日持平'
  return diff > 0 ? `较昨日 +${intFormatter.format(diff)}` : `较昨日 ${intFormatter.format(diff)}`
}
function trendRate(arr: number[]) {
  if (arr.length < 2) return '暂无趋势'
  const diff = arr[arr.length - 1] - arr[arr.length - 2]
  if (Math.abs(diff) < 0.01) return '较昨日持平'
  const text = numFormatter.format(Math.abs(diff))
  return diff > 0 ? `较昨日 +${text}%` : `较昨日 -${text}%`
}
function trendHour(arr: number[]) {
  if (arr.length < 2) return '暂无趋势'
  const diff = arr[arr.length - 1] - arr[arr.length - 2]
  if (Math.abs(diff) < 0.01) return '较昨日持平'
  const text = numFormatter.format(Math.abs(diff))
  return diff > 0 ? `较昨日 +${text}h` : `较昨日 -${text}h`
}

function buildBar(
  el: HTMLElement | undefined,
  data: number[],
  colors: [string, string],
  unit = ''
) {
  if (!el) return
  const [startColor, endColor] = colors
  const ins = echarts.init(el)
  chartInstances.push(ins)
  ins.setOption({
    animationDuration: 700,
    animationEasing: 'cubicOut',
    tooltip: { trigger: 'axis', valueFormatter: (value: number) => `${numFormatter.format(value)}${unit}` },
    grid: { left: 42, right: 18, top: 26, bottom: 32 },
    xAxis: {
      type: 'category',
      data: stats.dates,
      axisLine: { lineStyle: { color: '#c7d9e8' } },
      axisLabel: { color: '#5b7891' }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      splitLine: { lineStyle: { color: '#e5eef5' } },
      axisLabel: { color: '#5b7891' }
    },
    series: [{
      type: 'bar',
      data,
      barWidth: 16,
      itemStyle: {
        borderRadius: [10, 10, 0, 0],
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: startColor },
          { offset: 1, color: endColor }
        ])
      }
    }]
  })
}

function disposeCharts() {
  chartInstances.forEach((ins) => ins.dispose())
  chartInstances.length = 0
}

function renderCharts() {
  disposeCharts()
  buildBar(chart1.value, stats.reservationCounts, ['#5fa8d6', '#b8dbf2'])
  buildBar(chart2.value, stats.equipmentUsageRates, ['#57b89c', '#bcead9'], '%')
  buildBar(chart3.value, stats.exceptionCounts, ['#d39d63', '#f4d8b5'])
  buildBar(chart4.value, stats.approvalAvgHours, ['#bb7587', '#f0c8d2'], 'h')
}

async function load() {
  try {
    Object.assign(stats, await api.dashboard())
    await nextTick()
    renderCharts()
  } catch (e: any) {
    ElMessage.error(e.message || '加载统计数据失败')
  }
}

function onResize() {
  chartInstances.forEach((ins) => ins.resize())
}

onMounted(() => {
  load()
  window.addEventListener('resize', onResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', onResize)
  disposeCharts()
})
</script>

<style scoped>
.dashboard-page {
  display: grid;
  gap: 16px;
}

.charts {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.chart {
  height: 290px;
}

@media (max-width: 1100px) {
  .charts {
    grid-template-columns: 1fr;
  }
}
</style>
