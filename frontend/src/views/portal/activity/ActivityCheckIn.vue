<script setup lang="ts">
/**
 * 灵台鉴令 —— 扫码签到页（移动端）。
 *
 * 弟子扫描宗主展示的二维码后跳转至此，也可手动输入签到令。
 * 校验防伪盐 → 调用签到接口 → 展示结果。
 */
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast, showFailToast, showLoadingToast, closeToast } from 'vant'
import { checkIn } from '@/api/activity'
import type { CheckInForm } from '@/types'

const route = useRoute()
const router = useRouter()

// ==================== 状态 ====================

const submitting = ref(false)
const result = ref<'success' | 'fail' | null>(null)
const errorMsg = ref('')

// 签到令（从 URL query 或手动输入）
const form = ref<CheckInForm>({
  activityId: Number(route.query.activityId) || 0,
  salt: (route.query.salt as string) || '',
})

const manualMode = ref(false)

// ==================== 逻辑 ====================

onMounted(() => {
  // 如果 URL 带了完整参数（扫码进入），自动签到
  if (form.value.activityId > 0 && form.value.salt) {
    doCheckIn()
  } else {
    manualMode.value = true
  }
})

async function doCheckIn() {
  if (form.value.activityId <= 0 || !form.value.salt.trim()) {
    showToast('签到令残缺——请扫描正确的二维码')
    return
  }

  submitting.value = true
  showLoadingToast({ message: '道缘验证中……', forbidClick: true, duration: 0 })

  try {
    await checkIn(form.value.activityId, {
      activityId: form.value.activityId,
      salt: form.value.salt.trim(),
    })
    result.value = 'success'
  } catch (e: any) {
    result.value = 'fail'
    errorMsg.value = e?.message || '签到失败，天道紊乱'
  } finally {
    submitting.value = false
    closeToast()
  }
}

function goBack() {
  router.push('/portal/clubs')
}
</script>

<template>
  <div class="min-h-screen bg-yunbai-300 flex items-center justify-center px-4">
    <!-- ============ 签到结果：成功 ============ -->
    <div v-if="result === 'success'" class="w-full max-w-sm text-center">
      <div class="bg-white rounded-guoxue shadow-gold p-10">
        <div class="text-6xl mb-4">✨</div>
        <h1 class="text-2xl font-title text-daiqing tracking-wider">道缘已留</h1>
        <p class="mt-2 text-sm text-mohei-400 font-body">签到成功！灵石与气运已入你囊中</p>
        <button
          class="mt-8 w-full py-3 rounded-full bg-gradient-to-r from-daiqing to-daiqing-600 text-white font-title tracking-wider shadow-md hover:shadow-lg transition"
          @click="goBack"
        >
          返回宗门大厅
        </button>
      </div>
    </div>

    <!-- ============ 签到结果：失败 ============ -->
    <div v-else-if="result === 'fail'" class="w-full max-w-sm text-center">
      <div class="bg-white rounded-guoxue shadow-ink p-10 border border-zhusha/30">
        <div class="text-6xl mb-4">⚠️</div>
        <h1 class="text-xl font-title text-zhusha tracking-wider">签到未成</h1>
        <p class="mt-2 text-sm text-mohei-400 font-body">{{ errorMsg }}</p>
        <button
          class="mt-8 w-full py-3 rounded-full bg-zhusha text-white font-title tracking-wider shadow-md hover:shadow-lg transition"
          @click="goBack"
        >
          返回宗门大厅
        </button>
      </div>
    </div>

    <!-- ============ 手动输入 / 扫码中 ============ -->
    <div v-else class="w-full max-w-sm">
      <div class="bg-white rounded-guoxue shadow-ink p-6">
        <h1 class="text-xl font-title text-daiqing tracking-wider text-center">灵 台 鉴 令</h1>
        <p class="mt-1 text-xs text-mohei-400 text-center font-body">
          {{ manualMode ? '请输入签到令' : '正在校验道缘……' }}
        </p>

        <!-- 手动输入表单 -->
        <div class="mt-6 space-y-4">
          <div>
            <label class="block text-xs text-mohei-400 font-body mb-1">历练 ID</label>
            <input
              v-model.number="form.activityId"
              type="number"
              placeholder="如：15"
              class="w-full px-4 py-3 rounded-guoxue border border-yunbai-400/50 text-sm text-mohei bg-yunbai-200/50 outline-none focus:border-daiqing-300 transition"
            />
          </div>
          <div>
            <label class="block text-xs text-mohei-400 font-body mb-1">防伪盐值</label>
            <input
              v-model="form.salt"
              type="text"
              placeholder="二维码中解析出的盐值"
              class="w-full px-4 py-3 rounded-guoxue border border-yunbai-400/50 text-sm text-mohei bg-yunbai-200/50 outline-none focus:border-daiqing-300 transition"
            />
          </div>

          <button
            :disabled="submitting"
            class="w-full py-3 rounded-full bg-gradient-to-r from-daiqing to-daiqing-600 text-white font-title tracking-wider shadow-md hover:shadow-lg transition disabled:opacity-50"
            @click="doCheckIn"
          >
            <span v-if="submitting">灵气运转中……</span>
            <span v-else>验证道缘</span>
          </button>

          <button
            class="w-full py-2 text-xs text-mohei-400 font-body"
            @click="goBack"
          >
            返回宗门大厅
          </button>
        </div>
      </div>
    </div>
  </div>
</template>
