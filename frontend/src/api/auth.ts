/**
 * 认证 API —— 接引令。
 */
import request from '@/utils/request'

/** 微信登录 */
export function wxLogin(code: string): Promise<{
  token: string; userId: number; nickname: string; avatar: string
  studentId: string | null; realName: string | null
}> {
  return request.post('/auth/wx-login', { code }) as Promise<any>
}

/** 学号实名绑定 */
export function bindStudent(data: { studentId: string; realName: string }): Promise<null> {
  return request.post('/auth/bind', data) as Promise<null>
}

/** 退出登录（销毁令牌） */
export function logout(): Promise<null> {
  return request.post('/auth/logout') as Promise<null>
}
