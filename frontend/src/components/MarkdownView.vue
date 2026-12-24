<script setup>
import { computed } from 'vue'
import { marked } from 'marked'
import DOMPurify from 'dompurify'

const props = defineProps({
  source: { type: String, default: '' },
  compact: { type: Boolean, default: false },
})

marked.setOptions({ gfm: true, breaks: true })

const html = computed(() => {
  if (!props.source?.trim()) return '<p class="muted">这里还没有内容。</p>'
  const rendered = marked.parse(props.source)
  return DOMPurify.sanitize(rendered, {
    USE_PROFILES: { html: true },
    ADD_ATTR: ['target', 'rel'],
  })
})
</script>

<template>
  <div class="markdown-body" :class="{ compact }" v-html="html"></div>
</template>
