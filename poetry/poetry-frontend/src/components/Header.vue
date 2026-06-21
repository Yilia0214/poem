<template>
  <header class="header">
    <div class="header-container">
      <div class="logo" @click="router.push('/')">
        <span class="logo-text art-text">古诗词学习网</span>
      </div>
      
      <nav class="nav-menu">
        <router-link to="/" class="nav-item" :class="{ active: route.path === '/' }">
          <SvgIcon name="home" size="18px" />
          <span>首页</span>
        </router-link>
        <router-link to="/poetry" class="nav-item" :class="{ active: route.path.startsWith('/poetry') }">
          <SvgIcon name="poetry" size="18px" />
          <span>诗词</span>
        </router-link>
        <router-link to="/author" class="nav-item" :class="{ active: route.path.startsWith('/author') }">
          <SvgIcon name="author" size="18px" />
          <span>诗人</span>
        </router-link>
        <router-link to="/dynasty" class="nav-item" :class="{ active: route.path === '/dynasty' }">
          <SvgIcon name="dynasty" size="18px" />
          <span>朝代</span>
        </router-link>
        <router-link to="/category" class="nav-item" :class="{ active: route.path === '/category' }">
          <SvgIcon name="category" size="18px" />
          <span>分类</span>
        </router-link>
        <router-link to="/ai-assistant" class="nav-item ai-nav" :class="{ active: route.path === '/ai-assistant' }">
          <SvgIcon name="ai" size="18px" />
          <span>AI助手</span>
        </router-link>
        <router-link to="/battle" class="nav-item" :class="{ active: route.path === '/battle' }">
          <SvgIcon name="game" size="18px" />
          <span>林亭雅集</span>
        </router-link>
      </nav>
      
      <div class="header-right">
        <div class="search-box">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索诗词、诗人..."
            @keyup.enter="handleSearch"
            clearable
          >
            <template #prefix>
              <SvgIcon name="search" size="16px" />
            </template>
          </el-input>
        </div>
        
        <div class="user-area" v-if="userStore.isLoggedIn">
          <el-dropdown @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="userStore.userInfo?.avatar || defaultAvatar">
                {{ userStore.userInfo?.nickname?.charAt(0) || 'U' }}
              </el-avatar>
              <span class="username">{{ userStore.userInfo?.nickname || '用户' }}</span>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <SvgIcon name="user" size="16px" />
                  <span>个人中心</span>
                </el-dropdown-item>
                <el-dropdown-item command="collection">
                  <SvgIcon name="collect" size="16px" />
                  <span>我的收藏</span>
                </el-dropdown-item>
                <el-dropdown-item command="study">
                  <SvgIcon name="study" size="16px" />
                  <span>学习记录</span>
                </el-dropdown-item>
                <el-dropdown-item v-if="userStore.isAdmin" command="admin" divided>
                  <SvgIcon name="setting" size="16px" />
                  <span>后台管理</span>
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <SvgIcon name="logout" size="16px" />
                  <span>退出登录</span>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
        
        <div class="auth-buttons" v-else>
          <button class="auth-btn auth-btn-outline" @click="router.push('/login')">
            <SvgIcon name="user" size="16px" />
            <span>登录</span>
          </button>
          <button class="auth-btn auth-btn-filled" @click="router.push('/register')">
            <SvgIcon name="add" size="16px" />
            <span>注册</span>
          </button>
        </div>
      </div>
    </div>
  </header>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const searchKeyword = ref('')
const defaultAvatar = 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAxMDAgMTAwIj48cmVjdCB3aWR0aD0iMTAwIiBoZWlnaHQ9IjEwMCIgZmlsbD0iI0YyRThDNiIvPjx0ZXh0IHg9IjUwIiB5PSI2NSIgZm9udC1mYW1pbHk9InNlcmlmIiBmb250LXNpemU9IjQwIiBmaWxsPSIjNUM0MDMzIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIj7nlKg8L3RleHQ+PC9zdmc+'

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({ path: '/search', query: { keyword: searchKeyword.value.trim() } })
  }
}

const handleCommand = async (command) => {
  switch (command) {
    case 'profile':
      router.push('/user/profile')
      break
    case 'collection':
      router.push('/user/collection')
      break
    case 'study':
      router.push('/user/study')
      break
    case 'admin':
      router.push('/admin')
      break
    case 'logout':
      await userStore.logoutAction()
      ElMessage.success('已退出登录')
      router.push('/')
      break
  }
}
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';

.header {
  background: linear-gradient(135deg, $bg-light 0%, $bg-color 100%);
  border-bottom: 2px solid $border-color;
  position: sticky;
  top: 0;
  z-index: 100;
  box-shadow: $box-shadow;
}

.header-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 20px;
  height: 70px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  cursor: pointer;
  
  .logo-text {
    font-size: 28px;
    color: $primary-color;
    font-weight: bold;
    letter-spacing: 2px;
  }
}

.nav-menu {
  display: flex;
  gap: 8px;
  
  .nav-item {
    display: flex;
    align-items: center;
    gap: 6px;
    padding: 10px 18px;
    color: $text-color;
    border-radius: $border-radius;
    transition: all 0.3s;
    font-size: 15px;
    
    &:hover {
      background: $bg-dark;
      color: $text-dark;
    }
    
    &.active {
      background: $primary-color;
      color: $bg-light;
    }
    
    &.ai-nav {
      background: linear-gradient(135deg, rgba(92, 64, 51, 0.1) 0%, rgba(61, 40, 23, 0.1) 100%);
      border: 1px solid $border-color;
      
      &:hover {
        background: linear-gradient(135deg, rgba(92, 64, 51, 0.2) 0%, rgba(61, 40, 23, 0.2) 100%);
        border-color: $primary-color;
      }
      
      &.active {
        background: linear-gradient(135deg, $primary-color 0%, $text-dark 100%);
        border-color: transparent;
        color: $bg-light;
      }
    }
  }
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.search-box {
  width: 220px;
  
  :deep(.el-input__wrapper) {
    border-radius: 20px;
    padding-left: 15px;
  }
}

.user-area {
  .user-info {
    display: flex;
    align-items: center;
    gap: 10px;
    cursor: pointer;
    padding: 5px 10px;
    border-radius: $border-radius;
    transition: background 0.3s;
    
    &:hover {
      background: $bg-dark;
    }
    
    .username {
      font-size: 14px;
      color: $text-color;
    }
  }
}

.auth-buttons {
  display: flex;
  gap: 12px;
  
  .auth-btn {
    display: flex;
    align-items: center;
    gap: 6px;
    padding: 8px 18px;
    border-radius: 20px;
    font-size: 14px;
    cursor: pointer;
    transition: all 0.3s ease;
    border: 2px solid $primary-color;
    
    &.auth-btn-outline {
      background: transparent;
      color: $primary-color;
      
      &:hover {
        background: $primary-color;
        color: $bg-light;
      }
    }
    
    &.auth-btn-filled {
      background: $primary-color;
      color: $bg-light;
      
      &:hover {
        background: $text-dark;
        border-color: $text-dark;
      }
    }
  }
}

:deep(.el-dropdown-menu__item) {
  display: flex;
  align-items: center;
  gap: 8px;
}
</style>
