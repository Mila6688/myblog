<template>
  <div>
    <div class="link-item" @click="$router.push('/article/list')">文章</div>
    <div class="link-item" @click="$router.push('/message')">留言</div>   <!-- ★新增:和导航栏同一个地址 /message -->
    <div class="link-item" @click="$router.push('/experience')">岁月足迹</div>   <!-- ★新增 -->

  </div>
</template>

<script setup>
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
