<template>
  <div class="poetry-list-page">
    <div class="container">
      <h1 class="page-title art-text">诗词鉴赏</h1>
      
      <!-- 筛选区域 -->
      <div class="filter-section">
        <div class="filter-row">
          <span class="filter-label">朝代：</span>
          <div class="filter-options">
            <span 
              class="filter-item" 
              :class="{ active: !filters.dynastyId }"
              @click="filters.dynastyId = null"
            >全部</span>
            <span 
              v-for="item in dynastyList" 
              :key="item.id"
              class="filter-item"
              :class="{ active: filters.dynastyId === item.id }"
              @click="filters.dynastyId = item.id"
            >{{ item.name }}</span>
          </div>
        </div>
        
        <div class="filter-row">
          <span class="filter-label">分类：</span>
          <div class="filter-options">
            <span 
              class="filter-item" 
              :class="{ active: !filters.categoryId }"
              @click="filters.categoryId = null"
            >全部</span>
            <span 
              v-for="item in categoryList" 
              :key="item.id"
              class="filter-item"
              :class="{ active: filters.categoryId === item.id }"
              @click="filters.categoryId = item.id"
            >{{ item.name }}</span>
          </div>
        </div>
        
        <div class="filter-row">
          <span class="filter-label">搜索：</span>
          <el-input 
            v-model="filters.keyword" 
            placeholder="搜索诗词标题、内容..."
            clearable
            style="width: 300px"
            @keyup.enter="loadData"
          >
            <template #prefix>
              <SvgIcon name="search" size="16px" />
            </template>
            <template #append>
              <el-button @click="loadData">
                <SvgIcon name="search" size="16px" />
              </el-button>
            </template>
          </el-input>
        </div>
      </div>
      
      <!-- 诗词列表 -->
      <div class="poetry-list" v-loading="loading">
        <div 
          v-for="item in poetryList" 
          :key="item.id" 
          class="poetry-card hover-card"
          @click="router.push(`/poetry/${item.id}`)"
        >
          <div class="poetry-header">
            <h3 class="poetry-title art-text">{{ item.title }}</h3>
            <div class="poetry-tags">
              <el-tag 
                v-for="tag in (item.tags || []).slice(0, 3)" 
                :key="typeof tag === 'object' ? tag.id : tag" 
                size="small" 
                :color="typeof tag === 'object' ? tag.color : undefined"
                :style="typeof tag === 'object' && tag.color ? { color: '#fff', borderColor: tag.color } : {}"
              >
                {{ typeof tag === 'object' ? tag.name : tag }}
              </el-tag>
            </div>
          </div>
          <p class="poetry-author">
            <SvgIcon name="author" size="14px" />
            <span>{{ item.dynastyName }} · {{ item.authorName }}</span>
          </p>
          <p class="poetry-content art-text">{{ item.content }}</p>
          <div class="poetry-footer">
            <div class="poetry-stats">
              <span><SvgIcon name="view" size="14px" /> {{ item.viewCount || 0 }}</span>
              <span><SvgIcon name="like" size="14px" /> {{ item.likeCount || 0 }}</span>
              <span><SvgIcon name="collect" size="14px" /> {{ item.collectCount || 0 }}</span>
            </div>
          </div>
        </div>
        
        <div v-if="!loading && poetryList.length === 0" class="empty-state">
          <SvgIcon name="book" size="64px" class="empty-icon" />
          <p>暂无诗词数据</p>
        </div>
      </div>
      
      <!-- 分页 -->
      <div class="pagination-center" v-if="total > 0">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="total"
          :page-sizes="[10, 20, 30, 50]"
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
import { getPoetryList } from '@/api/poetry'
import { getDynastyList } from '@/api/dynasty'
import { getCategoryList } from '@/api/category'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const poetryList = ref([])
const dynastyList = ref([])
const categoryList = ref([])
const total = ref(0)

const filters = reactive({
  dynastyId: null,
  categoryId: null,
  keyword: ''
})

const pagination = reactive({
  page: 1,
  size: 10
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await getPoetryList({
      page: pagination.page,
      size: pagination.size,
      dynastyId: filters.dynastyId,
      categoryId: filters.categoryId,
      keyword: filters.keyword || undefined
    })
    poetryList.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const loadFilters = async () => {
  try {
    const [dynastyRes, categoryRes] = await Promise.all([
      getDynastyList(),
      getCategoryList()
    ])
    dynastyList.value = dynastyRes.data || []
    categoryList.value = categoryRes.data || []
  } catch (e) {
    console.error(e)
  }
}

watch(() => [filters.dynastyId, filters.categoryId], () => {
  pagination.page = 1
  loadData()
})

onMounted(() => {
  // 从URL获取筛选参数
  if (route.query.dynastyId) {
    filters.dynastyId = Number(route.query.dynastyId)
  }
  if (route.query.categoryId) {
    filters.categoryId = Number(route.query.categoryId)
  }
  if (route.query.keyword) {
    filters.keyword = route.query.keyword
  }
  
  loadFilters()
  loadData()
})
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';

.poetry-list-page {
  padding: 20px 0 40px;
}

.filter-section {
  background: $bg-light;
  border: 1px solid $border-color;
  border-radius: $border-radius;
  padding: 20px;
  margin-bottom: 30px;
}

.filter-row {
  display: flex;
  align-items: flex-start;
  margin-bottom: 15px;
  
  &:last-child {
    margin-bottom: 0;
  }
  
  .filter-label {
    min-width: 60px;
    color: $text-color;
    font-size: 14px;
    line-height: 32px;
  }
  
  .filter-options {
    flex: 1;
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
  }
  
  .filter-item {
    padding: 6px 16px;
    font-size: 14px;
    color: $text-color;
    background: $bg-color;
    border-radius: 16px;
    cursor: pointer;
    transition: all 0.3s;
    
    &:hover {
      background: $bg-dark;
    }
    
    &.active {
      background: $primary-color;
      color: $bg-light;
    }
  }
}

.poetry-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
  min-height: 300px;
}

.poetry-card {
  background: $bg-light;
  border: 1px solid $border-color;
  border-radius: $border-radius;
  padding: 25px;
  cursor: pointer;
  
  .poetry-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 10px;
    
    .poetry-title {
      font-size: 22px;
      color: $text-dark;
    }
    
    .poetry-tags {
      display: flex;
      gap: 8px;
    }
  }
  
  .poetry-author {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 14px;
    color: $text-light;
    margin-bottom: 15px;
  }
  
  .poetry-content {
    font-size: 16px;
    color: $text-color;
    line-height: 2;
    white-space: pre-line;
    max-height: 100px;
    overflow: hidden;
  }
  
  .poetry-footer {
    margin-top: 15px;
    padding-top: 15px;
    border-top: 1px solid $border-color;
    
    .poetry-stats {
      display: flex;
      gap: 20px;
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
