<template>
  <div class="home-page">
    <!-- Banner区域 -->
    <section class="banner">
      <div class="banner-content">
        <h1 class="art-text">品味诗词之美</h1>
        <p class="subtitle">传承千年文化，感受古人智慧</p>
        <div class="daily-poetry" v-if="dailyPoetry">
          <div class="poetry-content art-text">
            <p v-for="(line, index) in dailyPoetry.content?.split('\n').slice(0, 2)" :key="index">{{ line }}</p>
          </div>
          <div class="poetry-info">
            <span>—— {{ dailyPoetry.authorName }}《{{ dailyPoetry.title }}》</span>
          </div>
          <button class="theme-btn" @click="router.push(`/poetry/${dailyPoetry.id}`)">
            <SvgIcon name="book" size="16px" />
            <span>阅读全文</span>
          </button>
        </div>
      </div>
    </section>
    
    <!-- 林亭雅集入口 -->
    <div class="ancient-entry-card" @click="$router.push('/battle')">
      <div class="card-content">
        <h2 class="title">【林亭雅集】</h2>
        <p class="desc">曲水流觞，诗酒趁年华。来与历代文人一决高下。</p>
        <button class="enter-btn">入席对弈 ➔</button>
      </div>
      <div class="card-bg"></div>
    </div>
    
    <!-- 热门诗词 -->
    <section class="section">
      <div class="container">
        <div class="section-header">
          <h2 class="section-title art-text">
            <SvgIcon name="fire" size="28px" />
            <span>热门诗词</span>
          </h2>
          <router-link to="/poetry" class="more-link">
            <span>查看更多</span>
            <el-icon><ArrowRight /></el-icon>
          </router-link>
        </div>
        <div class="poetry-grid">
          <div 
            v-for="item in hotPoetryList" 
            :key="item.id" 
            class="poetry-card hover-card"
            @click="router.push(`/poetry/${item.id}`)"
          >
            <h3 class="poetry-title art-text">{{ item.title }}</h3>
            <p class="poetry-author">{{ item.dynastyName }} · {{ item.authorName }}</p>
            <p class="poetry-excerpt art-text">{{ getExcerpt(item.content) }}</p>
            <div class="poetry-stats">
              <span><SvgIcon name="view" size="14px" /> {{ item.viewCount || 0 }}</span>
              <span><SvgIcon name="like" size="14px" /> {{ item.likeCount || 0 }}</span>
              <span><SvgIcon name="collect" size="14px" /> {{ item.collectCount || 0 }}</span>
            </div>
          </div>
        </div>
      </div>
    </section>
    
    <!-- 名家诗人 -->
    <section class="section section-alt">
      <div class="container">
        <div class="section-header">
          <h2 class="section-title art-text">
            <SvgIcon name="author" size="28px" />
            <span>名家诗人</span>
          </h2>
          <router-link to="/author" class="more-link">
            <span>查看更多</span>
            <el-icon><ArrowRight /></el-icon>
          </router-link>
        </div>
        <div class="author-grid">
          <div 
            v-for="item in famousAuthors" 
            :key="item.id" 
            class="author-card hover-card"
            @click="router.push(`/author/${item.id}`)"
          >
            <div class="author-avatar">
              <el-avatar :size="80" :src="item.portrait">
                <span class="art-text">{{ item.name?.charAt(0) }}</span>
              </el-avatar>
            </div>
            <h3 class="author-name art-text">{{ item.name }}</h3>
            <p class="author-dynasty">{{ item.dynastyName }}</p>
            <p class="author-count">作品 {{ item.poemCount || 0 }} 首</p>
          </div>
        </div>
      </div>
    </section>
    
    <!-- 随机推荐 -->
    <section class="section">
      <div class="container">
        <div class="section-header">
          <h2 class="section-title art-text">
            <SvgIcon name="refresh" size="28px" />
            <span>随机推荐</span>
          </h2>
          <button class="theme-btn theme-btn-outline" @click="loadRandomPoetry">
            <SvgIcon name="refresh" size="16px" />
            <span>换一批</span>
          </button>
        </div>
        <div class="poetry-list">
          <div 
            v-for="item in randomPoetryList" 
            :key="item.id" 
            class="poetry-item hover-card"
            @click="router.push(`/poetry/${item.id}`)"
          >
            <div class="poetry-main">
              <h3 class="poetry-title art-text">{{ item.title }}</h3>
              <p class="poetry-author">{{ item.dynastyName }} · {{ item.authorName }}</p>
            </div>
            <p class="poetry-content art-text">{{ getExcerpt(item.content, 40) }}</p>
          </div>
        </div>
      </div>
    </section>
    
    <!-- 朝代浏览 -->
    <section class="section section-alt">
      <div class="container">
        <div class="section-header">
          <h2 class="section-title art-text">
            <SvgIcon name="dynasty" size="28px" />
            <span>朝代浏览</span>
          </h2>
          <router-link to="/dynasty" class="more-link">
            <span>查看更多</span>
            <el-icon><ArrowRight /></el-icon>
          </router-link>
        </div>
        <div class="dynasty-grid">
          <div 
            v-for="item in dynastyList" 
            :key="item.id" 
            class="dynasty-card hover-card"
            @click="router.push({ path: '/poetry', query: { dynastyId: item.id } })"
          >
            <span class="dynasty-name art-text">{{ item.name }}</span>
            <span class="dynasty-year">{{ item.startYear }}年 - {{ item.endYear }}年</span>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getHotPoetry, getRandomPoetry } from '@/api/poetry'
import { getFamousAuthors } from '@/api/author'
import { getDynastyList } from '@/api/dynasty'
import SvgIcon from '@/components/icons/SvgIcon.vue'
import { ArrowRight } from '@element-plus/icons-vue'

const router = useRouter()

const dailyPoetry = ref(null)
const hotPoetryList = ref([])
const randomPoetryList = ref([])
const famousAuthors = ref([])
const dynastyList = ref([])

const getExcerpt = (content, maxLen = 30) => {
  if (!content) return ''
  const text = content.replace(/\n/g, '，')
  return text.length > maxLen ? text.slice(0, maxLen) + '...' : text
}

const loadRandomPoetry = async () => {
  try {
    // 添加时间戳参数强制刷新，避免缓存返回相同数据
    const res = await getRandomPoetry(6, Date.now())
    randomPoetryList.value = res.data || []
    if (randomPoetryList.value.length > 0) {
      dailyPoetry.value = randomPoetryList.value[0]
    }
  } catch (e) {
    console.error(e)
  }
}

onMounted(async () => {
  try {
    const [hotRes, randomRes, authorRes, dynastyRes] = await Promise.all([
      getHotPoetry(8),
      getRandomPoetry(6),
      getFamousAuthors(8),
      getDynastyList()
    ])
    
    hotPoetryList.value = hotRes.data || []
    randomPoetryList.value = randomRes.data || []
    famousAuthors.value = authorRes.data || []
    dynastyList.value = (dynastyRes.data || []).slice(0, 8)
    
    if (randomPoetryList.value.length > 0) {
      dailyPoetry.value = randomPoetryList.value[0]
    }
  } catch (e) {
    console.error(e)
  }
})
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';

.banner {
  background: linear-gradient(135deg, $primary-color 0%, $text-dark 100%);
  padding: 80px 20px;
  text-align: center;
  color: $bg-color;
  
  .banner-content {
    max-width: 800px;
    margin: 0 auto;
    
    h1 {
      font-size: 48px;
      margin-bottom: 15px;
      letter-spacing: 8px;
    }
    
    .subtitle {
      font-size: 18px;
      opacity: 0.8;
      margin-bottom: 40px;
    }
    
    .daily-poetry {
      background: rgba(255, 255, 255, 0.1);
      border-radius: $border-radius-lg;
      padding: 30px;
      backdrop-filter: blur(10px);
      
      .poetry-content {
        font-size: 24px;
        line-height: 2;
        margin-bottom: 15px;
      }
      
      .poetry-info {
        font-size: 14px;
        opacity: 0.8;
        margin-bottom: 20px;
      }
      
      .el-button {
        display: inline-flex;
        align-items: center;
        gap: 8px;
      }
    }
  }
}

.section {
  padding: 60px 0;
  
  &.section-alt {
    background: $bg-dark;
  }
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  
  .section-title {
    display: flex;
    align-items: center;
    gap: 10px;
    font-size: 24px;
    color: $text-dark;
  }
  
  .more-link {
    display: flex;
    align-items: center;
    gap: 5px;
    color: $text-light;
    font-size: 14px;
    
    &:hover {
      color: $primary-color;
    }
  }
}

.poetry-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.poetry-card {
  background: $bg-light;
  border: 1px solid $border-color;
  border-radius: $border-radius;
  padding: 20px;
  cursor: pointer;
  
  .poetry-title {
    font-size: 18px;
    color: $text-dark;
    margin-bottom: 8px;
  }
  
  .poetry-author {
    font-size: 13px;
    color: $text-light;
    margin-bottom: 12px;
  }
  
  .poetry-excerpt {
    font-size: 14px;
    color: $text-color;
    line-height: 1.8;
    margin-bottom: 15px;
    min-height: 50px;
  }
  
  .poetry-stats {
    display: flex;
    gap: 15px;
    font-size: 12px;
    color: $text-light;
    
    span {
      display: flex;
      align-items: center;
      gap: 4px;
    }
  }
}

.author-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.author-card {
  background: $bg-light;
  border: 1px solid $border-color;
  border-radius: $border-radius;
  padding: 25px;
  text-align: center;
  cursor: pointer;
  
  .author-avatar {
    margin-bottom: 15px;
    
    .el-avatar {
      background: $primary-color;
      color: $bg-color;
      font-size: 32px;
    }
  }
  
  .author-name {
    font-size: 18px;
    color: $text-dark;
    margin-bottom: 5px;
  }
  
  .author-dynasty {
    font-size: 13px;
    color: $text-light;
    margin-bottom: 8px;
  }
  
  .author-count {
    font-size: 12px;
    color: $primary-color;
  }
}

.poetry-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.poetry-item {
  display: flex;
  align-items: center;
  background: $bg-light;
  border: 1px solid $border-color;
  border-radius: $border-radius;
  padding: 20px 25px;
  cursor: pointer;
  
  .poetry-main {
    min-width: 200px;
    
    .poetry-title {
      font-size: 18px;
      color: $text-dark;
      margin-bottom: 5px;
    }
    
    .poetry-author {
      font-size: 13px;
      color: $text-light;
    }
  }
  
  .poetry-content {
    flex: 1;
    font-size: 15px;
    color: $text-color;
    padding-left: 30px;
    border-left: 2px solid $border-color;
    margin-left: 30px;
  }
}

.dynasty-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 15px;
}

.dynasty-card {
  background: $bg-light;
  border: 1px solid $border-color;
  border-radius: $border-radius;
  padding: 20px;
  text-align: center;
  cursor: pointer;
  
  .dynasty-name {
    display: block;
    font-size: 20px;
    color: $text-dark;
    margin-bottom: 8px;
  }
  
  .dynasty-year {
    font-size: 12px;
    color: $text-light;
  }
}

/* 首页古风入口卡片样式 */
.ancient-entry-card {
  position: relative;
  width: 100%;
  max-width: 800px;
  margin: 30px auto;
  padding: 40px;
  border-radius: 12px;
  background: linear-gradient(135deg, #f4ecd8 0%, #e6d7b8 100%);
  box-shadow: 0 10px 30px rgba(139, 115, 85, 0.2);
  cursor: pointer;
  overflow: hidden;
  transition: transform 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275), box-shadow 0.4s;
  border: 1px solid #d4c4a8;

  &:hover {
    transform: translateY(-8px) scale(1.02);
    box-shadow: 0 15px 40px rgba(139, 115, 85, 0.3);
    
    .enter-btn {
      background-color: #5e4b3c;
      padding-right: 35px;
    }
  }

  .card-content {
    position: relative;
    z-index: 2;
    text-align: center;
    font-family: "STKaiti", "KaiTi", serif;

    .title {
      font-size: 32px;
      color: #2c2c2c;
      margin-bottom: 15px;
      letter-spacing: 4px;
    }

    .desc {
      font-size: 18px;
      color: #5e4b3c;
      margin-bottom: 25px;
    }

    .enter-btn {
      background-color: #8b7355;
      color: #f4ecd8;
      border: none;
      padding: 12px 30px;
      font-size: 18px;
      border-radius: 25px;
      cursor: pointer;
      font-family: inherit;
      transition: all 0.3s;
    }
  }

  .card-bg {
    position: absolute;
    top: 0;
    right: -20%;
    width: 60%;
    height: 100%;
    background: radial-gradient(circle, rgba(139,115,85,0.1) 0%, rgba(255,255,255,0) 70%);
    z-index: 1;
    pointer-events: none;
  }
}

@media (max-width: 1200px) {
  .poetry-grid, .author-grid, .dynasty-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .poetry-grid, .author-grid, .dynasty-grid {
    grid-template-columns: 1fr;
  }
  
  .banner .banner-content h1 {
    font-size: 32px;
  }
}

// 主题按钮样式
.theme-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  border-radius: $border-radius;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid $bg-light;
  background: $bg-light;
  color: $primary-color;
  
  &:hover {
    background: $bg-color;
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  }
  
  &.theme-btn-outline {
    background: transparent;
    border: 2px solid $primary-color;
    color: $primary-color;
    
    &:hover {
      background: $primary-color;
      color: $bg-light;
    }
  }
}
</style>
