<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { fetchExperiences } from '../../api.js'

const router = useRouter()
const sort = ref('desc')        // 默认：最新在前（近→远）
const grouped = ref([])         // [{ year: 2025, items: [...] }, ...]
const loading = ref(true)
const error = ref('')

// 按年份分组：后端已排好序（年 + 年内日期），这里按出现顺序收集年份即可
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
    sessionStorage.setItem('expSort', sort.value)   // ★记住排序方式
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}

function openDetail(exp) {
  sessionStorage.setItem('expScroll', String(window.scrollY))   // ★记住滚动位置
  router.push(`/experience/${exp.id}`)
}

onMounted(async () => {
  const saved = sessionStorage.getItem('expSort')
  if (saved === 'asc' || saved === 'desc') sort.value = saved   // 恢复排序
  await loadExperiences()
  const y = Number(sessionStorage.getItem('expScroll') || 0)
  if (y > 0) window.scrollTo(0, y)                              // 恢复滚动位置
})
</script>

<template>
  <div class="page">
    <div class="toolbar">
      <h2>岁月足迹</h2>
      <div class="toolbar-right">
        <select v-model="sort" @change="loadExperiences" class="sort-select">
          <option value="desc">最新在前</option>
          <option value="asc">最早在前</option>
        </select>
        <button class="add-btn" @click="router.push('/experience/new')">+ 新增经历</button>
      </div>
    </div>

    <p v-if="loading">加载中…</p>
    <p v-else-if="error" class="err">{{ error }}</p>
    <p v-else-if="grouped.length === 0">还没有经历，点「+ 新增经历」添加第一条</p>

    <div v-else class="timeline">
      <section v-for="group in grouped" :key="group.year" class="year-block">
        <!-- 圆点 + 年份标题 -->
        <div class="year-marker">
          <span class="dot"></span>
          <h3 class="year-label">{{ group.year }}</h3>
        </div>
        <!-- 卡片网格（参考图的样子） -->
        <div class="year-cards">
          <article v-for="exp in group.items" :key="exp.id" class="exp-card" @click="openDetail(exp)">
            <div class="date">{{ exp.happenedDate || '仅年份' }}</div>
            <h4 class="title">{{ exp.title }}</h4>
            <span class="category">#{{ exp.category }}</span>
            <p class="desc">{{ exp.description || '（暂无描述）' }}</p>
          </article>
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.page { max-width: 900px; margin: 0 auto; }
.toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
.toolbar h2 { margin: 0; }
.toolbar-right { display: flex; gap: 10px; align-items: center; }
.sort-select { padding: 6px 10px; border: 1px solid #ddd; border-radius: 8px; }
.add-btn { padding: 8px 14px; background: #2563eb; color: #fff; border: none; border-radius: 8px; cursor: pointer; }
.timeline { position: relative; padding-left: 32px; }
.timeline::before { content: ''; position: absolute; left: 8px; top: 4px; bottom: 4px; width: 2px; background: #2563eb; }
.year-block { position: relative; margin-bottom: 32px; }
.year-marker { position: relative; margin-bottom: 12px; }
.dot { position: absolute; left: -28px; top: 7px; width: 12px; height: 12px; border-radius: 50%; background: #fff; border: 2px solid #2563eb; }
.year-label { margin: 0; font-size: 20px; color: #2563eb; }
.year-cards { display: grid; grid-template-columns: repeat(auto-fill, minmax(200px, 1fr)); gap: 12px; }
.exp-card { background: #fff; border: 1px solid #e5e7eb; border-radius: 12px; padding: 14px; cursor: pointer; transition: box-shadow .2s, transform .2s; }
.exp-card:hover { box-shadow: 0 4px 16px rgba(0,0,0,.08); transform: translateY(-2px); }
.date { font-size: 12px; color: #888; margin-bottom: 6px; }
.title { margin: 0 0 6px; font-size: 16px; }
.category { display: inline-block; font-size: 12px; color: #2563eb; background: #eff6ff; padding: 2px 8px; border-radius: 999px; margin-bottom: 8px; }
.desc { margin: 0; font-size: 13px; color: #555; line-height: 1.5;
        display: -webkit-box; -webkit-line-clamp: 3; -webkit-box-orient: vertical; overflow: hidden; }
.err { color: #c0392b; }
</style>
