<template>
  <div>
    <div class="link-item" @click="$router.push('/article/list')">文章</div>
    <div class="link-item" @click="$router.push('/message')">留言</div>
    <div class="link-item" @click="goExperience">岁月足迹</div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
const router = useRouter()

function goExperience() {
  sessionStorage.setItem('playIntro', '1')   // 打标记：只有从这里进才播动画
  router.push('/experience')                 // ★ 路径没有空格
}
</script>

<style scoped>
.link-item {
  font-size: 20px;
  margin: 16px 0;
  cursor: pointer;
}
.link-item:hover {
  color: #42b983;
}
</style>
