<script setup>
    // ===== W10 原样,一根汗毛不动(Task 3.2 铁律)=====
    import { ref, onMounted } from 'vue'
    import { useRoute } from 'vue-router'
    import { useRouter } from 'vue-router'
    import { getData, deleteData, http } from '../../http.js'   // ★ W12:末尾加了 http,路径没动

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

    // ★ W12 新增:AI 起草,人拍板
    async function askSummary() {
      summary.value = ''; summaryError.value = ''; summarizing.value = true
      try {
        const { data: body } = await http.post('/ai/articles/summarize', {
          articleId: Number(route.params.id),      // 只送 id,不送正文
        })
        if (body.code !== 0) throw new Error(body.message || 'AI 请求失败')
        summary.value = body.data.summary
      } catch (e) {
        summaryError.value = e.message             // 后端说什么就显示什么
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

     <!-- ★ W12 新增:AI 建议,放在按钮排之后,不动原来的按钮 -->
     <section class="ai-panel">
       <div class="ai-head">
         <h3>AI 摘要</h3>
         <button class="btn btn-primary" :disabled="summarizing" @click="askSummary">
           {{ summarizing ? 'AI 思考中...' : '生成 AI 摘要' }}
         </button>
       </div>
       <p v-if="summaryError" class="msg msg-error">{{ summaryError }}</p>
       <p v-else-if="summarizing" class="ai-loading">大脑正在读这篇文章...</p>
       <div v-else-if="summary" class="ai-suggestion">
         <span class="ai-tag">建议 —— 请对照原文核验后再采用</span>
         <p class="ai-text">{{ summary }}</p>
       </div>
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
</style>
