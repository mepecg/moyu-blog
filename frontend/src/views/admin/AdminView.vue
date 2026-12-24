<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { user } from '../../stores/auth'

const route = useRoute()
const mobileNavOpen = ref(false)

const links = [
  { to: '/admin', label: '后台概览', glyph: '◈', exact: true },
  { to: '/admin/articles', label: '文章管理', glyph: '✎' },
  { to: '/admin/comments', label: '评论管理', glyph: '◌' },
  { to: '/admin/taxonomies', label: '分类与标签', glyph: '⌗' },
  { to: '/admin/users', label: '用户管理', glyph: '♙' },
]
const pageTitle = computed(() => route.meta.title || '后台管理')
watch(() => route.fullPath, () => { mobileNavOpen.value = false })
</script>

<template>
  <div class="admin-shell">
    <div class="container admin-toprow">
      <div>
        <p class="eyebrow"><span></span> EDITORIAL CONSOLE</p>
        <h1>墨屿后台</h1>
        <p>你好，{{ user?.displayName || user?.username }}。在这里照看每一篇文章与每一次交流。</p>
      </div>
      <button type="button" class="btn btn-outline admin-mobile-toggle" @click="mobileNavOpen = !mobileNavOpen">☰ {{ mobileNavOpen ? '收起菜单' : '管理菜单' }}</button>
    </div>
    <div class="container admin-layout">
      <aside class="admin-sidebar paper-card" :class="{ open: mobileNavOpen }">
        <div class="admin-profile">
          <span class="admin-avatar">{{ (user?.displayName || user?.username || 'A').slice(0, 1).toUpperCase() }}</span>
          <div><strong>{{ user?.displayName || user?.username }}</strong><small>管理员 · {{ pageTitle }}</small></div>
        </div>
        <nav class="admin-nav" aria-label="后台导航">
          <RouterLink v-for="link in links" :key="link.to" :to="link.to" :class="{ active: link.exact ? route.path === '/admin' || route.path === '/admin/' : route.path.startsWith(link.to) }">
            <span class="admin-nav-glyph">{{ link.glyph }}</span>{{ link.label }}
            <span class="admin-nav-arrow">→</span>
          </RouterLink>
        </nav>
        <div class="admin-sidebar-foot">
          <RouterLink to="/write" class="btn btn-primary btn-block">＋ 写一篇新文章</RouterLink>
          <RouterLink to="/" class="admin-back-site">← 回到博客首页</RouterLink>
        </div>
      </aside>
      <main class="admin-content"><RouterView /></main>
    </div>
  </div>
</template>
