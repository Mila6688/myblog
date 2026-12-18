<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getData, putData } from '../../http.js'

const route = useRoute()
const router = useRouter()
const id = route.params.id

const title = ref('')
const content = ref('')
const loading = ref(true)
const saving = ref(false)
const error = ref('')

// 第一步 load:表单打开时是当前真话(load 没跳过——空表单 = 脸在瞎猜)
onMounted(async () => {
  try {
    const article = await getData(`/articles/${id}`)
    title.value = article.title
    content.value = article.content
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
})

async function onSave() {
  saving.value = true
  error.value = ''
  try {
    // 第三步 update:PUT 默认(Week08 后端就是 PUT;PATCH 仅当后端已标准化)
    await putData(`/articles/${id}`, { title: title.value, content: content.value })
    // 第四步 confirm:回详情页复核(详情 onMounted 重新从后端拉取)
    router.push(`/articles/${id}`)
  } catch (e) {
    error.value = e.message
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <div class="editor-page">
    <div class="editor-card">
      <header class="editor-head">
               <div class="eyebrow">✦ 润色手稿 ✦</div>

        <p class="manuscript">手稿 · No.{{ id }}</p>
        <div class="golden-rule"></div>
      </header>

      <p v-if="loading" class="tip">正在展开手稿…</p>
      <form v-else @submit.prevent="onSave">
        <div class="field">
          <label for="title">标题</label>
          <input id="title" v-model="title" />
        </div>
        <div class="field">
          <label for="content">正文</label>
          <textarea id="content" v-model="content" rows="12"></textarea>
        </div>
        <div class="actions">
          <button type="submit" class="save-btn" :disabled="saving">{{ saving ? '保存中...' : '保存修订' }}</button>
          <RouterLink :to="`/articles/${id}`" class="cancel">返回原文</RouterLink>
        </div>
        <p v-if="error" class="msg msg-error">{{ error }}</p>
      </form>
    </div>
  </div>
</template>


<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Great+Vibes&family=Lora:wght@400;500;600;700&display=swap');

.editor-page {
  --cn: 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
  min-height: 100vh; padding: 48px 20px 70px; box-sizing: border-box;
  background: linear-gradient(180deg, #e8f2e9, #f3f8f1 50%, #fbfdf8);
  font-family: 'Lora', Georgia, serif;
}
.editor-card {
  max-width: 720px; margin: 0 auto; background: #fff;
  border: 1px solid #d8e8d5; border-top: 5px solid #1b4332;
  border-radius: 18px; padding: 36px 44px 40px;
  box-shadow: 0 16px 40px rgba(27,67,50,.12);
}
.editor-head { text-align: center; margin-bottom: 26px; }
.eyebrow {
  font-size: 24px; letter-spacing: 4px; font-weight: 700;
  background: linear-gradient(120deg, #a67c00, #f3d373 45%, #b8860b);
  -webkit-background-clip: text; background-clip: text; color: transparent;
}
.editor-head h2 { margin: 4px 0 2px; font-family: var(--cn); font-size: 24px; color: #1b4332; }
.manuscript { margin: 0 0 12px; font-family: var(--cn); font-size: 12px; color: #90a791; letter-spacing: 1px; }
.golden-rule { width: 100px; height: 4px; margin: 0 auto; border-radius: 99px; background: linear-gradient(90deg,#c9a227,#f3d373,#c9a227); }

.field { display: flex; flex-direction: column; gap: 8px; margin-bottom: 20px; }
label { font-family: var(--cn); font-size: 14px; font-weight: 700; color: #2d6a4f; }
input, textarea {
  width: 100%; box-sizing: border-box; padding: 12px 14px;
  font-size: 16px; font-family: 'Lora', var(--cn), serif; color: #26362b;
  background: #f8fcf6; border: 1px solid #cfe0cc; border-radius: 10px;
  transition: border-color .15s, box-shadow .15s;
}
input:focus, textarea:focus {
  outline: none; border-color: #c9a227; box-shadow: 0 0 0 3px rgba(201,162,39,.15); background: #fff;
}
textarea { min-height: 240px; line-height: 1.8; resize: vertical; }

.actions { display: flex; align-items: center; gap: 18px; margin-top: 6px; }
.save-btn {
  padding: 10px 28px; font-family: var(--cn); font-size: 15px; font-weight: 700; color: #2b1f00;
  background: linear-gradient(120deg, #a67c00, #f3d373 45%, #b8860b);
  border: 1px solid #b8860b; border-radius: 999px; cursor: pointer;
  box-shadow: 0 4px 14px rgba(166,124,0,.3), inset 0 1px 0 rgba(255,255,255,.5);
  transition: transform .15s;
}
.save-btn:hover { transform: translateY(-2px); }
.save-btn:disabled { opacity: .55; cursor: not-allowed; transform: none; }.cancel { font-family: var(--cn); font-size: 14px; color: #6b7f6e; text-decoration: none; }
.cancel:hover { color: #2d6a4f; }
.tip { text-align: center; font-family: var(--cn); color: #6b7f6e; }
.msg { margin-top: 14px; padding: 10px 14px; border-radius: 10px; font-family: var(--cn); font-size: 14px; }
.msg-error { background: #fef2f2; color: #b91c1c; border: 1px solid #fecaca; }
</style>