<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { drawLottery } from '@/api/lottery'
import { listActivity } from '@/api/activity'
import type { Activity } from '@/types/activity'
import type { LotteryResult } from '@/types/lottery'

const activities = ref<Activity[]>([])
const selectedActivityId = ref<number | undefined>(undefined)
const userId = ref<number | undefined>(undefined)
const loading = ref(false)
const resultVisible = ref(false)
const result = ref<LotteryResult | null>(null)

async function fetchActivities() {
  try {
    const { data } = await listActivity()
    activities.value = (data.data ?? []).filter((a) => a.status === 'ACTIVE' || a.status === 'PUBLISHED')
  } catch {
    // ignore
  }
}

async function handleDraw() {
  if (selectedActivityId.value === undefined || userId.value === undefined) {
    ElMessage.warning('请选择活动并输入用户ID')
    return
  }
  loading.value = true
  try {
    const { data } = await drawLottery({
      userId: Number(userId.value),
      activityId: Number(selectedActivityId.value),
    })
    result.value = data.data
    resultVisible.value = true
  } finally {
    loading.value = false
  }
}

onMounted(fetchActivities)
</script>

<template>
  <div class="lottery-manage">
    <h2>抽奖管理</h2>
    <el-form label-width="100px" style="max-width: 500px; margin-top: 24px;">
      <el-form-item label="选择活动">
        <el-select v-model="selectedActivityId" placeholder="请选择活动" style="width: 100%;">
          <el-option
            v-for="act in activities"
            :key="act.activityId"
            :label="act.name"
            :value="act.activityId"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="用户 ID">
        <el-input-number v-model="userId" :min="1" placeholder="请输入用户ID" style="width: 100%;" />
      </el-form-item>

      <el-form-item>
        <el-button type="primary" :loading="loading" @click="handleDraw">执行抽奖</el-button>
      </el-form-item>
    </el-form>

    <el-dialog v-model="resultVisible" title="抽奖结果" width="420px">
      <template v-if="result">
        <el-result
          :icon="result.win ? 'success' : 'info'"
          :title="result.win ? '恭喜中奖！' : '未中奖'"
          :sub-title="result.win ? `奖品：${result.prizeName ?? '未知'}` : '下次再接再厉'"
        />
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.lottery-manage {
  background: #fff;
  padding: 24px;
  border-radius: 4px;
}
</style>
