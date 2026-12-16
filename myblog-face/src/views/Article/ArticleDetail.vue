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
</script>

<template>
  <div>
    <p v-if="loading">加载中...</p>
    <p v-else-if="error" style="color: crimson">{{ error }}</p>
    <p v-else-if="!article">文章不存在</p>

   <article v-else>
     <RouterLink to="/article/list" class="back-link">← 返回文章列表</RouterLink>
     <h1>{{ article.title }}</h1>
     <p class="content">{{ article.content }}</p>

     <div class="actions">
       <RouterLink class="btn btn-primary" :to="`/articles/${id}/edit`">编辑这篇文章</RouterLink>
       <button class="btn btn-danger" :disabled="removing" @click="remove">
         {{ removing ? '删除中...' : '删除这篇文章' }}
       </button>
     </div>

     <!-- ★ W13:AI 面板升级为双按钮 + 流式四态,旧按钮原样保留 -->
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

       <!-- W12 老路(对照组/退路):error / loading / suggestion 原样 -->
       <p v-if="summaryError" class="msg msg-error">{{ summaryError }}</p>
       <p v-else-if="summarizing" class="ai-loading">大脑正在读这篇文章…</p>
       <div v-else-if="summary" class="ai-suggestion">
         <span class="ai-tag">建议 —— 请对照原文核验后再采用</span>
         <p class="ai-text">{{ summary }}</p>
       </div>

       <!-- ★ W13 流式面板:四态分明 -->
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
       <!-- idle:什么都不显示 -->
     </section>
   </article>
  </div>

</template>

<style scoped>
    article {
      background: #fff;
      border: 1px solid #e5e7eb;
      border-radius: 12px;
      padding: 24px 28px;
      box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
    }
    h1 { margin: 0 0 16px; font-size: 24px; line-height: 1.4; }
    .content { line-height: 1.8; white-space: pre-wrap; color: #374151; margin: 0; }

    .actions { display: flex; gap: 12px; margin-top: 24px; }

    .btn {
      display: inline-block;
      padding: 8px 18px;
      font-size: 14px;
      font-family: inherit;
      line-height: 1.5;
      border: none;
      border-radius: 8px;
      cursor: pointer;
      text-decoration: none;
      transition: background 0.15s;
    }
    .btn-primary { color: #fff; background: #2563eb; }
    .btn-primary:hover { background: #1d4ed8; }
    .btn-danger { color: #fff; background: #dc2626; }
    .btn-danger:hover { background: #b91c1c; }
    .btn:disabled { opacity: 0.55; cursor: not-allowed; }

    .back-link {
      display: inline-block;
      margin-bottom: 12px;
      color: #2563eb;
      text-decoration: none;
    }
    .back-link:hover { text-decoration: underline; }

    /* ★ W12 新增:AI 建议面板样式 */
    .ai-panel { margin-top: 16px; background: #f9fafb; border: 1px dashed #d1d5db;
                border-radius: 12px; padding: 14px 18px; }
    .ai-head { display: flex; justify-content: space-between; align-items: center; }
    .ai-head h3 { margin: 0; font-size: 15px; color: #374151; }
    .msg-error { color: #dc2626; font-size: 14px; margin: 10px 0 0; }
    .ai-loading { color: #6b7280; font-size: 14px; margin: 10px 0 0; }
    .ai-suggestion { margin-top: 10px; }
    .ai-tag { display: inline-block; font-size: 12px; padding: 3px 10px; border-radius: 999px;
              background: #fef3c7; color: #92400e; }
    .ai-text { margin: 8px 0 0; line-height: 1.7; white-space: pre-wrap; color: #374151; }

    /* ★ W13 追加:按钮组 + 流式四态 + 三色标签 */
    .ai-btns { display: flex; gap: 8px; }
    .btn-ghost { color: #374151; background: transparent; border: 1px solid #d1d5db; }
    .btn-ghost:hover { background: #f3f4f6; }
    .btn-sm { padding: 5px 12px; font-size: 13px; margin-top: 8px; }
    .ai-stream { margin-top: 10px; }
    .tag-green { background: #dcfce7; color: #166534; }
    .tag-red   { background: #fee2e2; color: #991b1b; }
    .cursor { display: inline-block; color: #2563eb; animation: blink 1s steps(1) infinite; }
    @keyframes blink { 50% { opacity: 0; } }
</style>
