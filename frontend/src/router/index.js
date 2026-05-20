import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const routes = [
  { path: '/', component: () => import('@/views/Home.vue'), meta: { title: '首页' } },
  { path: '/posts', component: () => import('@/views/PostList.vue'), meta: { title: '文章' } },
  { path: '/post/:id', component: () => import('@/views/PostDetail.vue'), meta: { title: '阅读' } },
  { path: '/categories', component: () => import('@/views/Categories.vue'), meta: { title: '分类' } },
  { path: '/tags', component: () => import('@/views/Tags.vue'), meta: { title: '标签' } },
  { path: '/archive', component: () => import('@/views/Archive.vue'), meta: { title: '归档' } },
  { path: '/interviews', component: () => import('@/views/InterviewList.vue'), meta: { title: '面试记录' } },
  { path: '/interviews/new', component: () => import('@/views/InterviewEditor.vue'), meta: { title: '新建面试' } },
  { path: '/interviews/edit/:id', component: () => import('@/views/InterviewEditor.vue'), meta: { title: '编辑面试' } },
  { path: '/interviews/:id', component: () => import('@/views/InterviewDetail.vue'), meta: { title: '面试详情' } },
  { path: '/companies', component: () => import('@/views/Companies.vue'), meta: { title: '公司情报' } },
  { path: '/companies/:id', component: () => import('@/views/CompanyDetail.vue'), meta: { title: '公司详情' } },
  { path: '/about', component: () => import('@/views/About.vue'), meta: { title: '关于' } },
  { path: '/login', component: () => import('@/views/Login.vue'), meta: { title: '登录' } },
  {
    path: '/admin',
    component: () => import('@/views/admin/AdminLayout.vue'),
    meta: { requiresAdmin: true },
    children: [
      { path: '', redirect: '/admin/posts' },
      { path: 'posts', component: () => import('@/views/admin/PostManage.vue'), meta: { title: '文章管理' } },
      { path: 'posts/new', component: () => import('@/views/admin/PostEditor.vue'), meta: { title: '写文章' } },
      { path: 'posts/edit/:id', component: () => import('@/views/admin/PostEditor.vue'), meta: { title: '编辑文章' } },
      { path: 'categories', component: () => import('@/views/admin/CategoryManage.vue'), meta: { title: '分类管理' } },
      { path: 'tags', component: () => import('@/views/admin/TagManage.vue'), meta: { title: '标签管理' } }
    ]
  },
  { path: '/:pathMatch(.*)*', component: () => import('@/views/NotFound.vue') }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() { return { top: 0 } }
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} · G·Code Blog` : 'G·Code Blog'
  if (to.meta.requiresAdmin) {
    const auth = useAuthStore()
    if (!auth.isLogin) return next('/login?redirect=' + to.fullPath)
    if (!auth.isAdmin) return next('/')
  }
  next()
})

export default router
