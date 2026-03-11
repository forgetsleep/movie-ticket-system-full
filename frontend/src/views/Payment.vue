<template>
  <div class="brutalist-cinema payment-page">
    <!-- Navigation -->
    <nav class="navbar">
      <div class="nav-grid">
        <button class="btn-nav" @click="goBack">← CANCEL</button>
        <div class="brand" @click="goHome">
          <span class="brand-bracket">[</span>
          <span class="brand-name">CINEMA</span>
          <span class="brand-bracket">]</span>
        </div>
      </div>
    </nav>

    <!-- Loading State -->
    <div v-if="loading" class="loading-screen">
      <div class="loading-text">LOADING</div>
      <div class="loading-bar"></div>
    </div>

    <!-- Error State -->
    <div v-else-if="error" class="brutalist-error">
      <div class="brutalist-error-title">{{ error }}</div>
      <button class="btn-brutal" @click="goBack">BACK TO ORDERS</button>
    </div>

    <!-- Payment Success -->
    <div v-else-if="paymentStatus === 'success'" class="payment-result success">
      <div class="result-icon">✓</div>
      <h1 class="result-title">PAYMENT SUCCESS</h1>
      <p class="result-message">Your order has been confirmed</p>

      <div class="order-info-mini">
        <div class="info-row">
          <span class="info-label">ORDER NO.</span>
          <span class="info-value">{{ orderInfo.orderNo }}</span>
        </div>
        <div class="info-row">
          <span class="info-label">AMOUNT</span>
          <span class="info-value">¥{{ orderInfo.finalAmount }}</span>
        </div>
      </div>

      <div class="result-actions">
        <button class="btn-brutal" @click="viewOrders">MY ORDERS</button>
        <button class="btn-brutal btn-primary" @click="goHome">BACK TO HOME</button>
      </div>
    </div>

    <!-- Payment Failed -->
    <div v-else-if="paymentStatus === 'failed'" class="payment-result failed">
      <div class="result-icon">✕</div>
      <h1 class="result-title">PAYMENT FAILED</h1>
      <p class="result-message">{{ errorMessage || 'Payment processing failed' }}</p>

      <div class="result-actions">
        <button class="btn-brutal" @click="goBack">CANCEL</button>
        <button class="btn-brutal btn-primary" @click="retryPayment">RETRY</button>
      </div>
    </div>

    <!-- Main Payment Content -->
    <div v-else class="payment-container">
      <!-- Order Summary -->
      <section class="payment-section">
        <h2 class="brutalist-title">ORDER SUMMARY</h2>

        <div class="order-card">
          <div class="order-movie">
            <div class="movie-poster-small" :style="{ backgroundImage: `url(${orderInfo.moviePoster})` }"></div>
            <div class="movie-details-compact">
              <h3 class="movie-title-pay">{{ orderInfo.movieTitle }}</h3>
              <div class="movie-meta-compact">
                <span>{{ orderInfo.cinemaName }}</span>
                <span class="separator">//</span>
                <span>{{ orderInfo.hallName }}</span>
              </div>
              <div class="movie-time">{{ formatDateTime(orderInfo.startTime) }}</div>
              <div class="movie-seats">{{ orderInfo.seats }}</div>
            </div>
          </div>

          <div class="order-total">
            <div class="total-label">TOTAL AMOUNT</div>
            <div class="total-amount">¥{{ orderInfo.finalAmount }}</div>
            <div class="total-count">{{ orderInfo.ticketCount }} TICKETS</div>
          </div>
        </div>
      </section>

      <!-- Payment Method -->
      <section class="payment-section">
        <h2 class="brutalist-title">PAYMENT METHOD</h2>

        <div class="payment-methods">
          <label
            class="method-option"
            :class="{ 'method-selected': paymentMethod === 'alipay' }"
          >
            <input type="radio" value="alipay" v-model="paymentMethod">
            <div class="method-content">
              <div class="method-icon alipay">支</div>
              <div class="method-info">
                <div class="method-name">ALIPAY</div>
                <div class="method-desc">支付宝支付</div>
              </div>
            </div>
            <div class="method-check"></div>
          </label>

          <label
            class="method-option"
            :class="{ 'method-selected': paymentMethod === 'wechat' }"
          >
            <input type="radio" value="wechat" v-model="paymentMethod">
            <div class="method-content">
              <div class="method-icon wechat">微</div>
              <div class="method-info">
                <div class="method-name">WECHAT PAY</div>
                <div class="method-desc">微信支付</div>
              </div>
            </div>
            <div class="method-check"></div>
          </label>
        </div>
      </section>

      <!-- Countdown Timer -->
      <section class="payment-section">
        <div class="countdown-box">
          <div class="countdown-label">PAYMENT DEADLINE</div>
          <div class="countdown-time">
            <span class="time-value">{{ formatTime(countdown) }}</span>
          </div>
          <div class="countdown-bar">
            <div class="countdown-progress" :style="{ width: `${progressPercent}%` }"></div>
          </div>
        </div>
      </section>

      <!-- QR Code / Payment Button -->
      <section class="payment-section action-section">
        <div class="payment-action">
          <div v-if="showQrCode" class="qr-code-container">
            <div class="qr-placeholder">
              <div class="qr-pattern">
                <div class="qr-corner qr-tl"></div>
                <div class="qr-corner qr-tr"></div>
                <div class="qr-corner qr-bl"></div>
                <div class="qr-corner qr-br"></div>
                <div class="qr-center"></div>
              </div>
            </div>
            <div class="qr-hint">SCAN TO PAY</div>
            <div class="qr-countdown">Expires in {{ formatTime(countdown) }}</div>
          </div>

          <button
            v-else
            class="btn-brutal btn-pay"
            @click="handlePay"
            :disabled="processing || countdown <= 0"
          >
            <span v-if="processing">PROCESSING...</span>
            <span v-else>PAY NOW ¥{{ orderInfo.finalAmount }}</span>
          </button>
        </div>

        <div class="payment-note">
          <p>By completing this payment, you agree to our Terms of Service</p>
          <p>Order will be cancelled if payment is not completed within the time limit</p>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getOrderDetail } from '@/api/order'
import { getPaymentStatus, mockPaymentSuccess } from '@/api/payment'

const router = useRouter()
const route = useRoute()

// State
const loading = ref(true)
const error = ref(null)
const processing = ref(false)
const paymentStatus = ref('pending') // pending, success, failed
const errorMessage = ref('')
const paymentMethod = ref('alipay')
const showQrCode = ref(false)

const orderInfo = ref({})
const countdown = ref(900) // 15 minutes in seconds
const countdownInterval = ref(null)
const orderCreateTime = ref(null)

// Computed
const progressPercent = computed(() => {
  return (countdown.value / 900) * 100
})

// Robust date parser for multiple formats
const parseOrderCreateTime = (createTime) => {
  if (!createTime) return null

  // If it's already a timestamp number
  if (typeof createTime === 'number') {
    return createTime
  }

  // If it's a Date object
  if (createTime instanceof Date) {
    return createTime.getTime()
  }

  // If it's a string, try different formats
  if (typeof createTime === 'string') {
    // Replace space with T to standardize (handles "2024-01-15 14:30:00" and "2024-01-15T14:30:00")
    const standardized = createTime.replace(' ', 'T')
    const parsed = new Date(standardized).getTime()

    if (!isNaN(parsed)) {
      return parsed
    }

    // Try parsing as-is (fallback)
    const fallback = new Date(createTime).getTime()
    if (!isNaN(fallback)) {
      return fallback
    }
  }

  // If it's an array format from Jackson: [2024,1,15,14,30,0]
  if (Array.isArray(createTime) && createTime.length >= 6) {
    const [year, month, day, hour, minute, second] = createTime
    return new Date(year, month - 1, day, hour, minute, second).getTime()
  }

  return null
}

// Methods
const loadOrder = async () => {
  try {
    loading.value = true
    error.value = null

    const orderId = route.query.orderId
    if (!orderId) {
      error.value = 'MISSING ORDER ID'
      return
    }

    const res = await getOrderDetail(orderId)
    orderInfo.value = formatOrderInfo(res.data)

    // 保存订单创建时间用于倒计时 (使用robust解析器)
    if (res.data.createTime) {
      orderCreateTime.value = parseOrderCreateTime(res.data.createTime)
      console.log('Payment: Parsed orderCreateTime', {
        input: res.data.createTime,
        parsed: orderCreateTime.value
      })
    }

    // 检查订单状态
    if (res.data.status === 1) {
      paymentStatus.value = 'success'
    } else if (res.data.status === 2) {
      paymentStatus.value = 'cancelled'
      error.value = 'ORDER CANCELLED'
    } else if (res.data.status === 3) {
      paymentStatus.value = 'cancelled'
      error.value = 'ORDER REFUNDED'
    }
  } catch (err) {
    console.error('加载订单失败:', err)
    error.value = 'FAILED TO LOAD ORDER'
  } finally {
    loading.value = false
  }
}

const formatOrderInfo = (data) => {
  // 格式化座位信息
  let formattedSeats = '--'
  if (data.seats) {
    try {
      // 如果是字符串，先解析
      const seatsArray = typeof data.seats === 'string' ? JSON.parse(data.seats) : data.seats
      // 格式化为 H8, H9 这样的格式
      formattedSeats = seatsArray
        .map(seat => {
          const row = seat.row || seat.seatRow
          const col = seat.col || seat.seatCol
          const rowLabel = String.fromCharCode(64 + (parseInt(row) || 1))
          return `${rowLabel}${col}`
        })
        .join(', ')
    } catch (e) {
      console.error('Failed to format seats:', e)
      formattedSeats = data.seats
    }
  }

  return {
    orderNo: data.orderNo,
    movieTitle: data.movieTitle,
    moviePoster: data.moviePoster,
    cinemaName: data.cinemaName,
    hallName: data.hallName,
    startTime: data.startTime,
    seats: formattedSeats,
    ticketCount: data.ticketCount,
    finalAmount: data.finalAmount
  }
}

const formatDateTime = (dateStr) => {
  if (!dateStr) return '--'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const formatTime = (seconds) => {
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`
}

const startCountdown = () => {
  // Clear any existing interval first
  if (countdownInterval.value) {
    clearInterval(countdownInterval.value)
  }

  // 根据订单创建时间计算剩余时间
  if (orderCreateTime.value) {
    const now = Date.now()
    const elapsed = Math.floor((now - orderCreateTime.value) / 1000)
    const remaining = 900 - elapsed // 15 minutes = 900 seconds

    console.log('Payment: Countdown calculation', {
      orderCreateTime: new Date(orderCreateTime.value).toLocaleString(),
      now: new Date(now).toLocaleString(),
      elapsed,
      remaining,
      finalValue: Math.max(0, remaining)
    })

    // Always set countdown value (even if 0 or negative)
    countdown.value = Math.max(0, remaining)

    if (remaining <= 0) {
      paymentStatus.value = 'failed'
      errorMessage.value = 'Payment timeout'
      return
    }
  } else {
    console.warn('Payment: No orderCreateTime available, countdown may not work correctly')
  }

  // 开始倒计时
  countdownInterval.value = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) {
      clearInterval(countdownInterval.value)
      paymentStatus.value = 'failed'
      errorMessage.value = 'Payment timeout'
    }

    // Debug: log every 10 seconds
    if (countdown.value % 10 === 0) {
      console.log(`Payment: Countdown: ${countdown.value}s`)
    }
  }, 1000)
}

const handlePay = async () => {
  try {
    processing.value = true

    // 模拟支付成功（实际项目中应该调用真实支付API）
    await mockPaymentSuccess(orderInfo.value.orderNo)

    // 轮询支付状态
    pollPaymentStatus()
  } catch (err) {
    console.error('支付失败:', err)
    processing.value = false
  }
}

const pollPaymentStatus = async () => {
  const maxAttempts = 20
  let attempts = 0

  const poll = setInterval(async () => {
    attempts++

    try {
      const res = await getPaymentStatus(orderInfo.value.orderNo)

      if (res.data.status === 'success') {
        clearInterval(poll)
        processing.value = false
        paymentStatus.value = 'success'
      } else if (res.data.status === 'failed' || res.data.status === 'cancelled') {
        clearInterval(poll)
        processing.value = false
        paymentStatus.value = 'failed'
        errorMessage.value = res.data.message || 'Payment failed'
      } else if (attempts >= maxAttempts) {
        clearInterval(poll)
        processing.value = false
        paymentStatus.value = 'failed'
        errorMessage.value = 'Payment timeout'
      }
    } catch (err) {
      console.error('查询支付状态失败:', err)
    }
  }, 2000)
}

const retryPayment = () => {
  paymentStatus.value = 'pending'
  errorMessage.value = ''
  // 重新计算剩余时间，而不是重置为900
  startCountdown()
}

const viewOrders = () => {
  router.push('/user-center')
}

const goBack = () => {
  router.back()
}

const goHome = () => {
  router.push('/')
}

// Lifecycle
onMounted(() => {
  loadOrder()
  if (paymentStatus.value === 'pending') {
    startCountdown()
  }
})

onUnmounted(() => {
  if (countdownInterval.value) {
    clearInterval(countdownInterval.value)
  }
})
</script>

<style scoped>
@import '@/styles/brutalist.css';

.payment-page {
  min-height: 100vh;
  padding-bottom: 40px;
  background: var(--color-bg);
}

/* Navigation */
.navbar {
  border-bottom: var(--border-thick);
  background: var(--color-bg);
}

.nav-grid {
  max-width: 1400px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 20px;
  padding: 16px 20px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 4px;
  cursor: pointer;
  user-select: none;
}

.brand-bracket {
  font-family: var(--font-display);
  font-size: 28px;
  color: var(--color-accent);
  font-weight: 900;
}

.brand-name {
  font-family: var(--font-display);
  font-size: 28px;
  color: var(--color-text);
  font-weight: 900;
  letter-spacing: 2px;
}

.btn-nav {
  font-family: var(--font-mono);
  font-size: 13px;
  font-weight: 700;
  letter-spacing: 2px;
  padding: 10px 20px;
  background: var(--color-surface);
  color: var(--color-text);
  border: var(--border-thick);
  cursor: pointer;
  transition: all var(--transition-fast);
  text-transform: uppercase;
}

.btn-nav:hover {
  background: var(--color-accent2);
  color: #fff;
  border-color: var(--color-accent2);
}

/* Payment Container */
.payment-container {
  max-width: 800px;
  margin: 0 auto;
}

.payment-section {
  padding: var(--space-xl) var(--space-md);
  border-bottom: var(--border-thick);
}

.brutalist-title {
  font-family: var(--font-display);
  font-size: 28px;
  font-weight: 900;
  letter-spacing: 2px;
  margin-bottom: var(--space-lg);
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.brutalist-title::before {
  content: '///';
  color: var(--color-accent);
}

/* Order Card */
.order-card {
  padding: var(--space-lg);
  background: var(--color-surface);
  border: var(--border-thick);
}

.order-movie {
  display: flex;
  gap: var(--space-md);
  margin-bottom: var(--space-md);
}

.movie-poster-small {
  width: 80px;
  height: 120px;
  background-size: cover;
  background-position: center;
  border: var(--border-thick);
  flex-shrink: 0;
}

.movie-details-compact {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.movie-title-pay {
  font-family: var(--font-display);
  font-size: 20px;
  font-weight: 900;
  letter-spacing: 1px;
}

.movie-meta-compact {
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--color-text-dim);
  display: flex;
  align-items: center;
  gap: 8px;
}

.separator {
  color: var(--color-border);
}

.movie-time {
  font-family: var(--font-mono);
  font-size: 14px;
  font-weight: 700;
  color: var(--color-accent);
}

.movie-seats {
  font-family: var(--font-display);
  font-size: 14px;
  color: var(--color-text-dim);
}

.order-total {
  padding-top: var(--space-md);
  border-top: var(--border-thick);
  text-align: center;
}

.total-label {
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--color-text-dim);
  letter-spacing: 2px;
  margin-bottom: 8px;
}

.total-amount {
  font-family: var(--font-display);
  font-size: 48px;
  font-weight: 900;
  color: var(--color-accent);
  letter-spacing: 2px;
  margin-bottom: 4px;
}

.total-count {
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--color-text-dim);
}

/* Payment Methods */
.payment-methods {
  display: flex;
  flex-direction: column;
  gap: var(--space-md);
}

.method-option {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--space-md);
  background: var(--color-surface);
  border: var(--border-thick);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.method-option:hover {
  border-color: var(--color-accent);
}

.method-option.method-selected {
  border-color: var(--color-accent);
  background: var(--color-bg);
  box-shadow: 0 0 15px rgba(0, 255, 136, 0.3);
}

.method-option input[type="radio"] {
  display: none;
}

.method-content {
  display: flex;
  align-items: center;
  gap: var(--space-md);
}

.method-icon {
  width: 50px;
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-family: var(--font-display);
  font-size: 24px;
  font-weight: 900;
  color: #fff;
  border: 2px solid;
}

.method-icon.alipay {
  background: #1677ff;
  border-color: #1677ff;
}

.method-icon.wechat {
  background: #07c160;
  border-color: #07c160;
}

.method-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.method-name {
  font-family: var(--font-display);
  font-size: 16px;
  font-weight: 700;
  letter-spacing: 1px;
}

.method-desc {
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--color-text-dim);
}

.method-check {
  width: 24px;
  height: 24px;
  border: 2px solid var(--color-border);
  position: relative;
}

.method-option.method-selected .method-check {
  border-color: var(--color-accent);
  background: var(--color-accent);
}

.method-option.method-selected .method-check::after {
  content: '✓';
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  font-size: 16px;
  color: #000;
}

/* Countdown */
.countdown-box {
  padding: var(--space-lg);
  background: var(--color-surface);
  border: var(--border-thick);
  text-align: center;
}

.countdown-label {
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--color-text-dim);
  letter-spacing: 2px;
  margin-bottom: 12px;
}

.countdown-time {
  margin-bottom: var(--space-md);
}

.time-value {
  font-family: var(--font-display);
  font-size: 56px;
  font-weight: 900;
  color: var(--color-accent2);
  letter-spacing: 4px;
}

.countdown-bar {
  height: 4px;
  background: var(--color-bg);
  position: relative;
  overflow: hidden;
}

.countdown-progress {
  height: 100%;
  background: var(--color-accent);
  transition: width 1s linear;
}

/* QR Code */
.payment-action {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-md);
}

.qr-code-container {
  text-align: center;
}

.qr-placeholder {
  width: 200px;
  height: 200px;
  background: #fff;
  border: var(--border-thick);
  padding: 20px;
  margin-bottom: var(--space-md);
}

.qr-pattern {
  width: 100%;
  height: 100%;
  position: relative;
  background:
    repeating-linear-gradient(0deg, transparent, transparent 8px, #000 8px, #000 16px),
    repeating-linear-gradient(90deg, transparent, transparent 8px, #000 8px, #000 16px);
}

.qr-corner {
  position: absolute;
  width: 40px;
  height: 40px;
  background: #000;
}

.qr-tl { top: 0; left: 0; }
.qr-tr { top: 0; right: 0; }
.qr-bl { bottom: 0; left: 0; }
.qr-br { bottom: 0; right: 0; }

.qr-center {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 40px;
  height: 40px;
  background: #000;
  border-radius: 4px;
}

.qr-hint {
  font-family: var(--font-mono);
  font-size: 14px;
  font-weight: 700;
  color: var(--color-text);
  letter-spacing: 2px;
  margin-bottom: 8px;
}

.qr-countdown {
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--color-accent2);
}

/* Pay Button */
.btn-pay {
  width: 100%;
  padding: 24px;
  font-size: 18px;
}

.btn-pay:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* Payment Note */
.payment-note {
  margin-top: var(--space-md);
  text-align: center;
}

.payment-note p {
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--color-text-dim);
  letter-spacing: 1px;
  margin: 4px 0;
}

/* Result Page */
.payment-result {
  max-width: 600px;
  margin: 60px auto;
  padding: var(--space-xl);
  text-align: center;
}

.result-icon {
  font-family: var(--font-display);
  font-size: 80px;
  font-weight: 900;
  margin-bottom: var(--space-lg);
}

.payment-result.success .result-icon {
  color: var(--color-accent);
}

.payment-result.failed .result-icon {
  color: var(--color-accent2);
}

.result-title {
  font-family: var(--font-display);
  font-size: 36px;
  font-weight: 900;
  letter-spacing: 2px;
  margin-bottom: var(--space-md);
}

.result-message {
  font-family: var(--font-mono);
  font-size: 14px;
  color: var(--color-text-dim);
  margin-bottom: var(--space-xl);
}

.order-info-mini {
  padding: var(--space-lg);
  background: var(--color-surface);
  border: var(--border-thick);
  margin-bottom: var(--space-xl);
}

.info-row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
}

.info-label {
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--color-text-dim);
  letter-spacing: 2px;
}

.info-value {
  font-family: var(--font-display);
  font-size: 14px;
  font-weight: 700;
}

.result-actions {
  display: flex;
  gap: var(--space-md);
}

.result-actions .btn-brutal {
  flex: 1;
}

/* Responsive */
@media (max-width: 768px) {
  .time-value {
    font-size: 40px;
  }

  .order-movie {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }

  .movie-poster-small {
    width: 120px;
    height: 180px;
  }

  .result-actions {
    flex-direction: column;
  }

  .brutalist-title {
    font-size: 24px;
  }
}
</style>
