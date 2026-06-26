<script setup lang="ts">
/**
 * 宗门大厅 —— 万宗巡览。
 *
 * 散修在此浏览天下宗门，以关键字和灵签标签快速寻访心仪山门。
 */
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showFailToast } from 'vant'
import { fetchClubList } from '@/api/club'
import { PRESET_TAGS } from '@/types'
import type { Club, PageResult } from '@/types'

const router = useRouter()

// ==================== 状态 ====================

const loading = ref(false)
const keyword = ref('')
const selectedTags = ref<string[]>([])
const clubs = ref<Club[]>([])
const pagination = reactive({ page: 1, size: 12, total: 0, pages: 0 })

// ==================== 标签筛选 ====================

/** 点击预设标签：切换选中状态 */
function toggleTag(tag: string) {
  const idx = selectedTags.value.indexOf(tag)
  if (idx >= 0) {
    selectedTags.value.splice(idx, 1)
  } else {
    selectedTags.value.push(tag)
  }
  pagination.page = 1
  loadClubs()
}

/** 判断标签是否选中（用于高亮样式） */
function isTagActive(tag: string): boolean {
  return selectedTags.value.includes(tag)
}

// ==================== 搜索 ====================

function onSearch() {
  pagination.page = 1
  loadClubs()
}

// ==================== 加载数据 ====================

async function loadClubs() {
  loading.value = true
  try {
    const res: PageResult<Club> = await fetchClubList({
      page: pagination.page,
      size: pagination.size,
      keyword: keyword.value || undefined,
      tags: selectedTags.value.length > 0 ? selectedTags.value.join(',') : undefined,
    })
    clubs.value = res.records
    pagination.total = res.total
    pagination.pages = res.pages
  } catch (e) {
    showFailToast('万宗名录获取失败，天道紊乱')
  } finally {
    loading.value = false
  }
}

// ==================== 导航 ====================

function goDetail(club: Club) {
  router.push(`/portal/clubs/${club.id}`)
}

// ==================== 标签色值（按 index 循环） ====================

const tagColors = [
  'bg-daiqing-50 text-daiqing border-daiqing-200',
  'bg-lingqi-jade/10 text-[#5B8C5A] border-[#5B8C5A]/30',
  'bg-lingqi-purple/10 text-[#7B4B8A] border-[#7B4B8A]/30',
  'bg-lingqi-blue/10 text-[#4A6FA5] border-[#4A6FA5]/30',
  'bg-zhusha-50 text-zhusha border-zhusha-200',
]

function tagColorClass(idx: number): string {
  return tagColors[idx % tagColors.length]
}

// ==================== 生命周期 ====================

onMounted(() => {
  loadClubs()
})
</script>

<template>
  <div class="min-h-screen bg-yunbai-300 pb-8">
    <!-- ============================================ -->
    <!--  水墨风横幅                                    -->
    <!-- ============================================ -->
    <header
      class="relative overflow-hidden bg-gradient-to-b from-daiqing via-daiqing-600 to-daiqing-800 pt-10 pb-8 px-4"
    >
      <!-- 装饰：水墨云纹（纯 CSS） -->
      <div class="absolute top-4 left-6 w-16 h-16 rounded-full bg-white/5 blur-xl" />
      <div class="absolute bottom-2 right-8 w-24 h-24 rounded-full bg-liujin/10 blur-2xl" />

      <div class="relative z-10 max-w-3xl mx-auto text-center">
        <h1 class="text-3xl font-title text-yunbai-300 tracking-[0.3em] drop-shadow-lg">
          万 宗 巡 览
        </h1>
        <p class="mt-2 text-yunbai-400/60 text-sm font-body">
          天下宗门林立，择一山门，结道缘于此
        </p>

        <!-- 搜索框 -->
        <form
          class="mt-6 flex items-center bg-white/15 backdrop-blur rounded-guoxue px-4 py-2.5 shadow-ink"
          @submit.prevent="onSearch"
        >
          <span class="text-yunbai-400/70 text-lg mr-2">🔍</span>
          <input
            v-model="keyword"
            type="text"
            placeholder="搜宗门名、官方名……"
            class="flex-1 bg-transparent text-yunbai-300 placeholder-yunbai-400/40 outline-none text-sm font-body"
            @keyup.enter="onSearch"
          />
          <button
            type="submit"
            class="ml-2 px-4 py-1 rounded-full bg-liujin/80 text-mohei-800 text-xs font-title tracking-wider hover:bg-liujin transition"
          >
            寻宗
          </button>
        </form>
      </div>
    </header>

    <!-- ============================================ -->
    <!--  灵签标签快速筛选栏                              -->
    <!-- ============================================ -->
    <section class="max-w-5xl mx-auto -mt-3 px-4 relative z-20">
      <div
        class="bg-white/90 backdrop-blur rounded-guoxue shadow-jade px-5 py-3 flex flex-wrap gap-2 items-center"
      >
        <span class="text-xs text-mohei-400 font-title tracking-wider mr-1">灵签：</span>
        <button
          v-for="(tag, idx) in PRESET_TAGS"
          :key="tag"
          type="button"
          class="px-3 py-1 rounded-full text-xs font-body border transition-all duration-200"
          :class="
            isTagActive(tag)
              ? 'bg-daiqing text-white border-daiqing shadow-md'
              : 'bg-yunbai-200 text-mohei-500 border-yunbai-400/40 hover:border-daiqing-300 hover:text-daiqing'
          "
          @click="toggleTag(tag)"
        >
          {{ tag }}
        </button>
      </div>
    </section>

    <!-- ============================================ -->
    <!--  宗门令牌卡片网格                                -->
    <!-- ============================================ -->
    <section class="max-w-5xl mx-auto mt-6 px-4">
      <!-- 加载态 -->
      <div v-if="loading" class="flex justify-center py-20">
        <span class="text-daiqing font-title text-lg animate-pulse">灵气运转中，宗门名录加载中……</span>
      </div>

      <!-- 空态 -->
      <div v-else-if="clubs.length === 0" class="flex flex-col items-center py-20 text-mohei-400">
        <span class="text-5xl mb-3">🏔️</span>
        <p class="font-title">此处无宗门，或可开宗立派</p>
        <p class="text-xs mt-1">试试调整灵签或关键字</p>
      </div>

      <!-- 卡片网格 -->
      <div v-else class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-5">
        <article
          v-for="club in clubs"
          :key="club.id"
          class="group cursor-pointer bg-white rounded-guoxue shadow-ink hover:shadow-gold hover:-translate-y-1 transition-all duration-300 overflow-hidden"
          @click="goDetail(club)"
        >
          <!-- 卡片顶部色带 -->
          <div class="h-2 bg-gradient-to-r from-daiqing via-daiqing-400 to-liujin" />

          <div class="p-4">
            <!-- 头部：Logo + 名号 -->
            <div class="flex items-start gap-3">
              <!-- Logo -->
              <div
                class="w-12 h-12 rounded-full bg-daiqing-100 flex items-center justify-center flex-shrink-0 border-2 border-daiqing-200 overflow-hidden"
              >
                <img
                  v-if="club.logo"
                  :src="club.logo"
                  :alt="club.clubName"
                  class="w-full h-full object-cover"
                />
                <span v-else class="text-xl font-title text-daiqing">{{ club.clubName.charAt(0) }}</span>
              </div>

              <!-- 名号区 -->
              <div class="flex-1 min-w-0">
                <h3 class="text-base font-bold text-mohei truncate">{{ club.officialName }}</h3>
                <!-- 宗门名挂件 -->
                <span
                  class="inline-block mt-1 px-2 py-0.5 rounded text-[11px] font-title tracking-widest bg-gradient-to-r from-daiqing to-daiqing-500 text-white"
                >
                  {{ club.clubName }}
                </span>
              </div>
            </div>

            <!-- 标语 -->
            <p
              v-if="club.slogan"
              class="mt-3 text-xs text-mohei-400 font-body leading-relaxed line-clamp-2"
            >
              「{{ club.slogan }}」
            </p>

            <!-- 特色标签 -->
            <div v-if="club.tags" class="mt-3 flex flex-wrap gap-1.5">
              <span
                v-for="(t, ti) in club.tags.split(',')"
                :key="ti"
                class="px-2 py-0.5 rounded border text-[11px] font-body"
                :class="tagColorClass(ti)"
              >
                {{ t.trim() }}
              </span>
            </div>

            <!-- 底部：宗主 + 气运 -->
            <div class="mt-4 pt-3 border-t border-yunbai-300 flex items-center justify-between">
              <!-- 宗主头像 -->
              <div class="flex items-center gap-1.5">
                <div
                  class="w-5 h-5 rounded-full bg-daiqing-100 overflow-hidden border border-daiqing-200"
                >
                  <img
                    v-if="club.ownerAvatar"
                    :src="club.ownerAvatar"
                    alt="宗主"
                    class="w-full h-full object-cover"
                  />
                  <span v-else class="text-[10px] text-daiqing-400 flex items-center justify-center h-full">
                    修
                  </span>
                </div>
                <span class="text-[11px] text-mohei-400 font-body">
                  {{ club.ownerNickname ?? '宗主' }}
                </span>
              </div>
              <!-- 气运值 -->
              <div class="flex items-center gap-1 text-liujin">
                <span class="text-xs">✨</span>
                <span class="text-xs font-title tracking-wider">{{ club.fortune }}</span>
              </div>
            </div>
          </div>
        </article>
      </div>

      <!-- 分页提示 -->
      <div v-if="pagination.total > pagination.size" class="mt-6 text-center text-xs text-mohei-400">
        共 {{ pagination.total }} 个宗门 · 当前第 {{ pagination.page }}/{{ pagination.pages }} 页
      </div>
    </section>
  </div>
</template>
