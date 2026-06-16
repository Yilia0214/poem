import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, logout, getUserInfo } from '@/api/user'
import { getToken, setToken, removeToken } from '@/utils/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(getToken() || '')
  const userInfo = ref(null)
  
  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => userInfo.value?.role === 1)
  
  // 登录
  async function loginAction(loginForm) {
    const res = await login(loginForm)
    token.value = res.data.token
    userInfo.value = res.data.userInfo
    setToken(res.data.token)
    return res
  }
  
  // 获取用户信息
  async function getInfo() {
    const res = await getUserInfo()
    userInfo.value = res.data
    return res
  }
  
  // 退出登录
  async function logoutAction() {
    try {
      await logout()
    } catch (e) {
      // 忽略错误
    }
    token.value = ''
    userInfo.value = null
    removeToken()
  }
  
  // 更新用户信息
  function updateUserInfo(info) {
    userInfo.value = { ...userInfo.value, ...info }
  }
  
  return {
    token,
    userInfo,
    isLoggedIn,
    isAdmin,
    loginAction,
    getInfo,
    logoutAction,
    updateUserInfo
  }
})
