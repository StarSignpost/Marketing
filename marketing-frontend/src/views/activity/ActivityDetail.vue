<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import StatusTag from '@/components/StatusTag.vue'
import { getActivity, publishActivity } from '@/api/activity'
import { formatDateTime, formatActivityType } from '@/utils/format'
import type { Activity } from '@/types/activity'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const activity = ref<Activity | null>(null)

async function fetchActivity() {
  const id = Number(route.params.id)
  if (!id) return
  loading.value = true
  try {
    const { data } = await getActivity(id)
    activity.value = data.data
  } finally {
    loading.value = false
  }
}

async function handlePublish() {
  if (!activity.value) return
  await ElMessageBox.confirm(`确定发布活动「${activity.value.name}」？`, '发布确认')
  await publishActivity(activity.value.activityId)
  ElMessage.success('发布成功')
  fetchActivity()
}

onMounted(fetchActivity)
</script>

<template>
  <div class="activity-detail" v-loading="loading">
    <el-page-header @back="router.push('/activity')" title="返回活动列表">
      <template #content>
        <span class="page-title">活动详情</span>
      </template>
    </el-page-header>

    <template v-if="activity">
      <el-descriptions :column="2" border style="margin-top: 24px;">
        <el-descriptions-item label="活动ID">{{ activity.activityId }}</el-descriptions-item>
        <el-descriptions-item label="活动名称">{{ activity.name }}</el-descriptions-item>
        <el-descriptions-item label="活动类型">{{ formatActivityType(activity.type) }}</el-descriptions-item>
        <el-descriptions-item label="活动状态">
          <StatusTag :status="activity.status" />
        </el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ formatDateTime(activity.startTime) }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ formatDateTime(activity.endTime) }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDateTime(activity.createTime ?? '') }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ formatDateTime(activity.updateTime ?? '') }}</el-descriptions-item>
      </el-descriptions>

      <div class="actions" style="margin-top: 24px;">
        <el-button
          v-if="activity.status === 'DRAFT'"
          type="success"
          @click="handlePublish"
        >
          发布活动
        </el-button>
      </div>

      <el-divider />
      <h3>奖品列表</h3>
      <el-empty description="暂无奖品数据（待后端奖品 CRUD 接口完善）" />
    </template>
  </div>
</template>

<style scoped>
.activity-detail {
  background: #fff;
  padding: 24px;
  border-radius: 4px;
}

.page-title {
  font-size: 16px;
  font-weight: 500;
}
</style>
