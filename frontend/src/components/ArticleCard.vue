<script setup>
import { computed, ref } from 'vue'
import { formatDate, safeColor } from '../utils/format'

const props = defineProps({
  article: { type: Object, required: true },
  featured: { type: Boolean, default: false },
})

const brokenImage = ref(false)
const color = computed(() => safeColor(props.article.categoryColor))
const hasImage = computed(() => Boolean(props.article.coverImage) && !brokenImage.value)
const date = computed(() => props.article.publishedAt || props.article.createdAt)
const coverStyle = computed(() => ({
  '--cover-color': color.value,
  backgroundImage: hasImage.value ? undefined : `linear-gradient(135deg, ${color.value} 0%, #163d3b 125%)`,
}))
</script>

<template>
  <article class="article-card" :class="{ 'is-featured': featured }">
    <RouterLink :to="`/articles/${article.slug}`" class="article-cover" :style="coverStyle" :aria-label="article.title">
      <img
        v-if="hasImage"
        :src="article.coverImage"
        :alt="article.title"
        loading="lazy"
        @error="brokenImage = true"
      />
      <template v-else>
        <span class="cover-orbit orbit-one"></span>
        <span class="cover-orbit orbit-two"></span>
        <span class="cover-monogram">{{ (article.categoryName || '墨').slice(0, 1) }}</span>
      </template>
      <span v-if="article.featured" class="cover-star">✦ 编辑精选</span>
    </RouterLink>
    <div class="article-card-body">
      <div class="article-meta-row">
        <RouterLink
          v-if="article.categorySlug"
          class="category-pill"
          :style="{ '--pill-color': color }"
          :to="{ path: '/articles', query: { category: article.categorySlug } }"
        >{{ article.categoryName }}</RouterLink>
        <span class="dot-separator">·</span>
        <span>{{ formatDate(date) }}</span>
        <span class="dot-separator">·</span>
        <span>{{ article.readingTime }} 分钟</span>
      </div>
      <h3 class="article-card-title">
        <RouterLink :to="`/articles/${article.slug}`">{{ article.title }}</RouterLink>
      </h3>
      <p class="article-card-summary">{{ article.summary || '打开这篇文章，读一读作者的新思考。' }}</p>
      <div class="article-card-footer">
        <span class="author-inline">
          <span class="mini-avatar">{{ (article.authorName || '墨').slice(0, 1) }}</span>
          {{ article.authorName }}
        </span>
        <span class="article-card-stats">
          <span title="阅读量">◉ {{ article.viewCount }}</span>
          <span title="评论数">✎ {{ article.commentCount }}</span>
        </span>
      </div>
    </div>
  </article>
</template>
