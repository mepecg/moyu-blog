<script setup>
import { computed, onMounted, ref } from 'vue'
import { api } from '../api'
import { formatDate, safeColor } from '../utils/format'
import { isLoggedIn } from '../stores/auth'
import ArticleCard from '../components/ArticleCard.vue'
import EmptyState from '../components/EmptyState.vue'

const latest = ref([])
const categories = ref([])
const hero = ref(null)
const loading = ref(true)
const error = ref('')

const gridArticles = computed(() => latest.value.slice(0, 3))
const heroStyle = computed(() => {
  const color = safeColor(hero.value?.categoryColor)
  return {
    backgroundImage: hero.value?.coverImage
      ? `linear-gradient(180deg, rgba(12,35,34,.08), rgba(12,35,34,.78)), url("${hero.value.coverImage}")`
      : `radial-gradient(circle at 78% 18%, ${color}cc 0, transparent 35%), linear-gradient(140deg, #173c3a 0%, #0f2928 65%, #1d4b45 100%)`,
    backgroundSize: 'cover',
    backgroundPosition: 'center',
  }
})

onMounted(async () => {
  try {
    const [latestPage, featuredPage, catList] = await Promise.all([
      api('/articles?size=6&sort=latest'),
      api('/articles?featured=true&size=1&sort=popular'),
      api('/categories'),
    ])
    latest.value = latestPage.content || []
    categories.value = catList || []
    hero.value = featuredPage.content?.[0] || latest.value[0] || null
  } catch (err) {
    error.value = err.message
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div>
    <section class="hero-section">
      <div class="hero-ornament ornament-a"></div>
      <div class="hero-ornament ornament-b"></div>
      <div class="container hero-grid">
        <div class="hero-copy">
          <p class="eyebrow"><span></span> PERSONAL NOTES · 2026</p>
          <h1>把思考，<br />写成可以<span class="ink-accent">回望</span>的岛屿。</h1>
          <p class="hero-lead">
            这里记录代码世界里的探索、学习路上的复盘，以及生活里不期而遇的微光。
            慢一点写，深一点想。
          </p>
          <div class="hero-actions">
            <RouterLink to="/articles" class="btn btn-primary btn-lg">开始阅读 <span>↗</span></RouterLink>
            <RouterLink :to="isLoggedIn ? '/write' : '/register'" class="btn btn-ghost btn-lg">
              {{ isLoggedIn ? '写下此刻所想' : '加入墨屿写作' }}
            </RouterLink>
          </div>
          <div class="hero-stats">
            <div><strong>{{ categories.length || '—' }}</strong><span>个专栏方向</span></div>
            <div><strong>{{ latest.length ? '∞' : '—' }}</strong><span>思考不设边界</span></div>
            <div><strong>每日</strong><span>保持一点好奇</span></div>
          </div>
        </div>
        <div class="hero-side">
          <div v-if="hero" class="hero-pick paper-card">
            <div class="hero-pick-cover" :style="heroStyle">
              <span class="hero-pick-label">✦ 编辑精选</span>
              <span v-if="!hero.coverImage" class="hero-pick-glyph">{{ (hero.categoryName || '墨').slice(0, 1) }}</span>
            </div>
            <div class="hero-pick-body">
              <p class="eyebrow small">{{ hero.categoryName }} · {{ formatDate(hero.publishedAt || hero.createdAt) }}</p>
              <h2><RouterLink :to="`/articles/${hero.slug}`">{{ hero.title }}</RouterLink></h2>
              <p>{{ hero.summary }}</p>
              <RouterLink :to="`/articles/${hero.slug}`" class="text-link">阅读这篇文章 <span>→</span></RouterLink>
            </div>
            <span class="paper-clip" aria-hidden="true"></span>
          </div>
          <div v-else-if="loading" class="hero-pick paper-card skeleton-card">
            <div class="skeleton" style="height: 210px"></div>
            <div class="skeleton-line" style="width: 40%"></div>
            <div class="skeleton-line" style="width: 85%; height: 28px"></div>
            <div class="skeleton-line" style="width: 65%"></div>
          </div>
          <div class="hero-note">
            <span class="note-pin"></span>
            <em>“写作，是把脑海里的雾，<br />一点点折成清晰的地图。”</em>
          </div>
        </div>
      </div>
    </section>

    <section class="section-block categories-section">
      <div class="container">
        <div class="section-heading compact-heading">
          <div>
            <p class="eyebrow"><span></span> EXPLORE BY TOPIC</p>
            <h2>沿着兴趣，慢慢逛</h2>
          </div>
          <RouterLink to="/articles" class="text-link">全部文章 <span>→</span></RouterLink>
        </div>
        <div class="category-strip">
          <RouterLink
            v-for="cat in categories"
            :key="cat.id"
            :to="{ path: '/articles', query: { category: cat.slug } }"
            class="category-tile"
            :style="{ '--tile-color': safeColor(cat.color) }"
          >
            <span class="category-tile-icon">◈</span>
            <span class="category-tile-text">
              <strong>{{ cat.name }}</strong>
              <small>{{ cat.description || '去看看这个方向的手记' }}</small>
            </span>
            <span class="category-tile-count">{{ cat.articleCount }} 篇</span>
          </RouterLink>
        </div>
      </div>
    </section>

    <section class="section-block latest-section">
      <div class="container">
        <div class="section-heading">
          <div>
            <p class="eyebrow"><span></span> LATEST NOTES</p>
            <h2>最近写下的</h2>
          </div>
          <p class="section-desc">一些关于技术、学习与生活的诚实记录。</p>
        </div>
        <div v-if="error" class="alert alert-error">{{ error }}</div>
        <div v-else-if="loading" class="article-grid">
          <div v-for="n in 3" :key="n" class="article-card skeleton-card">
            <div class="skeleton" style="height: 196px"></div>
            <div class="article-card-body">
              <div class="skeleton-line" style="width: 35%"></div>
              <div class="skeleton-line" style="width: 88%; height: 24px"></div>
              <div class="skeleton-line" style="width: 70%"></div>
            </div>
          </div>
        </div>
        <div v-else-if="gridArticles.length" class="article-grid">
          <ArticleCard v-for="article in gridArticles" :key="article.id" :article="article" />
        </div>
        <EmptyState v-else title="第一篇文章，正等你落笔。" text="这里还没有公开的文章，登录后就可以开始写作。" action-label="去写第一篇" action-to="/write" />
      </div>
    </section>

    <section class="manifesto-section">
      <div class="container manifesto-inner">
        <div class="manifesto-mark">“</div>
        <div>
          <p class="eyebrow light"><span></span> A SMALL PLACE FOR BIG THOUGHTS</p>
          <h2>不追逐喧哗，只认真记录。<br />愿每一次落笔，都让你更靠近自己。</h2>
        </div>
        <RouterLink v-if="!isLoggedIn" to="/register" class="btn btn-light btn-lg">在墨屿留下一页 →</RouterLink>
        <RouterLink v-else to="/write" class="btn btn-light btn-lg">写下新的手记 →</RouterLink>
      </div>
    </section>
  </div>
</template>
