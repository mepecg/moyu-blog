<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { signUp } from '../stores/auth'
import { notify } from '../stores/toast'

const route = useRoute()
const router = useRouter()
const form = reactive({ username: '', email: '', displayName: '', password: '', confirmPassword: '' })
const error = ref('')
const submitting = ref(false)
const showPassword = ref(false)

function destination() {
  const redirect = route.query.redirect
  return typeof redirect === 'string' && redirect.startsWith('/') && !redirect.startsWith('//') ? redirect : '/'
}

async function submit() {
  error.value = ''
  const username = form.username.trim()
  const email = form.email.trim()
  if (!username || !email || !form.password) {
    error.value = '请把用户名、邮箱和密码填写完整。'
    return
  }
  if (!/^[A-Za-z0-9_]{3,20}$/.test(username)) {
    error.value = '用户名只能包含字母、数字和下划线，长度 3–20 位。'
    return
  }
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
    error.value = '请输入正确的邮箱地址。'
    return
  }
  if (form.password.length < 8 || form.password.length > 72) {
    error.value = '密码长度需要在 8–72 个字符之间。'
    return
  }
  if (form.password !== form.confirmPassword) {
    error.value = '两次输入的密码不一致。'
    return
  }
  submitting.value = true
  try {
    await signUp({
      username,
      email,
      password: form.password,
      displayName: form.displayName.trim() || username,
    })
    notify('欢迎加入墨屿，你的第一页已经准备好了。')
    router.replace(destination())
  } catch (err) {
    error.value = err.message
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="auth-page">
    <div class="container auth-layout">
      <section class="auth-art auth-art-register">
        <RouterLink to="/" class="brand brand-light auth-brand">
          <span class="brand-mark">墨</span>
          <span class="brand-word"><strong>墨屿</strong><small>MOYU · NOTES</small></span>
        </RouterLink>
        <div class="auth-art-body">
          <p class="eyebrow light"><span></span> A NEW ISLAND</p>
          <h2>从今天起，<br />给想法留一片岸。</h2>
          <p>创建账号，发布你的文章，收藏阅读的足迹，也让思考在交流中慢慢长成一棵树。</p>
          <ul class="auth-benefits">
            <li><span>✦</span> 用 Markdown 自在地写作</li>
            <li><span>✦</span> 分类、标签，把灵感整理成册</li>
            <li><span>✦</span> 在留言里遇见同频的人</li>
          </ul>
        </div>
        <p class="auth-art-foot">MOYU · 让每一次表达都有回声</p>
      </section>

      <section class="auth-card paper-card">
        <p class="eyebrow"><span></span> JOIN MOYU</p>
        <h1>加入墨屿</h1>
        <p class="auth-lead">只需一分钟，创建属于你的写作空间。</p>
        <form class="form-stack" @submit.prevent="submit">
          <div v-if="error" class="alert alert-error">{{ error }}</div>
          <div class="form-two-cols">
            <label class="field">
              <span>用户名 <em>*</em></span>
              <input v-model="form.username" type="text" autocomplete="username" placeholder="3–20 位字母/数字/_" maxlength="20" autofocus />
            </label>
            <label class="field">
              <span>昵称</span>
              <input v-model="form.displayName" type="text" autocomplete="name" placeholder="大家怎么称呼你" maxlength="50" />
            </label>
          </div>
          <label class="field">
            <span>邮箱 <em>*</em></span>
            <input v-model="form.email" type="email" autocomplete="email" placeholder="name@example.com" maxlength="120" />
          </label>
          <div class="form-two-cols">
            <label class="field">
              <span>密码 <em>*</em></span>
              <div class="password-wrap">
                <input v-model="form.password" :type="showPassword ? 'text' : 'password'" autocomplete="new-password" placeholder="至少 8 个字符" maxlength="72" />
                <button type="button" class="password-toggle" @click="showPassword = !showPassword">{{ showPassword ? '隐藏' : '显示' }}</button>
              </div>
            </label>
            <label class="field">
              <span>确认密码 <em>*</em></span>
              <input v-model="form.confirmPassword" :type="showPassword ? 'text' : 'password'" autocomplete="new-password" placeholder="再输入一次" maxlength="72" />
            </label>
          </div>
          <p class="form-hint">密码至少 8 位。你的邮箱只用于登录与账号识别。</p>
          <button type="submit" class="btn btn-primary btn-block btn-lg" :disabled="submitting">{{ submitting ? '正在创建账号…' : '创建我的墨屿账号 →' }}</button>
        </form>
        <p class="auth-switch">已经有账号了？<RouterLink :to="{ path: '/login', query: route.query }">直接登录</RouterLink></p>
      </section>
    </div>
  </div>
</template>
