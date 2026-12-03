<script setup>
import { ref, onMounted } from 'vue'
import { getData } from '../../http.js'

const articles = ref([])
const loading = ref(true)
const error = ref('')

onMounted(async () => {
  try {
    const data = await getData('/articles', { params: { page: 1, size: 10 } })
    articles.value = data.items
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div>
    <!-- 新增：发表文章按钮，放在最顶部 -->
    <div style="margin-bottom: 20px;">
      <RouterLink to="/new">
        <button style="padding: 6px 12px; cursor: pointer;">发表文章</button>
      </RouterLink>
    </div>

    <!-- 你原来的四态逻辑全部保留 -->
    <p v-if="loading">加载中...</p>

    <p v-else-if="error" style="color: crimson">{{ error }}</p>

    <p v-else-if="articles.length === 0">还没有文章，去<RouterLink to="/new">发表</RouterLink>一篇吧</p>

    <ul v-else>
      <li v-for="a in articles" :key="a.id">
        <RouterLink :to="`/articles/${a.id}`">{{ a.title }}</RouterLink>
        <RouterLink :to="`/articles/${a.id}/edit`">编辑</RouterLink>
      </li>
    </ul>
  </div>
</template>

<style scoped>
li {
  margin: 8px 0;
}
li a {
  margin-right: 12px;
}
</style>
