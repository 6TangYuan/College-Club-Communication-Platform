<script setup lang="ts">
/**
 * 历练发布 —— 布道天下（PC 宽屏信笺版）。
 */
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { publishActivity } from '@/api/activity'
import { fetchClubDetail } from '@/api/club'
import type { Club } from '@/types'

const route = useRoute()
const router = useRouter()

// ==================== 宗门信息 ====================
const clubId = computed(() => Number(route.params.id))
const club = ref<Club | null>(null)
const loadingClub = ref(true)

// ==================== 表单状态 ====================
const form = ref({
  title: '',
  description: '',
  startTime: '',
  endTime: '',
  location: '',
  spiritStone: 50,
  fortuneReward: 100,
})

const submitting = ref(false)

// ==================== 表单校验 ====================
function validate(): boolean {
  if (!form.value.title.trim()) {
    ElMessage.warning('历练名号（标题）不可为空')
    return false
  }
  if (!form.value.startTime) {
    ElMessage.warning('请指定开始之时')
    return false
  }
  if (!form.value.endTime) {
    ElMessage.warning('请指定结束之时')
    return false
  }
  if (new Date(form.value.endTime) <= new Date(form.value.startTime)) {
    ElMessage.warning('结束之时必须晚于开始之时')
    return false
  }
  if (!form.value.location.trim()) {
    ElMessage.warning('历练福地（地点）不可为空，弟子们需知晓何处聚集')
    return false
  }
  return true
}

// ==================== 提交（昭告天下） ====================
async function onSubmit() {
  if (!validate()) return

  try {
    // 使用 Element Plus 优雅的 PC 确认弹窗
    await ElMessageBox.confirm(
        `确认发布历练「${form.value.title}」？一经发布，天下修士皆可见。`,
        '飞鸽传书 · 昭告天下',
        {
          confirmButtonText: '昭告天下',
          cancelButtonText: '再斟酌',
          type: 'warning',
          confirmButtonClass: 'el-button--danger'
        }
    )
  } catch {
    return // 用户取消
  }

  submitting.value = true
  try {
    await publishActivity({
      clubId: clubId.value,
      ...form.value,
    })
    ElMessage.success('飞鸽传书成功，历练已昭告天下！')
    setTimeout(() => router.push(`/portal/clubs/${clubId.value}`), 800)
  } catch {
    ElMessage.error('飞鸽折翼，发布失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}

function goBack() {
  router.push(`/portal/clubs/${clubId.value}`)
}

onMounted(async () => {
  try {
    club.value = await fetchClubDetail(clubId.value)
  } catch {
    ElMessage.error('宗门信息获取失败')
  } finally {
    loadingClub.value = false
  }
})
</script>

<template>
  <div class="min-h-screen bg-[#1A2C2C] py-12 px-4 flex items-center justify-center">
    <!-- 整体大信笺容器 (PC 宽屏两栏或宽卡片布局) -->
    <div v-if="!loadingClub" class="w-full max-w-4xl bg-[#F7F5F0] rounded-lg shadow-2xl border-2 border-[#D4AF37] overflow-hidden relative">

      <!-- 朱砂色顶部装饰条 -->
      <div class="h-2 bg-gradient-to-r from-[#C22A2A] via-[#D4AF37] to-[#C22A2A]" />

      <!-- 挂角装饰（右上角红符） -->
      <div class="absolute top-2 right-8 px-2 py-4 bg-[#E8D5B5] text-[#C22A2A] border border-[#C22A2A] text-xs font-bold rounded-b-md writing-mode-vertical">
        正统发布
      </div>

      <div class="p-8 md:p-12">
        <!-- 头部标题区 -->
        <div class="text-center mb-10 border-b border-[#D4AF37]/30 pb-6">
          <span class="text-4xl">🕊️</span>
          <h1 class="text-3xl font-bold text-[#1A2C2C] tracking-widest mt-3">飞 鸽 传 书 · 布 道 天 下</h1>
          <p class="text-sm text-slate-500 mt-2">撰写宗门历练规约，昭告天下修士</p>
          <p v-if="club" class="text-sm text-[#C22A2A] font-semibold tracking-wider mt-2">
            当前发布宗门：{{ club.clubName }}（{{ club.officialName }}）
          </p>
        </div>

        <!-- 表单正文 -->
        <form @submit.prevent="onSubmit" class="space-y-6">

          <!-- 历练名号 -->
          <div>
            <label class="block text-sm font-bold text-[#1A2C2C] mb-2">✦ 历练名号（标题）</label>
            <el-input
                v-model="form.title"
                placeholder="如：天机阁·代码筑基集训"
                maxlength="100"
                show-word-limit
                clearable
            />
          </div>

          <!-- 开始与结束时间（直接使用 Element Plus 极度稳定的 DatetimePicker） -->
          <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <label class="block text-sm font-bold text-[#1A2C2C] mb-2">✦ 开始之时</label>
              <el-date-picker
                  v-model="form.startTime"
                  type="datetime"
                  placeholder="选择开始时间"
                  format="YYYY-MM-DD HH:mm:ss"
                  value-format="YYYY-MM-DDTHH:mm:ss"
                  class="w-full"
              />
            </div>
            <div>
              <label class="block text-sm font-bold text-[#1A2C2C] mb-2">✦ 结束之时</label>
              <el-date-picker
                  v-model="form.endTime"
                  type="datetime"
                  placeholder="选择结束时间"
                  format="YYYY-MM-DD HH:mm:ss"
                  value-format="YYYY-MM-DDTHH:mm:ss"
                  class="w-full"
              />
            </div>
          </div>

          <!-- 历练地点 -->
          <div>
            <label class="block text-sm font-bold text-[#1A2C2C] mb-2">✦ 历练福地（地点）</label>
            <el-input
                v-model="form.location"
                placeholder="如：紫霄峰·A201 教室"
                maxlength="200"
                clearable
            />
          </div>

          <!-- 历练详情描述 -->
          <div>
            <label class="block text-sm font-bold text-[#1A2C2C] mb-2">✦ 历练章规（详情描述）</label>
            <el-input
                v-model="form.description"
                type="textarea"
                :rows="5"
                placeholder="描述此次历练的内容、要求与注意事项，以便吸引弟子参与……"
                maxlength="5000"
                show-word-limit
            />
          </div>

          <!-- 奖励机制配置区（大气的 PC 端横向滑块） -->
          <div class="bg-[#EBE7DF]/40 p-6 rounded-lg border border-[#D4AF37]/20 space-y-4">
            <h3 class="text-sm font-bold text-[#1A2C2C] border-b border-[#D4AF37]/20 pb-2">💎 功德通关奖励设置</h3>

            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
              <!-- 灵石滑块 -->
              <div>
                <div class="flex justify-between text-xs text-slate-700 mb-1">
                  <span>💎 赠予灵石（个人积分）</span>
                  <span class="font-bold text-[#C22A2A]">{{ form.spiritStone }}</span>
                </div>
                <el-slider v-model="form.spiritStone" :min="0" :max="500" :step="10" />
              </div>

              <!-- 气运滑块 -->
              <div>
                <div class="flex justify-between text-xs text-slate-700 mb-1">
                  <span>✨ 凝聚气运（宗门积分）</span>
                  <span class="font-bold text-[#C22A2A]">{{ form.fortuneReward }}</span>
                </div>
                <el-slider v-model="form.fortuneReward" :min="0" :max="1000" :step="50" />
              </div>
            </div>
          </div>

          <!-- 底部操作按钮 -->
          <div class="flex items-center justify-between pt-4 border-t border-slate-200">
            <el-button @click="goBack" size="large">← 暂缓发布</el-button>

            <el-button
                type="danger"
                native-type="submit"
                :loading="submitting"
                size="large"
                style="background-color: #C22A2A; border-color: #C22A2A; width: 220px;"
            >
              🕊️ 飞鸽传书 · 昭告天下
            </el-button>
          </div>

        </form>
      </div>
    </div>

    <!-- 加载等待 -->
    <div v-else class="text-center">
      <el-icon class="is-loading text-4xl text-[#D4AF37]"><Loading /></el-icon>
      <p class="text-sm text-slate-300 mt-2">正在感知天机，获取宗门卷宗...</p>
    </div>
  </div>
</template>

<style scoped>
/* 强制覆盖 Element Plus PC 端的默认高亮色为国潮朱砂红 */
:deep(.el-input__wrapper.is-focus),
:deep(.el-textarea__inner:focus) {
  box-shadow: 0 0 0 1px #C22A2A inset !important;
}
:deep(.el-slider__bar) {
  background-color: #C22A2A;
}
:deep(.el-slider__button) {
  border-color: #C22A2A;
}
.writing-mode-vertical {
  writing-mode: vertical-rl;
}
</style>
