<template>
  <div class="admin-login-page">
    <Icons />
    
    <!-- 装饰性背景元素 -->
    <div class="decorations">
      <SvgIcon name="setting" class="deco deco-setting-1" />
      <SvgIcon name="dashboard" class="deco deco-dashboard" />
      <SvgIcon name="cloud-pattern" class="deco deco-cloud-1" />
      <SvgIcon name="seal" class="deco deco-seal" />
    </div>
    
    <div class="login-container">
      <div class="login-left">
        <div class="brand">
          <h1 class="art-text">管理后台</h1>
          <p class="slogan">古诗词学习网 · 管理系统</p>
        </div>
        <div class="admin-features">
          <div class="feature-item">
            <SvgIcon name="poetry" size="24px" />
            <span>诗词管理</span>
          </div>
          <div class="feature-item">
            <SvgIcon name="author" size="24px" />
            <span>诗人管理</span>
          </div>
          <div class="feature-item">
            <SvgIcon name="user" size="24px" />
            <span>用户管理</span>
          </div>
          <div class="feature-item">
            <SvgIcon name="comment" size="24px" />
            <span>评论管理</span>
          </div>
        </div>
      </div>
      
      <div class="login-right">
        <div class="login-form-wrapper">
          <h2 class="form-title art-text">管理员登录</h2>
          
          <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
            <el-form-item prop="username">
              <el-input v-model="form.username" placeholder="请输入管理员账号" size="large">
                <template #prefix>
                  <SvgIcon name="user" size="18px" />
                </template>
              </el-input>
            </el-form-item>
            
            <el-form-item prop="password">
              <el-input v-model="form.password" type="password" placeholder="请输入密码" size="large" show-password>
                <template #prefix>
                  <SvgIcon name="lock" size="18px" />
                </template>
              </el-input>
            </el-form-item>
            
            <el-form-item>
              <button type="button" class="submit-btn" :disabled="loading" @click="handleLogin">
                <span class="btn-loading" v-if="loading"></span>
                <SvgIcon name="setting" size="18px" v-else />
                <span>登 录</span>
              </button>
            </el-form-item>
          </el-form>
          
          <div class="switch-login">
            <router-link to="/login" class="switch-link">
              <SvgIcon name="user" size="16px" />
              <span>切换到用户登录</span>
            </router-link>
          </div>
          
          <div class="back-home">
            <router-link to="/">
              <SvgIcon name="home" size="16px" />
              <span>返回首页</span>
            </router-link>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import SvgIcon from '@/components/icons/SvgIcon.vue'
import Icons from '@/components/icons/Icons.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入管理员账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  loading.value = true
  try {
    await userStore.loginAction(form)
    
    // 检查是否是管理员
    if (!userStore.isAdmin) {
      ElMessage.warning('该账号没有管理员权限')
      await userStore.logoutAction()
      return
    }
    
    ElMessage.success('登录成功')
    const redirect = route.query.redirect || '/admin'
    router.push(redirect)
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';

.admin-login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, $text-dark 0%, #2a1a10 100%);
  position: relative;
  overflow: hidden;
}

// 装饰元素容器
.decorations {
  position: absolute;
  inset: 0;
  pointer-events: none;
  z-index: 0;
}

.deco {
  position: absolute;
  color: $bg-color;
  opacity: 0.05;
}

.deco-setting-1 {
  width: 150px;
  height: 150px;
  top: 10%;
  left: 8%;
  animation: rotate 20s linear infinite;
}

.deco-dashboard {
  width: 120px;
  height: 120px;
  bottom: 15%;
  right: 10%;
  opacity: 0.04;
}

.deco-cloud-1 {
  width: 200px;
  height: 120px;
  top: 20%;
  right: 15%;
  opacity: 0.03;
}

.deco-seal {
  width: 80px;
  height: 80px;
  bottom: 20%;
  left: 15%;
  opacity: 0.06;
  transform: rotate(-10deg);
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.login-container {
  display: flex;
  width: 900px;
  min-height: 500px;
  background: $bg-light;
  border-radius: $border-radius-lg;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
  overflow: hidden;
  position: relative;
  z-index: 1;
}

.login-left {
  flex: 1;
  background: linear-gradient(135deg, $text-dark 0%, #1a0f08 100%);
  padding: 60px 40px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  color: $bg-color;
  
  .brand {
    margin-bottom: 50px;
    
    h1 {
      font-size: 32px;
      margin-bottom: 10px;
    }
    
    .slogan {
      font-size: 14px;
      opacity: 0.7;
    }
  }
  
  .admin-features {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 20px;
    
    .feature-item {
      display: flex;
      align-items: center;
      gap: 10px;
      padding: 15px;
      background: rgba(255, 255, 255, 0.08);
      border-radius: $border-radius;
      font-size: 14px;
      opacity: 0.9;
    }
  }
}

.login-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  position: relative;
  
  &::before {
    content: '';
    position: absolute;
    top: 20px;
    right: 20px;
    width: 60px;
    height: 60px;
    border: 2px solid $border-color;
    border-radius: 50%;
    opacity: 0.3;
  }
}

.login-form-wrapper {
  width: 100%;
  max-width: 320px;
  
  .form-title {
    font-size: 28px;
    color: $text-dark;
    margin-bottom: 30px;
    text-align: center;
  }
  
  .submit-btn {
    width: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
    padding: 14px 20px;
    background: $text-dark;
    color: $bg-light;
    border: none;
    border-radius: $border-radius;
    font-size: 16px;
    cursor: pointer;
    transition: all 0.3s ease;
    
    &:hover:not(:disabled) {
      background: #1a0f08;
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
    }
    
    &:disabled {
      opacity: 0.7;
      cursor: not-allowed;
    }
    
    .btn-loading {
      width: 18px;
      height: 18px;
      border: 2px solid transparent;
      border-top-color: $bg-light;
      border-radius: 50%;
      animation: spin 0.8s linear infinite;
    }
  }
  
  @keyframes spin {
    to { transform: rotate(360deg); }
  }
  
  .switch-login {
    text-align: center;
    margin-top: 25px;
    
    .switch-link {
      display: inline-flex;
      align-items: center;
      gap: 6px;
      color: $primary-color;
      font-size: 14px;
      padding: 10px 20px;
      border: 2px solid $primary-color;
      border-radius: 20px;
      transition: all 0.3s;
      
      &:hover {
        background: $primary-color;
        color: $bg-light;
      }
    }
  }
  
  .back-home {
    text-align: center;
    margin-top: 20px;
    
    a {
      display: inline-flex;
      ali