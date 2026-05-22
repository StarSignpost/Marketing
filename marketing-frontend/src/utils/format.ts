import { ActivityStatusMap, ActivityTypeMap, type ActivityStatus, type ActivityType } from '@/types/activity'

export function formatDateTime(dateStr: string): string {
  if (!dateStr) return '-'
  const d = new Date(dateStr)
  return d.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  })
}

export function formatActivityType(type: ActivityType): string {
  return ActivityTypeMap[type] ?? type
}

export function formatActivityStatus(status: ActivityStatus): string {
  return ActivityStatusMap[status] ?? status
}

export function statusTagType(status: ActivityStatus): string {
  const map: Record<ActivityStatus, string> = {
    DRAFT: 'info',
    PUBLISHED: 'warning',
    ACTIVE: 'success',
    ENDED: 'danger',
    CANCELLED: 'info',
  }
  return map[status] ?? 'info'
}
