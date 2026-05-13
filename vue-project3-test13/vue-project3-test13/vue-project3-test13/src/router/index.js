// src/router/index.js
import { createRouter, createWebHashHistory } from 'vue-router'
import Login from '../views/Login.vue'
import StudentLayout from '../layouts/StudentLayout.vue'
import AdminLayout from '../layouts/AdminLayout.vue'
import StudentDashboard from '../views/student/Dashboard.vue'
import AdminDashboard from '../views/admin/Dashboard.vue'
import BigScreen from '../views/BigScreen.vue'

const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', name: 'Login', component: Login, meta: { title: '登录' } },
  {
    path: '/student',
    component: StudentLayout,
    meta: { requiresAuth: true, role: 'student' },
    children: [{ path: 'dashboard', component: StudentDashboard, meta: { title: '用电看板' } }]
  },
  {
    path: '/admin',
    component: AdminLayout,
    meta: { requiresAuth: true, role: 'admin' },
    children: [{ path: 'dashboard', component: AdminDashboard, meta: { title: '管理平台' } }]
  },
  { path: '/bigscreen', name: 'BigScreen', component: BigScreen, meta: { title: '数据大屏' } }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes,
})

router.beforeEach((to, from, next) => {
  const user = localStorage.getItem('user')
  
  if (to.path === '/login') {
    if (user) {
      const userInfo = JSON.parse(user)
      if (userInfo.role === 'student') next('/student/dashboard')
      else if (userInfo.role === 'admin') next('/admin/dashboard')
      else next()
    } else next()
    return
  }
  
  if (to.path === '/bigscreen') { next(); return }
  
  if (to.meta.requiresAuth) {
    if (!user) { next('/login'); return }
    next()
  } else {
    next()
  }
})

export default router