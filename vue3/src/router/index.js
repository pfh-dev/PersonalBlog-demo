import { createRouter, createWebHistory } from 'vue-router'
import { useTokenStore } from '@/stores/token.js'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    // 前台（读者端）：免登录可访问
    { path: '/blog', name: 'blogHome', component: () => import('@/views/public/BlogHome.vue') },
    { path: '/blog/article/:id', name: 'blogArticle', component: () => import('@/views/public/BlogArticle.vue') },
    {
      path: '/', name: 'layout', component: () => import('@/views/Layout.vue'), redirect: '/article/category',
      //子路由（后台管理端）
      children: [
        { path: '/article/category', name: 'category', component: () => import('@/views/article/ArticleCategory.vue') },
        { path: '/article/manage', name: 'manager', component: () => import('@/views/article/ArticleManage.vue') },
        { path: '/user/avatar', name: 'avatar', component: () => import('@/views/user/UserAvatar.vue') },
        { path: '/user/info', name: 'info', component: () => import('@/views/user/UserInfo.vue') },
        { path: '/user/resetPassword', name: 'resetPassword', component: () => import('@/views/user/UserResetPassword.vue') }
      ]
    },
    { path: '/login', name: 'login', component: () => import('@/views/Login.vue') },
    // 兜底路由：未知路径回到前台首页，避免白屏
    { path: '/:pathMatch(.*)*', redirect: '/blog' }
  ]
})

// 全局前置守卫：后台页面必须登录；前台与登录页放行
router.beforeEach((to) => {
  const tokenStore = useTokenStore()
  const isPublic = to.path === '/login' || to.path.startsWith('/blog')
  if (!tokenStore.token && !isPublic) {
    return '/login'
  }
  if (tokenStore.token && to.path === '/login') {
    return '/'
  }
  return true
})

export default router
