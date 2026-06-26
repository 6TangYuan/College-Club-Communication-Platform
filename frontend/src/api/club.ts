/**
 * 宗门 API —— 万宗令。
 *
 * 封装所有与宗门相关的后端接口调用。
 */
import request from '@/utils/request'
import type { Club, PageResult, ClubUpdateForm } from '@/types'

/** 宗门分页列表查询 */
export function fetchClubList(params: {
  page: number
  size: number
  keyword?: string
  tags?: string
}): Promise<PageResult<Club>> {
  return request.get('/clubs', { params }) as Promise<PageResult<Club>>
}

/** 宗门详情 */
export function fetchClubDetail(id: number): Promise<Club> {
  return request.get(`/clubs/${id}`) as Promise<Club>
}

/** 更新宗门信息（需宗主权限） */
export function updateClub(id: number, data: ClubUpdateForm): Promise<null> {
  return request.put(`/clubs/${id}`, data) as Promise<null>
}
