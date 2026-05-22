import request from './request'
import type { Result } from '@/types/api'

export interface AIConfigResponse {
  config: string
}

export function generateConfig(userInput: string) {
  return request.post<Result<AIConfigResponse>>('/ai/generate-config', { userInput })
}
