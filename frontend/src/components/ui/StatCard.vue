<template>
  <article class="stat-card" :class="`tone-${tone}`">
    <header class="title-row">
      <div class="title">{{ title }}</div>
      <slot name="badge" />
    </header>
    <div class="value">{{ value }}</div>
    <div class="meta">
      <span class="trend">{{ trend }}</span>
      <span>{{ note }}</span>
    </div>
  </article>
</template>

<script setup lang="ts">
withDefaults(defineProps<{
  title: string
  value: string | number
  trend?: string
  note?: string
  tone?: 'blue' | 'green' | 'gold' | 'red'
}>(), {
  trend: '',
  note: '',
  tone: 'blue'
})
</script>

<style scoped>
.stat-card {
  padding: 18px;
  border-radius: 16px;
  border: 1px solid #dfebf4;
  background: linear-gradient(180deg, #fff, #f9fcff);
  box-shadow: 0 10px 24px rgba(34, 67, 102, 0.08);
  min-height: 132px;
  transition:
    transform 0.2s ease,
    box-shadow 0.2s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 16px 30px rgba(34, 67, 102, 0.12);
}

.title-row {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  align-items: center;
}

.title {
  font-size: 13px;
  color: #5c7488;
  font-weight: 600;
}

.value {
  margin-top: 8px;
  font-size: clamp(26px, 2.3vw, 32px);
  color: #173348;
  font-weight: 700;
  line-height: 1.2;
  font-variant-numeric: tabular-nums;
}

.meta {
  margin-top: 10px;
  font-size: 12px;
  color: #648097;
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.trend {
  font-weight: 600;
}

.tone-blue {
  background: linear-gradient(160deg, #ffffff, #f2f8ff);
}

.tone-green {
  background: linear-gradient(160deg, #ffffff, #effaf6);
}

.tone-gold {
  background: linear-gradient(160deg, #ffffff, #fff8ee);
}

.tone-red {
  background: linear-gradient(160deg, #ffffff, #fff1f2);
}
</style>
