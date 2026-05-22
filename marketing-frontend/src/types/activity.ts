export type ActivityType = 'LOTTERY' | 'PROMOTION' | 'CHECK_IN' | 'INTERACTIVE'

export type ActivityStatus = 'DRAFT' | 'PUBLISHED' | 'ACTIVE' | 'ENDED' | 'CANCELLED'

export interface Activity {
  activityId: number
  name: string
  type: ActivityType
  status: ActivityStatus
  startTime: string
  endTime: string
  createTime?: string
  updateTime?: string
}

export interface ActivityCreateDTO {
  name: string
  type: ActivityType
  startTime: string
  endTime: string
}

export const ActivityTypeMap: Record<ActivityType, string> = {
  LOTTERY: '抽奖',
  PROMOTION: '促销',
  CHECK_IN: '签到',
  INTERACTIVE: '互动',
}

export const ActivityStatusMap: Record<ActivityStatus, string> = {
  DRAFT: '草稿',
  PUBLISHED: '已发布',
  ACTIVE: '进行中',
  ENDED: '已结束',
  CANCELLED: '已取消',
}
