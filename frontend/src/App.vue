<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { isAdmin, isLoggedIn, signOut, user } from './stores/auth'
import { notify } from './stores/toast'
import ToastHost from './components/ToastHost.vue'

const route = useRoute()
const router = useRouter()
const menuOpen = ref(false)
const initial = computed(() => (user.value?.displayName || user.value?.username || '墨').slice(0, 1))

function closeMenu() {
  menuOpen.value = false
}

function logout() {
  signOut()
  closeMenu()
  notify('已安全退出，期待下次再来。', 'success')
  router.push('/')
}

watch(() => route.fullPath, () => {
  closeMenu()
  if (route.query.notice === 'admin-only') {
    notify('后台管理仅对管理员开放。', 'error')
    router.replace({ path: route.path, query: {} })
  }
})
</script>

<template>
  <div class="app-shell">
    <header class="site-header">
      <div class="container header-inner">
        <RouterLink to="/" class="brand" aria-label="墨屿首页" @click="closeMenu">
          <span class="brand-mark">墨</span>
          <span class="brand-word">
            <strong>墨屿</strong>
            <small>MOYU · NOTES</small>
          </span>
        </RouterLink>
        <button class="menu-toggle" type="button" :aria-expanded="menuOpen" aria-label="打开导航" @click="menuOpen = !menuOpen">
          <span></span><span></span><span></span>
        </button>
        <nav class="main-nav" :class="{ open: menuOpen }" aria-label="主导航">
          <RouterLink to="/" exact-active-class="active">首页</RouterLink>
          <RouterLink to="/articles" active-class="active">文章手记</RouterLink>
          <RouterLink to="/search" active-class="active">搜索</RouterLink>
          <template v-if="isLoggedIn">
            <RouterLink to="/me/articles" active-class="active">我的文章</RouterLink>
            <RouterLink v-if="isAdmin" to="/admin" active-class="active">后台管理</RouterLink>
          </template>
          <div class="nav-actions">
            <template v-if="isLoggedIn">
              <RouterLink to="/write" class="btn btn-primary btn-sm nav-write">＋ 写文章</RouterLink>
              <RouterLink to="/profile" class="nav-user" title="个人资料">
                <span class="user-avatar">{{ initial }}</span>
                <span class="nav-username">{{ user?.displayName || user?.username }}</span>
              </RouterLink>
              <button type="button" class="nav-logout" @click="logout">退出</button>
            </template>
            <template v-else>
              <RouterLink :to="{ path: '/login', query: { redirect: route.fullPath } }" class="nav-login">登录</RouterLink>
              <RouterLink to="/register" class="btn btn-primary btn-sm">加入墨屿</RouterLink>
            </template>
          </div>
        </nav>
      </div>
    </header>

    <main class="site-main">
      <RouterView v-slot="{ Component }">
        <Transition name="page" mode="out-in">
          <component :is="Component" />
        </Transition>
      </RouterView>
    </main>

    <footer class="site-footer">
      <div class="container footer-grid">
        <div class="footer-brand">
          <RouterLink to="/" class="brand brand-light">
            <span class="brand-mark">墨</span>
            <span class="brand-word"><strong>墨屿</strong><small>MOYU · NOTES</small></span>
          </RouterLink>
          <p>把零散的思考，写成一座座可以回望的岛。</p>
          <span class="footer-stamp">写于日常 · 长于思考</span>
        </div>
        <div class="footer-col">
          <h4>在这里</h4>
          <RouterLink to="/articles">文章手记</RouterLink>
          <RouterLink to="/search">站内搜索</RouterLink>
          <RouterLink v-if="isLoggedIn" to="/write">开始写作</RouterLink>
          <RouterLink v-else to="/login">登录账号</RouterLink>
        </div>
        <div class="footer-col">
          <h4>技术手记</h4>
          <span>Spring Boot 3 · JPA · JWT</span>
          <span>Vue 3 · Vue Router · Markdown</span>
          <span>MySQL 9 · 响应式设计</span>
        </div>
      </div>
      <div class="container footer-bottom">
        <span>© {{ new Date().getFullYear() }} 墨屿个人博客</span>
        <span>用文字，为日常留一盏灯。</span>
      </div>
    </footer>
    <ToastHost />
  </div>
</template>
