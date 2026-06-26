<script setup lang="ts">
/**
 * 宗门详情 —— 山门探微。
 *
 * 展示宗门徽章、宗旨、气运排行、发展时间轴以及近期历练。
 */
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showFailToast, showToast } from 'vant'
import { fetchClubDetail } from '@/api/club'
import { fetchActivityList } from '@/api/activity'
import type { Club, Activity } from '@/types'

const route = useRoute()
const router = useRouter()

// ==================== 状态 ====================

const clubId = computed(() => Number(route.params.id))
const club = ref<Club | null>(null)
const activities = ref<Activity[]>([])
const loading = ref(true)

// ==================== 模拟发展纪事（可后续接入后端接口） ====================

interface Milestone {
  date: string
  title: string
  description: string
  icon: string
}

const milestones = ref<Milestone[]>([
  { date: '辛丑年·秋', title: '开宗立派', description: '宗门正式创立，广纳门徒', icon: '🏔️' },
  { date: '壬寅年·春', title: '首次纳新', description: '百团大战中招揽首席弟子', icon: '🌸' },
  { date: '癸卯年·夏', title: '首场历练', description: '成功举办第一次宗门历练活动', icon: '⚔️' },
  { date: '甲辰年·秋', title: '名动四方', description: '荣获校级五星社团称号', icon: '🌟' },
])

// ==================== 加载数据 ====================

async function loadData() {
  loading.value = true
  try {
    const [clubData, activityData] = await Promise.all([
      fetchClubDetail(clubId.value),
      fetchActivityList({ clubId: clubId.value, page: 1, size: 5 }),
    ])
    club.value = clubData
    activities.value = activityData.records
  } catch {
    showFailToast('宗门详情获取失败')
  } finally {
    loading.value = false
  }
}

// ==================== 导航 ====================

function goPublish() {
  router.push(`/clubs/${clubId.value}/publish`)
}

function goQrCode(activityId: number) {
  router.push(`/portal/activities/${activityId}/qrcode`)
}

function goUserCenter() {
  router.push('/portal/user')
}

function goBack() {
  router.push('/clubs')
}

// ==================== 工具函数 ====================

/** 格式化时间（ISO → 可读） */
function fmtTime(iso: string): string {
  const d = new Date(iso)
  return `${d.getMonth() + 1}月${d.getDate()}日 ${d.getHours().toString().padStart(2, '0')}:${d.getMinutes().toString().padStart(2, '0')}`
}

/** 历练状态映射 */
function statusLabel(status: number): string {
  const map: Record<number, string> = { 0: '蓄势待发', 1: '进行中', 2: '已结束', 3: '已取消' }
  return map[status] ?? '未知'
}

function statusClass(status: number): string {
  const map: Record<number, string> = {
    0: 'bg-daiqing-100 text-daiqing',
    1: 'bg-green-100 text-green-700',
    2: 'bg-yunbai-400 text-mohei-400',
    3: 'bg-zhusha-100 text-zhusha',
  }
  return map[status] ?? 'bg-yunbai-400 text-mohei-400'
}

onMounted(() => loadData())
</script>

<template>
  <div class="min-h-screen bg-yunbai-300 pb-8">
    <!-- ============================================ -->
    <!--  加载态                                       -->
    <!-- ============================================ -->
    <div v-if="loading" class="flex justify-center items-center h-screen">
      <span class="text-daiqing font-title text-lg animate-pulse">灵气运转中……</span>
    </div>

    <template v-else-if="club">
      <!-- ============================================ -->
      <!--  英雄区：徽章 + 宗门名 + 标语 + 气运              -->
      <!-- ============================================ -->
      <section class="relative bg-gradient-to-b from-daiqing to-daiqing-700 pt-8 pb-12 px-4 overflow-hidden">
        <!-- 背景云纹装饰 -->
        <div class="absolute top-4 left-10 w-32 h-32 rounded-full bg-white/5 blur-3xl" />
        <div class="absolute bottom-4 right-6 w-48 h-48 rounded-full bg-liujin/8 blur-3xl" />

        <!-- 返回按钮 -->
        <div class="relative z-10 flex justify-between items-center">
          <button
            class="mb-4 text-yunbai-400/70 hover:text-yunbai-300 text-sm font-body flex items-center gap-1"
            @click="goBack"
          >
            ← 返回宗门大厅
          </button>
          <button
            class="mb-4 text-yunbai-400/70 hover:text-liujin text-sm font-body"
            @click="goUserCenter"
          >
            修行洞府 →
          </button>
        </div>

        <!-- 徽章 + 名号 -->
        <div class="relative z-10 flex flex-col items-center text-center">
          <div
            class="w-24 h-24 rounded-full border-4 border-liujin/60 shadow-gold bg-white overflow-hidden"
          >
            <img
              v-if="club.logo"
              :src="club.logo"
              :alt="club.clubName"
              class="w-full h-full object-cover"
            />
            <span
              v-else
              class="flex items-center justify-center w-full h-full text-3xl font-title text-daiqing"
            >
              {{ club.clubName.charAt(0) }}
            </span>
          </div>

          <h1 class="mt-4 text-2xl font-title text-yunbai-300 tracking-widest drop-shadow-lg">
            {{ club.clubName }}
          </h1>
          <p class="mt-1 text-sm text-yunbai-400/60 font-body">{{ club.officialName }}</p>

          <!-- 标语 -->
          <p
            v-if="club.slogan"
            class="mt-4 px-6 py-2 bg-white/10 backdrop-blur rounded-full text-sm text-liujin font-title italic"
          >
            「{{ club.slogan }}」
          </p>

          <!-- 气运 + 标签 -->
          <div class="mt-4 flex flex-wrap items-center gap-3 justify-center">
            <div class="flex items-center gap-1.5 px-3 py-1 bg-liujin/20 rounded-full">
              <span class="text-base">✨</span>
              <span class="text-sm text-liujin font-title tracking-wider">
                气运 {{ club.fortune }}
              </span>
            </div>
            <span
              v-for="tag in club.tags?.split(',') ?? []"
              :key="tag"
              class="px-3 py-1 rounded-full text-xs text-yunbai-300 bg-white/10 border border-white/15 font-body"
            >
              {{ tag.trim() }}
            </span>
          </div>
        </div>
      </section>

      <!-- ============================================ -->
      <!--  宗门介绍                                     -->
      <!-- ============================================ -->
      <section v-if="club.description" class="max-w-3xl mx-auto mt-6 px-4">
        <div
          class="bg-white rounded-guoxue shadow-ink p-5 text-mohei-600 text-sm font-body leading-relaxed"
          v-html="club.description"
        />
      </section>

      <!-- ============================================ -->
      <!--  垂直时间轴（发展历程）                            -->
      <!-- ============================================ -->
      <section class="max-w-3xl mx-auto mt-8 px-4">
        <h2 class="text-lg font-title text-daiqing tracking-wider flex items-center gap-2 mb-6">
          <span class="text-xl">📜</span> 宗门纪事
        </h2>

        <!-- 时间轴容器 -->
        <div class="relative pl-8">
          <!-- 中轴线 -->
          <div class="absolute left-[11px] top-2 bottom-2 w-0.5 bg-gradient-to-b from-daiqing-300 via-liujin to-daiqing-100" />

          <!-- 里程碑节点 -->
          <div
            v-for="(m, idx) in milestones"
            :key="idx"
            class="relative mb-8 last:mb-0"
          >
            <!-- 节点圆点 -->
            <div
              class="absolute -left-[29px] top-1 w-5 h-5 rounded-full border-2 flex items-center justify-center text-[10px]"
              :class="idx === 0
                ? 'bg-liujin border-liujin text-white shadow-gold'
                : 'bg-white border-daiqing-300 text-daiqing-400'"
            >
              {{ m.icon }}
            </div>

            <!-- 节点内容 -->
            <div class="bg-white rounded-guoxue shadow-ink p-4 hover:shadow-card-hover transition-shadow">
              <div class="flex items-center gap-2">
                <span class="text-xs text-mohei-400 font-body bg-yunbai-200 px-2 py-0.5 rounded">
                  {{ m.date }}
                </span>
                <h3 class="text-sm font-bold text-daiqing font-title">{{ m.title }}</h3>
              </div>
              <p class="mt-2 text-xs text-mohei-500 font-body leading-relaxed">
                {{ m.description }}
              </p>
            </div>
          </div>
        </div>
      </section>

      <!-- ============================================ -->
      <!--  近期历练                                     -->
      <!-- ============================================ -->
      <section class="max-w-3xl mx-auto mt-8 px-4">
        <div class="flex items-center justify-between mb-6">
          <h2 class="text-lg font-title text-daiqing tracking-wider flex items-center gap-2">
            <span class="text-xl">⚔️</span> 近期历练
          </h2>
          <button
            class="px-4 py-1.5 rounded-full bg-gradient-to-r from-zhusha to-zhusha-400 text-white text-xs font-title tracking-wider shadow-md hover:shadow-lg transition"
            @click="goPublish"
          >
            发布历练
          </button>
        </div>

        <!-- 历练卡片列表 -->
        <div v-if="activities.length > 0" class="space-y-3">
          <div
            v-for="act in activities"
            :key="act.id"
            class="bg-white rounded-guoxue shadow-ink p-4 hover:shadow-card-hover transition-shadow border-l-4"
            :class="act.status === 1 ? 'border-green-400' : 'border-daiqing-300'"
          >
            <div class="flex items-start justify-between gap-2">
              <div class="flex-1 min-w-0">
                <h3 class="text-sm font-bold text-mohei font-title truncate">{{ act.title }}</h3>
                <p
                  v-if="act.description"
                  class="mt-1 text-xs text-mohei-400 font-body line-clamp-2"
                >
                  {{ act.description }}
                </p>
              </div>
              <span
                class="flex-shrink-0 px-2 py-0.5 rounded text-[11px] font-body"
                :class="statusClass(act.status)"
              >
                {{ statusLabel(act.status) }}
              </span>
            </div>

            <!-- 时间/地点/奖励 -->
            <div class="mt-3 flex flex-wrap items-center gap-x-4 gap-y-1 text-[11px] text-mohei-400 font-body">
              <span>🕒 {{ fmtTime(act.startTime) }} — {{ fmtTime(act.endTime) }}</span>
              <span>📍 {{ act.location }}</span>
              <span v-if="act.spiritStone > 0" class="text-liujin font-title">
                💎 +{{ act.spiritStone }}
              </span>
              <span v-if="act.fortuneReward > 0" class="text-liujin font-title">
                ✨ +{{ act.fortuneReward }}
              </span>
              <!-- 签到二维码按钮（仅进行中活动显示） -->
              <button
                v-if="act.status === 1"
                class="ml-auto px-3 py-1 rounded-full text-[11px] font-title tracking-wider bg-liujin/20 text-liujin hover:bg-liujin/40 transition"
                @click.stop="goQrCode(act.id)"
              >
                📱 签到码
              </button>
            </div>
          </div>
        </div>

        <!-- 空态 -->
        <div v-else class="bg-white rounded-guoxue shadow-ink p-8 text-center">
          <span class="text-3xl">🍃</span>
          <p class="mt-2 text-sm text-mohei-400 font-body">暂无历练活动</p>
          <p class="text-xs text-mohei-300 mt-1">宗主或长老可发布历练，广纳门徒参与</p>
        </div>
      </section>
    </template>
  </div>
</template>
