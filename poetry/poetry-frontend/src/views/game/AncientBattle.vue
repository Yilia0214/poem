<template>
  <div class="battle-container">
    <div class="scene-background"></div>

    <transition name="fade">
      <div v-if="showDashboard" class="dashboard-view">
        <div class="exit-btn dashboard-exit" @click="$router.push('/')">↩ 返回书院</div>

        <div class="dashboard-content">
          <h1 class="dashboard-title">林亭雅集 · 游侠战绩</h1>

          <div class="dashboard-panels">
            <div class="panel-left">
              <h3 class="panel-title">游侠战力图</h3>
              <div class="chart-wrapper" ref="radarChartRef"></div>
            </div>

            <div class="panel-middle">
              <h3 class="panel-title">雅集诗眼 <span style="font-size:12px;color:#8b7355">(天下游侠常用字)</span></h3>
              <div class="chart-wrapper" ref="wordCloudRef"></div>
            </div>

            <div class="panel-right">
              <div class="stats-card">
                <div class="stat-item">
                  <span class="label">累计雅集</span>
                  <span class="value">{{ totalGamesPlayed }} <span class="unit">场</span></span>
                </div>
                <div class="stat-item">
                  <span class="label">最高连韵</span>
                  <span class="value">{{ highestComboRecord }} <span class="unit">次</span></span>
                </div>
                <div class="stat-item">
                  <span class="label">历史魁首分</span>
                  <span class="value">{{ highestScoreRecord }} <span class="unit">分</span></span>
                </div>
              </div>

              <div class="action-area">
                <p class="slogan">诗酒趁年华，敢与{{npcName}}一战否？</p>
                <button class="start-btn" @click="startGame">入席对弈 ➔</button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </transition>

    <transition name="fade">
      <div v-if="!showDashboard" class="game-view">
        <div class="header-status">
          <div class="exit-btn" @click="returnToDashboard">↩ 退席</div>

          <div class="score-board">
            <div class="score-item">得分: <span class="num">{{ totalScore }}</span></div>
            <div class="score-item" v-if="comboCount > 0">
              连韵: <span class="num combo-flash">×{{ comboCount }}</span>
            </div>
          </div>

          <div class="penalty-area">
            <span class="label">罚酒：</span>
            <div class="cups">
              <div
                  v-for="i in 3" :key="i"
                  class="cup"
                  :class="{ 'filled': i <= penaltyCount }"
              ></div>
            </div>
          </div>
        </div>

        <div class="npc-character character-float" :class="{ 'npc-win': penaltyCount >= 3 }">
          <img src="@/assets/images/npc-libai.png" alt="李白" class="character-img" />
          <div class="chat-bubble npc-bubble" v-if="npcMessage">
            <div class="text-content">{{ displayedNpcMessage }}</div>
          </div>
        </div>

        <div class="player-character character-float-delay">
          <img src="@/assets/images/player-avatar.png" alt="玩家" class="character-img" />
          <div class="chat-bubble player-bubble">
            <div v-if="isPlayerTurn && !isGameOver" class="input-wrapper">
              <input
                  v-model="playerInput"
                  @keyup.enter="submitPoem"
                  :placeholder="`请对出带‘${currentKeyword}’字的诗句...`"
                  class="ancient-input"
              />
              <button @click="submitPoem" class="ancient-btn">落笔</button>
            </div>
            <div v-else class="text-content">{{ playerMessage }}</div>
          </div>
        </div>

        <div class="incense-burner-container">
          <div class="timer-text">
            余时<span class="time-num">{{ countdown }}</span>秒
          </div>
          <div class="burner-body">
            <div class="smoke-layer" v-if="countdown > 0">
              <span class="smoke s-1"></span>
              <span class="smoke s-2"></span>
            </div>
            <div class="incense-stick" :style="{ height: (countdown / 30) * 100 + 'px' }">
              <div class="glow-tip"></div>
            </div>
            <div class="tripod"></div>
          </div>
        </div>

        <div class="game-over-mask" v-if="isGameOver">
          <div class="settlement-scroll">
            <h1 class="settle-title">对弈结算</h1>
            <div class="settle-content">
              <p>本次雅集切磋，小友表现不凡：</p>
              <div class="stat-row">最终得分: <span>{{ totalScore }} 分</span></div>
              <div class="stat-row">本局连击: <span>{{ currentMaxCombo }} 连韵</span></div>
              <p class="evaluation">{{ totalScore >= 500 ? '诗才冠绝古今，浮一大白！' : '酒力不胜，且回书院再行研习。' }}</p>
            </div>
            <button class="settle-btn" @click="confirmSettlement">归档并返回</button>
          </div>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
// ⚠️ 引入刚才写好的三个真实接口
import { submitBattlePoem, saveBattleRecord, getBattleStats } from '@/api/battle'
import * as echarts from 'echarts'
import 'echarts-wordcloud'

const router = useRouter()
const route = useRoute()

// 🌟 接住从 3D 诗人卡片传过来的名字！没传就默认李白
const npcName = ref(route.query.npc || '李白')

// === 视图控制与真实数据状态 ===
const showDashboard = ref(true)
const totalGamesPlayed = ref(0) // 变成0，等待接口覆盖
const highestScoreRecord = ref(0)
const highestComboRecord = ref(0)

// === ECharts 绘图逻辑 ===
const radarChartRef = ref(null)
const wordCloudRef = ref(null)
let radarChart = null
let wordCloudChart = null

// 加载真实战绩数据
const loadRealStats = async () => {
  try {
    const res = await getBattleStats()
    if (res.data) {
      // 从 MySQL 查出来的真实数据覆盖上去！
      totalGamesPlayed.value = res.data.totalGamesPlayed || 0
      highestScoreRecord.value = res.data.highestScoreRecord || 0
      highestComboRecord.value = res.data.highestComboRecord || 0
    }
  } catch (error) {
    console.error('获取真实战绩失败', error)
  }
}

const initCharts = () => {
  // --- 🌟 动态计算战力雷达图数值 ---
  const abilityReserve = Math.min(100, 50 + (highestScoreRecord.value / 50));
  const abilityFeihua = Math.min(100, 40 + (totalGamesPlayed.value * 3));
  const abilitySpeed = Math.min(100, 60 + (highestComboRecord.value * 2));
  const abilityCombo = Math.min(100, 40 + (highestComboRecord.value * 5));
  const abilityWinRate = Math.min(100, 30 + (totalGamesPlayed.value * 2) + (highestScoreRecord.value / 100));
  const abilityStyle = 85 + Math.floor(Math.random() * 10);

  // 1. 绘制战力雷达图
  if (radarChart) radarChart.dispose()
  radarChart = echarts.init(radarChartRef.value)
  radarChart.setOption({
    color: ['#8b7355'],
    tooltip: { trigger: 'item' },
    radar: {
      indicator: [
        { name: '诗词储备', max: 100 }, { name: '飞花令', max: 100 },
        { name: '反应迅捷', max: 100 }, { name: '连击造诣', max: 100 },
        { name: '雅集胜率', max: 100 }, { name: '文风辞藻', max: 100 }
      ],
      shape: 'polygon', splitNumber: 4,
      axisName: { color: '#e8e2d2', fontSize: 15, fontFamily: '"STKaiti", "KaiTi", serif' },
      splitArea: { areaStyle: { color: ['rgba(244, 236, 216, 0.05)', 'rgba(244, 236, 216, 0.1)'] } },
      axisLine: { lineStyle: { color: '#5c4b38' } },
      splitLine: { lineStyle: { color: '#8b7355' } }
    },
    series: [{
      name: '游侠战力', type: 'radar',
      data: [{
        value: [abilityReserve, abilityFeihua, abilitySpeed, abilityCombo, abilityWinRate, abilityStyle],
        name: '能力维度',
        areaStyle: { color: 'rgba(139, 115, 85, 0.4)' },
        lineStyle: { color: '#d4a357', width: 2 },
        itemStyle: { color: '#a62727' }
      }]
    }]
  })
  // ❌ 错误原因：你之前在这里加了一个 } ，导致词云图代码漏到了外面！现在去掉了。

  // 2. 绘制水墨风词云图 (保持不变，把它包在 initCharts 里面)
  if (wordCloudChart) wordCloudChart.dispose()
  wordCloudChart = echarts.init(wordCloudRef.value)
  wordCloudChart.setOption({
    tooltip: { show: true },
    series: [{
      type: 'wordCloud', shape: 'diamond', left: 'center', top: 'center', width: '100%', height: '100%',
      sizeRange: [18, 65], rotationRange: [-45, 45], rotationStep: 45, gridSize: 12, drawOutOfBound: false,
      textStyle: { fontFamily: '"STKaiti", "KaiTi", serif', fontWeight: 'bold', color: function () {
          const colors = ['#8b7355', '#4a4a4a', '#a62727', '#2c2c2c', '#5e4b3c', '#d4a357']
          return colors[Math.floor(Math.random() * colors.length)]
        }},
      data: [ { name: '月', value: 85 }, { name: '风', value: 72 }, { name: '花', value: 65 }, { name: '雪', value: 50 }, { name: '酒', value: 45 }, { name: '剑', value: 38 }, { name: '夜', value: 30 }, { name: '春', value: 28 }, { name: '秋', value: 25 }, { name: '山', value: 20 } ]
    }]
  })
} // ✅ 正确的闭合位置：在这里才把 initCharts 方法关上！


// === 游戏核心状态与引擎 ===
const keywordPool = ['月', '风', '花', '雪', '春', '秋', '夜', '山', '水', '云', '剑', '酒']
const currentKeyword = ref('')
const penaltyCount = ref(0)
const totalScore = ref(0)
const comboCount = ref(0)
const currentMaxCombo = ref(0)
const countdown = ref(30)

const isPlayerTurn = ref(true)
const playerInput = ref('')
const playerMessage = ref('')
const npcMessage = ref('')
const displayedNpcMessage = ref('')

let typeWriterTimer = null
let gameTimer = null

const isGameOver = computed(() => penaltyCount.value >= 3)

const startGame = () => {
  showDashboard.value = false
  penaltyCount.value = 0
  totalScore.value = 0
  comboCount.value = 0
  currentMaxCombo.value = 0
  isPlayerTurn.value = true
  playerInput.value = ''
  playerMessage.value = ''

  const randomIndex = Math.floor(Math.random() * keywordPool.length)
  currentKeyword.value = keywordPool[randomIndex]
  // 🌟 动态称呼：你从卡片选了谁，这里就是谁！
  npcMessage.value = `老夫${npcName.value}，今日且以“${currentKeyword.value}”字为题，小友请出招！`

  typeWriter(npcMessage.value, () => { startIncenseTimer() })
}

const returnToDashboard = () => {
  clearInterval(gameTimer)
  clearInterval(typeWriterTimer)
  showDashboard.value = true
  nextTick(() => { initCharts() })
}

// 🌟 核心：游戏结束落库！
const confirmSettlement = async () => {
  try {
    // 1. 调用真实接口存入 MySQL
    await saveBattleRecord(totalScore.value, currentMaxCombo.value)

    // 2. 存完之后，重新拉取最新的大屏数据
    await loadRealStats()

    // 3. 回到大屏展示最新成果
    returnToDashboard()
  } catch (error) {
    console.error('战绩落库失败', error)
    returnToDashboard()
  }
}

const startIncenseTimer = () => {
  clearInterval(gameTimer)
  countdown.value = 30
  gameTimer = setInterval(() => {
    if (isGameOver.value) { clearInterval(gameTimer); return }
    if (countdown.value > 0) countdown.value--
    else handleTimeout()
  }, 1000)
}

const handleTimeout = () => {
  clearInterval(gameTimer)
  comboCount.value = 0
  penaltyCount.value++
  playerMessage.value = '（冥思苦想，未能对出）'
  isPlayerTurn.value = false

  if (penaltyCount.value >= 3) triggerGameOver()
  else {
    npcMessage.value = "一柱香已燃尽，小友迟疑了！罚酒一杯，老夫换个题目，且听好！"
    typeWriter(npcMessage.value, () => {
      isPlayerTurn.value = true
      startIncenseTimer()
    })
  }
}

const typeWriter = (text, callback) => {
  displayedNpcMessage.value = ''
  let index = 0
  clearInterval(typeWriterTimer)
  typeWriterTimer = setInterval(() => {
    if (index < text.length) {
      displayedNpcMessage.value += text.charAt(index)
      index++
    } else {
      clearInterval(typeWriterTimer)
      if (callback) callback()
    }
  }, 60)
}

const submitPoem = async () => {
  if (!playerInput.value.trim() || !isPlayerTurn.value) return

  clearInterval(gameTimer)
  playerMessage.value = playerInput.value
  isPlayerTurn.value = false
  const currentInput = playerInput.value
  playerInput.value = ''
  displayedNpcMessage.value = ''

  npcMessage.value = '（正在斟酌...）'
  displayedNpcMessage.value = npcMessage.value

  try {
    const res = await submitBattlePoem(currentInput, currentKeyword.value)
    const battleResult = res.data

    if (battleResult.success) {
      comboCount.value++
      if (comboCount.value > currentMaxCombo.value) currentMaxCombo.value = comboCount.value
      totalScore.value += 100 * comboCount.value

      npcMessage.value = battleResult.message
      typeWriter(npcMessage.value, () => {
        isPlayerTurn.value = true
        startIncenseTimer()
      })
    } else {
      comboCount.value = 0
      penaltyCount.value++

      if (penaltyCount.value >= 3) {
        npcMessage.value = battleResult.message
        triggerGameOver()
      } else {
        npcMessage.value = battleResult.message
        typeWriter(npcMessage.value, () => {
          isPlayerTurn.value = true
          startIncenseTimer()
        })
      }
    }
  } catch (error) {
    npcMessage.value = "今日天色已晚，有些乏了，改日再战吧。"
    typeWriter(npcMessage.value, () => {
      isPlayerTurn.value = true
      startIncenseTimer()
    })
  }
}

const triggerGameOver = () => {
  clearInterval(gameTimer)
  npcMessage.value = "承让承让，小友大醉，今日雅集便到此处吧！"
  typeWriter(npcMessage.value)
}

onMounted(() => {
  nextTick(() => {
    if (showDashboard.value) {
      loadRealStats() // 🌟 页面刚挂载，先去读真实数据！
      initCharts()
    }
  })
})

onUnmounted(() => {
  clearInterval(typeWriterTimer)
  clearInterval(gameTimer)
  if (radarChart) radarChart.dispose()
  if (wordCloudChart) wordCloudChart.dispose()
})
</script>

<style scoped lang="scss">
.fade-enter-active, .fade-leave-active { transition: opacity 0.8s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; }

.battle-container { position: relative; width: 100vw; height: 100vh; overflow: hidden; background-color: #0d0d0d; font-family: "STKaiti", "KaiTi", serif; }
.scene-background { position: absolute; top: 0; left: 0; width: 100%; height: 100%; background-image: url('@/assets/images/bg-pavilion.jpg'); background-size: cover; background-position: center; opacity: 0.85; z-index: 1; }

/* ================= 战绩看板专属样式 ================= */
.dashboard-view { position: absolute; top: 0; left: 0; width: 100%; height: 100%; z-index: 10; display: flex; flex-direction: column; align-items: center; justify-content: center; background: rgba(0, 0, 0, 0.65); backdrop-filter: blur(8px); }
.dashboard-exit { position: absolute; top: 40px; left: 50px; font-size: 22px; color: #e8e2d2; cursor: pointer; transition: all 0.3s; &:hover { color: #d4a357; transform: scale(1.05); } }
.dashboard-content { width: 90%; max-width: 1400px; }
.dashboard-title { text-align: center; font-size: 48px; color: #f4ecd8; letter-spacing: 8px; margin-bottom: 40px; text-shadow: 0 4px 15px rgba(0,0,0,0.8); border-bottom: 2px solid rgba(139, 115, 85, 0.5); padding-bottom: 20px; }

/* 三栏布局 */
.dashboard-panels { display: flex; gap: 30px; align-items: stretch; justify-content: center; width: 100%; }
.panel-left, .panel-middle { flex: 1; background: rgba(30, 30, 30, 0.4); border-radius: 12px; border: 1px solid #5c4b38; padding: 20px; box-shadow: inset 0 0 30px rgba(0,0,0,0.5); display: flex; flex-direction: column; align-items: center; }
.panel-right { flex: 1; display: flex; flex-direction: column; gap: 30px; justify-content: center; }

.panel-title { color: #d4a357; font-size: 24px; margin-bottom: 10px; letter-spacing: 2px; text-shadow: 1px 1px 3px #000; border-bottom: 1px dashed rgba(212, 163, 87, 0.4); padding-bottom: 5px; }
.chart-wrapper { width: 100%; height: 380px; }

.stats-card { background: linear-gradient(135deg, rgba(244, 236, 216, 0.9), rgba(230, 215, 184, 0.95)); border-radius: 8px; padding: 30px; box-shadow: 0 10px 25px rgba(0,0,0,0.5); border: 1px solid #8b7355; display: flex; flex-direction: column; gap: 20px; .stat-item { display: flex; justify-content: space-between; align-items: center; font-size: 24px; color: #3a2e2b; border-bottom: 1px dashed #c0a98b; padding-bottom: 10px; .value { font-size: 32px; color: #a62727; font-weight: bold; } .unit { font-size: 18px; color: #5c4b38; font-weight: normal; } } }
.action-area { text-align: center; .slogan { font-size: 26px; color: #e8e2d2; margin-bottom: 25px; text-shadow: 2px 2px 5px #000; } .start-btn { background-color: #8b7355; color: #f4ecd8; border: 2px solid #d4a357; padding: 15px 50px; font-size: 28px; border-radius: 35px; cursor: pointer; font-family: inherit; transition: all 0.4s; box-shadow: 0 0 20px rgba(139, 115, 85, 0.6); &:hover { background-color: #a62727; border-color: #ff9999; transform: translateY(-5px); box-shadow: 0 10px 30px rgba(166, 39, 39, 0.8); } } }

/* 游戏本体样式隐藏以节约篇幅，下面直接复用之前写好的样式即可 */
.game-view { position: absolute; top: 0; left: 0; width: 100%; height: 100%; z-index: 5; }
.header-status { position: absolute; top: 30px; left: 40px; right: 40px; display: flex; justify-content: space-between; align-items: center; z-index: 5; }
.exit-btn { font-size: 20px; color: #e8e2d2; cursor: pointer; text-shadow: 1px 1px 3px rgba(0,0,0,0.8); transition: all 0.3s; &:hover { color: #fff; text-decoration: underline; } }
.score-board { display: flex; gap: 30px; background: rgba(30, 30, 30, 0.7); padding: 10px 25px; border-radius: 20px; border: 1px solid #5c4b38; backdrop-filter: blur(4px); .score-item { font-size: 22px; color: #f4ecd8; .num { color: #d4a357; font-weight: bold; text-shadow: 0 0 5px rgba(212, 163, 87, 0.5); } } }
.penalty-area { display: flex; align-items: center; .label { font-size: 24px; color: #e8e2d2; text-shadow: 1px 1px 3px #000; } .cups { display: flex; gap: 12px; .cup { width: 32px; height: 42px; border: 2px solid #e8e2d2; border-radius: 0 0 12px 12px; background: rgba(255, 255, 255, 0.15); transition: all 0.6s cubic-bezier(0.19, 1, 0.22, 1); &.filled { background: rgba(166, 39, 39, 0.9); box-shadow: 0 0 15px rgba(166, 39, 39, 0.8); border-color: #ff9999; } } } }
.incense-burner-container { position: absolute; bottom: 15px; right: 15px; transform: scale(0.85); transform-origin: bottom right; z-index: 4; display: flex; flex-direction: row; align-items: flex-end; gap: 20px; padding: 20px; background: radial-gradient(circle, rgba(0,0,0,0.4) 0%, rgba(0,0,0,0) 65%); border-radius: 50%; }
.timer-text { font-size: 22px; color: #e8e2d2; writing-mode: vertical-rl; text-orientation: upright; letter-spacing: 4px; font-weight: bold; text-shadow: 2px 2px 6px #000, 0 0 10px rgba(0,0,0,0.8); border-left: 1px dashed rgba(232, 226, 210, 0.3); padding-left: 20px; margin-bottom: 5px; .time-num { color: #ff4d4d; font-size: 28px; margin: 6px 0; text-shadow: 0 0 12px rgba(255, 77, 77, 0.8), 2px 2px 4px #000; } }
.burner-body { position: relative; width: 60px; height: 140px; display: flex; flex-direction: column; align-items: center; justify-content: flex-end; .incense-stick { width: 4px; background: linear-gradient(to right, #5c4033, #2a1d15); position: relative; transition: height 1s linear; border-radius: 2px 2px 0 0; box-shadow: 2px 0 6px rgba(0,0,0,0.8); .glow-tip { position: absolute; top: -4px; left: -1.5px; width: 7px; height: 7px; border-radius: 50%; background: #ff5500; box-shadow: 0 0 10px #ff5500, 0 0 15px #ffaa00; } } .tripod { width: 50px; height: 30px; background: linear-gradient(135deg, #3a3225, #1a150f); border-radius: 8px 8px 16px 16px; border: 2px solid #5c4f3a; box-shadow: 0 10px 20px rgba(0,0,0,0.8), inset 0 2px 4px rgba(255,255,255,0.1); position: relative; } .tripod::before, .tripod::after { content: ''; position: absolute; top: 4px; width: 8px; height: 12px; border: 2px solid #5c4f3a; border-radius: 3px; } .tripod::before { left: -10px; border-right: none; } .tripod::after { right: -10px; border-left: none; } }
.smoke-layer { position: absolute; top: 10px; width: 40px; height: 80px; .smoke { position: absolute; bottom: 0; width: 10px; height: 30px; background: radial-gradient(circle, rgba(230, 230, 230, 0.45) 0%, rgba(230, 230, 230, 0) 70%); border-radius: 50%; filter: blur(4px); animation: riseSmoke 3.5s infinite cubic-bezier(0.4, 0, 0.2, 1); &.s-2 { left: 12px; animation-delay: 1.8s; animation-duration: 4.5s; } } }
@keyframes riseSmoke { 0% { transform: translateY(0) scale(1) translateX(0); opacity: 0; } 20% { opacity: 0.7; } 50% { transform: translateY(-40px) scale(1.8) translateX(12px); opacity: 0.5; } 80% { transform: translateY(-70px) scale(2.5) translateX(-8px); opacity: 0.1; } 100% { transform: translateY(-90px) scale(3.5) translateX(0); opacity: 0; } }
.combo-flash { animation: flashScale 0.4s ease-in-out; color: #ff4d4d !important; }
@keyframes flashScale { 0% { transform: scale(1); } 50% { transform: scale(1.4); } 100% { transform: scale(1); } }
.game-over-mask { position: absolute; top: 0; left: 0; width: 100%; height: 100%; background: rgba(0, 0, 0, 0.8); z-index: 10; display: flex; justify-content: center; align-items: center; .settlement-scroll { background-color: #f4ecd8; width: 480px; padding: 40px; border-radius: 4px; border: 3px double #8b7355; box-shadow: 0 0 40px rgba(0,0,0,0.8); text-align: center; animation: unfoldScroll 0.6s cubic-bezier(0.1, 1, 0.2, 1); .settle-title { font-size: 36px; color: #3a2e2b; margin-bottom: 30px; border-bottom: 2px dashed #8b7355; padding-bottom: 10px; } .settle-content { font-size: 20px; line-height: 2; color: #4a4a4a; .stat-row { margin: 15px 0; font-size: 24px; span { color: #a62727; font-weight: bold; } } .evaluation { margin-top: 30px; font-size: 22px; color: #705435; font-style: italic; } } .settle-btn { margin-top: 40px; background-color: #8b7355; color: #f4ecd8; border: none; padding: 10px 40px; font-size: 20px; cursor: pointer; border-radius: 4px; transition: all 0.3s; &:hover { background-color: #3a2e2b; } } } }
@keyframes unfoldScroll { 0% { transform: scaleY(0); opacity: 0; } 100% { transform: scaleY(1); opacity: 1; } }
.npc-character { position: absolute; top: 15%; right: 10%; z-index: 2; display: flex; flex-direction: row-reverse; align-items: flex-start; transition: filter 1s;}
.npc-win { filter: drop-shadow(0 0 20px rgba(212, 163, 87, 0.8)); }
.player-character { position: absolute; bottom: 5%; left: 10%; z-index: 2; display: flex; align-items: center; }
.character-img { height: 60vh; object-fit: contain; filter: drop-shadow(5px 5px 15px rgba(0,0,0,0.6)); }
.character-float { animation: floatBreathe 4s ease-in-out infinite; }
.character-float-delay { animation: floatBreathe 4s ease-in-out infinite; animation-delay: 2s; }
@keyframes floatBreathe { 0%, 100% { transform: translateY(0); } 50% { transform: translateY(-15px); } }
.chat-bubble { max-width: 350px; padding: 20px 25px; background-color: rgba(244, 236, 216, 0.95); border-radius: 8px; box-shadow: 5px 5px 15px rgba(0,0,0,0.5), inset 0 0 20px rgba(180, 160, 120, 0.1); border: 1px solid #d4c4a8; position: relative; margin: 0 30px; backdrop-filter: blur(2px); .text-content { font-size: 22px; line-height: 1.8; color: #2c2c2c; letter-spacing: 2px; } }
.npc-bubble::after { content: ''; position: absolute; top: 30px; right: -15px; border-width: 15px 0 15px 15px; border-style: solid; border-color: transparent transparent transparent rgba(244, 236, 216, 0.95); }
.player-bubble::after { content: ''; position: absolute; top: 30px; left: -15px; border-width: 15px 15px 15px 0; border-style: solid; border-color: transparent rgba(244, 236, 216, 0.95) transparent transparent; }
.input-wrapper { display: flex; flex-direction: column; gap: 15px; .ancient-input { background: transparent; border: none; border-bottom: 2px solid #8b7355; font-size: 20px; font-family: "STKaiti", "KaiTi", serif; color: #2c2c2c; padding: 5px; outline: none; transition: border-color 0.3s; &:focus { border-bottom-color: #5c4b38; } &::placeholder { color: #a99a86; } } .ancient-btn { align-self: flex-end; background-color: #8b7355; color: #f4ecd8; border: 1px solid #5e4b3c; padding: 6px 20px; font-size: 18px; font-family: inherit; cursor: pointer; border-radius: 4px; transition: background 0.3s, transform 0.1s; &:hover { background-color: #5e4b3c; } &:active { transform: scale(0.95); } } }
</style>
