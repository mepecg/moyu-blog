<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api } from '../api'
import { isAdmin, isLoggedIn, user } from '../stores/auth'
import { notify } from '../stores/toast'
import { formatDate, initial, safeColor, statusLabel } from '../utils/format'
import MarkdownView from '../components/MarkdownView.vue'

const route = useRoute()
const router = useRouter()
const article = ref(null)
const comments = ref([])
const loading = ref(true)
const error = ref('')
const commentDraft = ref('')
const commentBusy = ref(false)
const deletingArticle = ref(false)

const slug = computed(() => route.params.slug)
const canEdit = computed(() => {
  if (!article.value || !user.value) return false
  return isAdmin.value || article.value.authorUsername === user.value.username
})
const isDraft = computed(() => article.value?.status === 'DRAFT')
const coverStyle = computed(() => {
  const color = safeColor(article.value?.categoryColor)
  return article.value?.coverImage
    ? { backgroundImage: `linear-gradient(180deg, rgba(11,35,34,.05), rgba(11,35,34,.56)), url("${article.value.coverImage}")`, backgroundSize: 'cover', backgroundPosition: 'center' }
    : { backgroundImage: `radial-gradient(circle at 76% 18%, ${color}bb, transparent 38%), linear-gradient(140deg, #173c3a, #0f2928 66%, #22514b)` }
})

async function loadArticle() {
  loading.value = true
  error.value = ''
  article.value = null
  comments.value = []
  try {
    const data = await api(`/articles/${encodeURIComponent(slug.value)}`)
    article.value = data
    const list = await api(`/articles/${encodeURIComponent(slug.value)}/comments`)
    comments.value = Array.isArray(list) ? list : []
  } catch (err) {
    error.value = err.status === 404 ? '这篇文章可能已被移走，或者仍是一篇未公开的草稿。' : err.message
  } finally {
    loading.value = false
  }
}

watch(slug, loadArticle, { immediate: true })

async function submitComment() {
  const content = commentDraft.value.trim()
  if (!content) return notify('写点什么再发表吧。', 'error')
  if (content.length > 1000) return notify('评论最多 1000 个字符。', 'error')
  commentBusy.value = true
  try {
    const created = await api(`/articles/${encodeURIComponent(slug.value)}/comments`, { method: 'POST', body: { content } })
    comments.value.unshift(created)
    article.value.commentCount = (article.value.commentCount || 0) + 1
    commentDraft.value = ''
    notify('评论已发表。')
  } catch (err) {
    notify(err.message, 'error')
  } finally {
    commentBusy.value = false
  }
}

function canDeleteComment(comment) {
  return Boolean(user.value && (isAdmin.value || comment.authorUsername === user.value.username))
}

async function deleteComment(comment) {
  if (!window.confirm('确定删除这条评论吗？')) return
  try {
    await api(`/comments/${comment.id}`, { method: 'DELETE' })
    comments.value = comments.value.filter((item) => item.id !== comment.id)
    if (article.value.commentCount > 0) article.value.commentCount -= 1
    notify('评论已删除。')
  } catch (err) {
    notify(err.message, 'error')
  }
}

async function deleteArticle() {
  if (!window.confirm(`确定删除文章《${article.value.title}》吗？文章的评论也会一并删除，且无法恢复。`)) return
  deletingArticle.value = true
  try {
    await api(`/articles/${article.value.id}`, { method: 'DELETE' })
    notify('文章已删除。')
    router.push('/me/articles')
  } catch (err) {
    notify(err.message, 'error')
  } finally {
    deletingArticle.value = false
  }
}
</script>

<template>
  <div class="article-page">
    <div v-if="loading" class="container article-loading">
      <div class="skeleton-line" style="width: 24%"></div>
      <div class="skeleton-line" style="width: 72%; height: 54px; margin-top: 24px"></div>
      <div class="skeleton-line" style="width: 46%"></div>
      <div class="skeleton" style="height: 360px; margin-top: 36px; border-radius: 24px"></div>
    </div>
    <div v-else-if="error" class="container narrow-container">
      <div class="empty-state error-state">
        <span class="empty-glyph">◌</span>
        <h3>这一页没能打开</h3>
        <p>{{ error }}</p>
        <div class="empty-actions">
          <RouterLink to="/articles" class="btn btn-primary">返回文章列表</RouterLink>
          <button type="button" class="btn btn-outline" @click="loadArticle">再试一次</button>
        </div>
      </div>
    </div>
    <article v-else-if="article">
      <div v-if="isDraft" class="draft-ribbon">
        <div class="container">这是一篇{{ statusLabel(article.status) }} · 仅作者与管理员可以查看</div>
      </div>
      <header class="article-header">
        <div class="container article-head-inner">
          <RouterLink to="/articles" class="back-link">← 返回文章手记</RouterLink>
          <div class="article-head-meta">
            <RouterLink
              v-if="article.categorySlug"
              :to="{ path: '/articles', query: { category: article.categorySlug } }"
              class="category-pill large"
              :style="{ '--pill-color': safeColor(article.categoryColor) }"
            >{{ article.categoryName }}</RouterLink>
            <span v-if="article.featured" class="featured-tag">✦ 编辑精选</span>
          </div>
          <h1>{{ article.title }}</h1>
          <p v-if="article.summary" class="article-subtitle">{{ article.summary }}</p>
          <div class="article-byline">
            <span class="author-avatar">{{ initial(article.authorName) }}</span>
            <div class="byline-author">
              <strong>{{ article.authorName }}</strong>
              <span>@{{ article.authorUsername }}</span>
            </div>
            <span class="byline-divider"></span>
            <span>发布于 {{ formatDate(article.publishedAt || article.createdAt) }}</span>
            <span class="dot-separator">·</span>
            <span>{{ article.readingTime }} 分钟阅读</span>
            <span class="dot-separator">·</span>
            <span>{{ article.viewCount }} 次阅读</span>
          </div>
          <div v-if="canEdit" class="article-manage">
            <RouterLink :to="`/write/${article.slug}`" class="btn btn-outline btn-sm">✎ 编辑文章</RouterLink>
            <button type="button" class="btn btn-danger-ghost btn-sm" :disabled="deletingArticle" @click="deleteArticle">{{ deletingArticle ? '删除中…' : '删除文章' }}</button>
          </div>
        </div>
      </header>

      <div class="container article-cover-wrap">
        <div class="article-cover-large" :style="coverStyle">
          <span v-if="!article.coverImage" class="article-cover-glyph">{{ (article.categoryName || '墨').slice(0, 1) }}</span>
        </div>
      </div>

      <div class="container article-layout">
        <div class="article-main">
          <MarkdownView :source="article.content" />
          <footer class="article-end">
            <div v-if="article.tags?.length" class="article-tags">
              <span>标签</span>
              <RouterLink v-for="tag in article.tags" :key="tag.id" :to="{ path: '/articles', query: { tag: tag.slug } }"># {{ tag.name }}</RouterLink>
            </div>
            <div class="article-end-divider"><span>✦</span></div>
            <p class="article-thanks">感谢你读到这里。愿这些文字，能在某个时刻给你一点启发。</p>
          </footer>
        </div>
        <aside class="article-aside">
          <div class="paper-card author-card">
            <span class="author-avatar large">{{ initial(article.authorName) }}</span>
            <p class="eyebrow small">ABOUT THE AUTHOR</p>
            <h3>{{ article.authorName }}</h3>
            <p>在墨屿记录技术与生活，也欢迎你在评论区留下想法。</p>
            <RouterLink v-if="isLoggedIn && user?.username === article.authorUsername" to="/me/articles" class="text-link">查看我的全部文章 →</RouterLink>
          </div>
          <div class="aside-tip">
            <span>✎</span>
            <p>有想法，不必等完美。<br />登录后，在下方写下你的评论。</p>
          </div>
        </aside>
      </div>

      <section id="comments" class="comments-section">
        <div class="container comments-container">
          <div class="comments-head">
            <div>
              <p class="eyebrow"><span></span> CONVERSATION</p>
              <h2>读后留言 <small>{{ article.commentCount }} 条</small></h2>
            </div>
          </div>

          <form v-if="isLoggedIn" class="comment-composer paper-card" @submit.prevent="submitComment">
            <span class="author-avatar">{{ initial(user?.displayName || user?.username) }}</span>
            <div class="composer-main">
              <textarea v-model="commentDraft" rows="3" maxlength="1000" placeholder="读完这篇文章，你想说些什么？" aria-label="评论内容"></textarea>
              <div class="composer-footer">
                <span>{{ commentDraft.length }} / 1000</span>
                <button type="submit" class="btn btn-primary btn-sm" :disabled="commentBusy">{{ commentBusy ? '发表中…' : '发表评论' }}</button>
              </div>
            </div>
          </form>
          <div v-else class="comment-login-hint paper-card">
            <span>✎</span>
            <p>登录后即可参与讨论，留下你的想法。</p>
            <RouterLink :to="{ path: '/login', query: { redirect: route.fullPath } }" class="btn btn-primary btn-sm">登录后留言</RouterLink>
            <RouterLink :to="{ path: '/register', query: { redirect: route.fullPath } }" class="btn btn-ghost btn-sm">注册账号</RouterLink>
          </div>

          <div v-if="comments.length" class="comment-list">
            <article v-for="comment in comments" :key="comment.id" class="comment-item">
              <span class="author-avatar soft">{{ initial(comment.authorDisplayName || comment.authorUsername) }}</span>
              <div class="comment-body">
                <div class="comment-head">
                  <div>
                    <strong>{{ comment.authorDisplayName || comment.authorUsername }}</strong>
                    <span>@{{ comment.authorUsername }}</span>
                    <time :datetime="comment.createdAt">{{ formatDate(comment.createdAt, true) }}</time>
                  </div>
                  <button v-if="canDeleteComment(comment)" type="button" class="text-danger" @click="deleteComment(comment)">删除</button>
                </div>
                <p>{{ comment.content }}</p>
              </div>
            </article>
          </div>
          <div v-else class="comments-empty">
            <span>◌</span>
            <p>还没有留言。来做第一个认真回应的人吧。</p>
          </div>
        </div>
      </section>
    </article>
  </div>
</template>
