<script setup>
import { onMounted, ref } from 'vue'
import { api } from '../../api'
import { formatDate, statusLabel } from '../../utils/format'

const overview = ref(null)
const loading = ref(true)
const error = ref('')

const cards = [
  { key: 'publishedCount', label: '已发布文章', note: (d) => `另有 ${d.draftCount} 篇草稿`, glyph: '✎', tone: 'green' },
  { key: 'commentCount', label: '读者评论', note: () => '每一次认真交流', glyph: '◌', tone: 'coral' },
  { key: 'userCount', label: ' registered 读者', labelText: '注册用户', note: (d) => `${d.userCount} 位同行者`, glyph: '♙', tone: 'gold' },
  { key: 'totalViews', label: '累计阅读', note: (d) => `${d.categoryCount} 个分类 · ${d.tagCount} 个标签`, glyph: '◉', tone: 'blue' },
]

async function load() {
  loading.value = true
  error.value = ''
  try {
    overview.value = await api('/admin/overview')
  } catch (err) {
    error.value = err.message
  } finally {
    loading.value = false
  }
}
onMounted(load)
</script>

<template>
  <div class="admin-overview">
    <div class="admin-section-head"><div><h2>今天，墨屿怎么样？</h2><p>一眼了解内容、读者与交流的最新情况。</p></div><button class="btn btn-ghost btn-small" type="button" @click="load">↻ 刷新</button></div>
    <div v-if="error" class="alert alert-error">{{ error }} <button class="link-button" @click="load">重试</button></div>
    <div v-if="loading" class="stat-grid"><div v-for="n in 4" :key="n" class="paper-card skeleton" style="height: 150px"></div></div>
    <template v-else-if="overview">
      <div class="stat-grid">
        <div v-for="card in cards" :key="card.labelText || card.label" class="paper-card stat-card" :class="`tone-${card.tone}`">
          <div class="stat-glyph">{{ card.glyph }}</div>
          <div><span class="stat-label">{{ card.labelText || card.label }}</span><strong class="stat-value">{{ overview[card.key] }}</strong><small>{{ card.note(overview) }}</small></div>
        </div>
      </div>
      <div class="admin-overview-grid">
        <section class="paper-card admin-panel">
          <div class="admin-panel-head"><h3>最近文章</h3><RouterLink to="/admin/articles">全部文章 →</RouterLink></div>
          <div v-if="!overview.recentArticles?.length" class="admin-empty">还没有文章，去写下第一篇吧。</div>
          <div v-else class="admin-mini-list">
            <div v-for="article in overview.recentArticles" :key="article.id" class="admin-mini-row">
              <div class="admin-mini-main">
                <RouterLink :to="`/write/${article.slug}`" class="admin-mini-title">{{ article.title }}</RouterLink>
                <small>{{ article.authorName }} · {{ formatDate(article.updatedAt) }} · {{ article.viewCount }} 阅读</small>
              </div>
              <span class="status-pill" :class="article.status === 'PUBLISHED' ? 'published' : 'draft'">{{ statusLabel(article.status) }}</span>
            </div>
          </div>
        </section>
        <section class="paper-card admin-panel">
          <div class="admin-panel-head"><h3>最新评论</h3><RouterLink to="/admin/comments">管理评论 →</RouterLink></div>
          <div v-if="!overview.recentComments?.length" class="admin-empty">还没有评论，等待第一条交流。</div>
          <div v-else class="admin-mini-list">
            <div v-for="comment in overview.recentComments" :key="comment.id" class="admin-mini-row comment-mini">
              <div class="comment-mini-avatar">{{ (comment.authorDisplayName || '读').slice(0, 1) }}</div>
              <div class="admin-mini-main">
                <p>{{ comment.content }}</p>
                <small><strong>{{ comment.authorDisplayName || comment.authorUsername }}</strong> 评论于《{{ comment.articleTitle }}》 · {{ formatDate(comment.createdAt, true) }}</small>
              </div>
            </div>
          </div>
        </section>
      </div>
      <div class="admin-quick-links">
        <RouterLink to="/admin/taxonomies" class="paper-card"><span>⌗</span><div><strong>整理分类与标签</strong><small>让文章更容易被找到</small></div>→</RouterLink>
        <RouterLink to="/admin/users" class="paper-card"><span>♙</span><div><strong>管理社区成员</strong><small>查看用户并调整角色或状态</small></div>→</RouterLink>
        <RouterLink to="/admin/comments" class="paper-card"><span>◌</span><div><strong>照顾评论区</strong><small>让每一次交流都有回应</small></div>→</RouterLink>
      </div>
    </template>
  </div>
</template>
