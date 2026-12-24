<script setup>
import { computed, nextTick, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api } from '../api'
import { isAdmin, user } from '../stores/auth'
import { notify } from '../stores/toast'
import { parseTags, statusLabel } from '../utils/format'
import MarkdownView from '../components/MarkdownView.vue'

const route = useRoute()
const router = useRouter()
const editing = computed(() => Boolean(route.params.slug))
const categories = ref([])
const allTags = ref([])
const selectedTags = ref([])
const tagInput = ref('')
const form = reactive({
  title: '', summary: '', content: '', coverImage: '', categoryId: '', status: 'DRAFT', featured: false,
})
const articleId = ref(null)
const originalStatus = ref('DRAFT')
const originalSlug = ref('')
const loading = ref(true)
const saving = ref('')
const error = ref('')
const pageError = ref('')
const mode = ref('split')
const contentInput = ref(null)

const wordCount = computed(() => form.content.replace(/\s/g, '').length)
const estimate = computed(() => Math.max(1, Math.ceil(wordCount.value / 400)))
const activeMode = computed({
  get: () => mode.value,
  set: (value) => { mode.value = value },
})

const tools = [
  { label: 'H2', title: '二级标题', before: '\n## ', after: '\n', placeholder: '小标题' },
  { label: 'H3', title: '三级标题', before: '\n### ', after: '\n', placeholder: '小标题' },
  { label: 'B', title: '加粗', before: '**', after: '**', placeholder: '加粗文字', bold: true },
  { label: 'I', title: '斜体', before: '*', after: '*', placeholder: '斜体文字', italic: true },
  { label: '“”', title: '引用', before: '\n> ', after: '', placeholder: '引用内容' },
  { label: '</>', title: '行内代码', before: '`', after: '`', placeholder: 'code' },
  { label: '{ }', title: '代码块', before: '\n```\n', after: '\n```\n', placeholder: '在这里写代码' },
  { label: '•', title: '无序列表', before: '\n- ', after: '', placeholder: '列表项' },
  { label: '1.', title: '有序列表', before: '\n1. ', after: '', placeholder: '列表项' },
  { label: '🔗', title: '链接', before: '[', after: '](https://)', placeholder: '链接文字' },
]

async function loadTaxonomies() {
  try {
    const [cats, tags] = await Promise.all([api('/categories'), api('/tags')])
    categories.value = cats || []
    allTags.value = tags || []
  } catch (err) {
    pageError.value = err.message
  }
}

async function loadArticle(slug) {
  error.value = ''
  pageError.value = ''
  if (!slug) {
    Object.assign(form, { title: '', summary: '', content: '', coverImage: '', categoryId: '', status: 'DRAFT', featured: false })
    selectedTags.value = []
    articleId.value = null
    originalStatus.value = 'DRAFT'
    originalSlug.value = ''
    loading.value = false
    return
  }
  loading.value = true
  try {
    const article = await api(`/articles/${encodeURIComponent(slug)}`)
    if (!isAdmin.value && article.authorUsername !== user.value?.username) {
      error.value = '你只能编辑自己创建的文章。'
      loading.value = false
      return
    }
    Object.assign(form, {
      title: article.title || '',
      summary: article.summary || '',
      content: article.content || '',
      coverImage: article.coverImage || '',
      categoryId: article.categorySlug
        ? (categories.value.find((cat) => cat.slug === article.categorySlug)?.id || '')
        : '',
      status: article.status || 'DRAFT',
      featured: Boolean(article.featured),
    })
    selectedTags.value = (article.tags || []).map((tag) => tag.name)
    articleId.value = article.id
    originalStatus.value = article.status
    originalSlug.value = article.slug
  } catch (err) {
    error.value = err.status === 404 ? '没有找到这篇文章，可能已被删除。' : err.message
  } finally {
    loading.value = false
  }
}

watch(() => route.params.slug, (slug) => loadArticle(slug), { immediate: true })
onMounted(loadTaxonomies)

function addTag(name) {
  const value = String(name || '').trim()
  if (!value) return
  if (selectedTags.value.includes(value)) return
  if (selectedTags.value.length >= 10) return notify('一篇文章最多添加 10 个标签。', 'error')
  if (value.length > 30) return notify('单个标签最多 30 个字符。', 'error')
  selectedTags.value.push(value)
}

function commitTagInput() {
  parseTags(tagInput.value).forEach(addTag)
  tagInput.value = ''
}

function toggleTag(name) {
  if (selectedTags.value.includes(name)) selectedTags.value = selectedTags.value.filter((tag) => tag !== name)
  else addTag(name)
}

function removeTag(name) {
  selectedTags.value = selectedTags.value.filter((tag) => tag !== name)
}

function onTagKeydown(event) {
  if (event.key === 'Enter' || event.key === ',' || event.key === '，') {
    event.preventDefault()
    commitTagInput()
  } else if (event.key === 'Backspace' && !tagInput.value && selectedTags.value.length) {
    selectedTags.value.pop()
  }
}

async function insertMarkdown(tool) {
  const textarea = contentInput.value
  const source = form.content || ''
  const start = textarea?.selectionStart ?? source.length
  const end = textarea?.selectionEnd ?? source.length
  const selected = source.slice(start, end) || tool.placeholder || ''
  const replacement = `${tool.before || ''}${selected}${tool.after || ''}`
  form.content = `${source.slice(0, start)}${replacement}${source.slice(end)}`
  await nextTick()
  if (textarea) {
    textarea.focus()
    const selectionStart = start + (tool.before || '').length
    textarea.setSelectionRange(selectionStart, selectionStart + selected.length)
  }
}

function validate() {
  if (!form.title.trim()) return '请先写下文章标题。'
  if (form.title.trim().length > 180) return '标题最多 180 个字符。'
  if (!form.content.trim()) return '正文不能为空，用 Markdown 开始写作吧。'
  if (form.summary.length > 600) return '摘要最多 600 个字符。'
  if (form.coverImage.trim() && !/^https?:\/\//i.test(form.coverImage.trim())) return '封面地址需要以 http:// 或 https:// 开头。'
  return ''
}

async function submit(targetStatus) {
  error.value = validate()
  if (error.value) return
  if (editing.value && originalStatus.value === 'PUBLISHED' && targetStatus === 'DRAFT') {
    if (!window.confirm('转为草稿后，文章会从公开列表隐藏，读者将无法访问。确定继续吗？')) return
  }
  saving.value = targetStatus
  try {
    const payload = {
      title: form.title.trim(),
      content: form.content,
      summary: form.summary.trim(),
      coverImage: form.coverImage.trim(),
      categoryId: form.categoryId ? Number(form.categoryId) : null,
      tags: selectedTags.value,
      status: targetStatus,
      featured: isAdmin.value ? form.featured : undefined,
    }
    const saved = editing.value
      ? await api(`/articles/${articleId.value}`, { method: 'PUT', body: payload })
      : await api('/articles', { method: 'POST', body: payload })
    notify(targetStatus === 'PUBLISHED' ? (editing.value ? '文章已更新并发布。' : '文章已发布，愿它遇见懂的人。') : '草稿已保存。')
    router.push(`/articles/${saved.slug}`)
  } catch (err) {
    error.value = err.message
    window.scrollTo({ top: 0, behavior: 'smooth' })
  } finally {
    saving.value = ''
  }
}
</script>

<template>
  <div class="container editor-page">
    <div class="editor-top">
      <div>
        <RouterLink to="/me/articles" class="back-link">← 返回我的文章</RouterLink>
        <p class="eyebrow"><span></span> {{ editing ? 'EDIT YOUR NOTE' : 'A NEW NOTE' }}</p>
        <h1>{{ editing ? '编辑文章' : '写一篇新文章' }}</h1>
        <p>{{ editing ? '打磨字句，让想法更清楚地被看见。' : '不必一开始就完美，先把此刻的想法留下来。' }}</p>
      </div>
      <div class="editor-status">
        <span class="status-pill" :class="form.status === 'PUBLISHED' ? 'published' : 'draft'">{{ statusLabel(form.status) }}</span>
        <span>{{ wordCount }} 字 · 约 {{ estimate }} 分钟读完</span>
      </div>
    </div>

    <div v-if="pageError" class="alert alert-error">{{ pageError }}</div>
    <div v-if="loading" class="editor-loading paper-card"><div class="skeleton-line" style="width: 40%; height: 32px"></div><div class="skeleton" style="height: 50px"></div><div class="skeleton" style="height: 300px"></div></div>
    <div v-else-if="error && !articleId && editing" class="empty-state error-state paper-card">
      <span class="empty-glyph">◌</span><h3>无法打开编辑器</h3><p>{{ error }}</p>
      <RouterLink to="/me/articles" class="btn btn-primary">回到我的文章</RouterLink>
    </div>
    <form v-else class="editor-form" @submit.prevent="submit('PUBLISHED')">
      <div v-if="error" class="alert alert-error">{{ error }}</div>
      <section class="paper-card editor-basic">
        <label class="field title-field">
          <span>文章标题 <em>*</em></span>
          <input v-model="form.title" type="text" maxlength="180" placeholder="给这篇文章一个有力的名字…" class="title-input" />
          <small class="field-count">{{ form.title.length }} / 180</small>
        </label>
        <div class="editor-two-cols">
          <label class="field">
            <span>所属分类</span>
            <select v-model="form.categoryId">
              <option value="">未分类</option>
              <option v-for="cat in categories" :key="cat.id" :value="cat.id">{{ cat.name }}</option>
            </select>
          </label>
          <label class="field">
            <span>封面图片地址 <small>可选</small></span>
            <input v-model="form.coverImage" type="url" maxlength="500" placeholder="https://… 一张能代表文章的图片" />
          </label>
        </div>
        <label class="field">
          <span>文章摘要 <small>可选，不填将由正文自动生成</small></span>
          <textarea v-model="form.summary" rows="2" maxlength="600" placeholder="用一两句话告诉读者这篇文章讲了什么…"></textarea>
          <small class="field-count">{{ form.summary.length }} / 600</small>
        </label>
        <div class="tags-editor">
          <div class="field-label-row"><span class="field-label">标签</span><small>最多 10 个，按回车或逗号添加</small></div>
          <div class="tag-input-shell">
            <span v-for="tag in selectedTags" :key="tag" class="selected-tag">{{ tag }}<button type="button" aria-label="移除标签" @click="removeTag(tag)">×</button></span>
            <input v-model="tagInput" type="text" maxlength="30" placeholder="输入标签，如：Vue 3" @keydown="onTagKeydown" @blur="commitTagInput" />
          </div>
          <div v-if="allTags.length" class="tag-suggestions">
            <span>常用标签</span>
            <button
              v-for="tag in allTags"
              :key="tag.id"
              type="button"
              :class="{ active: selectedTags.includes(tag.name) }"
              @click="toggleTag(tag.name)"
            ># {{ tag.name }}</button>
          </div>
        </div>
        <label v-if="isAdmin" class="checkbox-field">
          <input v-model="form.featured" type="checkbox" />
          <span>设为编辑精选（会优先出现在首页推荐中）</span>
        </label>
      </section>

      <section class="paper-card editor-workbench">
        <div class="editor-toolbar">
          <div class="toolbar-buttons">
            <button v-for="tool in tools" :key="tool.title" type="button" class="tool-btn" :title="tool.title" :class="{ bold: tool.bold, italic: tool.italic }" @click="insertMarkdown(tool)">{{ tool.label }}</button>
          </div>
          <div class="editor-modes" role="tablist" aria-label="编辑视图">
            <button type="button" :class="{ active: activeMode === 'split' }" @click="activeMode = 'split'">分栏预览</button>
            <button type="button" :class="{ active: activeMode === 'write' }" @click="activeMode = 'write'">仅编辑</button>
            <button type="button" :class="{ active: activeMode === 'preview' }" @click="activeMode = 'preview'">仅预览</button>
          </div>
        </div>
        <div class="editor-panes" :class="`mode-${activeMode}`">
          <div v-show="activeMode !== 'preview'" class="editor-pane write-pane">
            <div class="pane-label">MARKDOWN · 正文 <em>*</em></div>
            <textarea
              ref="contentInput"
              v-model="form.content"
              class="markdown-input"
              spellcheck="false"
              placeholder="# 从这里开始写作&#10;&#10;支持 Markdown 语法：标题、粗体、列表、引用、代码块与链接。&#10;&#10;左侧编辑，右侧实时预览你的文字。"
              aria-label="Markdown 正文"
            ></textarea>
          </div>
          <div v-show="activeMode !== 'write'" class="editor-pane preview-pane">
            <div class="pane-label">LIVE PREVIEW · 实时预览</div>
            <div class="preview-scroll">
              <MarkdownView :source="form.content" />
            </div>
          </div>
        </div>
      </section>

      <div class="editor-actions paper-card">
        <div class="editor-tip"><span>✦</span> {{ isAdmin ? '你拥有管理员权限，可将文章设为精选。' : '内容会经过基础校验，发布后仍可随时编辑。' }}</div>
        <div class="editor-action-buttons">
          <button type="button" class="btn btn-outline" :disabled="Boolean(saving)" @click="submit('DRAFT')">{{ saving === 'DRAFT' ? '保存中…' : '存为草稿' }}</button>
          <button type="submit" class="btn btn-primary" :disabled="Boolean(saving)">{{ saving === 'PUBLISHED' ? '发布中…' : originalStatus === 'PUBLISHED' ? '保存并更新' : '保存并发布 →' }}</button>
        </div>
      </div>
    </form>
  </div>
</template>
