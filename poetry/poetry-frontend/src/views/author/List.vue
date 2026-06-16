<template>
  <div class="author-list-page">
    <div class="container">
      <h1 class="page-title art-text">诗人介绍</h1>
      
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
          <span class="filter-label">搜索：</span>
          <el-input 
            v-model="filters.keyword" 
            placeholder="搜索诗人姓名..."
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
      
      <!-- 诗人列表 -->
      <div class="author-grid" v-loading="loading">
        <div 
          v-for="item in authorList" 
          :key="item.id" 
          class="author-card hover-card"
          @click="router.push(`/author/${item.id}`)"
        >
          <div class="author-avatar">
            <el-avatar :size="100" :src="item.portrait">
              <span class="art-text">{{ item.name?.charAt(0) }}</span>
            </el-avatar>
          </div>
          <div class="author-info">
            <h3 class="author-name art-text">{{ item.name }}</h3>
            <p class="author-dynasty">{{ item.dynastyName }}</p>
            <p class="author-alias" v-if="item.courtesyName || item.pseudonym">
              <span v-if="item.courtesyName">字 {{ item.courtesyName }}</span>
              <span v-if="item.pseudonym">号 {{ item.pseudonym }}</span>
            </p>
            <p class="author-count">
              <SvgIcon name="book" size="14px" />
              <span>作品 {{ item.poemCount || 0 }} 首</span>
            </p>
          </div>
        </div>
        
        <div v-if="!loading && authorList.length === 0" class="empty-state" style="grid-column: 1/-1;">
          <SvgIcon name="author" size="64px" class="empty-icon" />
          <p>暂无诗人数据</p>
        </div>
      </div>
      
      <!-- 分页 -->
      <div class="pagination-center" v-if="total > 0">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="total"
          :page-sizes="[12, 24, 36, 48]"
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
import { useRouter } from 'vue-router'
import { getAuthorList } from '@/api/author'
import { getDynastyList } from '@/api/dynasty'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const router = useRouter()

const loading = ref(false)
const authorList = ref([])
const dynastyList = ref([])
const total = ref(0)

const filters = reactive({
  dynastyId: null,
  keyword: ''
})

const pagination = reactive({
  page: 1,
  size: 12
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await getAuthorList({
      page: pagination.page,
      size: pagination.size,
      dynastyId: filters.dynastyId,
      keyword: filters.keyword || undefined
    })
    authorList.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const loadDynasties = async () => {
  try {
    const res = await getDynastyList()
    dynastyList.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

watch(() => filters.dynastyId, () => {
  pagination.page = 1
  loadData()
})

onMounted(() => {
  loadDynasties()
  loadData()
})
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';

.author-list-page {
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

.author-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  min-height: 300px;
}

.author-card {
  background: $bg-light;
  border: 1px solid $border-color;
  border-radius: $border-radius;
  padding: 30px 20px;
  text-align: center;
  cursor: pointer;
  
  .author-avatar {
    margin-bottom: 15px;
    
    .el-avatar {
      background: linear-gradient(135deg, $primary-color 0%, $text-dark 100%);
      color: $bg-color;
      font-size: 40px;
    }
  }
  
  .author-info {
    .author-name {
      font-size: 20px;
      color: $text-dark;
      margin-bottom: 8px;
    }
    
    .author-dynasty {
      font-size: 14px;
      color: $primary-color;
      margin-bottom: 8px;
    }
    
    .author-alias {
      font-size: 13px;
      color: $text-light;
      margin-bottom: 10px;
      
      span {
        margin-right: 10px;
      }
    }
    
    .author-count {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 5px;
      font-size: 13px;
      color: $text-light;
    }
  }
}

@media (max-width: 1200px) {
  .author-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .author-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
