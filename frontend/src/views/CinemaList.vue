<template>
  <div class="cinema-list">
    <div class="back-header">
      <el-button link @click="goBack">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
    </div>

    <el-card class="content-card">
      <h2>影院列表</h2>
      <p>选择影院和场次进行购票</p>
    </el-card>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'

const router = useRouter()

const goBack = () => {
  router.back()
}
</script>

<style scoped>
.cinema-list {
  padding: 20px;
}

.back-header {
  margin-bottom: 20px;
}

.content-card {
  text-align: center;
  padding: 40px;
}
</style>
