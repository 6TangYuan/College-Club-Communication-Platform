// ============================================================
//  修仙社团 · 类型宝典（全局 TypeScript 类型定义）
// ============================================================

/** 宗门实体 */
export interface Club {
  id: number
  officialName: string    // 官方社团名
  clubName: string        // 宗门名（修仙别名）
  logo: string            // Logo URL
  slogan: string          // 标语
  description: string     // 多媒体介绍
  tags: string            // 标签（逗号分隔）
  ownerId: number         // 宗主 ID
  fortune: number         // 气运值
  status: number          // 0-开山纳新 1-封山修养
  createdAt: string
  updatedAt: string
  /** 扩展字段：宗主昵称/头像（前端 JOIN 展示用） */
  ownerNickname?: string
  ownerAvatar?: string
}

/** 宗门成员 */
export interface ClubMember {
  id: number
  clubId: number
  userId: number
  role: 'ZONGZHU' | 'ZHANGLAO' | 'DIZI'
  joinedAt: string
  createdAt: string
  updatedAt: string
}

/** 历练活动实体 */
export interface Activity {
  id: number
  clubId: number
  title: string
  description: string
  startTime: string
  endTime: string
  location: string
  qrCodeSalt: string
  spiritStone: number
  fortuneReward: number
  status: number          // 0-蓄势待发 1-进行中 2-已结束 3-已取消
  createdAt: string
  updatedAt: string
}

/** 分页结果 */
export interface PageResult<T> {
  records: T[]
  total: number
  pages: number
  current: number
  size: number
}

/** 宗门更新表单 */
export interface ClubUpdateForm {
  slogan?: string
  description?: string
  tags?: string
}

/** 历练发布表单 */
export interface ActivityPublishForm {
  clubId: number
  title: string
  description?: string
  startTime: string
  endTime: string
  location: string
  spiritStone?: number
  fortuneReward?: number
}

/** 签到请求 */
export interface CheckInForm {
  activityId: number
  salt: string
}

/** 修士个人信息 */
export interface UserInfo {
  id: number
  openId: string
  nickname: string
  avatar: string
  studentId: string | null
  realName: string | null
  spiritStone: number
  fortune: number
  createdAt: string
}

/** 预设标签（前端快捷筛选用） */
export const PRESET_TAGS = [
  '零基础友好',
  '每周无压力',
  '修心不修肝',
  '竞赛',
  '学术',
  '文艺',
  '体育',
  '志愿服务',
] as const
