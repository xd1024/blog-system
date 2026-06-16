import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import BlogList from '../views/BlogList.vue'
import AddBlog from '../views/AddBlog.vue'
import EditBlog from '../views/EditBlog.vue'
import { useUserStore } from '../stores/user'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', redirect: '/login' },
    { path: '/login', component: Login },
    { path: '/register', component: Register },
    { 
      path: '/blogs', 
      component: BlogList,
      meta: { requireAuth: true } // 需要登录才能访问
    },
    { 
      path: '/add-blog', 
      component: AddBlog,
      meta: { requireAuth: true }
    },
    { 
      path: '/edit-blog/:id', 
      component: EditBlog,
      meta: { requireAuth: true }
    }
  ]
})

// 路由守卫：验证登录状态
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  const requiresAuth = to.meta.requireAuth

  // 需要登录但未登录 → 跳登录页
  if (requiresAuth && !userStore.token) {
    next('/login')
  } 
  // 已登录但访问登录/注册页 → 跳博客列表
  else if (!requiresAuth && userStore.token && (to.path === '/login' || to.path === '/register')) {
    next('/blogs')
  } 
  else {
    next()
  }
})

export default router