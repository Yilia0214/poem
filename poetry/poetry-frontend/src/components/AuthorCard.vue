<template>
  <div
      class="card-wrapper"
      ref="wrapperRef"
      @mousemove="handleMouseMove"
      @mouseleave="handleMouseLeave"
  >
    <div class="glow-card" :style="cardTransform">

      <div class="glow-blob" :style="glowPosition"></div>

      <div class="card-inner">

        <div class="card-face card-front">
          <div class="avatar-ring">
            <span class="avatar-text">{{ author.name?.charAt(0) || '佚' }}</span>
          </div>
          <h2 class="author-name">{{ author.name }}</h2>
          <p class="dynasty">[{{ author.dynastyName || author.dynasty || '未知' }}]</p>
          <div class="divider"></div>
          <p class="desc">{{ author.biography || '暂无生平简介，但其才情必有独到之处。' }}</p>
          <span class="hover-hint">翻转卡片，深入探查 ➦</span>
        </div>

        <div class="card-face card-back">
          <h3 class="back-title">名士小传</h3>

          <div class="stat-box">
            <div class="stat-row">
              <span class="lbl">收录作品：</span>
              <span class="val"><strong style="color: #d4a357; font-size: 18px;">{{ author.poemCount || 0 }}</strong> 首</span>
            </div>

            <div class="stat-row">
              <span class="lbl">字/号：</span>
              <span class="val">
                {{ author.courtesyName ? `字${author.courtesyName}` : '' }}
                {{ author.pseudonym ? `号${author.pseudonym}` : (author.courtesyName ? '' : '无考') }}
              </span>
            </div>

            <div class="stat-row">
              <span class="lbl">行诗风格：</span>
              <span class="val style-tag">{{ npcStats.style }}</span>
            </div>

            <div class="stat-row">
              <span class="lbl">常用意象：</span>
              <div class="word-tags">
                <span class="w-tag" v-for="w in npcStats.words" :key="w">{{ w }}</span>
              </div>
            </div>
          </div>

          <div class="action-group">
            <button class="btn detail-btn" @click.stop="handleDetail">
              <span class="icon">📖</span><br>品读生平
            </button>
            <button class="btn battle-btn" @click.stop="handleBattle">
              <span class="icon">⚔️</span><br>敬酒邀战
            </button>
          </div>
        </div>

      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'

const props = defineProps({
  author: {
    type: Object,
    default: () => ({ name: '李白', dynasty: '唐代', desc: '字太白，号青莲居士。', poemCount: 0 })
  }
})

// 🌟 抛出两个事件：详情 和 挑战
const emit = defineEmits(['view-detail', 'invite-battle'])

const wrapperRef = ref(null)
const mouseX = ref(0)
const mouseY = ref(0)
const rotateX = ref(0)
const rotateY = ref(0)
const isHovering = ref(false)

const handleMouseMove = (e) => {
  if (!wrapperRef.value) return
  isHovering.value = true
  const rect = wrapperRef.value.getBoundingClientRect()
  mouseX.value = e.clientX - rect.left
  mouseY.value = e.clientY - rect.top
  const percentX = (mouseX.value - (rect.width / 2)) / (rect.width / 2)
  const percentY = (mouseY.value - (rect.height / 2)) / (rect.height / 2)
  const maxTilt = 15
  rotateY.value = percentX * maxTilt
  rotateX.value = -(percentY * maxTilt)
}

const handleMouseLeave = () => {
  isHovering.value = false
  rotateX.value = 0
  rotateY.value = 0
}

const cardTransform = computed(() => ({
  transform: `rotateX(${rotateX.value}deg) rotateY(${rotateY.value}deg)`,
  transition: isHovering.value ? 'transform 0.1s ease-out' : 'transform 0.5s ease-in-out'
}))

const glowPosition = computed(() => ({
  left: `${mouseX.value}px`, top: `${mouseY.value}px`,
  opacity: isHovering.value ? 1 : 0
}))

// 🌟 触发查看详情页面
const handleDetail = () => {
  emit('view-detail', props.author.id)
}

// 🌟 触发跳转对战页面
const handleBattle = () => {
  emit('invite-battle', props.author)
}

const getHash = (str) => {
  let hash = 0
  if (!str) return hash
  for (let i = 0; i < str.length; i++) {
    hash = str.charCodeAt(i) + ((hash << 5) - hash)
  }
  return Math.abs(hash)
}

const npcStats = computed(() => {
  const name = props.author.name || '佚名'
  const specialNpcs = {
    '李白': { style: '豪放飘逸', words: ['酒', '月', '剑'] },
    '杜甫': { style: '沉郁顿挫', words: ['春', '秋', '夜'] },
    '苏轼': { style: '旷达豪放', words: ['月', '水', '风'] },
    '李清照': { style: '婉约细腻', words: ['花', '风', '酒'] },
    '白居易': { style: '通俗易懂', words: ['雪', '月', '花'] }
  }
  if (specialNpcs[name]) return specialNpcs[name]

  const hash = getHash(name)
  const styles = ['清奇雅正', '边塞苍凉', '骨气奇高', '平淡自然', '奇诡华丽']
  const pool = ['月', '风', '花', '雪', '春', '秋', '夜', '山', '水', '云', '剑', '酒']

  return {
    style: styles[hash % styles.length],
    words: [pool[hash % pool.length], pool[(hash + 3) % pool.length]]
  }
})
</script>

<style scoped>
.card-wrapper { perspective: 1000px; width: 280px; height: 400px; cursor: pointer; margin: 20px; }
.glow-card { position: relative; width: 100%; height: 100%; transform-style: preserve-3d; border-radius: 16px; background: rgba(92, 75, 56, 0.15); box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2); }
.glow-blob { position: absolute; width: 300px; height: 300px; background: radial-gradient(circle, rgba(212, 163, 87, 0.8) 0%, transparent 60%); transform: translate(-50%, -50%); border-radius: 50%; pointer-events: none; transition: opacity 0.3s ease; z-index: 1; }
.card-inner { position: absolute; top: 2px; right: 2px; bottom: 2px; left: 2px; background: #f4ecd8; border-radius: 14px; z-index: 2; transform-style: preserve-3d; transition: transform 0.6s cubic-bezier(0.4, 0.2, 0.2, 1); }

.card-wrapper:hover .card-inner { transform: rotateY(180deg); }

.card-face { position: absolute; width: 100%; height: 100%; backface-visibility: hidden; display: flex; flex-direction: column; align-items: center; padding: 30px 20px; box-sizing: border-box; }

/* 正面样式 */
.card-front { color: #5c4b38; }
.avatar-ring { width: 70px; height: 70px; border: 2px solid #d4a357; border-radius: 50%; display: flex; justify-content: center; align-items: center; margin-bottom: 15px; }
.avatar-text { font-size: 32px; font-family: "STKaiti", "KaiTi", serif; font-weight: bold; }
.author-name { margin: 0 0 5px 0; font-size: 24px; letter-spacing: 4px; }
.dynasty { font-size: 14px; color: #8b7355; margin: 0 0 15px 0; }
.divider { width: 40px; height: 2px; background: #d4a357; margin-bottom: 20px; }
.desc { font-size: 15px; line-height: 1.6; text-align: center; display: -webkit-box; -webkit-line-clamp: 4; -webkit-box-orient: vertical; overflow: hidden; }
.hover-hint { position: absolute; bottom: 20px; font-size: 12px; color: #a99a86; animation: float 2s infinite ease-in-out; }
@keyframes float { 0%, 100% { transform: translateY(0); } 50% { transform: translateY(-5px); } }

/* ==================================
   背面：学者档案与按钮
=================================== */
.card-back { background: #2a231f; color: #f4ecd8; transform: rotateY(180deg); border-radius: 14px; justify-content: space-between; }

.back-title { color: #d4a357; border-bottom: 1px dashed #5c4b38; padding-bottom: 10px; margin-top: 0; margin-bottom: 15px; letter-spacing: 2px; width: 100%; text-align: center;}

.stat-box { width: 100%; display: flex; flex-direction: column; gap: 15px; flex: 1; margin-top: 10px;}

.stat-row { display: flex; align-items: center; justify-content: space-between; font-size: 15px; border-bottom: 1px solid rgba(139, 115, 85, 0.2); padding-bottom: 8px;}
.stat-row .lbl { color: #a99a86; }

.style-tag { background: rgba(139, 115, 85, 0.3); border: 1px solid #8b7355; padding: 2px 8px; border-radius: 4px; color: #e8e2d2; font-size: 14px;}
.word-tags { display: flex; gap: 6px; }
.w-tag { background: rgba(255, 255, 255, 0.1); border: 1px solid rgba(212, 163, 87, 0.5); padding: 2px 6px; border-radius: 4px; color: #d4a357; font-size: 13px;}

/* 双轨按钮组 */
.action-group { display: flex; gap: 15px; width: 100%; margin-bottom: 5px;}

.btn { flex: 1; padding: 12px 0; border: none; border-radius: 8px; cursor: pointer; font-family: "STKaiti", "KaiTi", serif; font-size: 15px; transition: all 0.3s; line-height: 1.4;}
.btn .icon { font-size: 20px; }

.detail-btn { background: rgba(244, 236, 216, 0.1); color: #f4ecd8; border: 1px solid rgba(244, 236, 216, 0.3); }
.detail-btn:hover { background: rgba(244, 236, 216, 0.2); transform: translateY(-3px); }

.battle-btn { background: linear-gradient(135deg, #a62727, #8b1c1c); color: white; box-shadow: 0 4px 10px rgba(166, 39, 39, 0.4); }
.battle-btn:hover { transform: translateY(-3px); box-shadow: 0 6px 15px rgba(166, 39, 39, 0.6); filter: brightness(1.1); }
</style>