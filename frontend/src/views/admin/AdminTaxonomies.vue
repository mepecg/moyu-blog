<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { api } from '../../api'
import { notify } from '../../stores/toast'
import { safeColor } from '../../utils/format'

const kind = ref('categories')
const items = ref([])
const loading = ref(true)
const error = ref('')
const saving = ref(false)
const formError = ref('')
const editingId = ref(null)
const busyId = ref(null)
const formName = ref('')
const formSlug = ref('')
const formDescription = ref('')
const formColor = ref('#6b8f71')

const isCategory = computed(() => kind.value === 'categories')
const noun = computed(() => (isCategory.value ? '分类' : '标签'))
const editingItem = computed(() => items.value.find((item) => item.id === editingId.value))

async function load() {
  loading.value = true
  error.value = ''
  try {
    items.value = await api(`/admin/${kind.value}`)
  } catch (err) {
    error.value = err.message
  } finally {
    loading.value = false
  }
}

function resetForm() {
  editingId.value = null
  formName.value = ''
  formSlug.value = ''
  formDescription.value = ''
  formColor.value = '#6b8f71'
  formError.value = ''
}

function switchKind(value) {
  if (kind.value === value) return
  kind.value = value
  resetForm()
  load()
}

function startEdit(item) {
  editingId.value = item.id
  formName.value = item.name
  formSlug.value = item.slug
  formDescription.value = item.description || ''
  formColor.value = /^#[0-9a-f]{6}$/i.test(item.color || '') ? item.color : '#6b7a90'
  formError.value = ''
}

async function save() {
  formError.value = ''
  if (!formName.value.trim()) { formError.value = `${noun.value}名称不能为空。`; return }
  if (isCategory.value && !/^#[0-9a-f]{6}$/i.test(formColor.value)) { formError.value = '请选择有效的十六进制颜色值。'; return }
  saving.value = true
  try {
    const payload = { name: formName.value.trim(), slug: formSlug.value.trim() || null }
    if (isCategory.value) {
      payload.description = formDescription.value.trim() || null
      payload.color = formColor.value
    }
    if (editingId.value) await api(`/admin/${kind.value}/${editingId.value}`, { method: 'PUT', body: payload })
    else await api(`/admin/${kind.value}`, { method: 'POST', body: payload })
    notify(editingId.value ? `${noun.value}已更新。` : `${noun.value}已创建。`)
    resetForm()
    await load()
  } catch (err) {
    formError.value = err.message
  } finally {
    saving.value = false
  }
}

async function removeItem(item) {
  if (!window.confirm(`确定删除${noun.value}「${item.name}」吗？${item.articleCount ? '它仍有文章关联，可能无法删除。' : '此操作无法恢复。'}`)) return
  busyId.value = item.id
  try {
    await api(`/admin/${kind.value}/${item.id}`, { method: 'DELETE' })
    notify(`${noun.value}已删除。`)
    if (editingId.value === item.id) resetForm()
    await load()
  } catch (err) {
    notify(err.message, 'error')
  } finally {
    busyId.value = null
  }
}

onMounted(load)
</script>

<template>
  <div class="admin-taxonomies-page">
    <div class="admin-section-head"><div><h2>分类与标签</h2><p>用清晰的分类安放文章，用准确的标签连接兴趣。</p></div><span class="count-badge">共 {{ items.length }} 个{{ noun }}</span></div>
    <div class="taxonomy-switch" role="tablist">
      <button type="button" :class="{ active: kind === 'categories' }" @click="switchKind('categories')">分类管理 <span>按主题归档</span></button>
      <button type="button" :class="{ active: kind === 'tags' }" @click="switchKind('tags')">标签管理 <span>按关键词连接</span></button>
    </div>
    <div class="taxonomy-layout">
      <section class="paper-card taxonomy-list-card">
        <div v-if="error" class="alert alert-error">{{ error }} <button class="link-button" @click="load">重试</button></div>
        <div v-if="loading" class="admin-table-loading"><div v-for="n in 4" :key="n" class="skeleton" style="height: 56px"></div></div>
        <div v-else-if="!items.length" class="admin-empty-table">还没有{{ noun }}，在右侧创建第一个吧。</div>
        <div v-else class="taxonomy-list">
          <div v-for="item in items" :key="item.id" class="taxonomy-row" :class="{ editing: editingId === item.id }">
            <span class="taxonomy-mark" :style="{ background: isCategory ? safeColor(item.color) : '#d9c7a6' }">{{ isCategory ? (item.name || '类').slice(0, 1) : '#' }}</span>
            <div class="taxonomy-info">
              <strong>{{ item.name }}</strong>
              <small><code>{{ item.slug }}</code> · {{ item.articleCount || 0 }} 篇文章<span v-if="item.description"> · {{ item.description }}</span></small>
            </div>
            <div class="taxonomy-actions">
              <button type="button" class="table-action" @click="startEdit(item)">编辑</button>
              <button type="button" class="table-action danger" :disabled="busyId === item.id" @click="removeItem(item)">{{ busyId === item.id ? '…' : '删除' }}</button>
            </div>
          </div>
        </div>
      </section>
      <form class="paper-card taxonomy-form-card" @submit.prevent="save">
        <div class="taxonomy-form-head"><span class="taxonomy-form-glyph">{{ editingId ? '✎' : '＋' }}</span><div><h3>{{ editingId ? `编辑${noun}` : `新建${noun}` }}</h3><p>{{ editingId ? `正在修改「${editingItem?.name}」` : `添加一个新的${noun}，让内容更有秩序。` }}</p></div></div>
        <div v-if="formError" class="alert alert-error">{{ formError }}</div>
        <label class="field"><span>{{ noun }}名称 <em>*</em></span><input v-model="formName" type="text" :maxlength="isCategory ? 50 : 40" placeholder="例如：技术手记 / Spring Boot" /></label>
        <label class="field"><span>URL 标识 <small>可选，留空自动生成</small></span><input v-model="formSlug" type="text" maxlength="60" placeholder="例如：tech-notes" /></label>
        <template v-if="isCategory">
          <label class="field"><span>分类描述 <small>可选</small></span><textarea v-model="formDescription" rows="2" maxlength="200" placeholder="用一句话描述这个分类…"></textarea></label>
          <label class="field"><span>代表色</span><div class="color-picker-row"><input v-model="formColor" type="color" aria-label="选择分类颜色" /><input v-model="formColor" type="text" maxlength="7" placeholder="#6b8f71" /><span class="color-dot" :style="{ background: formColor }"></span></div></label>
        </template>
        <div class="taxonomy-form-actions"><button type="submit" class="btn btn-primary" :disabled="saving">{{ saving ? '保存中…' : editingId ? '保存修改' : `创建${noun}` }}</button><button v-if="editingId" type="button" class="btn btn-ghost" @click="resetForm">取消</button></div>
        <p class="taxonomy-form-tip">小提示：已有文章使用的{{ noun }}不能直接删除，请先调整相关文章。</p>
      </form>
    </div>
  </div>
</template>
