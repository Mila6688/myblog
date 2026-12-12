<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { fetchExperiences } from '../../api.js'

const router = useRouter()
const sort = ref('desc')
const grouped = ref([])
const loading = ref(true)
const error = ref('')

// ★ 年份跳转（不是筛选）：选中后滚到那一年，仍可继续上下滑看别的年
const jumpYear = ref('')
const yearOptions = computed(() => grouped.value.map(g => g.year))
function jumpToYear() {
  const y = jumpYear.value
  if (!y) return
  const el = document.getElementById('year-' + y)
  if (el) el.scrollIntoView({ behavior: 'smooth', block: 'start' })
  setTimeout(() => { jumpYear.value = '' }, 400)   // 复位，方便再选同一年
}

// ★ 动画：只有从 Home 进来（带 playIntro 标记）才播
const playIntro = sessionStorage.getItem('playIntro') === '1'
sessionStorage.removeItem('playIntro')
sessionStorage.removeItem('skipIntro')            // 清掉旧标记
const introState = ref(playIntro ? 'playing' : 'done')

// 颜文字泡泡
const bubbleTexts = ['(◕ᴗ◕)', '(˶ᵔ ᵕ ᵔ˶)', '(=^･ω･^=)', '(｡•ᴗ•｡)', '◕‿◕', '(๑˃ᴗ˂)ﻭ', '(^･ω･^)']
const bubbles = Array.from({ length: 30 }, (_, i) => ({
  text: bubbleTexts[i % bubbleTexts.length],
  left: (i * 37 + 3) % 94,
  top: (i * 53 + 2) % 96,
  size: 14 + (i * 9 % 13),
  delay: (i % 9) * 0.9,
  dur: 7 + (i % 6) * 1.4
}))

function groupByYear(list) {
  const groups = []
  for (const exp of list) {
    let g = groups.find(x => x.year === exp.year)
    if (!g) { g = { year: exp.year, items: [] }; groups.push(g) }
    g.items.push(exp)
  }
  return groups
}

async function loadExperiences() {
  loading.value = true
  error.value = ''
  try {
    const list = await fetchExperiences(sort.value)
    grouped.value = groupByYear(list)
    sessionStorage.setItem('expSort', sort.value)
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}

function openDetail(exp) {
  sessionStorage.setItem('expScroll', String(window.scrollY))
  router.push(`/experience/${exp.id}`)
}

function coverOf(exp) {
  if (exp.photoUrls) {
    try {
      const arr = JSON.parse(exp.photoUrls)
      if (arr.length) return arr[0]
    } catch (e) {}
  }
  return exp.photoUrl || ''
}

onMounted(async () => {
  const saved = sessionStorage.getItem('expSort')
  if (saved === 'asc' || saved === 'desc') sort.value = saved
  await loadExperiences()
  const y = Number(sessionStorage.getItem('expScroll') || 0)
  if (y > 0) window.scrollTo(0, y)

  if (introState.value === 'playing') {
    setTimeout(() => { introState.value = 'leaving' }, 800)
    setTimeout(() => { introState.value = 'done' }, 800 + 600)
  }
})
</script>

<template>
  <div class="page">
    <div v-if="introState !== 'done'" class="scene" :class="{ leaving: introState === 'leaving' }">
      <img src="/fishing.gif" class="scene-img" alt="甩竿动画" />
    </div>

    <div class="toolbar">
      <span class="title-bubble">岁月足迹</span>
      <div class="toolbar-right">
        <!-- ★ 跳转年份 -->
        <select v-model="jumpYear" @change="jumpToYear" class="bubble-ctrl bubble-select">
          <option value="">跳转年份</option>
          <option v-for="y in yearOptions" :key="y" :value="String(y)">{{ y }}</option>
        </select>
        <select v-model="sort" @change="loadExperiences" class="bubble-ctrl bubble-select">
          <option value="desc">最新在前</option>
          <option value="asc">最早在前</option>
        </select>
        <button class="bubble-ctrl add-btn" @click="router.push('/experience/new')">+ 新增经历</button>
      </div>
    </div>

    <p v-if="loading">加载中…</p>
    <p v-else-if="error" class="err">{{ error }}</p>
    <p v-else-if="grouped.length === 0">还没有经历，点「+ 新增经历」添加第一条</p>

    <div v-else class="timeline" :class="{ 'timeline-show': introState !== 'playing' }">
      <div class="bubbles" aria-hidden="true">
        <span v-for="(b, i) in bubbles" :key="i" class="bubble"
              :style="{ left: b.left + '%', top: b.top + '%', fontSize: b.size + 'px',
                        animationDelay: b.delay + 's', animationDuration: b.dur + 's' }">
          {{ b.text }}
        </span>
      </div>

      <section v-for="(group, gi) in grouped" :key="group.year" :id="'year-' + group.year"
               class="year-block" :style="{ animationDelay: (gi * 0.12) + 's' }">
        <div class="year-marker">
          <span class="dot"></span>
          <h3 class="year-label">{{ group.year }}</h3>
        </div>
        <div class="year-cards">
          <article v-for="exp in group.items" :key="exp.id" class="exp-card" @click="openDetail(exp)">
            <div class="card-photo">
              <img v-if="coverOf(exp)" :src="coverOf(exp)" :alt="exp.title" />
              <div v-else class="no-photo">🐟</div>
            </div>
            <!-- ★ 恢复日期/标题/类别，只删掉描述那一块 -->
            <div class="card-body">
              <div class="date">{{ exp.happenedDate || '仅年份' }}</div>
              <h4 class="title">{{ exp.title }}</h4>
              <span class="category">#{{ exp.category }}</span>
            </div>
          </article>
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.page { max-width: 900px; margin: 0 auto; }

.scene {
  position: fixed;
  inset: 0;
  width: 100vw;
  height: 100vh;
  z-index: 9999;
  background: #e0f2fe;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  transition: transform .6s cubic-bezier(.5, 0, .3, 1);
}
.scene.leaving { transform: translateY(-100%); }
.scene-img { width: 100%; height: 100%; object-fit: cover; display: block; }

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100vw;
  margin: 0 0 0 calc(50% - 50vw);
  padding: 12px calc(50% - 450px);
  background: #0369a1;
  box-sizing: border-box;
}
.toolbar-right { display: flex; gap: 12px; align-items: center; margin-right: 18px; }

/* 泡泡控件 */
.bubble-ctrl {
  color: #fff;
  border: 1px solid rgba(255,255,255,.65);
  background-color: rgba(255,255,255,.16);
  box-shadow: inset 0 2px 8px rgba(255,255,255,.45),
              inset 0 -4px 10px rgba(255,255,255,.12),
              0 6px 18px rgba(0,0,0,.18);
  border-radius: 999px;
  padding: 8px 18px;
  font-family: inherit;
  font-size: 14px;
  cursor: pointer;
  outline: none;
}
.bubble-select {
  appearance: none;
  -webkit-appearance: none;
  padding-right: 34px;
  background-image: url("data:image/svg+xml;utf8,<svg xmlns='http://www.w3.org/2000/svg' width='12' height='8'><path d='M1 1.5L6 6.5L11 1.5' stroke='white' stroke-width='2' fill='none' stroke-linecap='round' stroke-linejoin='round'/></svg>");
  background-repeat: no-repeat;
  background-position: right 13px center;
}
/* ★ 展开后的下拉项也做深蓝白字，别再是丑白的 */
.bubble-select option { color: #fff; background: #0c4a6e; padding: 6px; }
.add-btn.bubble-ctrl { background-color: rgba(255,255,255,.9); color: #0369a1; font-weight: 700; }

.title-bubble {
  position: relative;
  display: inline-flex;
  align-items: center;
  color: #fff;
  font-size: 20px;
  font-weight: 700;
  padding: 10px 30px;
  margin-left: 18px;
  border-radius: 999px;
  border: 1px solid rgba(255,255,255,.65);
  background-color: rgba(255,255,255,.16);
  box-shadow: inset 0 2px 8px rgba(255,255,255,.45),
              inset 0 -4px 10px rgba(255,255,255,.12),
              0 6px 18px rgba(0,0,0,.18);
  animation: titleFloat 4s ease-in-out infinite;
}
.title-bubble::before {
  content: '';
  position: absolute;
  left: 18px; top: 6px;
  width: 26px; height: 8px;
  background: rgba(255,255,255,.55);
  border-radius: 50%;
  transform: rotate(-18deg);
  filter: blur(1px);
}
@keyframes titleFloat { 0%,100% { transform: translateY(0); } 50% { transform: translateY(-7px); } }

.timeline {
  position: relative;
  width: 100vw;
  margin-left: calc(50% - 50vw);
  padding: 40px calc(50% - 450px) 60px calc(36vw + 40px);
  background: #0369a1;
  min-height: 66vh;
  box-sizing: border-box;
}
.timeline::before {
  content: '';
  position: absolute;
  left: 36vw;
  top: 0; bottom: 0;
  width: 3px;
  background: #fff;
}

.year-block {
  position: relative;
  margin-bottom: 52px;
  z-index: 1;
  opacity: 0;
  transform: translateY(30px);
  scroll-margin-top: 20px;
}
.timeline-show .year-block { animation: riseIn .6s ease forwards; }
@keyframes riseIn { to { opacity: 1; transform: translateY(0); } }

.year-marker { position: relative; margin-bottom: 14px; }
.year-label { margin: 0; font-size: 20px; color: #fff; }

/* 立体小鱼；尾巴用 rotate(180deg) 翻正 */
.dot {
  position: absolute;
  left: -51px;
  top: 5px;
  width: 22px;
  height: 15px;
  background: radial-gradient(circle at 30% 25%, #ffffff 0%, #eaf6fc 55%, #a9d2e6 100%);
  border-radius: 60% 45% 45% 60%;
  box-shadow: 0 2px 5px rgba(0,0,0,.3), inset 0 -2px 3px rgba(0,90,130,.25);
}
.dot::before {
  content: '';
  position: absolute;
  left: 5px; top: 3px;
  width: 4px; height: 4px;
  background: #0369a1;
  border-radius: 50%;
  box-shadow: inset 0 0 0 1px #fff;
}
.dot::after {
  content: '';
  position: absolute;
  right: -10px; top: 50%;
  transform: translateY(-50%) rotate(180deg);   /* ★ 尾巴转180° */
  border-left: 10px solid #dceef7;
  border-top: 6px solid transparent;
  border-bottom: 6px solid transparent;
  filter: drop-shadow(1px 1px 1px rgba(0,0,0,.2));
}

.year-cards { display: grid; grid-template-columns: repeat(auto-fill, minmax(200px, 1fr)); gap: 16px; }
.exp-card {
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: box-shadow .8s ease;
}
.exp-card:hover {
  animation: cardFloat 3s ease-in-out infinite;
  box-shadow: 0 0 18px 3px rgba(255,255,255,.6), 0 6px 18px rgba(0,0,0,.2);
}
@keyframes cardFloat { 0%,100% { transform: translateY(-3px); } 50% { transform: translateY(-9px); } }

.card-photo { width: 100%; height: 90px; overflow: hidden; }
.card-photo img { width: 100%; height: 100%; object-fit: cover; display: block; }
.no-photo {
  width: 100%; height: 100%;
  display: flex; align-items: center; justify-content: center;
  font-size: 30px;
  background: linear-gradient(135deg, #bae6fd, #7dd3fc);
}
.card-body { padding: 10px; }
.date { font-size: 12px; color: #888; margin-bottom: 6px; }
.title { margin: 0 0 6px; font-size: 14px; }
.category { display: inline-block; font-size: 12px; color: #2563eb; background: #eff6ff; padding: 2px 8px; border-radius: 999px; }
.err { color: #c0392b; }

.bubbles { position: absolute; inset: 0; overflow: hidden; pointer-events: none; z-index: 0; }
.bubble {
  position: absolute;
  color: rgba(255,255,255,.28);
  white-space: nowrap;
  animation: bubbleFloat 9s ease-in-out infinite;
}
@keyframes bubbleFloat { 0%,100% { transform: translateY(0); } 50% { transform: translateY(-18px); } }
</style>
