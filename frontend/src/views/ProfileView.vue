<script setup>
import { reactive, ref } from 'vue'
import { api } from '../api'
import { setUser, user } from '../stores/auth'
import { notify } from '../stores/toast'
import { formatDate, initial } from '../utils/format'

const form = reactive({
  displayName: user.value?.displayName || '',
  bio: user.value?.bio || '',
})
const saving = ref(false)
const error = ref('')

async function save() {
  error.value = ''
  const displayName = form.displayName.trim()
  if (!displayName) {
    error.value = '昵称不能为空。'
    return
  }
  if (form.bio.length > 300) {
    error.value = '个人简介最多 300 个字符。'
    return
  }
  saving.value = true
  try {
    const updated = await api('/auth/me', { method: 'PUT', body: { displayName, bio: form.bio.trim() } })
    setUser(updated)
    form.displayName = updated.displayName
    form.bio = updated.bio || ''
    notify('个人资料已更新。')
  } catch (err) {
    error.value = err.message
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <div class="container profile-page">
    <section class="page-banner plain-banner">
      <div class="banner-inner">
        <div>
          <p class="eyebrow"><span></span> YOUR SPACE</p>
          <h1>个人资料</h1>
          <p>让读到你文字的人，也认识写下它们的人。</p>
        </div>
      </div>
    </section>
    <div class="profile-layout">
      <aside class="profile-card paper-card">
        <span class="profile-avatar">{{ initial(user?.displayName || user?.username) }}</span>
        <h2>{{ user?.displayName || user?.username }}</h2>
        <p class="profile-handle">@{{ user?.username }}</p>
        <span class="role-badge" :class="{ admin: user?.role === 'ADMIN' }">{{ user?.role === 'ADMIN' ? '✦ 管理员' : '创作者' }}</span>
        <p class="profile-bio-preview">{{ form.bio || '这个人很低调，还没有写下简介。' }}</p>
        <div class="profile-meta">
          <div><span>邮箱</span><strong>{{ user?.email }}</strong></div>
          <div><span>加入墨屿</span><strong>{{ formatDate(user?.createdAt) }}</strong></div>
        </div>
        <RouterLink to="/me/articles" class="btn btn-outline btn-block btn-sm">管理我的文章</RouterLink>
        <RouterLink to="/write" class="btn btn-primary btn-block btn-sm">写一篇新文章</RouterLink>
      </aside>
      <section class="profile-form-card paper-card">
        <h2>编辑资料</h2>
        <p class="muted">这些信息会展示在你发表的文章和评论旁。</p>
        <form class="form-stack" @submit.prevent="save">
          <div v-if="error" class="alert alert-error">{{ error }}</div>
          <label class="field">
            <span>用户名</span>
            <input :value="user?.username" type="text" disabled />
            <small>用户名用于登录与展示，创建后不可修改。</small>
          </label>
          <label class="field">
            <span>邮箱</span>
            <input :value="user?.email" type="email" disabled />
          </label>
          <label class="field">
            <span>昵称 <em>*</em></span>
            <input v-model="form.displayName" type="text" maxlength="50" placeholder="你的昵称" />
            <small class="field-count">{{ form.displayName.length }} / 50</small>
          </label>
          <label class="field">
            <span>个人简介</span>
            <textarea v-model="form.bio" rows="5" maxlength="300" placeholder="用一两句话介绍自己，或者写一句喜欢的话…"></textarea>
            <small class="field-count">{{ form.bio.length }} / 300</small>
          </label>
          <button type="submit" class="btn btn-primary" :disabled="saving">{{ saving ? '保存中…' : '保存资料' }}</button>
        </form>
      </section>
    </div>
  </div>
</template>
