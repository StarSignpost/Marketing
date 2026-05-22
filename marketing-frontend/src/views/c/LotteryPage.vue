<script setup lang="ts">
import { onMounted, ref, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getActivity } from '@/api/activity'
import { drawLottery } from '@/api/lottery'
import { formatActivityType } from '@/utils/format'
import type { Activity } from '@/types/activity'
import type { LotteryResult } from '@/types/lottery'

const route = useRoute()
const activity = ref<Activity | null>(null)
const loading = ref(false)
const userId = ref<number | undefined>(undefined)
const spinning = ref(false)
const resultVisible = ref(false)
const result = ref<LotteryResult | null>(null)
const currentRotation = ref(0)

const canDraw = computed(() => {
  return activity.value?.status === 'ACTIVE' && !spinning.value && userId.value !== undefined
})

const segments = ['谢谢参与', '三等奖', '一等奖', '二等奖', '谢谢参与', '三等奖', '二等奖', '一等奖']
const segmentColors = ['#FF6B6B', '#4ECDC4', '#FFD93D', '#6C5CE7', '#FF6B6B', '#4ECDC4', '#6C5CE7', '#FFD93D']

async function fetchActivity() {
  const id = Number(route.params.activityId)
  if (!id) return
  try {
    const { data } = await getActivity(id)
    activity.value = data.data
  } catch {
    ElMessage.error('活动不存在')
  }
}

async function handleDraw() {
  if (!canDraw.value || !activity.value) return
  spinning.value = true
  result.value = null

  // 先调用 API
  try {
    const { data } = await drawLottery({
      userId: Number(userId.value),
      activityId: activity.value.activityId,
    })
    result.value = data.data

    // 转盘动画：随机多圈 + 偏移
    const extraDegrees = Math.floor(Math.random() * 360) + 1440
    currentRotation.value += extraDegrees

    // 动画结束后显示结果
    setTimeout(() => {
      spinning.value = false
      resultVisible.value = true
    }, 3500)
  } catch {
    spinning.value = false
  }
}

onMounted(fetchActivity)
</script>

<template>
  <div class="lottery-page">
    <div class="lottery-card" v-if="activity">
      <!-- 活动信息 -->
      <div class="activity-info">
        <h1 class="activity-name">{{ activity.name }}</h1>
        <span class="activity-type">{{ formatActivityType(activity.type) }}</span>
      </div>

      <!-- 转盘 -->
      <div class="wheel-container">
        <div class="wheel-outer">
          <div
            class="wheel"
            :class="{ 'wheel-spinning': spinning }"
            :style="{ transform: `rotate(${currentRotation}deg)` }"
          >
            <div
              v-for="(seg, i) in segments"
              :key="i"
              class="wheel-segment"
              :style="{
                transform: `rotate(${i * 45}deg)`,
                backgroundColor: segmentColors[i],
              }"
            >
              <span class="segment-text">{{ seg }}</span>
            </div>
          </div>
          <div class="wheel-pointer" @click="handleDraw">
            <span>{{ spinning ? '...' : 'GO' }}</span>
          </div>
        </div>
      </div>

      <!-- 用户 ID 输入 -->
      <div class="user-input">
        <el-input
          v-model="userId"
          type="number"
          placeholder="请输入您的用户ID"
          size="large"
          :disabled="spinning"
        >
          <template #prefix>
            <span style="font-size: 18px;">👤</span>
          </template>
        </el-input>
      </div>

      <el-button
        type="warning"
        size="large"
        round
        class="draw-btn"
        :loading="spinning"
        :disabled="!canDraw"
        @click="handleDraw"
      >
        {{ spinning ? '抽奖中...' : '立即抽奖' }}
      </el-button>
    </div>

    <!-- 加载中 -->
    <div class="lottery-card" v-else-if="loading">
      <el-skeleton :rows="5" animated />
    </div>

    <!-- 活动不存在 -->
    <div class="lottery-card" v-else>
      <el-empty description="活动不存在或已结束" />
    </div>

    <!-- 结果弹窗 -->
    <el-dialog
      v-model="resultVisible"
      :show-close="false"
      width="320px"
      center
      class="result-dialog"
    >
      <template v-if="result">
        <div class="result-content" :class="{ 'result-win': result.win }">
          <div class="result-icon">{{ result.win ? '🎉' : '😔' }}</div>
          <h2>{{ result.win ? '恭喜中奖！' : '很遗憾' }}</h2>
          <p v-if="result.win" class="prize-info">
            获得：{{ result.prizeName ?? '神秘奖品' }}
          </p>
          <p v-else class="no-prize">下次再接再厉！</p>
        </div>
      </template>
      <template #footer>
        <el-button type="primary" round @click="resultVisible = false">知道了</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.lottery-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.lottery-card {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 20px;
  padding: 32px 24px;
  width: 100%;
  max-width: 400px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
  text-align: center;
}

.activity-info {
  margin-bottom: 24px;
}

.activity-name {
  font-size: 22px;
  color: #303133;
  margin: 0 0 8px;
}

.activity-type {
  display: inline-block;
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
  padding: 2px 12px;
  border-radius: 12px;
  font-size: 13px;
}

/* 转盘 */
.wheel-container {
  display: flex;
  justify-content: center;
  margin: 24px 0;
}

.wheel-outer {
  position: relative;
  width: 260px;
  height: 260px;
}

.wheel {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  position: relative;
  transition: transform 3.5s cubic-bezier(0.17, 0.67, 0.12, 0.99);
  overflow: hidden;
  border: 6px solid #ffd93d;
  box-shadow: 0 0 20px rgba(255, 217, 61, 0.5);
}

.wheel-spinning {
  /* animation handled by transition */
}

.wheel-segment {
  position: absolute;
  width: 50%;
  height: 50%;
  top: 0;
  left: 50%;
  transform-origin: 0% 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.segment-text {
  position: absolute;
  top: 22%;
  left: 18%;
  font-size: 13px;
  font-weight: 600;
  color: #fff;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.3);
  transform: rotate(22.5deg);
  white-space: nowrap;
}

.wheel-pointer {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, #ff6b6b, #ee5a24);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 20px;
  font-weight: 700;
  cursor: pointer;
  box-shadow: 0 4px 15px rgba(238, 90, 36, 0.4);
  z-index: 10;
  user-select: none;
}

.wheel-pointer:hover {
  transform: translate(-50%, -50%) scale(1.1);
}

.wheel-pointer:active {
  transform: translate(-50%, -50%) scale(0.95);
}

/* 用户输入 */
.user-input {
  margin: 20px 0;
}

.draw-btn {
  width: 100%;
  height: 48px;
  font-size: 18px;
  font-weight: 600;
  background: linear-gradient(135deg, #ff6b6b, #ee5a24);
  border: none;
}

.draw-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, #ee5a24, #ff6b6b);
}

/* 结果弹窗 */
.result-content {
  text-align: center;
  padding: 16px 0;
}

.result-icon {
  font-size: 64px;
  margin-bottom: 12px;
}

.result-content h2 {
  font-size: 24px;
  margin: 0 0 8px;
  color: #303133;
}

.result-win h2 {
  color: #e6a23c;
}

.prize-info {
  font-size: 18px;
  color: #67c23a;
  font-weight: 600;
}

.no-prize {
  font-size: 16px;
  color: #909399;
}

:deep(.el-dialog) {
  border-radius: 16px;
}
</style>
