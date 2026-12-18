<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { postData } from '../../http.js'

const router = useRouter()
const title = ref('')
const content = ref('')
const loading = ref(false)
const error = ref('')
const success = ref('')

async function onSubmit() {
  if (!title.value.trim() || !content.value.trim()) {
    error.value = '标题和内容都不能为空'
    return
  }
  loading.value = true
  error.value = ''
  try {
    await postData('/articles', { title: title.value, content: content.value })
    success.value = '发布成功'
    setTimeout(() => router.push('/article/list'), 800)
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="create-page">
    <div class="create-card">
      <header class="create-head">
        <div class="quill">✦</div>
                <div class="eyebrow">✦ 新的篇章 ✦</div>

        <h2>写下新的一页</h2>
        <div class="golden-rule"></div>
      </header>

      <form @submit.prevent="onSubmit">
        <div class="field">
          <label for="title">标题</label>
          <input id="title" v-model="title" type="text" placeholder="给这一章起个名字" />
        </div>
        <div class="field">
          <label for="content">正文</label>
          <textarea id="content" v-model="content" rows="10" placeholder="落笔吧…"></textarea>
        </div>
        <div class="actions">
          <button type="submit" class="publish-btn" :disabled="loading">
            {{ loading ? '镌刻中...' : '发布篇章' }}
          </button>
          <RouterLink to="/article/list" class="cancel">返回列表</RouterLink>
        </div>
        <p v-if="error" class="msg msg-error">{{ error }}</p>
        <p v-if="success" class="msg msg-success">{{ success }}</p>
      </form>
    </div>
  </div>
</template>


<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Great+Vibes&family=Lora:wght@400;500;600;700&display=swap');

.create-page {
  --cn: 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
  min-height: 100vh; padding: 48px 20px 70px; box-sizing: border-box;
  background: linear-gradient(160deg, #1b4332 0%, #2d6a4f 32%, #e8f2e9 32%, #fbfdf8 100%);
  font-family: 'Lora', Georgia, serif;
}
.create-card {
  max-width: 720px; margin: 0 auto; background: #fff;
  border: 1px solid #d8e8d5; border-top: 5px solid #c9a227;
  border-radius: 18px; padding: 36px 44px 40px;
  box-shadow: 0 18px 44px rgba(27,67,50,.18);
}
.create-head { text-align: center; margin-bottom: 26px; }
.quill { font-family: 'Great Vibes', cursive; font-size: 34px; color: #f3d373; line-height: 1; }
.eyebrow {
  font-size: 22px; letter-spacing: 4px; font-weight: 700; margin-top: 4px;
  background: linear-gradient(120deg, #a67c00, #f3d373 45%, #b8860b);
  -webkit-background-clip: text; background-clip: text; color: transparent;
}.create-head h2 { margin: 2px 0 12px; font-family: var(--cn); font-size: 24px; color: #1b4332; }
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
textarea { min-height: 220px; line-height: 1.8; resize: vertical; }

.actions { display: flex; align-items: center; gap: 18px; margin-top: 6px; }
.publish-btn {
  padding: 10px 30px; font-family: var(--cn); font-size: 15px; font-weight: 700; color: #2b1f00;
  background: linear-gradient(120deg, #a67c00, #f3d373 45%, #b8860b);
  border: 1px solid #b8860b; border-radius: 999px; cursor: pointer;
  box-shadow: 0 4px 14px rgba(166,124,0,.3), inset 0 1px 0 rgba(255,255,255,.5);
  transition: transform .15s;
}
.publish-btn:hover { transform: translateY(-2px); }
.publish-btn:disabled { opacity: .55; cursor: not-allowed; transform: none; }.cancel { font-family: var(--cn); font-size: 14px; color: #6b7f6e; text-decoration: none; }
.cancel:hover { color: #2d6a4f; }
.msg { margin-top: 14px; padding: 10px 14px; border-radius: 10px; font-family: var(--cn); font-size: 14px; }
.msg-error { background: #fef2f2; color: #b91c1c; border: 1px solid #fecaca; }
.msg-success { background: #f0fdf4; color: #15803d; border: 1px solid #bbf7d0; }
</style>
