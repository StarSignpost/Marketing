<script setup lang="ts">
import { formatActivityStatus, statusTagType } from '@/utils/format'
import type { ActivityStatus } from '@/types/activity'

defineProps<{
  status: ActivityStatus
}>()
</script>

<template>
  <el-tag :type="statusTagType(status) as any" size="small">
    {{ formatActivityStatus(status) }}
  </el-tag>
</template>
