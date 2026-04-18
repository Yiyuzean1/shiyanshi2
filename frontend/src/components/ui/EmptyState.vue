<template>
  <div class="empty-state-block" role="status" aria-live="polite">
    <div class="icon" aria-hidden="true">{{ icon }}</div>
    <h4 class="title">{{ title }}</h4>
    <p class="desc">{{ description }}</p>
    <div class="action">
      <slot />
    </div>
  </div>
</template>

<script setup lang="ts">
withDefaults(defineProps<{
  icon?: string
  title: string
  description: string
}>(), {
  icon: '◎'
})
</script>

<style scoped>
.empty-state-block {
  text-align: center;
  border: 1px dashed #ccdceb;
  border-radius: 14px;
  background: linear-gradient(180deg, #fcfeff, #f6fafe);
  padding: 34px 18px;
}

.icon {
  font-size: 28px;
  color: #5f89a5;
}

.title {
  margin: 10px 0 0;
  color: #20415a;
  font-size: 17px;
}

.desc {
  margin: 8px auto 0;
  max-width: 460px;
  color: #668299;
  line-height: 1.7;
  font-size: 13px;
}

.action {
  margin-top: 14px;
}
</style>
