import request from './request'
import type { Result } from '@/types/api'
import type { LotteryRequest, LotteryResult } from '@/types/lottery'

export function drawLottery(data: LotteryRequest) {
  return request.post<Result<LotteryResult>>('/lottery', data)
}
