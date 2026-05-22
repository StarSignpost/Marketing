export type PrizeType = 'PHYSICAL' | 'COUPON' | 'RED_PACKET' | 'POINTS' | 'VIRTUAL'

export interface Prize {
  id: number
  activityId: number
  name: string
  type: PrizeType
  totalStock: number
  availableStock: number
  probability: number
  value: number
}

export const PrizeTypeMap: Record<PrizeType, string> = {
  PHYSICAL: '实物',
  COUPON: '优惠券',
  RED_PACKET: '红包',
  POINTS: '积分',
  VIRTUAL: '虚拟物品',
}
