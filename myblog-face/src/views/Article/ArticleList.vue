<script setup>
import { ref, onMounted } from 'vue'
import { getData } from '../../http.js'

const articles = ref([])
const loading = ref(true)
const error = ref('')

onMounted(async () => {
  try {
    const data = await getData('/articles', { params: { page: 1, size: 30 } })
    articles.value = data.items
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="list-page">

    <aside class="side-panel">
      <div class="side-inner">
        <div class="side-ornament">✦</div>
        <h1 class="side-title">Articles</h1>
        <div class="side-rule"></div>
        <p class="side-sub"></p>
        <p ></p>
        <RouterLink to="/new" class="new-btn">＋ 写新文章</RouterLink>
      </div>
    </aside>


    <main class="content-area">
      <p v-if="loading" class="tip">加载中...</p>
      <p v-else-if="error" class="err">{{ error }}</p>
      <p v-else-if="articles.length === 0" class="tip">
        还没有文章，去<RouterLink to="/new">写一篇</RouterLink>吧
      </p>

      <div v-else class="article-grid">
        <article v-for="a in articles" :key="a.id" class="article-card">
          <div class="card-top">
            <span class="gold-badge">{{ String(a.id).padStart(2, '0') }}</span>
            <span class="card-tag">GOLDEN TIME</span>
          </div>
          <h2 class="card-title">
            <RouterLink :to="`/articles/${a.id}`">{{ a.title }}</RouterLink>
          </h2>
          <p v-if="a.content" class="card-excerpt">{{ a.content.slice(0, 90) }}…</p>
          <div class="card-foot">
            <RouterLink class="read-more" :to="`/articles/${a.id}`">阅读全文 →</RouterLink>
            <RouterLink class="edit-link" :to="`/articles/${a.id}/edit`">编辑</RouterLink>
          </div>
        </article>
      </div>
    </main>
  </div>
</template>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Great+Vibes&family=Lora:wght@400;500;600;700&display=swap');

.list-page { min-height: 100vh; background: #f5f9f2; font-family: 'Lora', Georgia, serif; }


.side-panel {
  position: fixed;
  top: 0; left: 0; bottom: 0;
  width: 25vw;
  z-index: 1;
  background: linear-gradient(160deg, #1b4332 0%, #2d6a4f 60%, #40916c 100%);
  border-right: 5px solid #c9a227;
  display: flex; align-items: center; justify-content: center;
  overflow: hidden;
}
.side-inner { text-align: center; padding: 20px; position: relative; z-index: 2; }
.side-ornament { font-family: 'Great Vibes', cursive; font-size: 40px; color: #f3d373; }
.side-title {
  margin: 4px 0 10px; font-family: 'Great Vibes', cursive;
  font-size: clamp(38px, 5vw, 62px); font-weight: 400; color: #fff;
}
.side-rule { width: 90px; height: 4px; margin: 0 auto 16px; border-radius: 99px; background: linear-gradient(90deg,#c9a227,#f3d373,#c9a227); }
.side-sub { margin: 0 0 26px; color: #cfe3d2; font-size: 13px; letter-spacing: 1px; }
.new-btn {
  display: inline-block; padding: 10px 26px; border-radius: 999px;
  background: linear-gradient(135deg, #d4af37, #f3d373);
  color: #3b2f00; font-weight: 700; font-size: 14px; text-decoration: none;
  box-shadow: 0 6px 18px rgba(0,0,0,.2); transition: transform .2s;
}
.new-btn:hover { transform: translateY(-3px); }
.side-lemon { margin-top: 30px; font-size: 46px; animation: lemonSway 4s ease-in-out infinite; }
@keyframes lemonSway { 0%,100% { transform: rotate(-8deg); } 50% { transform: rotate(8deg); } }


.content-area { margin-left: 25vw; padding: 40px 32px 70px; min-height: 100vh; }

.tip { text-align: center; color: #6b7f6e; }
.tip a { color: #2d6a4f; }
.err { text-align: center; color: #b91c1c; }


.article-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 24px; }
.article-card {
  background: #fff; border: 1px solid #d8e8d5; border-top: 4px solid #c9a227;
  border-radius: 16px; padding: 22px 24px;
  box-shadow: 0 8px 22px rgba(27, 67, 50, .08);
  transition: transform .25s, box-shadow .25s;
}
.article-card:hover { transform: translateY(-6px); box-shadow: 0 16px 32px rgba(27, 67, 50, .16); }
.card-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.gold-badge { font-family: 'Great Vibes', cursive; font-size: 32px; color: #c9a227; line-height: 1; }
.card-tag { font-size: 10px; letter-spacing: 2px; color: #90a791; }
.card-title { margin: 0 0 10px; font-size: 20px; line-height: 1.4; }
.card-title a { color: #1b4332; text-decoration: none; }
.card-title a:hover { color: #b8860b; }
.card-excerpt {
  margin: 0 0 18px; font-size: 13px; color: #6b7f6e; line-height: 1.7;
  display: -webkit-box; -webkit-line-clamp: 3; -webkit-box-orient: vertical; overflow: hidden;
}
.card-foot {
  display: flex; justify-content: space-between; align-items: center;
  border-top: 1px solid #eef3ea; padding-top: 14px;
}
.read-more { color: #2d6a4f; font-size: 13px; text-decoration: none; font-weight: 600; }
.read-more:hover { text-decoration: underline; }
.edit-link { color: #a8b8a8; font-size: 12px; text-decoration: none; }
.edit-link:hover { color: #2d6a4f; }


@media (max-width: 1100px) { .article-grid { grid-template-columns: repeat(2, 1fr); } }
@media (max-width: 760px) {
  .side-panel { position: relative; width: 100%; height: auto; min-height: 200px; border-right: none; border-bottom: 5px solid #c9a227; }
  .content-area { margin-left: 0; padding: 28px 16px 60px; }
  .article-grid { grid-template-columns: 1fr; }
}
</style>
