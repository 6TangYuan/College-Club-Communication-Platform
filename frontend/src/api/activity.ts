/**
 * 历练 API —— 布道令。
 *
 * 封装所有与历练活动相关的后端接口调用。
 */
import request from '@/utils/request'
import type { Activity, PageResult, ActivityPublishForm } from '@/types'

/** 近期历练列表 */
export function fetchActivityList(params: {
  clubId?: number
  page: number
  size: number
}): Promise<PageResult<Activity>> {
  return request.get('/activities', { params }) as Promise<PageResult<Activity>>
}

/** 历练详情 */
export function fetchActivityDetail(id: number): Promise<Activity> {
  return request.get(`/activities/${id}`) as Promise<Activity>
}

/** 发布历练（需宗主/长老权限） */
export function publishActivity(data: ActivityPublishForm): Promise<null> {
  return request.post('/activities', data) as Promise<null>
}

/** 扫码签到 */
export function checkIn(activityId: number, data: { activityId: number; salt: string }): Promise<null> {
  return request.post(`/activities/${activityId}/check-in`, data) as Promise<null>
}
