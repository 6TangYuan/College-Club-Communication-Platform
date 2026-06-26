<script setup lang="ts">
/**
 * 灵台显令 —— 展示签到二维码（PC/平板端，供宗主/长老投屏）。
 *
 * 组织者打开此页面，弟子用手机扫描二维码即可签到。
 * 二维码内容为 JSON：{"activityId": X, "salt": "xxx"}
 */
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showFailToast, showToast } from 'vant'
import { fetchActivityDetail } from '@/api/activity'
import type { Activity } from '@/types'

const route = useRoute()
const router = useRouter()

// ==================== 状态 ====================
const activity = ref<Activity | null>(null)
const loading = ref(true)

// 二维码数据（前端扫码后跳转的链接）
const qrData = computed(() => {
  if (!activity.value) return ''
  return JSON.stringify({
    activityId: activity.value.id,
    salt: activity.value.qrCodeSalt,
  })
})

// 签到页链接（带参数，移动端扫码打开后直接调签到接口）
const checkInUrl = computed(() => {
  if (!activity.value) return ''
  const base = window.location.origin
  return `${base}/portal/check-in?activityId=${activity.value.id}&salt=${activity.value.qrCodeSalt}`
})

// ==================== 加载 ====================
onMounted(async () => {
  const id = Number(route.params.id)
  if (!id) {
    showFailToast('历练 ID 有误')
    router.push('/portal/clubs')
    return
  }
  try {
    activity.value = await fetchActivityDetail(id)
  } catch {
    showFailToast('历练信息获取失败')
  } finally {
    loading.value = false
  }
})

function goBack() {
  router.back()
}

function copyQrData() {
  navigator.clipboard.writeText(qrData.value).then(() => {
    showToast('签到令已复制')
  })
}

function copyCheckInUrl() {
  navigator.clipboard.writeText(checkInUrl.value).then(() => {
    showToast('签到链接已复制，可发送给弟子')
  })
}

// ==================== 格式化 ====================
function fmtTime(iso: string): string {
  const d = new Date(iso)
  return `${d.getMonth() + 1}月${d.getDate()}日 ${d.getHours().toString().padStart(2, '0')}:${d.getMinutes().toString().padStart(2, '0')}`
}
</script>

<template>
  <div class="min-h-screen bg-yunbai-300 flex items-center justify-center px-4 py-8">
    <div v-if="loading" class="text-center">
      <span class="text-daiqing font-title text-lg animate-pulse">灵气运转中……</span>
    </div>

    <div v-else-if="activity" class="w-full max-w-md">
      <!-- 顶部标题 -->
      <div class="text-center mb-6">
        <h1 class="text-2xl font-title text-daiqing tracking-wider">灵 台 显 令</h1>
        <p class="mt-1 text-sm text-mohei-400 font-body">弟子扫码即可签到</p>
      </div>

      <!-- 活动信息卡片 -->
      <div class="bg-white rounded-guoxue shadow-gold p-6 border-2 border-liujin/30">
        <h2 class="text-lg font-bold text-mohei font-title">{{ activity.title }}</h2>
        <div class="mt-3 space-y-1 text-xs text-mohei-400 font-body">
          <p>🕒 {{ fmtTime(activity.startTime) }} — {{ fmtTime(activity.endTime) }}</p>
          <p>📍 {{ activity.location }}</p>
          <p v-if="activity.spiritStone > 0">💎 签到奖励 +{{ activity.spiritStone }} 灵石</p>
          <p v-if="activity.fortuneReward > 0">✨ 签到奖励 +{{ activity.fortuneReward }} 气运</p>
        </div>

        <!-- 二维码占位区 -->
        <div class="mt-6 bg-yunbai-200 rounded-guoxue p-8 text-center border-2 border-dashed border-daiqing-200">
          <p class="text-5xl mb-2">📱</p>
          <p class="text-xs text-mohei-400 font-body mb-4">
            请将此二维码投屏给弟子扫描
          </p>
          <!-- 核心数据（用于生成二维码） -->
          <div class="bg-white rounded p-3 text-left">
            <p class="text-[10px] text-mohei-300 font-mono break-all leading-relaxed">
              {{ qrData }}
            </p>
          </div>
        </div>

        <!-- 操作按钮 -->
        <div class="mt-4 space-y-2">
          <button
            class="w-full py-2.5 rounded-full bg-gradient-to-r from-daiqing to-daiqing-600 text-white text-sm font-title tracking-wider shadow-md hover:shadow-lg transition"
            @click="copyCheckInUrl"
          >
            📋 复制签到链接（可发送到群聊）
          </button>
          <button
            class="w-full py-2.5 rounded-full border border-daiqing-300 text-daiqing text-sm font-title tracking-wider hover:bg-daiqing-50 transition"
            @click="copyQrData"
          >
            📋 复制签到令（纯数据）
          </button>
        </div>

        <p class="mt-3 text-[10px] text-mohei-300 text-center font-body">
          提示：安装 qrcode 包后可在此处渲染可视化二维码
        </p>
      </div>

      <button
        class="mt-6 w-full py-2 text-sm text-mohei-400 font-body"
        @click="goBack"
      >
        ← 返回
      </button>
    </div>
  </div>
</template>
