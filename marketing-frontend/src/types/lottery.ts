export interface LotteryRequest {
  userId: number
  activityId: number
}

export interface LotteryResult {
  win: boolean
  prizeName?: string
  prizeType?: string
  message?: string
}
