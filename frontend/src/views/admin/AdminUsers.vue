<script setup>
import { onMounted, ref } from 'vue'
import { api } from '../../api'
import { user as currentUser } from '../../stores/auth'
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
    data.value = await api(`/admin/users?${params}`)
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

async function patchAccount(account, payload) {
  busyId.value = account.id
  try {
    const updated = await api(`/admin/users/${account.id}`, { method: 'PATCH', body: payload })
    Object.assign(account, updated)
    notify('用户设置已更新。')
  } catch (err) {
    notify(err.message, 'error')
    await load()
  } finally {
    busyId.value = null
  }
}

function changeRole(account, event) {
  const nextRole = event.target.value
  try { event.target.value = account.role } catch { /* readonly fallback */ }
  if (nextRole === account.role) return
  const label = nextRole === 'ADMIN' ? '管理员' : '普通读者'
  if (!window.confirm(`确定将 ${account.displayName || account.username} 的角色改为「${label}」吗？`)) return
  patchAccount(account, { role: nextRole })
}

function toggleEnabled(account) {
  const next = !account.enabled
  if (!next && !window.confirm(`确定停用账号「${account.username}」吗？停用后该用户将无法登录或继续发表内容。`)) return
  patchAccount(account, { enabled: next })
}
onMounted(() => load(0))
</script>

<template>
  <div class="admin-list-page">
    <div class="admin-section-head"><div><h2>用户管理</h2><p>查看成员信息，维护角色与账号状态。请谨慎授予管理员权限。</p></div><span class="count-badge">共 {{ data.totalElements }} 位</span></div>
    <form class="admin-filter paper-card" @submit.prevent="search">
      <div class="admin-search"><span>⌕</span><input v-model="keyword" type="search" placeholder="搜索用户名、昵称或邮箱…" aria-label="搜索用户" /></div>
      <button type="submit" class="btn btn-primary btn-small">搜索</button>
      <button type="button" class="btn btn-ghost btn-small" @click="reset">重置</button>
    </form>
    <div v-if="error" class="alert alert-error">{{ error }} <button class="link-button" @click="load()">重试</button></div>
    <div class="paper-card admin-table-card">
      <div v-if="loading" class="admin-table-loading"><div v-for="n in 5" :key="n" class="skeleton" style="height: 48px"></div></div>
      <div v-else-if="!data.content.length" class="admin-empty-table">没有找到符合条件的用户。</div>
      <div v-else class="table-scroll">
        <table class="admin-table users-table">
          <thead><tr><th>成员</th><th>邮箱</th><th>角色</th><th>状态</th><th>内容</th><th>加入时间</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="account in data.content" :key="account.id" :class="{ muted: !account.enabled }">
              <td><div class="user-cell"><span class="user-avatar" :style="{ background: safeColor(account.username) }">{{ initial(account.displayName || account.username) }}</span><div><strong>{{ account.displayName || account.username }}</strong><small>@{{ account.username }}<span v-if="account.id === currentUser?.id" class="you-tag">你</span></small></div></div></td>
              <td class="table-email">{{ account.email }}</td>
              <td><select class="role-select" :value="account.role" :disabled="busyId === account.id || (account.id === currentUser?.id && account.role === 'ADMIN')" aria-label="用户角色" @change="changeRole(account, $event)"><option value="USER">普通读者</option><option value="ADMIN">管理员</option></select></td>
              <td><span class="status-pill" :class="account.enabled ? 'published' : 'disabled'">{{ account.enabled ? '正常' : '已停用' }}</span></td>
              <td class="table-stats"><span>✎ {{ account.articleCount }}</span><span>◌ {{ account.commentCount }}</span></td>
              <td class="table-date">{{ formatDate(account.createdAt) }}</td>
              <td><button type="button" class="btn btn-small" :class="account.enabled ? 'btn-danger-ghost' : 'btn-outline'" :disabled="busyId === account.id || (account.id === currentUser?.id && account.enabled)" @click="toggleEnabled(account)">{{ busyId === account.id ? '…' : account.enabled ? '停用' : '启用' }}</button></td>
            </tr>
          </tbody>
        </table>
      </div>
      <AppPagination v-if="!loading && data.totalPages > 1" :page="page" :total-pages="data.totalPages" @change="load" />
    </div>
    <div class="admin-note paper-card"><span>ⓘ</span><div><strong>账号安全说明</strong><p>管理员不能停用自己或取消自己的管理员角色；被停用的用户无法登录，已有登录会话也会在验证时被拒绝。</p></div></div>
  </div>
</template>
