import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { Activity } from '@/types/activity'
import { listActivity } from '@/api/activity'

export const useActivityStore = defineStore('activity', () => {
  const activities = ref<Activity[]>([])
  const loading = ref(false)

  async function fetchActivities(status?: string) {
    loading.value = true
    try {
      const { data } = await listActivity(status)
      activities.value = data.data
    } finally {
      loading.value = false
    }
  }

  return { activities, loading, fetchActivities }
})
