<template>
  <div class="payment">
    <div class="back-header">
      <el-button link @click="goBack">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
    </div>

    <el-card class="content-card">
      <h2>支付</h2>
      <p>请选择支付方式完成订单支付</p>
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
.payment {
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
