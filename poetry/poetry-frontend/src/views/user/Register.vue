<template>
  <div class="register-page">
    <Icons />
    
    <!-- 装饰性背景元素 -->
    <div class="decorations">
      <SvgIcon name="bamboo" class="deco deco-bamboo-1" />
      <SvgIcon name="plum" class="deco deco-plum-1" />
      <SvgIcon name="cloud-pattern" class="deco deco-cloud-1" />
      <SvgIcon name="cloud-pattern" class="deco deco-cloud-2" />
      <SvgIcon name="orchid" class="deco deco-orchid-1" />
      <SvgIcon name="orchid" class="deco deco-orchid-2" />
      <SvgIcon name="mountain" class="deco deco-mountain" />
      <SvgIcon name="seal" class="deco deco-seal" />
      <SvgIcon name="brush" class="deco deco-brush" />
      <SvgIcon name="scroll" class="deco deco-scroll" />
    </div>
    
    <div class="register-container">
      <div class="register-left">
        <div class="brand">
          <h1 class="art-text">古诗词学习网</h1>
          <p class="slogan">传承中华文化 · 品味诗词之美</p>
        </div>
        <div class="poetry-quote art-text">
          <p>海内存知己，天涯若比邻。</p>
          <p>无为在歧路，儿女共沾巾。</p>
          <span class="author">—— 王勃《送杜少府之任蜀州》</span>
        </div>
        <div class="left-decorations">
          <SvgIcon name="scroll" class="left-deco scroll-icon" />
        </div>
      </div>
      
      <div class="register-right">
        <div class="register-form-wrapper">
          <h2 class="form-title art-text">注册账号</h2>
          
          <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
            <el-form-item prop="username">
              <el-input v-model="form.username" placeholder="请输入用户名" size="large">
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
            
            <el-form-item prop="confirmPassword">
              <el-input v-model="form.confirmPassword" type="password" placeholder="请确认密码" size="large" show-password>
                <template #prefix>
                  <SvgIcon name="lock" size="18px" />
                </template>
              </el-input>
            </el-form-item>
            
            <el-form-item prop="nickname">
              <el-input v-model="form.nickname" placeholder="请输入昵称" size="large">
                <template #prefix>
                  <SvgIcon name="author" size="18px" />
                </template>
              </el-input>
            </el-form-item>
            
            <el-form-item prop="email">
              <el-input v-model="form.email" placeholder="请输入邮箱（选填）" size="large">
                <template #prefix>
                  <SvgIcon name="email" size="18px" />
                </template>
              </el-input>
            </el-form-item>
            
            <el-form-item>
              <button type="button" class="submit-btn" :disabled="loading" @click="handleRegister">
                <span class="btn-loading" v-if="loading"></span>
                <SvgIcon name="add" size="18px" v-else />
                <span>注 册</span>
              </button>
            </el-form-item>
          </el-form>
          
          <div class="form-footer">
            <span>已有账号？</span>
            <router-link to="/login" class="link">立即登录</router-link>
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
import { useRouter } from 'vue-router'
import { register } from '@/api/user'
import { ElMessage } from 'element-plus'
import SvgIcon from '@/components/icons/SvgIcon.vue'
import Icons from '@/components/icons/Icons.vue'

const router = useRouter()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  nickname: '',
  email: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为3-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  loading.value = true
  try {
    await register({
      username: form.username,
      password: form.password,
      nickname: form.nickname,
      email: form.email || undefined
    })
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';

.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, $bg-color 0%, $bg-dark 100%);
  padding: 20px;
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
  color: $primary-color;
  opacity: 0.08;
}

.deco-bamboo-1 {
  width: 100px;
  height: 160px;
  top: 5%;
  left: 5%;
  opacity: 0.06;
  animation: sway 6s ease-in-out infinite;
}

.deco-plum-1 {
  width: 100px;
  height: 100px;
  bottom: 10%;
  left: 10%;
  animation: float 8s ease-in-out infinite;
}

.deco-cloud-1 {
  width: 160px;
  height: 90px;
  top: 10%;
  right: 8%;
  opacity: 0.05;
  animation: drift 12s ease-in-out infinite;
}

.deco-cloud-2 {
  width: 120px;
  height: 70px;
  top: 35%;
  left: 3%;
  opacity: 0.04;
  animation: drift 14s ease-in-out infinite reverse;
}

.deco-orchid-1 {
  width: 70px;
  height: 90px;
  top: 15%;
  left: 18%;
  opacity: 0.07;
  animation: float 10s ease-in-out infinite 2s;
}

.deco-orchid-2 {
  width: 60px;
  height: 80px;
  bottom: 25%;
  right: 8%;
  opacity: 0.06;
  animation: float 11s ease-in-out infinite 1s;
}

.deco-mountain {
  width: 180px;
  height: 100px;
  bottom: 3%;
  right: 12%;
  opacity: 0.06;
}

.deco-seal {
  width: 55px;
  height: 55px;
  top: 20%;
  right: 18%;
  opacity: 0.1;
  transform: rotate(10deg);
}

.deco-brush {
  width: 65px;
  height: 85px;
  bottom: 15%;
  left: 25%;
  opacity: 0.06;
  transform: rotate(-20deg);
  animation: float 9s ease-in-out infinite 3s;
}

.deco-scroll {
  width: 50px;
  height: 60px;
  bottom: 8%;
  right: 25%;
  opacity: 0.07;
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-15px); }
}

@keyframes sway {
  0%, 100% { transform: rotate(-2deg); }
  50% { transform: rotate(2deg); }
}

@keyframes drift {
  0%, 100% { transform: translateX(0); }
  50% { transform: translateX(20px); }
}

.register-container {
  display: flex;
  width: 900px;
  min-height: 620px;
  background: $bg-light;
  border-radius: $border-radius-lg;
  box-shadow: $box-shadow-lg;
  overflow: hidden;
  position: relative;
  z-index: 1;
}

.register-left {
  flex: 1;
  background: linear-gradient(135deg, $primary-color 0%, $text-dark 100%);
  padding: 60px 40px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  color: $bg-color;
  position: relative;
  
  .brand {
    margin-bottom: 60px;
    
    h1 {
      font-size: 32px;
      margin-bottom: 10px;
    }
    
    .slogan {
      font-size: 14px;
      opacity: 0.8;
    }
  }
  
  .poetry-quote {
    font-size: 20px;
    line-height: 2;
    
    .author {
      display: block;
      margin-top: 15px;
      font-size: 14px;
      opacity: 0.7;
    }
  }
  
  .left-decorations {
    position: absolute;
    bottom: 30px;
    right: 30px;
    
    .scroll-icon {
      width: 50px;
      height: 50px;
      color: $bg-color;
      opacity: 0.2;
    }
  }
}

.register-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 40px 30px;
  position: relative;
  
  &::before {
    content: '';
    position: absolute;
    top: 20px;
    right: 20px;
    width: 50px;
    height: 50px;
    border: 2px solid $border-color;
    border-radius: 50%;
    opacity: 0.3;
  }
  
  &::after {
    content: '';
    position: absolute;
    bottom: 25px;
    left: 25px;
    width: 35px;
    height: 35px;
    border: 2px solid $border-color;
    opacity: 0.2;
    transform: rotate(45deg);
  }
}

.register-form-wrapper {
  width: 100%;
  max-width: 320px;
  
  .form-title {
    font-size: 28px;
    color: $text-dark;
    margin-bottom: 20px;
    text-align: center;
  }
  
  :deep(.el-form-item) {
    margin-bottom: 18px;
  }
  
  .submit-btn {
    width: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
    padding: 14px 20px;
    background: $primary-color;
    color: $bg-light;
    border: none;
    border-radius: $border-radius;
    font-size: 16px;
    cursor: pointer;
    transition: all 0.3s ease;
    
    &:hover:not(:disabled) {
      background: $text-dark;
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(92, 64, 51, 0.3);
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
  
  .form-footer {
    text-align: center;
    margin-top: 16px;
    color: $text-light;
    font-size: 14px;
    
    .link {
      color: $primary-color;
      margin-left: 5px;
      font-weight: 500;
      
      &:hover {
        text-decoration: underline;
      }
    }
  }
  
  .back-home {
    text-align: center;
    margin-top: 20px;
    
    a {
      display: inline-flex;
      align-items: center;
      gap: 5px;
      color: $text-light;
      font-size: 14px;
      padding: 8px 16px;
      border-radius: 20px;
      transition: all 0.3s;
      
      &:hover {
        color: $primary-color;
        background: $bg-dark;
      }
    }
  }
}
</style>
