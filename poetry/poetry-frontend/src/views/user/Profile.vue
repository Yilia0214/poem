<template>
  <div class="profile-page">
    <div class="container">
      <h1 class="page-title art-text">个人中心</h1>
      
      <div class="profile-content">
        <div class="profile-sidebar">
          <div class="user-card">
            <div class="avatar-wrapper">
              <el-avatar :size="100" :src="userStore.userInfo?.avatar">
                <span class="art-text">{{ userStore.userInfo?.nickname?.charAt(0) || 'U' }}</span>
              </el-avatar>
              <el-upload
                class="avatar-upload"
                :show-file-list="false"
                :before-upload="beforeAvatarUpload"
                :http-request="handleAvatarUpload"
              >
                <el-button size="small" circle>
                  <SvgIcon name="edit" size="14px" />
                </el-button>
              </el-upload>
            </div>
            <h2 class="user-name art-text">{{ userStore.userInfo?.nickname }}</h2>
            <p class="user-account">@{{ userStore.userInfo?.username }}</p>
          </div>
          
          <div class="menu-list">
            <router-link to="/user/profile" class="menu-item active">
              <SvgIcon name="user" size="18px" />
              <span>个人资料</span>
            </router-link>
            <router-link to="/user/collection" class="menu-item">
              <SvgIcon name="collect" size="18px" />
              <span>我的收藏</span>
            </router-link>
            <router-link to="/user/study" class="menu-item">
              <SvgIcon name="study" size="18px" />
              <span>学习记录</span>
            </router-link>
          </div>
        </div>
        
        <div class="profile-main">
          <el-tabs v-model="activeTab">
            <el-tab-pane label="基本信息" name="info">
              <el-form ref="infoFormRef" :model="infoForm" :rules="infoRules" label-width="100px">
                <el-form-item label="昵称" prop="nickname">
                  <el-input v-model="infoForm.nickname" placeholder="请输入昵称">
                    <template #prefix>
                      <SvgIcon name="author" size="16px" />
                    </template>
                  </el-input>
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="infoForm.email" placeholder="请输入邮箱">
                    <template #prefix>
                      <SvgIcon name="email" size="16px" />
                    </template>
                  </el-input>
                </el-form-item>
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="infoForm.phone" placeholder="请输入手机号">
                    <template #prefix>
                      <SvgIcon name="phone" size="16px" />
                    </template>
                  </el-input>
                </el-form-item>
                <el-form-item label="性别" prop="gender">
                  <el-radio-group v-model="infoForm.gender">
                    <el-radio :value="0">保密</el-radio>
                    <el-radio :value="1">男</el-radio>
                    <el-radio :value="2">女</el-radio>
                  </el-radio-group>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleUpdateInfo" :loading="infoLoading">
                    <SvgIcon name="edit" size="16px" />
                    <span>保存修改</span>
                  </el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
            
            <el-tab-pane label="修改密码" name="password">
              <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="100px">
                <el-form-item label="原密码" prop="oldPassword">
                  <el-input v-model="pwdForm.oldPassword" type="password" placeholder="请输入原密码" show-password>
                    <template #prefix>
                      <SvgIcon name="lock" size="16px" />
                    </template>
                  </el-input>
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input v-model="pwdForm.newPassword" type="password" placeholder="请输入新密码" show-password>
                    <template #prefix>
                      <SvgIcon name="lock" size="16px" />
                    </template>
                  </el-input>
                </el-form-item>
                <el-form-item label="确认密码" prop="confirmPassword">
                  <el-input v-model="pwdForm.confirmPassword" type="password" placeholder="请确认新密码" show-password>
                    <template #prefix>
                      <SvgIcon name="lock" size="16px" />
                    </template>
                  </el-input>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleUpdatePassword" :loading="pwdLoading">
                    <SvgIcon name="lock" size="16px" />
                    <span>修改密码</span>
                  </el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
          </el-tabs>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { updateUser, updatePassword, uploadAvatar } from '@/api/user'
import { ElMessage } from 'element-plus'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const userStore = useUserStore()

const activeTab = ref('info')
const infoFormRef = ref()
const pwdFormRef = ref()
const infoLoading = ref(false)
const pwdLoading = ref(false)

const infoForm = reactive({
  nickname: '',
  email: '',
  phone: '',
  gender: 0
})

const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const infoRules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  email: [{ type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }]
}

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const beforeAvatarUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB')
    return false
  }
  return true
}

const handleAvatarUpload = async ({ file }) => {
  try {
    const res = await uploadAvatar(file)
    userStore.updateUserInfo({ avatar: res.data })
    ElMessage.success('头像上传成功')
  } catch (e) {
    console.error(e)
  }
}

const handleUpdateInfo = async () => {
  const valid = await infoFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  infoLoading.value = true
  try {
    await updateUser(infoForm)
    userStore.updateUserInfo(infoForm)
    ElMessage.success('信息更新成功')
  } catch (e) {
    console.error(e)
  } finally {
    infoLoading.value = false
  }
}

const handleUpdatePassword = async () => {
  const valid = await pwdFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  pwdLoading.value = true
  try {
    await updatePassword({
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword
    })
    ElMessage.success('密码修改成功')
    pwdFormRef.value.resetFields()
  } catch (e) {
    console.error(e)
  } finally {
    pwdLoading.value = false
  }
}

onMounted(() => {
  if (userStore.userInfo) {
    infoForm.nickname = userStore.userInfo.nickname || ''
    infoForm.email = userStore.userInfo.email || ''
    infoForm.phone = userStore.userInfo.phone || ''
    infoForm.gender = userStore.userInfo.gender || 0
  }
})
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';

.profile-page {
  padding: 20px 0 40px;
}

.profile-content {
  display: flex;
  gap: 30px;
}

.profile-sidebar {
  width: 280px;
  flex-shrink: 0;
  
  .user-card {
    background: $bg-light;
    border: 1px solid $border-color;
    border-radius: $border-radius-lg;
    padding: 30px;
    text-align: center;
    margin-bottom: 20px;
    
    .avatar-wrapper {
      position: relative;
      display: inline-block;
      margin-bottom: 15px;
      
      .el-avatar {
        background: linear-gradient(135deg, $primary-color 0%, $text-dark 100%);
        color: $bg-color;
        font-size: 40px;
      }
      
      .avatar-upload {
        position: absolute;
        bottom: 0;
        right: 0;
        
        .el-button {
          background: $bg-light;
          border: 1px solid $border-color;
        }
      }
    }
    
    .user-name {
      font-size: 22px;
      color: $text-dark;
      margin-bottom: 5px;
    }
    
    .user-account {
      font-size: 14px;
      color: $text-light;
    }
  }
  
  .menu-list {
    background: $bg-light;
    border: 1px solid $border-color;
    border-radius: $border-radius-lg;
    overflow: hidden;
    
    .menu-item {
      display: flex;
      align-items: center;
      gap: 10px;
      padding: 15px 20px;
      color: $text-color;
      border-bottom: 1px solid $border-color;
      transition: all 0.3s;
      
      &:last-child {
        border-bottom: none;
      }
      
      &:hover {
        background: $bg-color;
        color: $primary-color;
      }
      
      &.active {
        background: $primary-color;
        color: $bg-light;
      }
    }
  }
}

.profile-main {
  flex: 1;
  background: $bg-light;
  border: 1px solid $border-color;
  border-radius: $border-radius-lg;
  padding: 30px;
  
  .el-form {
    max-width: 500px;
    
    .el-button {
      display: flex;
      align-items: center;
      gap: 6px;
    }
  }
}
</style>
