<template>
  <div class="search-result-page">
    <div class="container">
      <div class="search-header">
        <h1 class="page-title art-text">搜索结果</h1>
        <p class="search-info" v-if="keyword">
          关键词 "<span class="keyword">{{ keyword }}</span>" 共找到 <span class="count">{{ total }}</span> 条结果
        </p>
      </div>
      
      <div class="search-box">
        <el-input 
          v-model="searchKeyword" 
          placeholder="搜索诗词、诗人..."
          size="large"
          clearable
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <SvgIcon name="search" size="18px" />
          </template>
          <template #append>
            <el-button type="primary" @click="handleSearch">
              <SvgIcon name="search" size="16px" />
              <span>搜索</span>
            </el-button>
          </template>
        </el-input>
      </div>
      
      <div class="result-list" v-loading="loading">
        <div
          v-for="item in resultList"
          :key="item.id"
          class="result-item hover-card"
          @click="router.push(`/poetry/${item.id}`)"
        >
          <h3 class="result-title art-text" v-html="highlightText(item.title, keyword)"></h3>
          <p class="result-author">
            <SvgIcon name="author" size="14px" />
            <span v-html="highlightText(`${item.dynastyName} · ${item.authorName}`, keyword)"></span>
          </p>
          <p class="result-content art-text" v-html="highlightText(item.content, keyword)"></p>
          <div class="result-stats">
            <span><SvgIcon name="view" size="14px" /> {{ item.viewCount || 0 }}</span>
            <span><SvgIcon name="like" size="14px" /> {{ item.likeCount || 0 }}</span>
          </div>
        </div>

        <div v-if="!loading && resultList.length === 0 && keyword" class="empty-state">
          <SvgIcon name="search" size="64px" class="empty-icon" />
          <p class="empty-title">未找到相关结果</p>
          <p class="empty-sub">为你推荐以下诗词</p>
          <div class="recommend-grid" v-if="recommendList.length">
            <div
              v-for="item in recommendList"
              :key="item.id"
              class="recommend-card hover-card"
              @click="router.push(`/poetry/${item.id}`)"
            >
              <h4 class="recommend-title art-text">{{ item.title }}</h4>
              <p class="recommend-author">{{ item.dynastyName }} · {{ item.authorName }}</p>
              <p class="recommend-content art-text">{{ item.content }}</p>
            </div>
          </div>
          <el-button class="refresh-btn" @click="loadRecommend" :loading="loading">
            <SvgIcon name="refresh" size="14px" />
            <span>换一批</span>
          </el-button>
        </div>
      </div>
      
      <div class="pagination-center" v-if="total > 0">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="total"
          :page-sizes="[10, 20, 30]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @change="loadData"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { searchPoetry, getRandomPoetry } from '@/api/poetry'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const keyword = ref('')
const searchKeyword = ref('')
const resultList = ref([])
const total = ref(0)
const recommendList = ref([])

const pagination = reactive({
  page: 1,
  size: 10
})

// 高亮关键词
const highlightText = (text, kw) => {
  if (!text || !kw) return text || ''
  const escaped = kw.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')
  return text.replace(new RegExp(escaped, 'gi'), (match) => `<mark>${match}</mark>`)
}

// 加载随机推荐
const loadRecommend = async () => {
  try {
    const res = await getRandomPoetry(6, Date.now())
    recommendList.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const loadData = async () => {
  if (!keyword.value) return

  loading.value = true
  recommendList.value = []
  try {
    const res = await searchPoetry({
      page: pagination.page,
      size: pagination.size,
      keyword: keyword.value
    })
    resultList.value = res.data?.records || []
    total.value = res.data?.total || 0
    // 无结果时加载随机推荐
    if (total.value === 0) {
      loadRecommend()
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    keyword.value = searchKeyword.value.trim()
    pagination.page = 1
    router.replace({ query: { keyword: keyword.value } })
    loadData()
  }
}

watch(() => route.query.keyword, (val) => {
  if (val) {
    keyword.value = val
    searchKeyword.value = val
    pagination.page = 1
    loadData()
  }
}, { immediate: true })

onMounted(() => {
  if (route.query.keyword) {
    keyword.value = route.query.keyword
    searchKeyword.value = route.query.keyword
    loadData()
  }
})
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';

.search-result-page {
  padding: 20px 0 40px;
}

.search-header {
  text-align: center;
  margin-bottom: 30px;
  
  .search-info {
    color: $text-light;
    margin-top: 10px;
    
    .keyword {
      color: $primary-color;
      font-weight: 500;
    }
    
    .count {
      color: $primary-color;
      font-weight: 500;
    }
  }
}

.search-box {
  max-width: 600px;
  margin: 0 auto 40px;
  
  :deep(.el-input-group__append) {
    .el-button {
      display: flex;
      align-items: center;
      gap: 5px;
    }
  }
}

.result-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
  min-height: 200px;
}

:deep(mark) {
  background: rgba($warning-color, 0.25);
  color: inherit;
  padding: 1px 2px;
  border-radius: 3px;
}

.result-item {
  background: $bg-light;
  border: 1px solid $border-color;
  border-radius: $border-radius;
  padding: 25px;
  cursor: pointer;

  .result-title {
    font-size: 20px;
    color: $text-dark;
    margin-bottom: 10px;
  }

  .result-author {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 14px;
    color: $text-light;
    margin-bottom: 15px;
  }

  .result-content {
    font-size: 15px;
    color: $text-color;
    line-height: 2;
    white-space: pre-line;
    max-height: 80px;
    overflow: hidden;
  }

  .result-stats {
    display: flex;
    gap: 20px;
    margin-top: 15px;
    padding-top: 15px;
    border-top: 1px solid $border-color;
    font-size: 13px;
    color: $text-light;

    span {
      display: flex;
      align-items: center;
      gap: 5px;
    }
  }
}

.empty-state {
  text-align: center;
  padding: 40px 0;

  .empty-icon {
    color: $text-light;
    opacity: 0.4;
  }

  .empty-title {
    color: $text-light;
    font-size: 16px;
    margin-top: 15px;
  }

  .empty-sub {
    color: $text-light;
    font-size: 14px;
    margin-top: 8px;
    opacity: 0.7;
  }

  .refresh-btn {
    margin-top: 24px;
    display: inline-flex;
    align-items: center;
    gap: 6px;
  }
}

.recommend-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  max-width: 800px;
  margin: 24px auto 0;

  .recommend-card {
    background: $bg-light;
    border: 1px solid $border-color;
    border-radius: $border-radius;
    padding: 20px;
    text-align: left;
    cursor: pointer;
    transition: all 0.3s;

    &:hover {
      border-color: $primary-color;
      box-shadow: $box-shadow;
    }

    .recommend-title {
      font-size: 17px;
      color: $text-dark;
      margin-bottom: 6px;
    }

    .recommend-author {
      font-size: 13px;
      color: $text-light;
      margin-bottom: 10px;
    }

    .recommend-content {
      font-size: 14px;
      color: $text-color;
      line-height: 1.8;
      display: -webkit-box;
      -webkit-line-clamp: 3;
      -webkit-box-orient: vertical;
      overflow: hidden;
    }
  }
}
</style>
