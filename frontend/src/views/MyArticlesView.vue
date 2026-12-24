<script setup>
import { onMounted, ref, watch } from 'vue'
import { api } from '../api'
import { notify } from '../stores/toast'
import { formatDate, statusLabel } from '../utils/format'
import AppPagination from '../components/AppPagination.vue'

const tabs = [
  { value: 'ALL', label: '全部文章' },
  { value: 'PUBLISHED', label: '已发布' },
  { value: 'DRAFT', label: '草稿箱' },
]
const activeStatus = ref('ALL')
const page = ref(0)
const data = ref({ content: [], totalElements: 0, totalPages: 0, number: 0 })
const counts = ref({})
const loading = ref(true)
const error = ref('')
const busyId = ref(null)

async function load(preferredPage = page.value) {
  loading.value = true
  error.value = ''
  try {
    const params = new URLSearchParams({ page: String(preferredPage), size: '8' })
    if (activeStatus.value !== 'ALL') params.set('status', activeStatus.value)
    data.value = await api(`/me/articles?${params}`)
    page.value = data.value.number || 0
    if (activeStatus.value === 'ALL') {
      const [published, drafts] = await Promise.all([
        api('/me/articles?status=PUBLISHED&page=0&size=1'),
        api('/me/articles?status=DRAFT&page=0&size=1'),
      ])
      counts.value = { ALL: data.value.totalElements, PUBLISHED: published.totalElements, DRAFT: drafts.totalElements }
    }
  } catch (err) {
    error.value = err.message
  } finally {
    loading.value = false
  }
}

function switchStatus(status) {
  if (activeStatus.value === status) return
  activeStatus.value = status
  page.value = 0
  load(0)
}

async function removeArticle(article) {
  if (!window.confirm(`确定删除《${article.title}》吗？文章及其评论、标签关联会一并删除，无法恢复。`)) return
  busyId.value = article.id
  try {
    await api(`/articles/${article.id}`, { method: 'DELETE' })
    notify('文章已删除。')
    if (data.value.content.length === 1 && page.value > 0) page.value -= 1
    await load()
  } catch (err) {
    notify(err.message, 'error')
  } finally {
    busyId.value = null
  }
}

watch(activeStatus, () => {})
onMounted(() => load(0))
</script>

<template>
  <div class="container my-articles-page">
    <div class="page-heading split-heading">
      <div>
        <p class="eyebrow"><span></span> YOUR WRITING DESK</p>
        <h1>我的文章</h1>
        <p>回看每一次落笔，也管理仍在生长的草稿。</p>
      </div>
      <RouterLink to="/write" class="btn btn-primary">＋ 写新文章</RouterLink>
    </div>

    <div class="status-tabs" role="tablist" aria-label="文章状态">
      <button v-for="tab in tabs" :key="tab.value" type="button" :class="{ active: activeStatus === tab.value }" @click="switchStatus(tab.value)">
        {{ tab.label }} <span v-if="counts[tab.value] !== undefined">{{ counts[tab.value] }}</span>
      </button>
    </div>

    <div v-if="error" class="alert alert-error">{{ error }} <button class="link-button" @click="load()">重试</button></div>
    <div v-if="loading" class="paper-card articles-loading"><div v-for="n in 4" :key="n" class="skeleton article-skeleton"></div></div>
    <div v-else-if="!data.content.length" class="empty-state paper-card">
      <span class="empty-glyph">✎</span>
      <h3>{{ activeStatus === 'DRAFT' ? '草稿箱还是空的' : activeStatus === 'PUBLISHED' ? '还没有发布过文章' : '还没有文章' }}</h3>
      <p>{{ activeStatus === 'DRAFT' ? '有未成形的灵感？先存为草稿，慢慢写。' : '把最近的一个想法写下来，就是很好的开始。' }}</p>
      <RouterLink to="/write" class="btn btn-primary">开始写第一篇</RouterLink>
    </div>
    <div v-else class="my-article-list">
      <article v-for="article in data.content" :key="article.id" class="paper-card my-article-card">
        <div class="my-article-main">
          <div class="my-article-topline">
            <span class="status-pill" :class="article.status === 'PUBLISHED' ? 'published' : 'draft'">{{ statusLabel(article.status) }}</span>
            <span v-if="article.featured" class="featured-star">✦ 精选</span>
            <span v-if="article.categoryName" class="my-article-category">{{ article.categoryName }}</span>
          </div>
          <RouterLink :to="`/articles/${article.slug}`" class="my-article-title"><h2>{{ article.title }}</h2></RouterLink>
          <p class="my-article-summary">{{ article.summary || '暂无摘要' }}</p>
          <div class="my-article-meta">
            <span>最后更新 {{ formatDate(article.updatedAt, true) }}</span>
            <span>· 约 {{ article.readingTime || 1 }} 分钟阅读</span>
            <span>· {{ article.viewCount || 0 }} 次阅读</span>
            <span v-if="article.commentCount">· {{ article.commentCount }} 条评论</span>
          </div>
          <div v-if="article.tags?.length" class="my-article-tags">
            <span v-for="tag in article.tags" :key="tag.id"># {{ tag.name }}</span>
          </div>
        </div>
        <div class="my-article-actions">
          <RouterLink :to="`/write/${article.slug}`" class="btn btn-outline btn-small">编辑</RouterLink>
          <RouterLink :to="`/articles/${article.slug}`" class="btn btn-ghost btn-small">查看</RouterLink>
          <button type="button" class="btn btn-danger-ghost btn-small" :disabled="busyId === article.id" @click="removeArticle(article)">{{ busyId === article.id ? '删除中…' : '删除' }}</button>
        </div>
      </article>
      <AppPagination :page="page" :total-pages="data.totalPages" @change="load" />
    </div>
  </div>
</template>
