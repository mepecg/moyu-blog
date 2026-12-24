<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { signIn } from '../stores/auth'
import { notify } from '../stores/toast'

const route = useRoute()
const router = useRouter()
const form = reactive({ login: '', password: '' })
const error = ref('')
const submitting = ref(false)
const showPassword = ref(false)

function destination() {
  const redirect = route.query.redirect
  return typeof redirect === 'string' && redirect.startsWith('/') && !redirect.startsWith('//') ? redirect : '/'
}

async function submit() {
  error.value = ''
  if (!form.login.trim() || !form.password) {
    error.value = '请填写用户名（或邮箱）和密码。'
    return
  }
  submitting.value = true
  try {
    await signIn({ login: form.login.trim(), password: form.password })
    notify('欢迎回来，继续书写吧。')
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
      <section class="auth-art auth-art-login">
        <RouterLink to="/" class="brand brand-light auth-brand">
          <span class="brand-mark">墨</span>
          <span class="brand-word"><strong>墨屿</strong><small>MOYU · NOTES</small></span>
        </RouterLink>
        <div class="auth-art-body">
          <p class="eyebrow light"><span></span> WELCOME BACK</p>
          <h2>好久不见，<br />你的岛屿还在等你。</h2>
          <p>回来继续读几页书，写几行字，和同路的思考者聊一聊。</p>
        </div>
        <div class="auth-quote">
          <span>“</span>
          <p>我们写作，不是为了被看见，<br />而是为了看清自己。</p>
        </div>
      </section>

      <section class="auth-card paper-card">
        <p class="eyebrow"><span></span> SIGN IN</p>
        <h1>欢迎回来</h1>
        <p class="auth-lead">登录你的墨屿账号，继续阅读与记录。</p>
        <form class="form-stack" @submit.prevent="submit">
          <div v-if="error" class="alert alert-error">{{ error }}</div>
          <label class="field">
            <span>用户名或邮箱</span>
            <input v-model="form.login" type="text" autocomplete="username" placeholder="例如：moyu_writer" maxlength="120" autofocus />
          </label>
          <label class="field">
            <span>密码</span>
            <div class="password-wrap">
              <input v-model="form.password" :type="showPassword ? 'text' : 'password'" autocomplete="current-password" placeholder="输入你的密码" maxlength="72" />
              <button type="button" class="password-toggle" @click="showPassword = !showPassword">{{ showPassword ? '隐藏' : '显示' }}</button>
            </div>
          </label>
          <button type="submit" class="btn btn-primary btn-block btn-lg" :disabled="submitting">{{ submitting ? '正在登录…' : '登录墨屿 →' }}</button>
        </form>
        <p class="auth-switch">还没有账号？<RouterLink :to="{ path: '/register', query: route.query }">注册一个，开始写作</RouterLink></p>
        <div class="auth-help">
          <span>ℹ</span> 本地开发环境的管理员账号见项目 README，可登录后进入后台管理。
        </div>
      </section>
    </div>
  </div>
</template>
