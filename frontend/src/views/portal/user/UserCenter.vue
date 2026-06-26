<script setup lang="ts">
/**
 * 修行洞府 —— 个人中心（移动端）。
 *
 * 展示修士信息、灵石/气运余额、退出登录。
 */
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast, showFailToast, showConfirmDialog } from 'vant'
import { logout } from '@/api/auth'
import type { UserInfo } from '@/types'

const router = useRouter()

// ==================== 状态 ====================

const user = ref<UserInfo | null>(null)
const loading = ref(true)

// 从 localStorage 读取本地缓存的用户信息（登录时写入）
onMounted(() => {
  const cached = localStorage.getItem('user_info')
  if (cached) {
    try {
      user.value = JSON.parse(cached)
    } catch {}
  }
  loading.value = false
})

// ==================== 退出登录 ====================

async function doLogout() {
  try {
    await showConfirmDialog({
      title: '暂离仙途',
      message: '确定要退出登录吗？令牌将销毁，需重新入仙门。',
      confirmButtonText: '退出',
      cancelButtonText: '再留片刻',
      confirmButtonColor: '#C22A2A',
    })
  } catch {
    return // 取消
  }

  try {
    await logout()
  } catch {
    // 即使后端调用失败，也清除本地状态
  }

  localStorage.removeItem('token')
  localStorage.removeItem('xian_token')
  localStorage.removeItem('user_info')
  localStorage.removeItem('user_role')

  showToast('仙途暂歇，后会有期')
  setTimeout(() => router.push('/portal/clubs'), 500)
}

function goBack() {
  router.push('/portal/clubs')
}
</script>

<template>
  <div class="min-h-screen bg-yunbai-300 pb-8">
    <!-- ============ 顶部修士卡片 ============ -->
    <header class="relative bg-gradient-to-b from-daiqing to-daiqing-700 pt-10 pb-6 px-4 overflow-hidden">
      <div class="absolute top-4 right-6 w-24 h-24 rounded-full bg-liujin/10 blur-2xl" />
      <div class="absolute bottom-2 left-8 w-32 h-32 rounded-full bg-white/5 blur-3xl" />

      <button class="relative z-10 mb-4 text-yunbai-400/70 hover:text-yunbai-300 text-sm font-body" @click="goBack">
        ← 返回宗门大厅
      </button>

      <div v-if="loading" class="relative z-10 text-center py-8">
        <span class="text-yunbai-400/60 animate-pulse">灵气运转中……</span>
      </div>

      <div v-else-if="user" class="relative z-10 flex flex-col items-center text-center">
        <!-- 头像 -->
        <div class="w-20 h-20 rounded-full border-3 border-liujin/60 shadow-gold bg-white overflow-hidden">
          <img v-if="user.avatar" :src="user.avatar" alt="头像" class="w-full h-full object-cover" />
          <span v-else class="flex items-center justify-center w-full h-full text-2xl font-title text-daiqing">
            修
          </span>
        </div>

        <h1 class="mt-3 text-xl font-title text-yunbai-300 tracking-wider">
          {{ user.realName || user.nickname || '未名修士' }}
        </h1>
        <p v-if="user.studentId" class="mt-1 text-xs text-yunbai-400/60 font-body">
          学号 {{ user.studentId }}
        </p>
        <p v-else class="mt-1 text-xs text-zhusha/70 font-body">未绑定学号 · 散修</p>

        <!-- 灵石 / 气运 -->
        <div class="mt-4 flex gap-4">
          <div class="px-4 py-2 rounded-full bg-white/10 backdrop-blur text-center">
            <span class="text-lg">💎</span>
            <span class="ml-1 text-sm text-liujin font-title tracking-wider">
              {{ user.spiritStone ?? 0 }} 灵石
            </span>
          </div>
          <div class="px-4 py-2 rounded-full bg-white/10 backdrop-blur text-center">
            <span class="text-lg">✨</span>
            <span class="ml-1 text-sm text-liujin font-title tracking-wider">
              {{ user.fortune ?? 0 }} 气运
            </span>
          </div>
        </div>
      </div>
    </header>

    <!-- ============ 退出按钮 ============ -->
    <section class="max-w-lg mx-auto mt-8 px-4">
      <div class="bg-white rounded-guoxue shadow-ink p-4">
        <button
          class="w-full py-3 rounded-full text-zhusha border border-zhusha/30 font-title tracking-wider hover:bg-zhusha/5 transition text-sm"
          @click="doLogout"
        >
          退出登录 · 暂离仙途
        </button>
        <p class="mt-2 text-center text-[11px] text-mohei-300 font-body">
          退出后令牌将销毁，需重新通过微信登录入仙门
        </p>
      </div>
    </section>
  </div>
</template>
