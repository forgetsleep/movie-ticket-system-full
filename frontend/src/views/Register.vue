<template>
  <div class="register">
    <el-card class="register-card">
      <h2>注册</h2>
      <p>请使用登录页面进行注册</p>
      <el-button type="primary" @click="goToLogin">去登录</el-button>
    </el-card>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const goToLogin = () => {
  router.push('/login')
}
</script>

<style scoped>
.register {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.register-card {
  width: 400px;
  text-align: center;
}
</style>
