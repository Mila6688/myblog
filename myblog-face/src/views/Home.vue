<template>
  <div>
    <div class="link-item" @click="$router.push('/article/list')">文章</div>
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
