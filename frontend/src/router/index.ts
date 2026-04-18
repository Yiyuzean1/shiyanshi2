import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', component: () => import('../pages/LoginPage.vue') },
    { path: '/register', component: () => import('../pages/RegisterPage.vue') },
    {
      path: '/',
      component: () => import('../layout/MainLayout.vue'),
      children: [
        { path: '', redirect: '/dashboard' },
        { path: 'dashboard', component: () => import('../pages/DashboardPage.vue'), meta: { roles: ['TEACHER', 'ADMIN'] } },
        { path: 'profile', component: () => import('../pages/ProfilePage.vue') },
        { path: 'equipments', component: () => import('../pages/EquipmentPage.vue') },
        { path: 'reservations/create', component: () => import('../pages/ReservationCreatePage.vue'), meta: { roles: ['STUDENT', 'TEACHER'] } },
        { path: 'reservations/mine', component: () => import('../pages/ReservationListPage.vue'), meta: { roles: ['STUDENT', 'TEACHER'] } },
        { path: 'approvals', component: () => import('../pages/ApprovalBoardPage.vue'), meta: { roles: ['TEACHER', 'ADMIN'] } },
        { path: 'checkin', component: () => import('../pages/CheckinPage.vue'), meta: { roles: ['STUDENT', 'ADMIN', 'TEACHER'] } },
        { path: 'repairs', component: () => import('../pages/RepairPage.vue') },
        { path: 'maintenances', component: () => import('../pages/MaintenancePage.vue'), meta: { roles: ['TEACHER', 'ADMIN'] } },
        { path: 'notifications', component: () => import('../pages/NotificationPage.vue') },
        { path: 'admin/users', component: () => import('../pages/AdminUsersPage.vue'), meta: { roles: ['ADMIN'] } },
        { path: 'admin/resources', component: () => import('../pages/AdminResourcesPage.vue'), meta: { roles: ['ADMIN', 'TEACHER'] } }
      ]
    }
  ]
})

router.beforeEach((to, _from, next) => {
  const auth = useAuthStore()
  if (to.path !== '/login' && to.path !== '/register' && !auth.isLogin) {
    next('/login')
    return
  }
  const roles = to.meta.roles as string[] | undefined
  if (roles && auth.role && !roles.includes(auth.role)) {
    next('/profile')
    return
  }
  next()
})

export default router
