<template>
  <div class="order-confirm">
    <div class="back-header">
      <el-button link @click="goBack">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
    </div>

    <el-card class="content-card">
      <h2>确认订单</h2>
      <p>请确认您的订单信息</p>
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
.order-confirm {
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
