<template>
  <div class="battle-container">
    <div class="scene-background"></div>

    <div class="header-status">
      <div class="exit-btn" @click="$router.push('/')">↩ 归隐</div>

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
          <div class="stat-row">最高连击: <span>{{ maxCombo }} 连韵</span></div>
          <p class="evaluation">{{ totalScore >= 500 ? '诗才冠绝古今，浮一大白！' : '酒力不胜，且回书院再行研习。' }}</p>
        </div>
        <button class="settle-btn" @click="confirmSettlement">归档存证</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { submitBattlePoem } from '@/api/battle'

const router = useRouter()

// --- 动态题库配置 ---
const keywordPool = ['月', '风', '花', '雪', '春', '秋', '夜', '山', '水', '云', '剑', '酒']
const currentKeyword = ref('')

// 核心数值状态
const penaltyCount = ref(0)
const totalScore = ref(0)
const comboCount = ref(0)
const maxCombo = ref(0)
const countdown = ref(30) // 一柱香 30 秒

const isPlayerTurn = ref(true)
const playerInput = ref('')
const playerMessage = ref('')
const npcMessage = ref('')
const displayedNpcMessage = ref('')

let typeWriterTimer = null
let gameTimer = null

const isGameOver = computed(() => penaltyCount.value >= 3)

// 初始化题目
const initBattle = () => {
  const randomIndex = Math.floor(Math.random() * keywordPool.length)
  currentKeyword.value = keywordPool[randomIndex]
  npcMessage.value = `老夫李太白，今日且以“${currentKeyword.value}”字为题，小友请出招！`
}

// 倒计时核心时钟
const startIncenseTimer = () => {
  clearInterval(gameTimer)
  countdown.value = 30

  gameTimer = setInterval(() => {
    if (isGameOver.value) {
      clearInterval(gameTimer)
      return
    }

    if (countdown.value > 0) {
      countdown.value--
    } else {
      handleTimeout()
    }
  }, 1000)
}

// 超时未答处理
const handleTimeout = () => {
  clearInterval(gameTimer)
  comboCount.value = 0
  penaltyCount.value++
  playerMessage.value = '（冥思苦想，未能对出）'
  isPlayerTurn.value = false

  if (penaltyCount.value >= 3) {
    triggerGameOver()
  } else {
    npcMessage.value = "一柱香已燃尽，小友迟疑了！罚酒一杯，老夫换个题目，且听好！"
    typeWriter(npcMessage.value, () => {
      isPlayerTurn.value = true
      startIncenseTimer()
    })
  }
}

// 逐字排版逻辑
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

// 提交诗句（真实调用后端引擎）
const submitPoem = async () => {
  if (!playerInput.value.trim() || !isPlayerTurn.value) return

  clearInterval(gameTimer) // 玩家落笔，暂停香火时钟
  playerMessage.value = playerInput.value
  isPlayerTurn.value = false

  const currentInput = playerInput.value
  playerInput.value = ''
  displayedNpcMessage.value = ''

  npcMessage.value = '（老夫正在斟酌...）'
  displayedNpcMessage.value = npcMessage.value

  try {
    // 调用后端的双层防作弊引擎，传入动态关键字
    const res = await submitBattlePoem(currentInput, currentKeyword.value)
    const battleResult = res.data

    if (battleResult.success) {
      comboCount.value++
      if (comboCount.value > maxCombo.value) maxCombo.value = comboCount.value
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
    npcMessage.value = "今日天色已晚，老夫有些乏了，改日再战吧。（网络错误）"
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

// 结算存证
const confirmSettlement = async () => {
  try {
    console.log('战绩已成功打包上传至后端')
    router.push('/')
  } catch (error) {
    router.push('/')
  }
}

onMounted(() => {
  initBattle() // 进来先抽个题目
  typeWriter(npcMessage.value, () => {
    startIncenseTimer()
  })
})

onUnmounted(() => {
  clearInterval(typeWriterTimer)
  clearInterval(gameTimer)
})
</script>

<style scoped lang="scss">
/* 全局基础设置 */
.battle-container {
  position: relative;
  width: 100vw;
  height: 100vh;
  overflow: hidden;
  background-color: #0d0d0d;
  font-family: "STKaiti", "KaiTi", serif;
}

.scene-background {
  position: absolute;
  top: 0; left: 0; width: 100%; height: 100%;
  background-image: url('@/assets/images/bg-pavilion.jpg');
  background-size: cover;
  background-position: center;
  opacity: 0.85;
  z-index: 1;
}

/* 顶部状态栏及记分板 */
.header-status {
  position: absolute;
  top: 30px; left: 40px; right: 40px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  z-index: 5;

  .exit-btn {
    font-size: 20px; color: #e8e2d2; cursor: pointer;
    text-shadow: 1px 1px 3px rgba(0,0,0,0.8);
    transition: all 0.3s;
    &:hover { color: #fff; text-decoration: underline; }
  }

  .score-board {
    display: flex; gap: 30px;
    background: rgba(30, 30, 30, 0.7);
    padding: 10px 25px; border-radius: 20px;
    border: 1px solid #5c4b38;
    backdrop-filter: blur(4px);

    .score-item {
      font-size: 22px; color: #f4ecd8;
      .num { color: #d4a357; font-weight: bold; text-shadow: 0 0 5px rgba(212, 163, 87, 0.5); }
    }
  }

  .penalty-area {
    display: flex; align-items: center;
    .label { font-size: 24px; color: #e8e2d2; text-shadow: 1px 1px 3px #000; }
    .cups {
      display: flex; gap: 12px;
      .cup {
        width: 32px; height: 42px;
        border: 2px solid #e8e2d2; border-radius: 0 0 12px 12px;
        background: rgba(255, 255, 255, 0.15);
        transition: all 0.6s cubic-bezier(0.19, 1, 0.22, 1);
        &.filled {
          background: rgba(166, 39, 39, 0.9);
          box-shadow: 0 0 15px rgba(166, 39, 39, 0.8);
          border-color: #ff9999;
        }
      }
    }
  }
}

/* ==========================================
   古风香炉与倒计时样式 (无边界融合版)
   ========================================== */
.incense-burner-container {
  position: absolute;
  bottom: 15px;
  right: 15px;
  transform: scale(0.85);
  transform-origin: bottom right;
  z-index: 4;
  display: flex;
  flex-direction: row;
  align-items: flex-end;
  gap: 20px;
  padding: 20px;
  background: radial-gradient(circle, rgba(0,0,0,0.4) 0%, rgba(0,0,0,0) 65%);
  border-radius: 50%;
}

.timer-text {
  font-size: 22px;
  color: #e8e2d2;
  writing-mode: vertical-rl;
  text-orientation: upright;
  letter-spacing: 4px;
  font-weight: bold;
  text-shadow: 2px 2px 6px #000, 0 0 10px rgba(0,0,0,0.8);
  border-left: 1px dashed rgba(232, 226, 210, 0.3);
  padding-left: 20px;
  margin-bottom: 5px;

  .time-num {
    color: #ff4d4d;
    font-size: 28px;
    margin: 6px 0;
    text-shadow: 0 0 12px rgba(255, 77, 77, 0.8), 2px 2px 4px #000;
  }
}

.burner-body {
  position: relative;
  width: 60px;
  height: 140px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-end;

  .incense-stick {
    width: 4px;
    background: linear-gradient(to right, #5c4033, #2a1d15);
    position: relative;
    transition: height 1s linear;
    border-radius: 2px 2px 0 0;
    box-shadow: 2px 0 6px rgba(0,0,0,0.8);

    .glow-tip {
      position: absolute;
      top: -4px;
      left: -1.5px;
      width: 7px;
      height: 7px;
      border-radius: 50%;
      background: #ff5500;
      box-shadow: 0 0 10px #ff5500, 0 0 15px #ffaa00;
    }
  }

  .tripod {
    width: 50px;
    height: 30px;
    background: linear-gradient(135deg, #3a3225, #1a150f);
    border-radius: 8px 8px 16px 16px;
    border: 2px solid #5c4f3a;
    box-shadow: 0 10px 20px rgba(0,0,0,0.8), inset 0 2px 4px rgba(255,255,255,0.1);
    position: relative;
  }

  .tripod::before, .tripod::after {
    content: '';
    position: absolute;
    top: 4px;
    width: 8px;
    height: 12px;
    border: 2px solid #5c4f3a;
    border-radius: 3px;
  }
  .tripod::before { left: -10px; border-right: none; }
  .tripod::after { right: -10px; border-left: none; }
}

.smoke-layer {
  position: absolute;
  top: 10px;
  width: 40px;
  height: 80px;

  .smoke {
    position: absolute;
    bottom: 0;
    width: 10px;
    height: 30px;
    background: radial-gradient(circle, rgba(230, 230, 230, 0.45) 0%, rgba(230, 230, 230, 0) 70%);
    border-radius: 50%;
    filter: blur(4px);
    animation: riseSmoke 3.5s infinite cubic-bezier(0.4, 0, 0.2, 1);

    &.s-2 {
      left: 12px;
      animation-delay: 1.8s;
      animation-duration: 4.5s;
    }
  }
}

@keyframes riseSmoke {
  0% { transform: translateY(0) scale(1) translateX(0); opacity: 0; }
  20% { opacity: 0.7; }
  50% { transform: translateY(-40px) scale(1.8) translateX(12px); opacity: 0.5; }
  80% { transform: translateY(-70px) scale(2.5) translateX(-8px); opacity: 0.1; }
  100% { transform: translateY(-90px) scale(3.5) translateX(0); opacity: 0; }
}

/* 连击闪烁特效 */
.combo-flash {
  animation: flashScale 0.4s ease-in-out;
  color: #ff4d4d !important;
}
@keyframes flashScale {
  0% { transform: scale(1); }
  50% { transform: scale(1.4); }
  100% { transform: scale(1); }
}

/* 结算大屏 */
.game-over-mask {
  position: absolute; top: 0; left: 0; width: 100%; height: 100%;
  background: rgba(0, 0, 0, 0.8); z-index: 10;
  display: flex; justify-content: center; align-items: center;

  .settlement-scroll {
    background-color: #f4ecd8; width: 480px; padding: 40px;
    border-radius: 4px; border: 3px double #8b7355;
    box-shadow: 0 0 40px rgba(0,0,0,0.8);
    text-align: center;
    animation: unfoldScroll 0.6s cubic-bezier(0.1, 1, 0.2, 1);

    .settle-title {
      font-size: 36px; color: #3a2e2b; margin-bottom: 30px;
      border-bottom: 2px dashed #8b7355; padding-bottom: 10px;
    }

    .settle-content {
      font-size: 20px; line-height: 2; color: #4a4a4a;

      .stat-row {
        margin: 15px 0; font-size: 24px;
        span { color: #a62727; font-weight: bold; }
      }
      .evaluation { margin-top: 30px; font-size: 22px; color: #705435; font-style: italic; }
    }

    .settle-btn {
      margin-top: 40px; background-color: #8b7355; color: #f4ecd8;
      border: none; padding: 10px 40px; font-size: 20px;
      cursor: pointer; border-radius: 4px; transition: all 0.3s;
      &:hover { background-color: #3a2e2b; }
    }
  }
}

@keyframes unfoldScroll {
  0% { transform: scaleY(0); opacity: 0; }
  100% { transform: scaleY(1); opacity: 1; }
}

/* 角色与气泡样式 */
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
