import request from './request'
import type { Result } from '@/types/api'
import type { Activity, ActivityCreateDTO } from '@/types/activity'

export function createActivity(data: ActivityCreateDTO) {
  return request.post<Result<Activity>>('/activity', data)
}

export function getActivity(id: number) {
  return request.get<Result<Activity>>(`/activity/${id}`)
}

export function listActivity(status?: string) {
  return request.get<Result<Activity[]>>('/activity/list', { params: { status } })
}

export function publishActivity(id: number) {
  return request.post<Result<void>>(`/activity/${id}/publish`)
}

export function deleteActivity(id: number) {
  return request.delete<Result<void>>(`/activity/${id}`)
}
