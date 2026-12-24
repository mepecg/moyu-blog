<script setup>
import { onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api, queryString } from '../api'
import { safeColor } from '../utils/format'
import ArticleCard from '../components/ArticleCard.vue'
import AppPagination from '../components/AppPagination.vue'
import EmptyState from '../components/EmptyState.vue'

const route = useRoute()
const router = useRouter()
const categories = ref([])
const tags = ref([])
const articles = ref([])
const loading = ref(true)
const error = ref('')
const totalElements = ref(0)
const totalPages = ref(0)
const page = ref(0)
const filters = reactive({ keyword: '', category: '', tag: '', sort: 'latest' })

function readQuery() {
  filters.keyword = route.query.keyword || ''
  filters.category = route.query.category || ''
  filters.tag = route.query.tag || ''
  filters.sort = route.query.sort || 'latest'
  page.value = Math.max(0, Number.parseInt(route.query.page || '0', 10) || 0)
}

function pushQuery(patch = {}, resetPage = true) {
  const next = {
    keyword: filters.keyword || undefined,
    category: filters.category || undefined,
    tag: filters.tag || undefined,
    sort: filters.sort !== 'latest' ? filters.sort : undefined,
    page: resetPage ? undefined : page.value || undefined,
    ...patch,
  }
  router.push({ path: '/articles', query: Object.fromEntries(Object.entries(next).filter(([, v]) => v !== undefined && v !== '')) })
}

async function load() {
  loading.value = true
  error.value = ''
  try {
    const data = await api(`/articles${queryString({
      keyword: filters.keyword, category: filters.category, tag: filters.tag,
      sort: filters.sort, page: page.value, size: 9,
    })}`)
    articles.value = data.content || []
    totalElements.value = data.totalElements || 0
    totalPages.value = data.totalPages || 0
  } catch (err) {
    error.value = err.message
  } finally {
    loading.value = false
  }
}

function selectCategory(slug) {
  filters.category = filters.category === slug ? '' : slug
  pushQuery({ category: filters.category || undefined, tag: filters.tag || undefined })
}

function submitKeyword() {
  pushQuery({ keyword: filters.keyword.trim() || undefined })
}

function resetFilters() {
  filters.keyword = ''
  filters.category = ''
  filters.tag = ''
  filters.sort = 'latest'
  router.push('/articles')
}

watch(() => route.query, () => {
  readQuery()
  load()
}, { immediate: true, deep: true })

onMounted(async () => {
  try {
    const [catData, tagData] = await Promise.all([api('/categories'), api('/tags')])
    categories.value = catData
    tags.value = tagData
  } catch {
    // 分类和标签只是筛选增强，加载失败不阻断文章列表。
  }
})
</script>

<template>
  <div>
    <section class="page-banner">
      <div class="container banner-inner">
        <div>
          <p class="eyebrow"><span></span> THE JOURNAL</p>
          <h1>文章手记</h1>
          <p>技术是骨架，思考是血肉。这里收藏每一次认真写下的过程与答案。</p>
        </div>
        <div class="banner-seal">墨<br /><small>屿</small></div>
      </div>
    </section>

    <section class="container listing-layout">
      <div class="filter-panel paper-card">
        <div class="filter-row category-filter">
          <span class="filter-label">分类</span>
          <div class="chip-row">
            <button type="button" class="filter-chip" :class="{ active: !filters.category }" @click="selectCategory('')">全部</button>
            <button
              v-for="cat in categories"
              :key="cat.id"
              type="button"
              class="filter-chip"
              :class="{ active: filters.category === cat.slug }"
              :style="{ '--chip-color': safeColor(cat.color) }"
              @click="selectCategory(cat.slug)"
            >{{ cat.name }} <small>{{ cat.articleCount }}</small></button>
          </div>
        </div>
        <div v-if="tags.length" class="filter-row">
          <span class="filter-label">标签</span>
          <div class="chip-row">
            <button type="button" class="filter-chip tag-chip" :class="{ active: !filters.tag }" @click="pushQuery({ tag: undefined })">不限</button>
            <button
              v-for="tag in tags"
              :key="tag.id"
              type="button"
              class="filter-chip tag-chip"
              :class="{ active: filters.tag === tag.slug }"
              @click="pushQuery({ tag: filters.tag === tag.slug ? undefined : tag.slug })"
            ># {{ tag.name }}</button>
          </div>
        </div>
        <div class="filter-row filter-search-row">
          <form class="inline-search" @submit.prevent="submitKeyword">
            <span class="search-icon">⌕</span>
            <input v-model="filters.keyword" type="search" maxlength="60" placeholder="在标题、摘要和正文中查找…" aria-label="搜索文章" />
            <button type="submit" class="btn btn-primary btn-sm">筛选</button>
          </form>
          <label class="sort-select">
            <span>排序</span>
            <select :value="filters.sort" @change="filters.sort = $event.target.value; pushQuery({ sort: filters.sort !== 'latest' ? filters.sort : undefined })">
              <option value="latest">最新发布</option>
              <option value="popular">最多阅读</option>
            </select>
          </label>
        </div>
      </div>

      <div class="listing-summary">
        <span>共 <strong>{{ totalElements }}</strong> 篇文章</span>
        <span v-if="filters.category || filters.tag || filters.keyword" class="active-filters">
          已筛选
          <button type="button" class="clear-filter" @click="resetFilters">清空条件 ×</button>
        </span>
      </div>

      <div v-if="error" class="alert alert-error">{{ error }}</div>
      <div v-else-if="loading" class="article-grid">
        <div v-for="n in 6" :key="n" class="article-card skeleton-card">
          <div class="skeleton" style="height: 196px"></div>
          <div class="article-card-body">
            <div class="skeleton-line" style="width: 38%"></div>
            <div class="skeleton-line" style="width: 88%; height: 26px"></div>
            <div class="skeleton-line" style="width: 68%"></div>
          </div>
        </div>
      </div>
      <div v-else-if="articles.length" class="article-grid">
        <ArticleCard v-for="article in articles" :key="article.id" :article="article" />
      </div>
      <EmptyState v-else title="没有找到合适的文章" text="或许可以换一个关键词，或者清空筛选，看看新的风景。" action-label="清空筛选" action-to="/articles" />

      <AppPagination :page="page" :total-pages="totalPages" @change="pushQuery({ page: $event || undefined }, false)" />
    </section>
  </div>
</template>
