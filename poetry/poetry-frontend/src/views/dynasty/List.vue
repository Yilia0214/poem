<template>
  <div class="dynasty-universe" @wheel.prevent="handleWheel" v-loading="loading">

    <div class="parallax-layer layer-bg"
         :style="{ transform: `translateX(${scrollX * 0.25}px)` }">
    </div>

    <div class="dynasty-track" :style="{ transform: `translateX(${scrollX}px)` }">

      <div
          v-for="(item, index) in dynastyList"
          :key="item.id"
          class="dynasty-node"
          :class="{ 'is-diving': activeIndex === index }"
      >
        <div class="artifact-container">
          <img :src="getArtifactImg(item.name)" class="artifact-img" />
        </div>

        <div class="glass-stele">
          <h2 class="d-name">{{ item.name }}</h2>
          <p class="d-year">{{ item.startYear }} 年 - {{ item.endYear }} 年</p>
          <div class="d-desc">{{ item.description || '历史长河，波澜壮阔。' }}</div>

          <div class="action-group" v-if="activeIndex !== index">
            <div class="action-item" @click.stop="diveIntoDynasty(index, item.id, 'poetry')">
              <span class="icon">📜</span>
              <span class="text">传世名篇</span>
            </div>

            <div class="divider"></div> <div class="action-item" @click.stop="diveIntoDynasty(index, item.id, 'author')">
            <span class="icon">🎎</span>
            <span class="text">绝代名士</span>
          </div>
          </div>
        </div>
      </div>

      <div class="track-padding"></div>
    </div>

    <div class="flash-bang" :class="{ 'flash-active': isFlashing }"></div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { getDynastyList } from '@/api/dynasty'

// === 🌟 1. 引入你找齐的所有文物图片 ===
import imgXianqin from '@/assets/images/dynasty/item-xianqin.png'
import imgQin from '@/assets/images/dynasty/item-qin.png'
import imgHan from '@/assets/images/dynasty/item-han.png'
import imgWeijin from '@/assets/images/dynasty/item-weijin.png'
import imgNanbei from '@/assets/images/dynasty/item-nanbei.png'
import imgSui from '@/assets/images/dynasty/item-sui.png'
import imgTang from '@/assets/images/dynasty/item-tang.png'
import imgWudai from '@/assets/images/dynasty/item-wudaishiguo.png'
import imgSong from '@/assets/images/dynasty/item-song.png'
import imgYuan from '@/assets/images/dynasty/item-yuan.png'
import imgMing from '@/assets/images/dynasty/item-ming.png'
import imgQing from '@/assets/images/dynasty/item-qing.png'

const router = useRouter()
const loading = ref(false)
const dynastyList = ref([])

const loadData = async () => {
  loading.value = true
  try {
    const res = await getDynastyList()
    dynastyList.value = res.data || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

// === 🌟 2. 动态匹配文物核心算法 ===
const getArtifactImg = (name) => {
  if (!name) return imgHan

  // 根据数据库中的朝代名称，智能分配你找的文物图片
  if (name.includes('先秦') || name.includes('夏') || name.includes('商') || name.includes('周')) return imgXianqin
  // 排除掉“先秦”里的“秦”字干扰
  if (name.includes('秦') && !name.includes('先秦')) return imgQin
  if (name.includes('汉')) return imgHan
  if (name.includes('魏') || name.includes('晋') || name.includes('三国')) return imgWeijin
  if (name.includes('南北朝')) return imgNanbei
  if (name.includes('隋')) return imgSui
  if (name.includes('唐')) return imgTang
  if (name.includes('五代') || name.includes('十国')) return imgWudai
  if (name.includes('宋')) return imgSong
  if (name.includes('元')) return imgYuan
  if (name.includes('明')) return imgMing
  if (name.includes('清')) return imgQing

  return imgHan // 兜底图：万一数据库里有个名字没匹配上，默认显示汉代的鼎
}

const scrollX = ref(0)
const maxScroll = computed(() => {
  const nodeWidthAndGap = 450; // 卡片间距
  const totalWidth = dynastyList.value.length * nodeWidthAndGap;
  return -Math.max(0, totalWidth - window.innerWidth + 500);
})

const handleWheel = (e) => {
  if (activeIndex.value !== -1) return
  scrollX.value -= e.deltaY * 0.9
  if (scrollX.value > 0) scrollX.value = 0
  if (scrollX.value < maxScroll.value) scrollX.value = maxScroll.value
}

const activeIndex = ref(-1)
const isFlashing = ref(false)

const diveIntoDynasty = (index, dynastyId, type) => {
  if (activeIndex.value !== -1) return
  activeIndex.value = index

  setTimeout(() => { isFlashing.value = true }, 600)

  setTimeout(() => {
    if (type === 'poetry') {
      router.push({ path: '/poetry', query: { dynastyId: dynastyId } })
    } else {
      router.push({ path: '/author', query: { dynastyId: dynastyId } })
    }
  }, 1000)
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.dynasty-universe { position: relative; width: 100vw; height: 100vh; overflow: hidden; background-color: #050505; }

.parallax-layer { position: absolute; top: 0; left: 0; width: 300vw; height: 100vh; will-change: transform; transition: transform 0.1s linear; }
.layer-bg {
  background-image: url('@/assets/images/dynasty/bg-dynasty.jpg');
  background-size: auto 100%;
  background-position: left top;
  background-repeat: repeat-x;
  filter: brightness(0.5) contrast(1.2);
  z-index: 1;
}
.dynasty-track { position: absolute; top: 0; left: 0; height: 100vh; display: flex; align-items: center; padding-left: 10vw; gap: 8vw; z-index: 3; will-change: transform; transition: transform 0.1s linear; }
.track-padding { width: 15vw; height: 10px; flex-shrink: 0; }

/* 🌟 微调底座高度和下移比例，适配小屏幕 */
.dynasty-node { position: relative; width: 340px; height: 420px; margin-top: 8vh; flex-shrink: 0; display: flex; flex-direction: column; align-items: center; justify-content: flex-end; perspective: 1000px; transition: all 0.4s ease; }

.dynasty-node:hover:not(.is-diving) { transform: translateY(-15px) scale(1.02); z-index: 50; }
.dynasty-node:hover:not(.is-diving) .glass-stele { box-shadow: 0 15px 40px rgba(212, 163, 87, 0.3), inset 0 0 20px rgba(255,255,255,0.1); border-color: rgba(212, 163, 87, 0.6); }
.dynasty-node:hover:not(.is-diving) .artifact-img { transform: translateY(-20px) scale(1.08); filter: drop-shadow(0 25px 40px rgba(0,0,0,0.9)) drop-shadow(0 0 60px rgba(212, 163, 87, 0.8)) brightness(1.25); }

/* 文物图片容器：pointer-events: none 防止文物本身遮挡石碑的点击事件 */
.artifact-container { position: absolute; top: -140px; left: 0; width: 100%; height: 220px; display: flex; justify-content: center; align-items: flex-end; z-index: 2; pointer-events: none;}
.artifact-img {
  max-width: 90%;
  max-height: 100%;
  object-fit: contain;
  transition: all 0.5s ease;
  filter: drop-shadow(0 20px 30px rgba(0,0,0,0.9)) drop-shadow(0 0 20px rgba(212, 163, 87, 0.3)) brightness(1.2);
  animation: floatArtifact 4s infinite ease-in-out;
}

@keyframes floatArtifact { 0%, 100% { transform: translateY(0); } 50% { transform: translateY(-10px); } }

.glass-stele { width: 100%; height: 100%; background: linear-gradient(135deg, rgba(25, 20, 15, 0.65), rgba(40, 30, 20, 0.85)); backdrop-filter: blur(10px); -webkit-backdrop-filter: blur(10px); border: 1px solid rgba(212, 163, 87, 0.2); border-radius: 16px; padding: 70px 20px 25px; text-align: center; box-shadow: 0 10px 30px rgba(0,0,0,0.6); transition: all 0.4s ease; z-index: 1; display: flex; flex-direction: column; }

.d-name { font-size: 28px; color: #f4ecd8; font-family: "STKaiti", "KaiTi", serif; letter-spacing: 4px; margin: 0 0 8px 0; text-shadow: 0 2px 5px rgba(0,0,0,0.8); }
.d-year { font-size: 14px; color: #d4a357; font-family: 'Courier New', Courier, monospace; font-weight: bold; margin-bottom: 15px; }
.d-desc { font-size: 14px; color: #c4b5a0; line-height: 1.7; text-align: justify; flex: 1; overflow: hidden; display: -webkit-box; -webkit-line-clamp: 5; -webkit-box-orient: vertical; padding: 0 10px;}

/* 🌟 全新的底部纯净版交互样式 */
.action-group {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 15px;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px dashed rgba(212, 163, 87, 0.2);
  opacity: 0;
  transform: translateY(10px);
  transition: all 0.4s ease;
}
.dynasty-node:hover .action-group { opacity: 1; transform: translateY(0); }

.action-item {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  color: #c4b5a0;
  transition: all 0.3s ease;
}
.action-item:hover {
  color: #d4a357;
  text-shadow: 0 0 8px rgba(212, 163, 87, 0.6);
  transform: translateY(-2px);
}
.action-item .icon { font-size: 16px; opacity: 0.8; }
.action-item .text {
  font-family: "STKaiti", "KaiTi", serif;
  font-size: 15px;
  letter-spacing: 2px;
}

.divider {
  width: 1px;
  height: 14px;
  background: linear-gradient(to bottom, transparent, rgba(212, 163, 87, 0.8), transparent);
}

.is-diving { z-index: 999 !important; animation: diveIn 1.2s cubic-bezier(0.7, 0, 0.3, 1) forwards; pointer-events: none;}
@keyframes diveIn {
  0% { transform: scale(1) translateY(0); opacity: 1; filter: brightness(1); }
  40% { filter: brightness(1.5) drop-shadow(0 0 50px #d4a357); }
  100% { transform: scale(4) translateY(-30px); opacity: 0; filter: brightness(3); }
}

.flash-bang { position: fixed; top: 0; left: 0; width: 100vw; height: 100vh; background-color: #f4ecd8; opacity: 0; pointer-events: none; z-index: 1000; transition: opacity 0.4s ease; }
.flash-active { opacity: 1; }
</style>
