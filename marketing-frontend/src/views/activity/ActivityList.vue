<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import StatusTag from '@/components/StatusTag.vue'
import { listActivity, publishActivity, deleteActivity } from '@/api/activity'
import { formatDateTime, formatActivityType } from '@/utils/format'
import type { Activity, ActivityStatus, ActivityType } from '@/types/activity'

const router = useRouter()
const loading = ref(false)
const activities = ref<Activity[]>([])
const statusFilter = ref<ActivityStatus | ''>('')
const typeFilter = ref<ActivityType | ''>('')

const statusOptions = [
  { label: '全部', value: '' },
  { label: '草稿', value: 'DRAFT' },
  { label: '已发布', value: 'PUBLISHED' },
  { label: '进行中', value: 'ACTIVE' },
  { label: '已结束', value: 'ENDED' },
]

const typeOptions = [
  { label: '全部', value: '' },
  { label: '抽奖', value: 'LOTTERY' },
  { label: '促销', value: 'PROMOTION' },
  { label: '签到', value: 'CHECK_IN' },
  { label: '互动', value: 'INTERACTIVE' },
]

async function fetchActivities() {
  loading.value = true
  try {
    const { data } = await listActivity(statusFilter.value || undefined)
    let list = data.data ?? []
    if (typeFilter.value) {
      list = list.filter((a) => a.type === typeFilter.value)
    }
    activities.value = list
  } finally {
    loading.value = false
  }
}

async function handlePublish(activity: Activity) {
  await ElMessageBox.confirm(`确定发布活动「${activity.name}」？`, '发布确认')
  await publishActivity(activity.activityId)
  ElMessage.success('发布成功')
  fetchActivities()
}

async function handleDelete(activity: Activity) {
  await ElMessageBox.confirm(`确定删除活动「${activity.name}」？删除后不可恢复。`, '删除确认', { type: 'warning' })
  await deleteActivity(activity.activityId)
  ElMessage.success('删除成功')
  fetchActivities()
}

function goCreate() {
  router.push('/activity/create')
}

function goDetail(id: number) {
  router.push(`/activity/${id}`)
}

onMounted(fetchActivities)
</script>

<template>
  <div class="activity-list">
    <div class="list-header">
      <div class="filters">
        <el-select v-model="statusFilter" placeholder="状态筛选" clearable @change="fetchActivities">
          <el-option v-for="opt in statusOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
        </el-select>
        <el-select v-model="typeFilter" placeholder="类型筛选" clearable @change="fetchActivities" style="margin-left: 12px;">
          <el-option v-for="opt in typeOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
        </el-select>
      </div>
      <el-button type="primary" :icon="Plus" @click="goCreate">创建活动</el-button>
    </div>

    <el-table :data="activities" v-loading="loading" stripe style="width: 100%;">
      <el-table-column prop="activityId" label="ID" width="80" />
      <el-table-column prop="name" label="活动名称" min-width="180" />
      <el-table-column label="类型" width="100">
        <template #default="{ row }">
          {{ formatActivityType(row.type as ActivityType) }}
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <StatusTag :status="row.status" />
        </template>
      </el-table-column>
      <el-table-column label="开始时间" width="180">
        <template #default="{ row }">{{ formatDateTime(row.startTime) }}</template>
      </el-table-column>
      <el-table-column label="结束时间" width="180">
        <template #default="{ row }">{{ formatDateTime(row.endTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="250" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="goDetail(row.activityId)">详情</el-button>
          <el-button
            v-if="row.status === 'DRAFT'"
            link
            type="success"
            @click="handlePublish(row)"
          >
            发布
          </el-button>
          <el-button
            link
            type="danger"
            @click="handleDelete(row)"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<style scoped>
.activity-list {
  background: #fff;
  padding: 20px;
  border-radius: 4px;
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.filters {
  display: flex;
  align-items: center;
}
</style>
