<template>
  <div class="poetry-detail-page" v-loading="loading">
    <div class="container" v-if="poetry">
      <!-- 诗词主体 -->
      <div class="poetry-main">
        <div class="poetry-header">
          <h1 class="poetry-title art-text">{{ poetry.title }}</h1>
          <div class="poetry-meta">
            <router-link :to="`/author/${poetry.authorId}`" class="author-link">
              <SvgIcon name="author" size="16px" />
              <span>{{ poetry.dynastyName }} · {{ poetry.authorName }}</span>
            </router-link>
          </div>
          <div class="poetry-tags" v-if="poetry.tags?.length">
            <el-tag 
              v-for="tag in poetry.tags" 
              :key="typeof tag === 'object' ? tag.id : tag" 
              size="small"
              :color="typeof tag === 'object' ? tag.color : undefined"
              :style="typeof tag === 'object' && tag.color ? { color: '#fff', borderColor: tag.color } : {}"
            >{{ typeof tag === 'object' ? tag.name : tag }}</el-tag>
          </div>
        </div>
        
        <div class="poetry-content art-text">
          {{ poetry.content }}
        </div>
        
        <div class="poetry-actions">
          <el-button 
            :type="poetry.isLiked ? 'danger' : 'default'" 
            @click="handleLike"
            :loading="likeLoading"
          >
            <SvgIcon :name="poetry.isLiked ? 'liked' : 'like'" size="18px" />
            <span>{{ poetry.isLiked ? '已点赞' : '点赞' }} {{ poetry.likeCount || 0 }}</span>
          </el-button>
          <el-button 
            :type="poetry.isCollected ? 'warning' : 'default'" 
            @click="handleCollect"
            :loading="collectLoading"
          >
            <SvgIcon :name="poetry.isCollected ? 'collected' : 'collect'" size="18px" />
            <span>{{ poetry.isCollected ? '已收藏' : '收藏' }} {{ poetry.collectCount || 0 }}</span>
          </el-button>
          <el-button @click="handleStudy" :loading="studyLoading" :type="studyStatus !== null ? 'success' : 'default'">
            <SvgIcon name="study" size="18px" />
            <span v-if="studyStatus !== null">{{ studyStatusText[studyStatus] }}</span>
            <span v-else>加入学习</span>
          </el-button>
        </div>
        
        <div class="poetry-stats">
          <span><SvgIcon name="view" size="14px" /> 浏览 {{ poetry.viewCount || 0 }}</span>
        </div>
      </div>
      
      <!-- 详情标签页 -->
      <div class="poetry-tabs">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="译文" name="translation">
            <div class="tab-content" v-if="poetry.translation">
              <p>{{ poetry.translation }}</p>
            </div>
            <div class="tab-empty" v-else>暂无译文</div>
          </el-tab-pane>
          <el-tab-pane label="注释" name="annotation">
            <div class="tab-content" v-if="poetry.annotation">
              <p>{{ poetry.annotation }}</p>
            </div>
            <div class="tab-empty" v-else>暂无注释</div>
          </el-tab-pane>
          <el-tab-pane label="赏析" name="appreciation">
            <div class="tab-content" v-if="poetry.appreciation">
              <p>{{ poetry.appreciation }}</p>
            </div>
            <div class="tab-empty" v-else>暂无赏析</div>
          </el-tab-pane>
          <el-tab-pane label="背景" name="background">
            <div class="tab-content" v-if="poetry.background">
              <p>{{ poetry.background }}</p>
            </div>
            <div class="tab-empty" v-else>暂无创作背景</div>
          </el-tab-pane>
        </el-tabs>
      </div>
      
      <!-- 评论区 -->
      <div class="comment-section">
        <h3 class="section-title art-text">
          <SvgIcon name="comment" size="24px" />
          <span>评论交流</span>
        </h3>
        
        <div class="comment-input" v-if="userStore.isLoggedIn">
          <el-input
            v-model="commentContent"
            type="textarea"
            :rows="3"
            placeholder="发表你的看法..."
            maxlength="500"
            show-word-limit
          />
          <el-button type="primary" @click="handleComment" :loading="commentLoading" :disabled="!commentContent.trim()">
            <SvgIcon name="comment" size="16px" />
            <span>发表评论</span>
          </el-button>
        </div>
        <div class="login-tip" v-else>
          <router-link to="/login">登录</router-link> 后参与评论
        </div>
        
        <div class="comment-list">
          <div v-for="item in commentList" :key="item.id" class="comment-item">
            <div class="comment-avatar">
              <el-avatar :size="40" :src="item.userAvatar">
                {{ item.userNickname?.charAt(0) || 'U' }}
              </el-avatar>
            </div>
            <div class="comment-body">
              <div class="comment-header">
                <span class="comment-user">{{ item.userNickname }}</span>
                <span class="comment-time">{{ formatTime(item.createTime) }}</span>
              </div>
              <p class="comment-content">{{ item.content }}</p>
              <div class="comment-actions">
                <span @click="handleLikeComment(item)">
                  <SvgIcon :name="item.isLiked ? 'liked' : 'like'" size="14px" />
                  <span>{{ item.likeCount || 0 }}</span>
                </span>
                <span v-if="item.userId === userStore.userInfo?.id" @click="handleDeleteComment(item.id)">
                  <SvgIcon name="delete" size="14px" />
                  <span>删除</span>
                </span>
              </div>
            </div>
          </div>
          
          <div v-if="commentList.length === 0" class="empty-state">
            <p>暂无评论，快来发表第一条评论吧</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getPoetryDetail, likePoetry, unlikePoetry } from '@/api/poetry'
import { addCollection, removeCollection } from '@/api/collection'
import { recordStudy, getStudyStatus } from '@/api/study'
import { getCommentList, addComment, deleteComment, likeComment, unlikeComment } from '@/api/comment'
import { ElMessage, ElMessageBox } from 'element-plus'
import { timeAgo } from '@/utils/format'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const poetry = ref(null)
const activeTab = ref('translation')
const commentList = ref([])
const commentContent = ref('')

const likeLoading = ref(false)
const collectLoading = ref(false)
const studyLoading = ref(false)
const commentLoading = ref(false)
const studyStatus = ref(null) // null: 未加入, 0: 未学习, 1: 学习中, 2: 已掌握

const studyStatusText = {
  0: '未学习',
  1: '学习中',
  2: '已掌握'
}

const formatTime = (time) => timeAgo(time)

const loadPoetry = async () => {
  loading.value = true
  try {
    const res = await getPoetryDetail(route.params.id)
    poetry.value = res.data
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const loadStudyStatus = async () => {
  if (!userStore.isLoggedIn) return
  try {
    const res = await getStudyStatus(route.params.id)
    studyStatus.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const loadComments = async () => {
  try {
    const res = await getCommentList(route.params.id)
    commentList.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const handleLike = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }
  
  likeLoading.value = true
  try {
    if (poetry.value.isLiked) {
      await unlikePoetry(poetry.value.id)
      poetry.value.isLiked = false
      poetry.value.likeCount--
    } else {
      await likePoetry(poetry.value.id)
      poetry.value.isLiked = true
      poetry.value.likeCount++
    }
  } catch (e) {
    console.error(e)
  } finally {
    likeLoading.value = false
  }
}

const handleCollect = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }
  
  collectLoading.value = true
  try {
    if (poetry.value.isCollected) {
      await removeCollection(poetry.value.id)
      poetry.value.isCollected = false
      poetry.value.collectCount--
      ElMessage.success('已取消收藏')
    } else {
      await addCollection({ poetryId: poetry.value.id })
      poetry.value.isCollected = true
      poetry.value.collectCount++
      ElMessage.success('收藏成功')
    }
  } catch (e) {
    console.error(e)
  } finally {
    collectLoading.value = false
  }
}

const handleStudy = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }
  
  studyLoading.value = true
  try {
    await recordStudy({ poetryId: poetry.value.id })
    studyStatus.value = 1 // 默认设置为学习中
    ElMessage.success('已加入学习计划')
  } catch (e) {
    console.error(e)
  } finally {
    studyLoading.value = false
  }
}

const handleComment = async () => {
  if (!commentContent.value.trim()) return
  
  commentLoading.value = true
  try {
    await addComment({
      poetryId: poetry.value.id,
      content: commentContent.value.trim()
    })
    ElMessage.success('评论成功')
    commentContent.value = ''
    loadComments()
  } catch (e) {
    console.error(e)
  } finally {
    commentLoading.value = false
  }
}

const handleLikeComment = async (item) => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }
  
  try {
    if (item.isLiked) {
      await unlikeComment(item.id)
      item.isLiked = false
      item.likeCount--
    } else {
      await likeComment(item.id)
      item.isLiked = true
      item.likeCount++
    }
  } catch (e) {
    console.error(e)
  }
}

const handleDeleteComment = async (id) => {
  try {
    await ElMessageBox.confirm('确定删除这条评论吗？', '提示', { type: 'warning' })
    await deleteComment(id)
    ElMessage.success('删除成功')
    loadComments()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

onMounted(() => {
  loadPoetry()
  loadComments()
  loadStudyStatus()
})
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';

.poetry-detail-page {
  padding: 20px 0 40px;
  min-height: 500px;
}

.poetry-main {
  background: $bg-light;
  border: 1px solid $border-color;
  border-radius: $border-radius-lg;
  padding: 40px;
  text-align: center;
  margin-bottom: 30px;
  
  .poetry-header {
    margin-bottom: 30px;
    
    .poetry-title {
      font-size: 36px;
      color: $text-dark;
      margin-bottom: 15px;
    }
    
    .poetry-meta {
      margin-bottom: 15px;
      
      .author-link {
        display: inline-flex;
        align-items: center;
        gap: 6px;
        font-size: 16px;
        color: $text-light;
        
        &:hover {
          color: $primary-color;
        }
      }
    }
    
    .poetry-tags {
      display: flex;
      justify-content: center;
      gap: 10px;
    }
  }
  
  .poetry-content {
    font-size: 24px;
    line-height: 2.2;
    color: $text-color;
    white-space: pre-line;
    margin-bottom: 30px;
    padding: 30px;
    background: $bg-color;
    border-radius: $border-radius;
  }
  
  .poetry-actions {
    display: flex;
    justify-content: center;
    gap: 15px;
    margin-bottom: 20px;
    
    .el-button {
      display: flex;
      align-items: center;
      gap: 6px;
    }
  }
  
  .poetry-stats {
    color: $text-light;
    font-size: 14px;
    
    span {
      display: inline-flex;
      align-items: center;
      gap: 5px;
    }
  }
}

.poetry-tabs {
  background: $bg-light;
  border: 1px solid $border-color;
  border-radius: $border-radius-lg;
  padding: 20px 30px;
  margin-bottom: 30px;
  
  .tab-content {
    padding: 20px 0;
    line-height: 2;
    color: $text-color;
    white-space: pre-line;
  }
  
  .tab-empty {
    padding: 40px;
    text-align: center;
    color: $text-light;
  }
}

.comment-section {
  background: $bg-light;
  border: 1px solid $border-color;
  border-radius: $border-radius-lg;
  padding: 30px;
  
  .section-title {
    display: flex;
    align-items: center;
    gap: 10px;
    font-size: 20px;
    color: $text-dark;
    margin-bottom: 20px;
  }
  
  .comment-input {
    margin-bottom: 30px;
    
    .el-button {
      margin-top: 10px;
      display: flex;
      align-items: center;
      gap: 6px;
    }
  }
  
  .login-tip {
    padding: 20px;
    text-align: center;
    background: $bg-color;
    border-radius: $border-radius;
    margin-bottom: 20px;
    color: $text-light;
    
    a {
      color: $primary-color;
    }
  }
}

.comment-list {
  .comment-item {
    display: flex;
    gap: 15px;
    padding: 20px 0;
    border-bottom: 1px solid $border-color;
    
    &:last-child {
      border-bottom: none;
    }
    
    .comment-avatar {
      .el-avatar {
        background: $primary-color;
        color: $bg-color;
      }
    }
    
    .comment-body {
      flex: 1;
      
      .comment-header {
        display: flex;
        align-items: center;
        gap: 15px;
        margin-bottom: 8px;
        
        .comment-user {
          font-weight: 500;
          color: $text-dark;
        }
        
        .comment-time {
          font-size: 12px;
          color: $text-light;
        }
      }
      
      .comment-content {
        color: $text-color;
        line-height: 1.8;
        margin-bottom: 10px;
      }
      
      .comment-actions {
        display: flex;
        gap: 20px;
        
        span {
          display: flex;
          align-items: center;
          gap: 5px;
          font-size: 13px;
          color: $text-light;
          cursor: pointer;
          
          &:hover {
            color: $primary-color;
          }
        }
      }
    }
  }
}
</style>
