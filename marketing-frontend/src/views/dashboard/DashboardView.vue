<script setup lang="ts">
import { onMounted, ref, computed, shallowRef } from 'vue'
import { listActivity } from '@/api/activity'
import type { Activity } from '@/types/activity'
import { ActivityTypeMap, ActivityStatusMap } from '@/types/activity'
import * as echarts from 'echarts'

const activities = ref<Activity[]>([])
const loading = ref(false)
const typeChartRef = ref<HTMLElement>()
const statusChartRef = ref<HTMLElement>()

const totalActivities = computed(() => activities.value.length)
const activeCount = computed(() => activities.value.filter((a) => a.status === 'ACTIVE').length)
const draftCount = computed(() => activities.value.filter((a) => a.status === 'DRAFT').length)

async function fetchData() {
  loading.value = true
  try {
    const { data } = await listActivity()
    activities.value = data.data ?? []
  } finally {
    loading.value = false
  }
}

function renderCharts() {
  // Type distribution pie chart
  if (typeChartRef.value) {
    const chart = echarts.init(typeChartRef.value)
    const typeCounts = Object.keys(ActivityTypeMap).map((key) => ({
      name: ActivityTypeMap[key as keyof typeof ActivityTypeMap],
      value: activities.value.filter((a) => a.type === key).length,
    }))
    chart.setOption({
      title: { text: '活动类型分布', left: 'center' },
      tooltip: { trigger: 'item' },
      series: [{
        type: 'pie',
        radius: '60%',
        data: typeCounts,
        emphasis: { itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0, 0, 0, 0.5)' } },
      }],
    })
  }

  // Status distribution bar chart
  if (statusChartRef.value) {
    const chart = echarts.init(statusChartRef.value)
    const statusKeys = Object.keys(ActivityStatusMap)
    const statusCounts = statusKeys.map((key) =>
      activities.value.filter((a) => a.status === key).length,
    )
    chart.setOption({
      title: { text: '活动状态分布', left: 'center' },
      tooltip: {},
      xAxis: {
        type: 'category',
        data: statusKeys.map((k) => ActivityStatusMap[k as keyof typeof ActivityStatusMap]),
      },
      yAxis: { type: 'value' },
      series: [{
        type: 'bar',
        data: statusCounts,
        itemStyle: { color: '#409eff' },
      }],
    })
  }
}

onMounted(async () => {
  await fetchData()
  renderCharts()
})
</script>

<template>
  <div class="dashboard" v-loading="loading">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-value">{{ totalActivities }}</div>
          <div class="stat-label">活动总数</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-value active">{{ activeCount }}</div>
          <div class="stat-label">进行中</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-value draft">{{ draftCount }}</div>
          <div class="stat-label">草稿</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <div ref="typeChartRef" style="height: 350px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <div ref="statusChartRef" style="height: 350px;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.stat-card {
  text-align: center;
  padding: 20px 0;
}

.stat-value {
  font-size: 36px;
  font-weight: 700;
  color: #409eff;
}

.stat-value.active {
  color: #67c23a;
}

.stat-value.draft {
  color: #909399;
}

.stat-label {
  margin-top: 8px;
  font-size: 14px;
  color: #909399;
}
</style>
