<script setup>
defineProps({
  title: { type: String, default: '这里还是一片安静的海。' },
  text: { type: String, default: '暂时没有找到内容，换个条件再试试。' },
  actionLabel: { type: String, default: '' },
  actionTo: { type: [String, Object], default: '' },
})
</script>

<template>
  <div class="empty-state">
    <span class="empty-glyph">◌</span>
    <h3>{{ title }}</h3>
    <p>{{ text }}</p>
    <RouterLink v-if="actionLabel && actionTo" :to="actionTo" class="btn btn-primary btn-sm">{{ actionLabel }}</RouterLink>
    <slot />
  </div>
</template>
