<template>
  <div class="admin-layout">
    <Icons />
    <!-- 固定侧边栏 -->
    <aside class="admin-sidebar">
      <div class="sidebar-header">
        <h1 class="logo art-text" @click="router.push('/')">古诗词管理</h1>
      </div>
      
      <nav class="sidebar-menu">
        <router-link to="/admin" class="menu-item" :class="{ active: route.path === '/admin' }">
          <SvgIcon name="dashboard" size="20px" />
          <span>仪表盘</span>
        </router-link>
        <router-link to="/admin/user" class="menu-item" :class="{ active: route.path === '/admin/user' }">
          <SvgIcon name="user" size="20px" />
          <span>用户管理</span>
        </router-link>
        <router-link to="/admin/poetry" class="menu-item" :class="{ active: route.path === '/admin/poetry' }">
          <SvgIcon name="poetry" size="20px" />
          <span>诗词管理</span>
        </router-link>
        <router-link to="/admin/author" class="menu-item" :class="{ active: route.path === '/admin/author' }">
          <SvgIcon name="author" size="20px" />
          <span>诗人管理</span>
        </router-link>
        <router-link to="/admin/dynasty" class="menu-item" :class="{ active: route.path === '/admin/dynasty' }">
          <SvgIcon name="dynasty" size="20px" />
          <span>朝代管理</span>
        </router-link>
        <router-link to="/admin/category" class="menu-item" :class="{ active: route.path === '/admin/category' }">
          <SvgIcon name="category" size="20px" />
          <span>分类管理</span>
        </router-link>
        <router-link to="/admin/tag" class="menu-item" :class="{ active: route.path === '/admin/tag' }">
          <SvgIcon name="tag" size="20px" />
          <span>标签管理</span>
        </router-link>
        <router-link to="/admin/comment" class="menu-item" :class="{ active: route.path === '/admin/comment' }">
          <SvgIcon name="comment" size="20px" />
          <span>评论管理</span>
        </router-link>
      </nav>
      
      <div class="sidebar-footer">
        <router-link to="/" class="back-link">
          <SvgIcon name="home" size="18px" />
          <span>返回前台</span>
        </router-link>
      </div>
    </aside>
    
    <!-- 主内容区 -->
    <div class="admin-main">
      <header class="admin-header">
        <div class="header-left">
          <span class="page-name">{{ currentPageName }}</span>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="userStore.userInfo?.avatar">
                {{ userStore.userInfo?.nickname?.charAt(0) || 'A' }}
              </el-avatar>
              <span>{{ userStore.userInfo?.nickname || '管理员' }}</span>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <SvgIcon name="user" size="16px" />
                  <span>个人中心</span>
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <SvgIcon name="logout" size="16px" />
                  <span>退出登录</span>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>
      
      <main class="admin-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import SvgIcon from '@/components/icons/SvgIcon.vue'
import Icons from '@/components/icons/Icons.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const pageNames = {
  '/admin': '仪表盘',
  '/admin/user': '用户管理',
  '/admin/poetry': '诗词管理',
  '/admin/author': '诗人管理',
  '/admin/dynasty': '朝代管理',
  '/admin/category': '分类管理',
  '/admin/tag': '标签管理',
  '/admin/comment': '评论管理'
}

const currentPageName = computed(() => pageNames[route.path] || '后台管理')

const handleCommand = async (command) => {
  if (command === 'profile') {
    router.push('/user/profile')
  } else if (command === 'logout') {
    await userStore.logoutAction()
    ElMessage.success('已退出登录')
    router.push('/login')
  }
}
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';

.admin-layout {
  display: flex;
  min-height: 100vh;
  background: $bg-color;
}

.admin-sidebar {
  width: 240px;
  background: $text-dark;
  color: $bg-color;
  display: flex;
  flex-direction: column;
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  z-index: 100;
  
  .sidebar-header {
    padding: 20px;
    border-bottom: 1px solid rgba(255, 255, 255, 0.1);
    
    .logo {
      font-size: 20px;
      color: $bg-color;
      cursor: pointer;
      text-align: center;
    }
  }
  
  .sidebar-menu {
    flex: 1;
    padding: 15px 0;
    overflow-y: auto;
    
    .menu-item {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 14px 20px;
      color: rgba(255, 255, 255, 0.7);
      transition: all 0.3s;
      
      &:hover {
        background: rgba(255, 255, 255, 0.1);
        color: $bg-color;
      }
      
      &.active {
        background: $primary-color;
        color: $bg-color;
      }
    }
  }
  
  .sidebar-footer {
    padding: 15px 20px;
    border-top: 1px solid rgba(255, 255, 255, 0.1);
    
    .back-link {
      display: flex;
      align-items: center;
      gap: 10px;
      color: rgba(255, 255, 255, 0.7);
      font-size: 14px;
      
      &:hover {
        color: $bg-color;
      }
    }
  }
}

.admin-main {
  flex: 1;
  margin-left: 240px;
  display: flex;
  flex-direction: column;
}

.admin-header {
  height: 60px;
  background: $bg-light;
  border-bottom: 1px solid $border-color;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  position: sticky;
  top: 0;
  z-index: 50;
  
  .page-name {
    font-size: 18px;
    font-weight: 500;
    color: $text-dark;
  }
  
  .user-info {
    display: flex;
    align-items: center;
    gap: 10px;
    cursor: pointer;
    padding: 5px 10px;
    border-radius: $border-radius;
    
    &:hover {
      background: $bg-color;
    }
    
    .el-avatar {
      background: $primary-color;
      color: $bg-color;
    }
    
    span {
      font-size: 14px;
      color: $text-color;
    }
  }
}

.admin-content {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  background: $bg-dark;
}

:deep(.el-dropdown-menu__item) {
  display: flex;
  align-items: center;
  gap: 8px;
}
</style>
