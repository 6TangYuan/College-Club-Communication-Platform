<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { wxLogin, bindStudent } from '@/api/auth'

const router = useRouter()

// 表单响应式数据
const studentId = ref('')
const realName = ref('')
const isSubmitting = ref(false)
const errorMsg = ref('')

const handleBind = async () => {
  if (!studentId.value || !realName.value) {
    errorMsg.value = '仙籍要素不全，请输入完整信息'
    return
  }

  isSubmitting.value = true
  errorMsg.value = ''

  try {
    // ====== Step 1：微信模拟登录，获取 JWT 令牌 ======
    // 实际微信环境中，此处应传入微信网页授权返回的 code
    const mockCode = 'mock_code_' + Date.now()
    const loginResult = await wxLogin(mockCode)

    // 存储令牌（两个 key 都要存）：
    //   - 'token'         → request.ts 拦截器自动读取，注入 Authorization header
    //   - 'xian_token'    → router 路由守卫读取，判断登录状态
    localStorage.setItem('token', loginResult.token)
    localStorage.setItem('xian_token', loginResult.token)

    // ====== Step 2：学号实名绑定 ======
    // bindStudent 内部使用 request 实例，拦截器会自动携带 Authorization: Bearer <token>
    await bindStudent({
      studentId: studentId.value,
      realName: realName.value,
    })

    // 绑定成功 → 跳转宗门大厅
    setTimeout(() => {
      router.push({ name: 'ClubList' })
    }, 1000)
  } catch (error: any) {
    if (error.message) {
      errorMsg.value = error.message
    } else {
      errorMsg.value = '灵网波动较大，无法感知山门服务器'
    }
  } finally {
    isSubmitting.value = false
  }
}
</script>

<template>
  <div class="bind-container flex items-center justify-center min-h-screen p-4">
    <div class="immortal-card w-full max-w-md p-8 relative overflow-hidden">
      <!-- 装饰用符箓标签 -->
      <div class="absolute top-0 right-4 px-2 py-4 fulu-badge text-xs font-bold rounded-b-sm">
        正统登记
      </div>

      <!-- 标题区 -->
      <div class="text-center mb-8">
        <h1 class="text-2xl font-bold title-text">登仙录 · 凡俗身份认证</h1>
        <p class="text-xs text-slate-400 mt-2">一微信/学号仅可绑定一账户，绑定后不可自主更改</p>
      </div>

      <!-- 表单区 -->
      <form @submit.prevent="handleBind" class="space-y-6">
        <div>
          <label class="block text-sm font-semibold text-slate-300 mb-2">学号（凡俗法号）</label>
          <input
              v-model="studentId"
              type="text"
              required
              placeholder="请输入您的真实学号"
              class="w-full px-4 py-3 rounded input-field text-sm"
          >
        </div>

        <div>
          <label class="block text-sm font-semibold text-slate-300 mb-2">真实姓名（本命真名）</label>
          <input
              v-model="realName"
              type="text"
              required
              placeholder="请输入您的姓名"
              class="w-full px-4 py-3 rounded input-field text-sm"
          >
        </div>

        <!-- 错误提示 -->
        <div v-if="errorMsg" class="error-banner p-3 rounded text-xs leading-relaxed">
          <strong>无法登记：</strong> {{ errorMsg }}
        </div>

        <!-- 提示框 -->
        <div class="tips-banner p-3 rounded text-xs leading-relaxed">
          <strong>注意：</strong> 系统对接学校数据库，绑定身份作为后续参与活动、“问真台”悬赏及结算“灵石”的唯一凭证。
        </div>

        <!-- 提交按钮 -->
        <button
            type="submit"
            :disabled="isSubmitting"
            class="w-full py-4 rounded font-bold guofeng-btn flex items-center justify-center space-x-2"
        >
          <span>{{ isSubmitting ? '正在录入因果...' : '录入仙籍，开启修行' }}</span>
        </button>
      </form>
    </div>
  </div>
</template>

<style scoped>
/* 现代国潮修仙配色与布局 */
.bind-container {
  background-color: #1A2C2C; /* 黛青主背景 */
  background-image: radial-gradient(circle at 50% 120%, rgba(194, 42, 42, 0.15) 0%, transparent 60%);
}

.immortal-card {
  background: rgba(30, 48, 48, 0.95);
  border: 1px solid #D4AF37; /* 鎏金色细边框 */
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.5);
  border-radius: 8px;
}

.title-text {
  color: #E2E8F0;
}

.input-field {
  background: rgba(15, 23, 23, 0.6);
  border: 1px solid rgba(212, 175, 55, 0.3);
  color: #E2E8F0;
  transition: all 0.3s ease;
}

.input-field:focus {
  outline: none;
  border-color: #C22A2A; /* 朱砂红 */
  box-shadow: 0 0 5px rgba(194, 42, 42, 0.4);
}

.guofeng-btn {
  background: #C22A2A; /* 朱砂红 */
  color: #FFFFFF;
  transition: all 0.3s ease;
  letter-spacing: 2px;
}

.guofeng-btn:hover:not(:disabled) {
  background: #A22020;
  box-shadow: 0 0 12px rgba(194, 42, 42, 0.4);
}

.guofeng-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.fulu-badge {
  background: #E8D5B5;
  color: #C22A2A;
  border: 1px dashed #C22A2A;
  writing-mode: vertical-rl;
}

.tips-banner {
  background-color: rgba(212, 175, 55, 0.1);
  border: 1px solid rgba(212, 175, 55, 0.3);
  color: #D4AF37;
}

.error-banner {
  background-color: rgba(194, 42, 42, 0.1);
  border: 1px solid rgba(194, 42, 42, 0.3);
  color: #EF4444;
}
</style>
