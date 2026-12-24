<script setup>
import { computed } from 'vue'

const props = defineProps({
  page: { type: Number, default: 0 },
  totalPages: { type: Number, default: 0 },
})
const emit = defineEmits(['change'])

const visiblePages = computed(() => {
  const total = props.totalPages
  if (total <= 7) return Array.from({ length: total }, (_, index) => index)
  const start = Math.max(0, Math.min(props.page - 1, total - 5))
  return Array.from({ length: 5 }, (_, index) => start + index)
})

function go(page) {
  if (page >= 0 && page < props.totalPages && page !== props.page) emit('change', page)
}
</script>

<template>
  <nav v-if="totalPages > 1" class="pagination" aria-label="分页导航">
    <button type="button" class="page-btn" :disabled="page === 0" @click="go(page - 1)">← 上一页</button>
    <button
      v-for="item in visiblePages"
      :key="item"
      type="button"
      class="page-btn page-number"
      :class="{ active: item === page }"
      :aria-current="item === page ? 'page' : undefined"
      @click="go(item)"
    >{{ item + 1 }}</button>
    <span v-if="totalPages > 7" class="page-hint">共 {{ totalPages }} 页</span>
    <button type="button" class="page-btn" :disabled="page >= totalPages - 1" @click="go(page + 1)">下一页 →</button>
  </nav>
</template>
