import { createRouter, createWebHashHistory } from 'vue-router'
import { token, user } from '../stores/auth'

const routes = [
  { path: '/', name: 'home', component: () => import('../views/HomeView.vue'), meta: { title: '首页' } },
  { path: '/articles', name: 'articles', component: () => import('../views/ArticlesView.vue'), meta: { title: '文章手记' } },
  { path: '/articles/:slug', name: 'article', component: () => import('../views/ArticleDetailView.vue'), meta: { title: '阅读文章' } },
  { path: '/search', name: 'search', component: () => import('../views/SearchView.vue'), meta: { title: '搜索' } },
  { path: '/login', name: 'login', component: () => import('../views/LoginView.vue'), meta: { title: '登录', guestOnly: true } },
  { path: '/register', name: 'register', component: () => import('../views/RegisterView.vue'), meta: { title: '加入墨屿', guestOnly: true } },
  { path: '/profile', name: 'profile', component: () => import('../views/ProfileView.vue'), meta: { title: '个人资料', requiresAuth: true } },
  { path: '/write', name: 'write', component: () => import('../views/EditorView.vue'), meta: { title: '写新文章', requiresAuth: true } },
  { path: '/write/:slug', name: 'edit', component: () => import('../views/EditorView.vue'), meta: { title: '编辑文章', requiresAuth: true } },
  { path: '/me/articles', name: 'my-articles', component: () => import('../views/MyArticlesView.vue'), meta: { title: '我的文章', requiresAuth: true } },
  {
    path: '/admin',
    component: () => import('../views/admin/AdminView.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      { path: '', name: 'admin-overview', component: () => import('../views/admin/AdminOverview.vue'), meta: { title: '后台概览' } },
      { path: 'articles', name: 'admin-articles', component: () => import('../views/admin/AdminArticles.vue'), meta: { title: '文章管理' } },
      { path: 'comments', name: 'admin-comments', component: () => import('../views/admin/AdminComments.vue'), meta: { title: '评论管理' } },
      { path: 'taxonomies', name: 'admin-taxonomies', component: () => import('../views/admin/AdminTaxonomies.vue'), meta: { title: '分类与标签' } },
      { path: 'users', name: 'admin-users', component: () => import('../views/admin/AdminUsers.vue'), meta: { title: '用户管理' } },
    ],
  },
  { path: '/:pathMatch(.*)*', name: 'not-found', component: () => import('../views/NotFoundView.vue'), meta: { title: '页面未找到' } },
]

const router = createRouter({
  history: createWebHashHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) return savedPosition
    if (to.hash) return { el: to.hash, behavior: 'smooth' }
    return { top: 0 }
  },
})

router.beforeEach((to) => {
  if (to.meta.requiresAuth && !token.value) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.matched.some((record) => record.meta.requiresAdmin)) {
    if (!token.value) return { path: '/login', query: { redirect: to.fullPath } }
    if (user.value?.role !== 'ADMIN') return { path: '/', query: { notice: 'admin-only' } }
  }
  if (to.meta.guestOnly && token.value) return { path: '/' }
  return true
})

router.afterEach((to) => {
  document.title = `${to.meta.title || '阅读'} · 墨屿`
})

export default router
