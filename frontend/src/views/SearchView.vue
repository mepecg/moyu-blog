<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api, queryString } from '../api'
import { formatDate, initial } from '../utils/format'
import ArticleCard from '../components/ArticleCard.vue'
import AppPagination from '../components/AppPagination.vue'
import EmptyState from '../components/EmptyState.vue'

const route = useRoute()
const router = useRouter()
const keyword = ref('')
const submitted = ref('')
const page = ref(0)
const loading = ref(false)
const error = ref('')
const result = ref(null)
const categories = ref([])
const searched = computed(() => Boolean(submitted.value))
const totalPages = computed(() => Math.max(result.value?.articleTotalPages || 0, result.value?.commentTotalPages || 0))

function readQuery() {
  submitted.value = String(route.query.q || '').trim()
  keyword.value = submitted.value
  page.value = Math.max(0, Number.parseInt(route.query.page || '0', 10) || 0)
}

async function load() {
  if (!submitted.value) {
    result.value = null
    return
  }
  loading.value = true
  error.value = ''
  try {
    result.value = await api(`/search${queryString({ q: submitted.value, page: page.value, size: 4 })}`)
  } catch (err) {
    error.value = err.message
  } finally {
    loading.value = false
  }
}

function search(query = keyword.value) {
  const q = query.trim()
  if (!q) return
  router.push({ path: '/search', query: { q } })
}

function goPage(next) {
  router.push({ path: '/search', query: { q: submitted.value, ...(next ? { page: next } : {}) } })
  window.setTimeout(() => document.querySelector('.search-result-heading')?.scrollIntoView({ behavior: 'smooth', block: 'start' }), 80)
}

watch(() => route.query, () => {
  readQuery()
  load()
}, { immediate: true, deep: true })

onMounted(async () => {
  try {
    categories.value = await api('/categories')
  } catch {
    categories.value = []
  }
})
</script>

<template>
  <div>
    <section class="search-hero">
      <div class="container narrow-container">
        <p class="eyebrow centered"><span></span> FIND YOUR THOUGHTS <span></span></p>
        <h1>找一个词，<br />遇见一段<span class="ink-accent">思考</span>。</h1>
        <form class="search-big" role="search" @submit.prevent="search()">
          <span class="search-big-icon">⌕</span>
          <input v-model="keyword" type="search" maxlength="60" placeholder="搜索文章标题、摘要、正文或评论…" aria-label="搜索关键词" />
          <button type="submit" class="btn btn-primary btn-lg">搜索</button>
        </form>
        <div v-if="!searched && categories.length" class="search-suggest">
          <span>试试搜索：</span>
          <button v-for="cat in categories" :key="cat.id" type="button" @click="search(cat.name)">{{ cat.name }}</button>
          <button type="button" @click="search('Vue')">Vue</button>
          <button type="button" @click="search('Spring Boot')">Spring Boot</button>
        </div>
      </div>
    </section>

    <section class="container search-content">
      <div v-if="!searched" class="search-empty-prompt">
        <div class="prompt-orbit"></div>
        <h3>在墨屿，慢慢找</h3>
        <p>输入一个关键词，我们会同时翻找已发布文章的标题、摘要、正文，以及读者们的留言。</p>
      </div>
      <template v-else>
        <div class="search-result-heading">
          <p class="eyebrow"><span></span> SEARCH RESULT</p>
          <h2>关于「{{ submitted }}」的搜索结果</h2>
          <p v-if="result">找到 {{ result.totalArticles }} 篇文章，{{ result.totalComments }} 条相关留言。</p>
        </div>
        <div v-if="error" class="alert alert-error">{{ error }}</div>
        <div v-else-if="loading" class="article-grid">
          <div v-for="n in 4" :key="n" class="article-card skeleton-card">
            <div class="skeleton" style="height: 180px"></div>
            <div class="article-card-body"><div class="skeleton-line" style="width: 40%"></div><div class="skeleton-line" style="width: 88%; height: 24px"></div></div>
          </div>
        </div>
        <template v-else-if="result">
          <div class="result-section">
            <div class="result-section-title"><h3>文章</h3><span>{{ result.totalArticles }} 篇</span></div>
            <div v-if="result.articles?.length" class="article-grid">
              <ArticleCard v-for="article in result.articles" :key="article.id" :article="article" />
            </div>
            <EmptyState v-else title="文章里暂时没有这个词" text="换一个更短或更常用的关键词试试看。" />
          </div>
          <div class="result-section comment-results">
            <div class="result-section-title"><h3>留言里也提到了</h3><span>{{ result.totalComments }} 条</span></div>
            <div v-if="result.comments?.length" class="search-comment-list">
              <RouterLink
                v-for="comment in result.comments"
                :key="comment.id"
                :to="`/articles/${comment.articleSlug}#comments`"
                class="search-comment-card paper-card"
              >
                <span class="author-avatar soft">{{ initial(comment.authorDisplayName || comment.authorUsername) }}</span>
                <div>
                  <p>{{ comment.content }}</p>
                  <span>{{ comment.authorDisplayName || comment.authorUsername }} · {{ formatDate(comment.createdAt) }} · 来自《{{ comment.articleTitle }}》</span>
                </div>
                <span class="search-comment-arrow">→</span>
              </RouterLink>
            </div>
            <p v-else class="muted result-no-comment">留言中暂时没有找到相关内容。</p>
          </div>
          <AppPagination :page="page" :total-pages="totalPages" @change="goPage" />
        </template>
      </template>
    </section>
  </div>
</template>
