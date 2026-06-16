<template>
  <div class="author-detail-page" v-loading="loading">
    <div class="container" v-if="author">
      <!-- 诗人信息 -->
      <div class="author-profile">
        <div class="author-avatar">
          <el-avatar :size="150" :src="author.portrait">
            <span class="art-text">{{ author.name?.charAt(0) }}</span>
          </el-avatar>
        </div>
        <div class="author-info">
          <h1 class="author-name art-text">{{ author.name }}</h1>
          <div class="author-meta">
            <span class="dynasty">{{ author.dynastyName }}</span>
            <span v-if="author.birthYear || author.deathYear" class="years">
              {{ author.birthYear || '?' }} - {{ author.deathYear || '?' }}
            </span>
          </div>
          <div class="author-alias" v-if="author.courtesyName || author.pseudonym">
            <span v-if="author.courtesyName">字：{{ author.courtesyName }}</span>
            <span v-if="author.pseudonym">号：{{ author.pseudonym }}</span>
          </div>
          <div class="author-stats">
            <div class="stat-item">
              <span class="stat-value">{{ author.poemCount || 0 }}</span>
              <span class="stat-label">作品数</span>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 生平简介 -->
      <div class="author-bio" v-if="author.biography">
        <h2 class="section-title art-text">
          <SvgIcon name="book" size="24px" />
          <span>生平简介</span>
        </h2>
        <div class="bio-content">
          <p>{{ author.biography }}</p>
        </div>
      </div>
      
      <!-- 代表作品 -->
      <div class="author-works">
        <h2 class="section-title art-text">
          <SvgIcon name="poetry" size="24px" />
          <span>代表作品</span>
        </h2>
        
        <div class="works-list" v-loading="worksLoading">
          <div 
            v-for="item in worksList" 
            :key="item.id" 
            class="work-item hover-card"
            @click="router.push(`/poetry/${item.id}`)"
          >
            <h3 class="work-title art-text">{{ item.title }}</h3>
            <p class="work-content art-text">{{ getExcerpt(item.content) }}</p>
            <div class="work-stats">
              <span><SvgIcon name="view" size="14px" /> {{ item.viewCount || 0 }}</span>
              <span><SvgIcon name="like" size="14px" /> {{ item.likeCount || 0 }}</span>
            </div>
          </div>
          
          <div v-if="!worksLoading && worksList.length === 0" class="empty-state">
            <p>暂无作品</p>
          </div>
        </div>
        
        <!-- 分页 -->
        <div class="pagination-center" v-if="worksTotal > 0">
          <el-pagination
            v-model:current-page="pagination.page"
            v-model:page-size="pagination.size"
            :total="worksTotal"
            :page-sizes="[10, 20, 30]"
            layout="total, sizes, prev, pager, next"
            background
            @change="loadWorks"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getAuthorDetail, getAuthorPoems } from '@/api/author'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const worksLoading = ref(false)
const author = ref(null)
const worksList = ref([])
const worksTotal = ref(0)

const pagination = reactive({
  page: 1,
  size: 10
})

const getExcerpt = (content, maxLen = 50) => {
  if (!content) return ''
  const text = content.replace(/\n/g, '，')
  return text.length > maxLen ? text.slice(0, maxLen) + '...' : text
}

const loadAuthor = async () => {
  loading.value = true
  try {
    const res = await getAuthorDetail(route.params.id)
    author.value = res.data
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const loadWorks = async () => {
  worksLoading.value = true
  try {
    const res = await getAuthorPoems(route.params.id, {
      page: pagination.page,
      size: pagination.size
    })
    worksList.value = res.data?.records || []
    worksTotal.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    worksLoading.value = false
  }
}

onMounted(() => {
  loadAuthor()
  loadWorks()
})
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';

.author-detail-page {
  padding: 20px 0 40px;
  min-height: 500px;
}

.author-profile {
  display: flex;
  gap: 40px;
  background: $bg-light;
  border: 1px solid $border-color;
  border-radius: $border-radius-lg;
  padding: 40px;
  margin-bottom: 30px;
  
  .author-avatar {
    .el-avatar {
      background: linear-gradient(135deg, $primary-color 0%, $text-dark 100%);
      color: $bg-color;
      font-size: 60px;
    }
  }
  
  .author-info {
    flex: 1;
    
    .author-name {
      font-size: 36px;
      color: $text-dark;
      margin-bottom: 15px;
    }
    
    .author-meta {
      display: flex;
      gap: 20px;
      margin-bottom: 15px;
      
      .dynasty {
        font-size: 16px;
        color: $primary-color;
        padding: 4px 12px;
        background: rgba($primary-color, 0.1);
        border-radius: 4px;
      }
      
      .years {
        font-size: 14px;
        color: $text-light;
        line-height: 28px;
      }
    }
    
    .author-alias {
      font-size: 14px;
      color: $text-light;
      margin-bottom: 20px;
      
      span {
        margin-right: 20px;
      }
    }
    
    .author-stats {
      display: flex;
      gap: 30px;
      
      .stat-item {
        text-align: center;
        
        .stat-value {
          display: block;
          font-size: 28px;
          font-weight: bold;
          color: $primary-color;
        }
        
        .stat-label {
          font-size: 13px;
          color: $text-light;
        }
      }
    }
  }
}

.author-bio {
  background: $bg-light;
  border: 1px solid $border-color;
  border-radius: $border-radius-lg;
  padding: 30px;
  margin-bottom: 30px;
  
  .section-title {
    display: flex;
    align-items: center;
    gap: 10px;
    font-size: 20px;
    color: $text-dark;
    margin-bottom: 20px;
  }
  
  .bio-content {
    line-height: 2;
    color: $text-color;
    text-indent: 2em;
  }
}

.author-works {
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
}

.works-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
  min-height: 200px;
  
  .work-item {
    display: flex;
    align-items: center;
    background: $bg-color;
    border: 1px solid $border-color;
    border-radius: $border-radius;
    padding: 20px;
    cursor: pointer;
    
    .work-title {
      min-width: 150px;
      font-size: 18px;
      color: $text-dark;
    }
    
    .work-content {
      flex: 1;
      font-size: 14px;
      color: $text-color;
      padding: 0 30px;
    }
    
    .work-stats {
      display: flex;
      gap: 15px;
      font-size: 13px;
      color: $text-light;
      
      span {
        display: flex;
        align-items: center;
        gap: 5px;
      }
    }
  }
}
</style>
