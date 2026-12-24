<script setup>
import { onMounted, reactive, ref } from 'vue'
import { api } from '../../api'
import { notify } from '../../stores/toast'
import { formatDate, statusLabel } from '../../utils/format'
import AppPagination from '../../components/AppPagination.vue'

const keyword = ref('')
const appliedKeyword = ref('')
const status = ref('')
const page = ref(0)
const data = ref({ content: [], totalElements: 0, totalPages: 0 })
const loading = ref(true)
const error = ref('')
const busyId = ref(null)

async function load(targetPage = page.value) {
  loading.value = true
  error.value = ''
  try {
    const params = new URLSearchParams({ page: String(targetPage), size: '8' })
    if (appliedKeyword.value) params.set('keyword', appliedKeyword.value)
    if (status.value) params.set('status', status.value)
    data.value = await api(`/admin/articles?${params}`)
    page.value = data.value.number || 0
  } catch (err) {
    error.value = err.message
  } finally {
    loading.value = false
  }
}

function search() {
  appliedKeyword.value = keyword.value.trim()
  page.value = 0
  load(0)
}

function reset() {
  keyword.value = ''
  appliedKeyword.value = ''
  status.value = ''
  page.value = 0
  load(0)
}

async function removeArticle(article) {
  if (!window.confirm(`确定删除《${article.title}》吗？文章及其评论、标签关联将一并删除，且无法恢复。`)) return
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
onMounted(() => load(0))
</script>

<template>
  <div class="admin-list-page">
    <div class="admin-section-head"><div><h2>文章管理</h2><p>查看文章状态与数据，快速进入编辑或清理内容。</p></div><span class="count-badge">共 {{ data.totalElements }} 篇</span></div>
    <form class="admin-filter paper-card" @submit.prevent="search">
      <div class="admin-search"><span>⌕</span><input v-model="keyword" type="search" placeholder="搜索标题、摘要或作者…" aria-label="搜索文章" /></div>
      <select v-model="status" aria-label="文章状态" @change="load(0)">
        <option value="">全部状态</option><option value="PUBLISHED">已发布</option><option value="DRAFT">草稿</option>
      </select>
      <button type="submit" class="btn btn-primary btn-small">搜索</button>
      <button type="button" class="btn btn-ghost btn-small" @click="reset">重置</button>
    </form>
    <div v-if="error" class="alert alert-error">{{ error }} <button class="link-button" @click="load()">重试</button></div>
    <div class="paper-card admin-table-card">
      <div v-if="loading" class="admin-table-loading"><div v-for="n in 5" :key="n" class="skeleton" style="height: 42px"></div></div>
      <div v-else-if="!data.content.length" class="admin-empty-table">没有符合条件的文章。</div>
      <div v-else class="table-scroll">
        <table class="admin-table">
          <thead><tr><th>文章</th><th>作者 / 分类</th><th>状态</th><th>数据</th><th>最后更新</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="article in data.content" :key="article.id">
              <td><RouterLink :to="`/articles/${article.slug}`" class="table-title">{{ article.title }}</RouterLink><span v-if="article.featured" class="featured-star">✦ 精选</span></td>
              <td><span>{{ article.authorName }}</span><small class="table-sub">{{ article.categoryName || '未分类' }}</small></td>
              <td><span class="status-pill" :class="article.status === 'PUBLISHED' ? 'published' : 'draft'">{{ statusLabel(article.status) }}</span></td>
              <td class="table-stats"><span>◉ {{ article.viewCount }}</span><span>◌ {{ article.commentCount || 0 }}</span></td>
              <td class="table-date">{{ formatDate(article.updatedAt, true) }}</td>
              <td><div class="table-actions"><RouterLink :to="`/write/${article.slug}`" class="table-action">编辑</RouterLink><button type="button" class="table-action danger" :disabled="busyId === article.id" @click="removeArticle(article)">{{ busyId === article.id ? '…' : '删除' }}</button></div></td>
            </tr>
          </tbody>
        </table>
      </div>
      <AppPagination v-if="!loading && data.totalPages > 1" :page="page" :total-pages="data.totalPages" @change="load" />
    </div>
  </div>
</template>
