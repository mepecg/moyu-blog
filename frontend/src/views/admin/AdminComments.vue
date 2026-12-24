<script setup>
import { onMounted, ref } from 'vue'
import { api } from '../../api'
import { notify } from '../../stores/toast'
import { formatDate, initial, safeColor } from '../../utils/format'
import AppPagination from '../../components/AppPagination.vue'

const keyword = ref('')
const appliedKeyword = ref('')
const page = ref(0)
const data = ref({ content: [], totalElements: 0, totalPages: 0 })
const loading = ref(true)
const error = ref('')
const busyId = ref(null)

async function load(targetPage = page.value) {
  loading.value = true
  error.value = ''
  try {
    const params = new URLSearchParams({ page: String(targetPage), size: '10' })
    if (appliedKeyword.value) params.set('keyword', appliedKeyword.value)
    data.value = await api(`/admin/comments?${params}`)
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
  load(0)
}

async function removeComment(comment) {
  if (!window.confirm(`确定删除 ${comment.authorDisplayName || comment.authorUsername} 的这条评论吗？删除后无法恢复。`)) return
  busyId.value = comment.id
  try {
    await api(`/admin/comments/${comment.id}`, { method: 'DELETE' })
    notify('评论已删除。')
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
    <div class="admin-section-head"><div><h2>评论管理</h2><p>倾听读者的声音，也维护友善、有营养的交流空间。</p></div><span class="count-badge">共 {{ data.totalElements }} 条</span></div>
    <form class="admin-filter paper-card" @submit.prevent="search">
      <div class="admin-search"><span>⌕</span><input v-model="keyword" type="search" placeholder="搜索评论内容、作者或文章标题…" aria-label="搜索评论" /></div>
      <button type="submit" class="btn btn-primary btn-small">搜索</button>
      <button type="button" class="btn btn-ghost btn-small" @click="reset">重置</button>
    </form>
    <div v-if="error" class="alert alert-error">{{ error }} <button class="link-button" @click="load()">重试</button></div>
    <div class="paper-card admin-table-card">
      <div v-if="loading" class="admin-table-loading"><div v-for="n in 5" :key="n" class="skeleton" style="height: 54px"></div></div>
      <div v-else-if="!data.content.length" class="admin-empty-table">没有符合条件的评论。</div>
      <div v-else class="comment-admin-list">
        <article v-for="comment in data.content" :key="comment.id" class="comment-admin-row">
          <span class="comment-avatar" :style="{ background: safeColor(comment.authorUsername) }">{{ initial(comment.authorDisplayName || comment.authorUsername) }}</span>
          <div class="comment-admin-main">
            <p class="comment-admin-content">{{ comment.content }}</p>
            <div class="comment-admin-meta">
              <strong>{{ comment.authorDisplayName || comment.authorUsername }}</strong>
              <span>评论于</span>
              <RouterLink :to="`/articles/${comment.articleSlug}#comments`">《{{ comment.articleTitle }}》</RouterLink>
              <span>· {{ formatDate(comment.createdAt, true) }}</span>
            </div>
          </div>
          <button type="button" class="btn btn-danger-ghost btn-small" :disabled="busyId === comment.id" @click="removeComment(comment)">{{ busyId === comment.id ? '删除中…' : '删除评论' }}</button>
        </article>
        <AppPagination v-if="data.totalPages > 1" :page="page" :total-pages="data.totalPages" @change="load" />
      </div>
    </div>
  </div>
</template>
