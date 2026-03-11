<template>
  <div class="login-page">
    <!-- Film grain overlay -->
    <div class="film-grain"></div>

    <div class="login-container">
      <!-- Left side - Hero content -->
      <div class="hero-section">
        <div class="hero-content">
          <h1 class="hero-title">
            <span class="title-main">MOVIE</span>
            <span class="title-accent">TICKET</span>
          </h1>
          <p class="hero-subtitle">沉浸式观影体验</p>
          <div class="hero-stats">
            <div class="stat-item">
              <span class="stat-number">1000+</span>
              <span class="stat-label">影院</span>
            </div>
            <div class="stat-item">
              <span class="stat-number">50000+</span>
              <span class="stat-label">场次</span>
            </div>
          </div>
        </div>
        <div class="hero-decoration"></div>
      </div>

      <!-- Right side - Form -->
      <div class="form-section">
        <div class="form-container">
          <div class="form-header">
            <h2 class="form-title">{{ isLogin ? '欢迎回来' : '创建账户' }}</h2>
            <p class="form-subtitle">{{ isLogin ? '登录您的账户继续观影之旅' : '加入我们开启精彩体验' }}</p>
          </div>

          <!-- Login Form -->
          <el-form v-if="isLogin" ref="loginFormRef" :model="loginForm" :rules="loginRules" class="auth-form">
            <el-form-item prop="username">
              <el-input
                v-model="loginForm.username"
                placeholder="用户名"
                prefix-icon="User"
                size="large"
                class="custom-input"
              />
            </el-form-item>
            <el-form-item prop="password">
              <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="密码"
                prefix-icon="Lock"
                size="large"
                show-password
                class="custom-input"
                @keyup.enter="handleLogin"
              />
            </el-form-item>
            <el-form-item>
              <el-button
                type="primary"
                size="large"
                class="submit-btn"
                :loading="loading"
                @click="handleLogin"
              >
                <span v-if="!loading">登录</span>
                <span v-else>登录中...</span>
              </el-button>
            </el-form-item>
            <div class="form-footer">
              <span class="footer-text">还没有账号？</span>
              <el-link type="primary" @click="toggleMode">立即注册</el-link>
            </div>
          </el-form>

          <!-- Register Form -->
          <el-form v-else ref="registerFormRef" :model="registerForm" :rules="registerRules" class="auth-form">
            <el-form-item prop="username">
              <el-input
                v-model="registerForm.username"
                placeholder="用户名"
                prefix-icon="User"
                size="large"
                class="custom-input"
              />
            </el-form-item>
            <el-form-item prop="password">
              <el-input
                v-model="registerForm.password"
                type="password"
                placeholder="密码"
                prefix-icon="Lock"
                size="large"
                show-password
                class="custom-input"
              />
            </el-form-item>
            <el-form-item prop="confirmPassword">
              <el-input
                v-model="registerForm.confirmPassword"
                type="password"
                placeholder="确认密码"
                prefix-icon="Lock"
                size="large"
                show-password
                class="custom-input"
              />
            </el-form-item>
            <el-form-item prop="nickname">
              <el-input
                v-model="registerForm.nickname"
                placeholder="昵称"
                prefix-icon="User"
                size="large"
                class="custom-input"
              />
            </el-form-item>
            <el-form-item prop="phone">
              <el-input
                v-model="registerForm.phone"
                placeholder="手机号"
                prefix-icon="Phone"
                size="large"
                class="custom-input"
              />
            </el-form-item>
            <el-form-item prop="email">
              <el-input
                v-model="registerForm.email"
                placeholder="邮箱"
                prefix-icon="Message"
                size="large"
                class="custom-input"
              />
            </el-form-item>
            <el-form-item>
              <el-button
                type="primary"
                size="large"
                class="submit-btn"
                :loading="loading"
                @click="handleRegister"
              >
                <span v-if="!loading">注册</span>
                <span v-else>注册中...</span>
              </el-button>
            </el-form-item>
            <div class="form-footer">
              <span class="footer-text">已有账号？</span>
              <el-link type="primary" @click="toggleMode">立即登录</el-link>
            </div>
          </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const isLogin = ref(true)
const loading = ref(false)

const loginFormRef = ref(null)
const registerFormRef = ref(null)

const loginForm = reactive({
  username: '',
  password: ''
})

const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  nickname: '',
  phone: '',
  email: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于 6 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

const toggleMode = () => {
  isLogin.value = !isLogin.value
  loginFormRef.value?.resetFields()
  registerFormRef.value?.resetFields()
}

const handleLogin = async () => {
  const valid = await loginFormRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await userStore.login(loginForm)
    ElMessage.success('登录成功')
    router.push('/')
  } catch (error) {
    ElMessage.error(error.message || '登录失败')
  } finally {
    loading.value = false
  }
}

const handleRegister = async () => {
  const valid = await registerFormRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await userStore.register(registerForm)
    ElMessage.success('注册成功，请登录')
    isLogin.value = true
    registerFormRef.value?.resetFields()
  } catch (error) {
    ElMessage.error(error.message || '注册失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
:root {
  --color-primary: #e94560;
  --color-dark: #1a1a2e;
  --color-darker: #0f0f1e;
  --color-gray: #16213e;
  --color-text: #ffffff;
  --color-text-muted: #a0a0b0;
  --font-display: 'Impact', 'Arial Black', sans-serif;
  --font-body: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
}

.login-page {
  position: relative;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, var(--color-darker) 0%, var(--color-dark) 50%, var(--color-gray) 100%);
  overflow: hidden;
}

.film-grain {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image: url("data:image/svg+xml,%3Csvg viewBox='0 0 200 200' xmlns='http://www.w3.org/2000/svg'%3E%3Cfilter id='noise'%3E%3CfeTurbulence type='fractalNoise' baseFrequency='0.9' numOctaves='4' stitchTiles='stitch'/%3E%3C/filter%3E%3Crect width='100%' height='100%' filter='url(%23noise)'/%3E%3C/svg%3E");
  opacity: 0.03;
  pointer-events: none;
  z-index: 1;
}

.login-container {
  position: relative;
  z-index: 2;
  display: flex;
  width: 90%;
  max-width: 1200px;
  min-height: 600px;
  background: rgba(22, 33, 62, 0.6);
  backdrop-filter: blur(20px);
  border-radius: 20px;
  border: 1px solid rgba(233, 69, 96, 0.2);
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.5);
  overflow: hidden;
}

.hero-section {
  flex: 1;
  position: relative;
  background: linear-gradient(135deg, rgba(233, 69, 96, 0.2) 0%, rgba(15, 15, 30, 0.8) 100%);
  padding: 60px 50px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  overflow: hidden;
}

.hero-content {
  position: relative;
  z-index: 2;
}

.hero-title {
  font-family: var(--font-display);
  font-size: 64px;
  line-height: 1;
  margin: 0 0 20px 0;
  letter-spacing: -2px;
}

.title-main {
  display: block;
  color: var(--color-text);
  text-shadow: 0 0 60px rgba(255, 255, 255, 0.3);
}

.title-accent {
  display: block;
  color: var(--color-primary);
  text-shadow: 0 0 60px rgba(233, 69, 96, 0.8);
  animation: glow 2s ease-in-out infinite alternate;
}

@keyframes glow {
  from {
    text-shadow: 0 0 60px rgba(233, 69, 96, 0.8);
  }
  to {
    text-shadow: 0 0 80px rgba(233, 69, 96, 1), 0 0 120px rgba(233, 69, 96, 0.6);
  }
}

.hero-subtitle {
  font-size: 18px;
  color: var(--color-text-muted);
  margin: 0 0 50px 0;
  font-weight: 300;
  letter-spacing: 2px;
}

.hero-stats {
  display: flex;
  gap: 40px;
}

.stat-item {
  display: flex;
  flex-direction: column;
}

.stat-number {
  font-family: var(--font-display);
  font-size: 36px;
  color: var(--color-primary);
  line-height: 1;
}

.stat-label {
  font-size: 14px;
  color: var(--color-text-muted);
  margin-top: 8px;
}

.hero-decoration {
  position: absolute;
  bottom: -100px;
  right: -100px;
  width: 300px;
  height: 300px;
  background: radial-gradient(circle, rgba(233, 69, 96, 0.3) 0%, transparent 70%);
  border-radius: 50%;
  filter: blur(40px);
}

.form-section {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.form-container {
  width: 100%;
  max-width: 400px;
}

.form-header {
  margin-bottom: 40px;
}

.form-title {
  font-family: var(--font-display);
  font-size: 36px;
  color: var(--color-text);
  margin: 0 0 10px 0;
  letter-spacing: -1px;
}

.form-subtitle {
  font-size: 14px;
  color: var(--color-text-muted);
  margin: 0;
}

.auth-form {
  margin-top: 30px;
}

.auth-form :deep(.el-form-item) {
  margin-bottom: 20px;
}

.custom-input :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  box-shadow: none;
  transition: all 0.3s;
}

.custom-input :deep(.el-input__wrapper:hover),
.custom-input :deep(.el-input__wrapper.is-focus) {
  background: rgba(255, 255, 255, 0.08);
  border-color: var(--color-primary);
  box-shadow: 0 0 20px rgba(233, 69, 96, 0.2);
}

.custom-input :deep(.el-input__inner) {
  color: var(--color-text);
  font-size: 15px;
}

.custom-input :deep(.el-input__inner::placeholder) {
  color: var(--color-text-muted);
}

.submit-btn {
  width: 100%;
  height: 50px;
  font-size: 16px;
  font-weight: 600;
  background: var(--color-primary);
  border: none;
  box-shadow: 0 10px 30px rgba(233, 69, 96, 0.3);
  transition: all 0.3s;
}

.submit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 15px 40px rgba(233, 69, 96, 0.4);
}

.submit-btn:active {
  transform: translateY(0);
}

.form-footer {
  text-align: center;
  margin-top: 20px;
}

.footer-text {
  color: var(--color-text-muted);
  font-size: 14px;
  margin-right: 8px;
}

:deep(.el-link--primary) {
  color: var(--color-primary);
  font-weight: 600;
}

:deep(.el-link--primary:hover) {
  color: #ff6b8a;
}

@media (max-width: 900px) {
  .login-container {
    flex-direction: column;
    width: 95%;
    min-height: auto;
  }

  .hero-section {
    padding: 40px 30px;
    min-height: 300px;
  }

  .hero-title {
    font-size: 48px;
  }

  .form-section {
    padding: 30px;
  }

  .form-title {
    font-size: 28px;
  }
}
</style>
