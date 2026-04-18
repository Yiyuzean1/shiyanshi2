<template>
  <section class="page-card info-card">
    <header class="head">
      <div class="meta">
        <h4 class="title">{{ title }}</h4>
        <p v-if="subtitle" class="subtitle">{{ subtitle }}</p>
      </div>
      <div class="action">
        <slot name="action" />
      </div>
    </header>
    <div class="body">
      <slot />
    </div>
  </section>
</template>

<script setup lang="ts">
defineProps<{
  title: string
  subtitle?: string
}>()
</script>

<style scoped>
.info-card {
  padding: 20px;
}

.head {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: flex-start;
  margin-bottom: 14px;
}

.meta {
  min-width: 0;
}

.title {
  margin: 0;
  font-size: 18px;
  color: #19354b;
  line-height: 1.3;
}

.subtitle {
  margin: 6px 0 0;
  color: #628098;
  font-size: 13px;
  line-height: 1.6;
}

.action {
  flex: none;
}

.body {
  min-width: 0;
}
</style>
