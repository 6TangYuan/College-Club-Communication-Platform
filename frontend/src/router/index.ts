import { createRouter, createWebHistory } from 'vue-router'
import { showToast } from 'vant'

/**
 * 修仙社团 · 界域图（双端路由配置）。
 */
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      redirect: '/portal/clubs',
    },
    // ==================== 📱 弟子移动端路由 ====================
    {
      path: '/portal/bind',
      name: 'Bind',
      component: () => import('@/views/portal/auth/Bind.vue'),
      meta: {
        title: '登仙录 · 凡俗身份认证',
        requiresAuth: false,
      },
    },
    {
      path: '/portal/clubs',
      name: 'ClubList',
      component: () => import('@/views/portal/club/ClubList.vue'),
      meta: {
        title: '万宗巡览 · 宗门大厅',
        requiresAuth: true,
      },
    },
    {
      path: '/portal/clubs/:id',
      name: 'ClubDetail',
      component: () => import('@/views/portal/club/ClubDetail.vue'),
      meta: {
        title: '山门探微 · 宗门详情',
        requiresAuth: true,
      },
    },

    // ==================== 📱 签到相关 ====================
    {
      path: '/portal/check-in',
      name: 'ActivityCheckIn',
      component: () => import('@/views/portal/activity/ActivityCheckIn.vue'),
      meta: {
        title: '灵台鉴令 · 扫码签到',
        requiresAuth: true,
      },
    },
    {
      path: '/portal/user',
      name: 'UserCenter',
      component: () => import('@/views/portal/user/UserCenter.vue'),
      meta: {
        title: '修行洞府 · 个人中心',
        requiresAuth: true,
      },
    },

    // ==================== 💻 掌门/长老管理端路由 ====================
    {
      path: '/admin/clubs/:id/publish',
      name: 'PublishActivity',
      component: () => import('@/views/admin/PublishActivity.vue'),
      meta: {
        title: '布道天下 · 发布历练',
        requiresAuth: true,
        requiresAdmin: true,
      },
    },
    {
      path: '/portal/activities/:id/qrcode',
      name: 'ActivityQrCode',
      component: () => import('@/views/admin/ActivityQrCode.vue'),
      meta: {
        title: '灵台显令 · 签到二维码',
        requiresAuth: true,
      },
    },

    // ==================== 🚫 404 兜底路由 ====================
    {
      path: '/:pathMatch(.*)*',  // ✅ 修复：去掉双斜杠
      name: 'NotFound',
      redirect: '/portal/clubs',
    },
  ],
})

/**
 * 枢纽守护 —— 全局前置守卫
 */
router.beforeEach((to, from, next) => {
  // 1. 设置页面标题
  document.title = (to.meta.title as string) ?? '修仙社团'

  // 2. 获取本地存储的身份令牌与角色值
  const token = localStorage.getItem('xian_token')
  const userRole = Number(localStorage.getItem('user_role') || '1') // 默认为 1（普通弟子）

  // 3. 调试日志（排查时使用，生产环境可删除）
  console.log('🔐 路由守卫:', {
    from: from.path,
    to: to.path,
    name: to.name,
    token: !!token,
    role: userRole,
    requiresAuth: to.meta.requiresAuth,
    requiresAdmin: to.meta.requiresAdmin,
  })

  // ========== 场景 A：需要登录但未登录 ==========
  if (to.meta.requiresAuth && !token) {
    // 如果已经在绑定页，不用重复跳转
    if (to.name === 'Bind') {
      next()
      return
    }
    // 跳转到绑定页，并记录来源
    next({
      name: 'Bind',
      query: { redirect: to.fullPath },
    })
    return
  }

  // ========== 场景 B：需要管理员权限但角色不足 ==========
  if (to.meta.requiresAdmin && userRole < 2) {
    // 使用 Vant 的提示（更优雅）
    showToast({
      message: '法力低微 —— 仅各宗门长老或掌门方可进入此结界！',
      duration: 3000,
    })
    // 如果已经在列表页，不重复跳转
    if (from.name === 'ClubList') {
      next(false) // 取消导航
      return
    }
    next({ name: 'ClubList' })
    return
  }

  // ========== 场景 C：已登录用户去绑定页 ==========
  if (to.name === 'Bind' && token) {
    next({ name: 'ClubList' })
    return
  }

  // ========== 场景 D：正常放行 ==========
  next()
})

export default router
