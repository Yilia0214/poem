import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/',
    component: () => import('@/views/layout/UserLayout.vue'),
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('@/views/home/Index.vue')
      },
      {
        path: 'poetry',
        name: 'PoetryList',
        component: () => import('@/views/poetry/List.vue')
      },
      {
        path: 'poetry/:id',
        name: 'PoetryDetail',
        component: () => import('@/views/poetry/Detail.vue')
      },
      {
        path: 'author',
        name: 'AuthorList',
        component: () => import('@/views/author/List.vue')
      },
      {
        path: 'author/:id',
        name: 'AuthorDetail',
        component: () => import('@/views/author/Detail.vue')
      },
      {
        path: 'dynasty',
        name: 'DynastyList',
        component: () => import('@/views/dynasty/List.vue')
      },
      {
        path: 'category',
        name: 'CategoryList',
        component: () => import('@/views/category/List.vue')
      },
      {
        path: 'search',
        name: 'SearchResult',
        component: () => import('@/views/search/Result.vue')
      },
      {
        path: 'user/profile',
        name: 'Profile',
        component: () => import('@/views/user/Profile.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: 'user/collection',
        name: 'Collection',
        component: () => import('@/views/user/Collection.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: 'user/study',
        name: 'Study',
        component: () => import('@/views/user/Study.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: 'ai-assistant',
        name: 'AiAssistant',
        component: () => import('@/views/ai/Assistant.vue'),
        meta: { requiresAuth: true }
      }
    ]
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/user/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/user/Register.vue')
  },
  {
    path: '/battle',
    name: 'AncientBattle',
    component: () => import('@/views/game/AncientBattle.vue')
  },
  {
    path: '/admin',
    component: () => import('@/views/admin/Layout.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: '',
        name: 'Dashboard',
        component: () => import('@/views/admin/Dashboard.vue')
      },
      {
        path: 'user',
        name: 'UserManage',
        component: () => import('@/views/admin/UserManage.vue')
      },
      {
        path: 'poetry',
        name: 'PoetryManage',
        component: () => import('@/views/admin/PoetryManage.vue')
      },
      {
        path: 'author',
        name: 'AuthorManage',
        component: () => import('@/views/admin/AuthorManage.vue')
      },
      {
        path: 'dynasty',
        name: 'DynastyManage',
        component: () => import('@/views/admin/DynastyManage.vue')
      },
      {
        path: 'category',
        name: 'CategoryManage',
        component: () => import('@/views/admin/CategoryManage.vue')
      },
      {
        path: 'tag',
        name: 'TagManage',
        component: () => import('@/views/admin/TagManage.vue')
      },
      {
        path: 'comment',
        name: 'CommentManage',
        component: () => import('@/views/admin/CommentManage.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()
  
  // 如果有token但没有用户信息，先获取用户信息
  if (userStore.isLoggedIn && !userStore.userInfo) {
    try {
      await userStore.getInfo()
    } catch (e) {
      // 获取用户信息失败，清除token
      userStore.logoutAction()
      if (to.meta.requiresAuth) {
        next({ name: 'Login', query: { redirect: to.fullPath } })
        return
      }
    }
  }
  
  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else if (to.meta.requiresAdmin && !userStore.isAdmin) {
    next({ name: 'Home' })
  } else {
    next()
  }
})

export default router
