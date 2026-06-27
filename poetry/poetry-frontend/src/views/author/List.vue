<template>
  <div class="author-list-page">
    <div class="container">
      <h1 class="page-title art-text">文人图鉴</h1>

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

      <div class="author-grid" v-loading="loading">
        <AuthorCard
            v-for="item in authorList"
            :key="item.id"
            :author="item"
            @invite-battle="goToBattle"
            @view-detail="goToDetail"
        />

        <div v-if="!loading && authorList.length === 0" class="empty-state" style="grid-column: 1/-1;">
          <SvgIcon name="author" size="64px" class="empty-icon" />
          <p>暂无诗人数据</p>
        </div>
      </div>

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
import AuthorCard from '@/components/AuthorCard.vue' // 👈 引入新写的 3D 卡片组件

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

// 🌟 核心改造点：跳转到林亭雅集并传递 NPC 名字
const goToBattle = (author) => {
  // 假设你的对战页面路由配置的是 /battle。如果不一致，请改成你实际的路由！
  router.push({
    path: '/battle',
    query: {
      npc: author.name // 把“李白”、“杜甫”当做参数传过去
    }
  })
}
const goToDetail = (authorId) => {
  router.push(`/author/${authorId}`)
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

/* 替换原本单调的背景，增加一点暗色纹理感适应 3D 卡片 */
.author-list-page {
  padding: 20px 0 40px;
  background-color: #fcf9f2; /* 淡淡的宣纸底色 */
  min-height: 100vh;
}

.filter-section {
  background: rgba(255, 255, 255, 0.7);
  border: 1px solid $border-color;
  border-radius: $border-radius;
  padding: 20px;
  margin-bottom: 30px;
  box-shadow: 0 4px 15px rgba(0,0,0,0.03);
  backdrop-filter: blur(5px);
}

.filter-row {
  display: flex;
  align-items: flex-start;
  margin-bottom: 15px;

  &:last-child { margin-bottom: 0; }

  .filter-label {
    min-width: 60px; color: $text-color; font-size: 14px; line-height: 32px; font-weight: bold;
  }

  .filter-options {
    flex: 1; display: flex; flex-wrap: wrap; gap: 10px;
  }

  .filter-item {
    padding: 6px 16px; font-size: 14px; color: $text-color;
    background: $bg-color; border-radius: 16px; cursor: pointer; transition: all 0.3s;

    &:hover { background: #e8e2d2; }

    &.active { background: #8b7355; color: $bg-light; box-shadow: 0 2px 8px rgba(139, 115, 85, 0.4); }
  }
}

/* 🌟 修改网格布局以完美适配 3D 卡片 */
.author-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  justify-content: center; /* 居中对齐卡片 */
  min-height: 300px;
  padding: 20px 0;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: $text-light;
  padding: 60px 0;
}
</style>