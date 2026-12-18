<script setup>
    // ===== W10 原样,一根汗毛不动(Task 3.2 铁律)=====
    import { ref, onMounted, onUnmounted } from 'vue'   // ★ W13: onUnmounted 新增
    import { useRoute } from 'vue-router'
    import { useRouter } from 'vue-router'
    import { getData, deleteData, http, API_BASE } from '../../http.js'   // ★ W13: 加了 API_BASE,路径没动

    const route = useRoute()
    const router = useRouter()
    const id = route.params.id
    const removing = ref(false)

    const article = ref(null)
    const loading = ref(true)
    const error = ref('')

    // ★ W12 新增:AI 建议面板的三个状态
    const summary = ref('')
    const summarizing = ref(false)
    const summaryError = ref('')

    // ★ W13 流式消费者:四态 idle / streaming / done / error
    let es = null
    const panelText = ref('')          // 流面板的全文(只追加,不替换)
    const streamState = ref('idle')

    function askSummaryStream() {
      if (es) es.close()               // 先断旧流 —— 换文章再点不会串台
      panelText.value = ''
      summary.value = ''               // W12 老面板清空,两代不同台
      summaryError.value = ''
      streamState.value = 'streaming'

      es = new EventSource(
        `${API_BASE}/ai/articles/summarize/stream?articleId=${route.params.id}`)

      es.onmessage = (e) => {
        const msg = JSON.parse(e.data)
        if (msg.done) {
          es.close()
          streamState.value = 'done'          // 停光标,亮"已完成"
          return
        }
        panelText.value += msg.text || ''     // ★ 本周的灵魂运算符:+=(追加,不是赋值!)
      }
      es.onerror = () => {
        es.close()                            // 不 close 会 EventSource 自动重连,僵尸循环
        streamState.value = 'error'           // 部分文本留在 panelText 里 —— 藏起来就是说谎
      }
    }

    onUnmounted(() => { if (es) es.close() }) // 离开页面掐掉流,不留僵尸连接

    async function remove() {
      if (!confirm('确定删除这篇文章?此操作不可撤销。')) return
      removing.value = true
      try {
        await deleteData(`/articles/${id}`)
        router.replace('/article/list')
        } catch (e) {
        error.value = e.message
      } finally {
        removing.value = false
      }
    }

    onMounted(async () => {
      try {
        const data = await getData(`/articles/${id}`)
        article.value = data
      } catch (e) {
        error.value = e.message
      } finally {
        loading.value = false
      }
    })

    // ★ W12 新增:AI 起草,人拍板(旧版·一次性,保留当退路)
    async function askSummary() {
      summary.value = ''; summaryError.value = ''; summarizing.value = true
      try {
        const { data: body } = await http.post('/ai/articles/summarize', {
          articleId: Number(route.params.id),
        })
        if (body.code !== 0) throw new Error(body.message || 'AI 请求失败')
        summary.value = body.data.summary
      } catch (e) {
        summaryError.value = e.message
      } finally {
        summarizing.value = false
      }
    }

          // ===== 阅读字号调节（不碰上面任何原逻辑）=====
           const fontSize = ref(Number(localStorage.getItem('article-font-size') || 20))
           function changeFontSize(step) {
             const next = Math.min(44, Math.max(16, fontSize.value + step))   // 16–44，范围更大
             fontSize.value = next
             localStorage.setItem('article-font-size', String(next))
           }

</script>

<template>
  <div class="reader-page">
    <p v-if="loading">加载中...</p>
    <p v-else-if="error" style="color: crimson">{{ error }}</p>
    <p v-else-if="!article">文章不存在</p>

    <article v-else>
      <RouterLink to="/article/list" class="back-link">← 返回文章列表</RouterLink>

            <header class="article-head">
              <h1><span class="title-star">✦</span> {{ article.title }} <span class="title-star">✦</span></h1>
              <div class="golden-rule"></div>
            </header>


      <!-- ★ 字号调节 -->
            <div class="reader-toolbar">
              <span class="reader-label">字号</span>
              <div class="font-control">
                <button class="font-btn" @click="changeFontSize(-2)">A−</button>
                <span class="font-size">{{ fontSize }}</span>
                <button class="font-btn" @click="changeFontSize(2)">A+</button>
              </div>
            </div>


      <p class="content" :style="{ fontSize: fontSize + 'px' }">{{ article.content }}</p>

      <div class="actions">
        <RouterLink class="btn btn-primary" :to="`/articles/${id}/edit`">编辑这篇文章</RouterLink>
        <button class="btn btn-danger" :disabled="removing" @click="remove">
          {{ removing ? '删除中...' : '删除这篇文章' }}
        </button>
      </div>

      <section class="ai-panel">
        <div class="ai-head">
          <h3>AI 摘要</h3>
          <div class="ai-btns">
            <button class="btn btn-primary" :disabled="streamState === 'streaming'"
                    @click="askSummaryStream">
              {{ streamState === 'streaming' ? 'AI 正在思考…' : '流式生成摘要' }}
            </button>
            <button class="btn btn-ghost" :disabled="summarizing" @click="askSummary">
              {{ summarizing ? '生成中…' : '旧版·一次性' }}
            </button>
          </div>
        </div>

        <p v-if="summaryError" class="msg msg-error">{{ summaryError }}</p>
        <p v-else-if="summarizing" class="ai-loading">大脑正在读这篇文章…</p>
        <div v-else-if="summary" class="ai-suggestion">
          <span class="ai-tag">建议 —— 请对照原文核验后再采用</span>
          <p class="ai-text">{{ summary }}</p>
        </div>

        <div v-if="streamState === 'streaming'" class="ai-stream">
          <span class="ai-tag">建议 —— 生成中</span>
          <p class="ai-text">{{ panelText }}<span class="cursor">▌</span></p>
        </div>
        <div v-else-if="streamState === 'done'" class="ai-stream">
          <span class="ai-tag tag-green">✓ 已完成 —— 请对照原文核验后再采用</span>
          <p class="ai-text">{{ panelText }}</p>
        </div>
        <div v-else-if="streamState === 'error'" class="ai-stream">
          <span class="ai-tag tag-red">⚠ 已到达的部分,未完成</span>
          <p class="ai-text">{{ panelText }}</p>
          <p class="msg msg-error">连接中断 —— 摘要没生成完整,可重试</p>
          <button class="btn btn-primary btn-sm" @click="askSummaryStream">重试</button>
        </div>
      </section>
    </article>
  </div>
</template>


<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Great+Vibes&family=Lora:wght@400;500;600;700&display=swap');

.reader-page {
  --cn: 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
  min-height: 100vh; padding: 40px 20px 70px; box-sizing: border-box;
  background: linear-gradient(180deg, #e8f2e9 0%, #f3f8f1 45%, #fbfdf8 100%);
  font-family: 'Lora', Georgia, serif;
}
article {
  max-width: 820px; margin: 0 auto; background: #fff;
  border: 1px solid #d8e8d5; border-top: 6px solid #c9a227;
  border-radius: 18px; padding: 36px 48px 44px;
  box-shadow: 0 16px 40px rgba(27, 67, 50, .12);
}

.article-head { text-align: center; margin-bottom: 28px; }
h1 {
  margin: 0 0 14px; font-family: 'Great Vibes', cursive;
  font-size: clamp(40px, 6vw, 62px); font-weight: 400; line-height: 1.25;
  background: linear-gradient(120deg, #a67c00, #f3d373 45%, #b8860b);
  -webkit-background-clip: text; background-clip: text; color: transparent;
}
.title-star { color: #c9a227; font-size: .8em; vertical-align: .08em; margin: 0 .14em; }
.golden-rule {
  width: 120px; height: 5px; margin: 0 auto; border-radius: 99px;
  background: linear-gradient(90deg, #c9a227, #f3d373, #c9a227);
}

/* 字号条：一行锁定 */
.reader-toolbar { display: flex; align-items: center; justify-content: flex-end; gap: 12px; margin-bottom: 22px; }
.reader-label { font-family: var(--cn); font-size: 13px; color: #6b7f6e; }
.font-control { display: flex; align-items: center; gap: 8px; white-space: nowrap; }
.font-btn {
  width: 36px; height: 36px; display: inline-flex; align-items: center; justify-content: center;
  white-space: nowrap; line-height: 1;
  border: 1px solid #b9d3bb; background: #eef5ee; color: #1b4332;
  border-radius: 999px; cursor: pointer; font-family: 'Lora', serif; font-size: 15px; font-weight: 700;
  transition: background .15s, transform .15s;
}
.font-btn:hover { background: #d8ead9; transform: translateY(-2px); }
.font-size { min-width: 48px; text-align: center; font-family: var(--cn); font-size: 13px; color: #2d6a4f; }

/* 正文：中文用宋体兜底，大字更耐看 */
.content {
  color: #26362b; line-height: 1.95; white-space: pre-wrap; margin: 0;
  font-family: 'Lora', 'Noto Serif SC', 'Songti SC', Georgia, serif;
  letter-spacing: .3px; text-rendering: optimizeLegibility;
  transition: font-size .18s ease;
}

.actions { display: flex; gap: 12px; margin-top: 32px; }
.btn {
  display: inline-block; padding: 9px 22px; font-size: 14px; line-height: 1.5;
  border-radius: 999px; cursor: pointer; text-decoration: none;
  font-family: 'Lora', var(--cn), serif; transition: transform .15s, box-shadow .15s;
}
.btn:hover { transform: translateY(-2px); }
/* 主按钮：和标题同一个淡金 */
.btn-primary {
  color: #2b1f00; font-weight: 700;
  background: linear-gradient(120deg, #a67c00, #f3d373 45%, #b8860b);
  border: 1px solid #b8860b;
  box-shadow: 0 4px 12px rgba(166,124,0,.3), inset 0 1px 0 rgba(255,255,255,.5);
}
.btn-primary:hover { background: linear-gradient(120deg, #b8900a, #f8df95 45%, #c9970f); }

.btn-danger {
  color: #6b2d2d; font-weight: 700;
  background: none;
  border: none;
}
.btn-danger:hover { background: linear-gradient(120deg, #eecccc, #f8e2e2 45%, #dcafab); }

/* AI 面板 */
.ai-panel { margin-top: 36px; padding: 22px 24px; background: #f4f9f2; border: 1px dashed #a8c9a6; border-radius: 14px; }
.ai-head { display: flex; justify-content: space-between; align-items: center; gap: 12px; flex-wrap: wrap; }
.ai-head h3 { margin: 0; font-family: var(--cn); font-size: 16px; color: #1b4332; }
.ai-btns { display: flex; gap: 8px; flex-wrap: wrap; }
.msg-error { color: #b91c1c; font-family: var(--cn); font-size: 14px; margin: 10px 0 0; }
.ai-loading { color: #6b7f6e; font-family: var(--cn); font-size: 14px; margin: 10px 0 0; }
.ai-suggestion, .ai-stream { margin-top: 12px; }
.ai-tag { display: inline-block; font-family: var(--cn); font-size: 12px; padding: 4px 12px; border-radius: 999px; background: #fef3c7; color: #92400e; }
.tag-green { background: #dcfce7; color: #166534; }
.tag-red { background: #fee2e2; color: #991b1b; }
.ai-text { margin: 10px 0 0; line-height: 1.75; white-space: pre-wrap; color: #2f3d33; font-family: 'Lora', var(--cn), serif; }
.cursor { display: inline-block; color: #2d6a4f; animation: blink 1s steps(1) infinite; }
@keyframes blink { 50% { opacity: 0; } }

</style>
