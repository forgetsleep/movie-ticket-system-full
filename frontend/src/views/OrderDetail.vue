<template>
  <div class="brutalist-cinema order-detail-page">
    <!-- Navigation -->
    <nav class="navbar">
      <div class="nav-grid">
        <button class="btn-nav" @click="goBack">← BACK</button>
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
      <button class="btn-brutal" @click="loadOrderDetail">RETRY</button>
    </div>

    <!-- Main Content -->
    <div v-else class="order-detail-container">
      <!-- Order Status -->
      <section class="status-section">
        <div class="status-header">
          <h1 class="status-title">ORDER #{{ order.orderNo }}</h1>
          <div :class="['status-badge', `status-${order.status}`]">
            {{ getStatusText(order.status) }}
          </div>
        </div>
        <div class="status-time">
          Created: {{ formatDateTime(order.createTime) }}
        </div>
      </section>

      <!-- Countdown Timer for Pending Orders -->
      <div v-if="isPendingOrder && !isExpired" class="countdown-banner">
        <div class="countdown-label">⏰ PAYMENT DEADLINE</div>
        <div class="countdown-time">{{ countdownDisplay }}</div>
        <div class="countdown-text">Please complete payment within 15 minutes</div>
      </div>

      <!-- Expired Banner -->
      <div v-if="isExpired" class="expired-banner">
        <div class="expired-icon">⚠️</div>
        <div class="expired-text">Order has expired. Please create a new order.</div>
      </div>

      <!-- Movie Info -->
      <section class="movie-section">
        <h2 class="brutalist-title">MOVIE INFO</h2>
        <div class="movie-card">
          <div class="movie-poster" :style="{ backgroundImage: `url(${order.moviePoster})` }"></div>
          <div class="movie-details">
            <h3 class="movie-title">{{ order.movieTitle }}</h3>
            <div class="meta-grid">
              <div class="meta-item">
                <span class="meta-label">CINEMA</span>
                <span class="meta-value">{{ order.cinemaName }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">HALL</span>
                <span class="meta-value">{{ order.hallName }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">TIME</span>
                <span class="meta-value">{{ formatDateTime(order.startTime) }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">SEATS</span>
                <span class="meta-value seats">{{ formatSeats(order.seats) }}</span>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- Price Details -->
      <section class="price-section">
        <h2 class="brutalist-title">PRICE DETAILS</h2>
        <div class="price-breakdown">
          <div class="price-row">
            <span class="price-label">TICKETS ({{ order.ticketCount }})</span>
            <span class="price-value">¥{{ order.originalAmount }}</span>
          </div>
          <div v-if="order.discountAmount > 0" class="price-row discount">
            <span class="price-label">DISCOUNT</span>
            <span class="price-value">-¥{{ order.discountAmount }}</span>
          </div>
          <div v-if="order.pointsUsed > 0" class="price-row discount">
            <span class="price-label">POINTS USED</span>
            <span class="price-value">-¥{{ (order.pointsUsed / 100).toFixed(2) }}</span>
          </div>
          <div class="price-row total">
            <span class="price-label">TOTAL PAID</span>
            <span class="price-value total-price">¥{{ order.finalAmount }}</span>
          </div>
        </div>
      </section>

      <!-- Actions -->
      <section class="action-section">
        <div v-if="order.status === 0" class="action-buttons">
          <button class="btn-brutal btn-pay" @click="goToPayment">
            PAY NOW →
          </button>
          <button class="btn-brutal btn-cancel" @click="handleCancel">
            CANCEL ORDER
          </button>
        </div>
        <div v-else-if="order.status === 1" class="success-message">
          <div class="success-icon">✓</div>
          <div class="success-text">Payment completed successfully</div>
          <div class="action-buttons">
            <button class="btn-brutal" @click="viewTicket">
              VIEW TICKET
            </button>
            <button class="btn-brutal btn-refund" @click="showRefundDialog = true">
              REQUEST REFUND
            </button>
          </div>
        </div>
        <div v-else-if="order.status === 2" class="cancelled-message">
          <div class="cancelled-icon">✕</div>
          <div class="cancelled-text">Order has been cancelled</div>
        </div>
        <div v-else-if="order.status === 3" class="refunded-message">
          <div class="refunded-icon">↺</div>
          <div class="refunded-text">Order has been refunded</div>
        </div>
      </section>
    </div>

    <!-- Refund Dialog -->
    <div v-if="showRefundDialog" class="dialog-overlay" @click.self="showRefundDialog = false">
      <div class="dialog-box">
        <div class="dialog-header">
          <h3>REQUEST REFUND</h3>
          <button class="dialog-close" @click="showRefundDialog = false">×</button>
        </div>

        <div class="dialog-body">
          <div class="form-group">
            <label class="form-label">REFUND REASON</label>
            <select v-model="refundForm.reason" class="form-select">
              <option value="">Please select a reason</option>
              <option value="Change of plans">Change of plans</option>
              <option value="Schedule conflict">Schedule conflict</option>
              <option value="Duplicate order">Duplicate order</option>
              <option value="Other">Other</option>
            </select>
          </div>

          <div class="refund-notice">
            <div class="notice-icon">⚠</div>
            <div class="notice-text">
              Refunds are only allowed at least {{ refundTimeLimit }} minutes before showtime.
              Points and coupons will be returned to your account.
            </div>
          </div>
        </div>

        <div class="dialog-footer">
          <button class="btn-cancel" @click="showRefundDialog = false">CANCEL</button>
          <button class="btn-submit btn-submit-refund" @click="handleRefund" :disabled="refunding">
            {{ refunding ? 'PROCESSING...' : 'SUBMIT REFUND' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getOrderDetail, cancelOrder } from '@/api/order'
import { requestRefund } from '@/api/refund'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()

// State
const loading = ref(true)
const error = ref(null)
const order = ref({})
const showRefundDialog = ref(false)
const refunding = ref(false)
const refundTimeLimit = ref(30) // 30 minutes

const refundForm = ref({
  reason: ''
})

// Countdown timer (for pending orders)
const countdown = ref(0)
const timerInterval = ref(null)
const isExpired = ref(false)

// Methods
const loadOrderDetail = async () => {
  try {
    loading.value = true
    error.value = null

    const orderId = route.query.orderId
    if (!orderId) {
      error.value = 'MISSING ORDER ID'
      return
    }

    const res = await getOrderDetail(orderId)
    order.value = res.data

    // Start countdown if order is pending
    if (order.value.status === 0) {
      startCountdown()
    }
  } catch (err) {
    console.error('Failed to load order:', err)
    error.value = 'FAILED TO LOAD ORDER'
  } finally {
    loading.value = false
  }
}

const getStatusText = (status) => {
  const texts = {
    0: 'PENDING PAYMENT',
    1: 'PAID',
    2: 'CANCELLED',
    3: 'REFUNDED'
  }
  return texts[status] || 'UNKNOWN'
}

const formatDateTime = (dateStr) => {
  if (!dateStr) return '--'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const formatSeats = (seats) => {
  if (!seats) return '--'
  try {
    const seatsArray = typeof seats === 'string' ? JSON.parse(seats) : seats
    return seatsArray.map(s => {
      const row = String.fromCharCode(64 + s.row)
      return `${row}${s.col}`
    }).join(', ')
  } catch {
    return seats
  }
}

const handleRefund = async () => {
  if (!refundForm.value.reason) {
    ElMessage.error('请选择退款原因')
    return
  }

  if (!confirm('确定要申请退款吗？退款后积分和优惠券将返还到您的账户。')) {
    return
  }

  try {
    refunding.value = true
    await requestRefund({
      orderId: order.value.id,
      reason: refundForm.value.reason
    })

    ElMessage.success('退款申请成功')
    showRefundDialog.value = false

    // Reload order details
    await loadOrderDetail()
  } catch (err) {
    console.error('Refund error:', err)
    const errorMsg = err.response?.data?.message || err.message || '退款申请失败'
    ElMessage.error(errorMsg)
  } finally {
    refunding.value = false
  }
}

const goToPayment = () => {
  router.push({
    path: '/payment',
    query: {
      orderId: order.value.id,
      orderNo: order.value.orderNo
    }
  })
}

const handleCancel = async () => {
  if (!confirm('Are you sure you want to cancel this order?')) return

  try {
    await cancelOrder(order.value.id)
    order.value.status = 2
    alert('Order cancelled successfully')
  } catch (err) {
    alert('Failed to cancel order: ' + (err.message || 'Unknown error'))
  }
}

const viewTicket = () => {
  router.push({
    path: '/ticket',
    query: {
      orderId: order.value.id
    }
  })
}

const goBack = () => {
  router.back()
}

const goHome = () => {
  router.push('/')
}

// Computed for countdown display
const countdownDisplay = computed(() => {
  if (countdown.value <= 0) return '00:00'
  const minutes = Math.floor(countdown.value / 60)
  const seconds = countdown.value % 60
  return `${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}`
})

// Check if order is pending payment
const isPendingOrder = computed(() => {
  return order.value.status === 0
})

// Parse date with support for multiple formats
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

// Start countdown for pending orders
const startCountdown = () => {
  // Clear any existing interval first
  if (timerInterval.value) {
    clearInterval(timerInterval.value)
  }

  if (!order.value.createTime) return

  console.log('OrderDetail: Starting countdown for order', {
    id: order.value.id,
    createTime: order.value.createTime,
    createTimeType: typeof order.value.createTime
  })

  // Calculate remaining time (15 minutes - elapsed time)
  const createdTime = parseOrderCreateTime(order.value.createTime)

  console.log('OrderDetail: Date parsing:', {
    input: order.value.createTime,
    parsed: createdTime,
    parsedDate: createdTime ? new Date(createdTime).toLocaleString() : null,
    isValid: createdTime !== null
  })

  if (createdTime === null) {
    console.error('OrderDetail: Failed to parse createTime')
    countdown.value = 0
    isExpired.value = true
    return
  }

  const now = Date.now()
  const elapsed = Math.floor((now - createdTime) / 1000)
  const remaining = 900 - elapsed // 15 minutes = 900 seconds

  console.log('OrderDetail: Countdown calculation:', {
    createdTime: new Date(createdTime).toLocaleString(),
    now: new Date(now).toLocaleString(),
    elapsed,
    remaining,
    finalValue: Math.max(0, remaining)
  })

  // Always set countdown value (even if 0 or negative)
  countdown.value = Math.max(0, remaining)

  if (countdown.value === 0) {
    isExpired.value = true
    return
  }

  // Start timer
  timerInterval.value = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) {
      clearInterval(timerInterval.value)
      isExpired.value = true
      // Reload order to check status
      loadOrderDetail()
    }

    // Debug: log every 10 seconds
    if (countdown.value % 10 === 0) {
      console.log(`OrderDetail: Countdown: ${countdown.value}s`)
    }
  }, 1000)
}

// Lifecycle
onMounted(() => {
  loadOrderDetail()
})

onUnmounted(() => {
  if (timerInterval.value) {
    clearInterval(timerInterval.value)
  }
})
</script>

<style scoped>
@import '@/styles/brutalist.css';

.order-detail-page {
  min-height: 100vh;
  background: var(--color-bg);
}

/* Navigation */
.navbar {
  border-bottom: var(--border-thick);
  background: var(--color-bg);
}

.nav-grid {
  max-width: 1200px;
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
  background: var(--color-accent);
  color: #000;
  border-color: var(--color-accent);
}

/* Container */
.order-detail-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: var(--space-xl) var(--space-md);
}

/* Countdown Banner */
.countdown-banner {
  background: linear-gradient(135deg, #ff0066 0%, #ff3366 100%);
  color: #fff;
  padding: var(--space-lg);
  margin-bottom: var(--space-xl);
  border: var(--border-thick);
  box-shadow: var(--shadow-hard);
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: var(--space-md);
  flex-wrap: wrap;
}

.countdown-label {
  font-family: var(--font-mono);
  font-size: 14px;
  font-weight: 700;
  letter-spacing: 2px;
}

.countdown-time {
  font-family: var(--font-display);
  font-size: 42px;
  font-weight: 900;
  letter-spacing: 4px;
  text-shadow: 4px 4px 0 rgba(0, 0, 0, 0.3);
}

.countdown-text {
  font-family: var(--font-mono);
  font-size: 12px;
  letter-spacing: 1px;
  opacity: 0.9;
  text-align: right;
}

/* Expired Banner */
.expired-banner {
  background: linear-gradient(135deg, #666 0%, #888 100%);
  color: #fff;
  padding: var(--space-lg);
  margin-bottom: var(--space-xl);
  border: var(--border-thick);
  box-shadow: var(--shadow-hard);
  display: flex;
  align-items: center;
  gap: var(--space-md);
  animation: pulse 2s infinite;
}

.expired-icon {
  font-size: 32px;
}

.expired-text {
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 1px;
}

/* Section */
section {
  margin-bottom: var(--space-xl);
}

.brutalist-title {
  font-family: var(--font-display);
  font-size: 24px;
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

/* Status Section */
.status-section {
  padding: var(--space-xl);
  background: var(--color-surface);
  border: var(--border-thick);
  text-align: center;
}

.status-header {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: var(--space-md);
  margin-bottom: var(--space-sm);
}

.status-title {
  font-family: var(--font-display);
  font-size: 28px;
  font-weight: 900;
  color: var(--color-text);
  letter-spacing: 2px;
}

.status-badge {
  font-family: var(--font-mono);
  font-size: 12px;
  font-weight: 700;
  padding: 8px 16px;
  letter-spacing: 2px;
  text-transform: uppercase;
}

.status-badge.status-0 {
  background: var(--color-accent2);
  color: #fff;
}

.status-badge.status-1 {
  background: #4ade80;
  color: #000;
}

.status-badge.status-2,
.status-badge.status-3 {
  background: #666;
  color: #fff;
}

.status-time {
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--color-text-dim);
  letter-spacing: 2px;
}

/* Movie Section */
.movie-card {
  display: grid;
  grid-template-columns: auto 1fr;
  gap: var(--space-lg);
  padding: var(--space-xl);
  background: var(--color-surface);
  border: var(--border-thick);
}

.movie-poster {
  width: 120px;
  height: 180px;
  background-size: cover;
  background-position: center;
  border: var(--border-thick);
}

.movie-details {
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: var(--space-md);
}

.movie-title {
  font-family: var(--font-display);
  font-size: 24px;
  font-weight: 900;
  color: var(--color-text);
  letter-spacing: 1px;
  margin: 0;
}

.meta-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: var(--space-md);
}

.meta-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.meta-label {
  font-family: var(--font-mono);
  font-size: 10px;
  color: var(--color-text-dim);
  letter-spacing: 2px;
  text-transform: uppercase;
}

.meta-value {
  font-family: var(--font-mono);
  font-size: 14px;
  color: var(--color-text);
}

.meta-value.seats {
  color: var(--color-accent);
  font-weight: 700;
}

/* Price Section */
.price-breakdown {
  padding: var(--space-xl);
  background: var(--color-surface);
  border: var(--border-thick);
}

.price-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--space-md) 0;
  border-bottom: 2px solid var(--color-border);
}

.price-row:last-child {
  border-bottom: none;
}

.price-label {
  font-family: var(--font-mono);
  font-size: 14px;
  color: var(--color-text-dim);
  letter-spacing: 2px;
}

.price-value {
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 700;
  color: var(--color-text);
}

.price-row.discount .price-value {
  color: var(--color-accent);
}

.price-row.total {
  padding-top: var(--space-lg);
  border-top: var(--border-thick);
  border-bottom: none;
  margin-top: var(--space-sm);
}

.total-price {
  font-size: 32px;
  color: var(--color-accent);
}

/* Action Section */
.action-buttons {
  display: flex;
  gap: var(--space-md);
}

.btn-brutal {
  flex: 1;
  font-family: var(--font-display);
  font-size: 14px;
  font-weight: 900;
  letter-spacing: 2px;
  padding: 16px 32px;
  background: var(--color-surface);
  color: var(--color-text);
  border: var(--border-thick);
  cursor: pointer;
  transition: all var(--transition-fast);
  text-transform: uppercase;
  box-shadow: var(--shadow-hard);
}

.btn-brutal:hover {
  background: var(--color-accent);
  color: #000;
  transform: translate(-2px, -2px);
  box-shadow: 8px 8px 0 var(--color-accent);
}

.btn-pay {
  background: var(--color-accent);
  color: #000;
}

.btn-cancel {
  border-color: var(--color-accent2);
}

.btn-cancel:hover {
  background: var(--color-accent2);
  box-shadow: 8px 8px 0 var(--color-accent2);
}

.success-message,
.cancelled-message {
  padding: var(--space-xl);
  background: var(--color-surface);
  border: var(--border-thick);
  text-align: center;
}

.success-icon {
  font-family: var(--font-display);
  font-size: 64px;
  color: #4ade80;
  margin-bottom: var(--space-md);
}

.success-text {
  font-family: var(--font-mono);
  font-size: 14px;
  color: var(--color-text-dim);
  letter-spacing: 2px;
  margin-bottom: var(--space-lg);
}

.cancelled-icon {
  font-family: var(--font-display);
  font-size: 64px;
  color: #666;
  margin-bottom: var(--space-md);
}

.cancelled-text {
  font-family: var(--font-mono);
  font-size: 14px;
  color: var(--color-text-dim);
  letter-spacing: 2px;
  margin-bottom: var(--space-lg);
}

.refunded-message {
  padding: var(--space-xl);
  background: var(--color-surface);
  border: var(--border-thick);
  text-align: center;
}

.refunded-icon {
  font-family: var(--font-display);
  font-size: 64px;
  color: var(--color-accent2);
  margin-bottom: var(--space-md);
}

.refunded-text {
  font-family: var(--font-mono);
  font-size: 14px;
  color: var(--color-text-dim);
  letter-spacing: 2px;
  margin-bottom: var(--space-lg);
}

.btn-refund {
  border-color: var(--color-accent2);
}

.btn-refund:hover {
  background: var(--color-accent2);
  box-shadow: 8px 8px 0 var(--color-accent2);
}

/* Refund Dialog */
.dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(5, 5, 5, 0.9);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 20px;
}

.dialog-box {
  background: var(--color-surface);
  border: var(--border-thick);
  box-shadow: 12px 12px 0 var(--color-accent);
  max-width: 500px;
  width: 100%;
}

.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 3px solid var(--color-border);
}

.dialog-header h3 {
  font-family: var(--font-display);
  font-size: 24px;
  color: var(--color-text);
  margin: 0;
  text-transform: uppercase;
}

.dialog-close {
  background: transparent;
  border: none;
  color: var(--color-text);
  font-size: 36px;
  cursor: pointer;
  padding: 0;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-family: var(--font-display);
}

.dialog-body {
  padding: 20px;
}

.form-group {
  margin-bottom: 20px;
}

.form-label {
  display: block;
  font-family: var(--font-mono);
  font-size: 12px;
  font-weight: bold;
  color: var(--color-accent);
  text-transform: uppercase;
  letter-spacing: 1px;
  margin-bottom: 10px;
}

.form-select {
  width: 100%;
  background: var(--color-bg);
  border: 3px solid var(--color-border);
  padding: 12px 15px;
  font-family: var(--font-mono);
  font-size: 14px;
  color: var(--color-text);
  cursor: pointer;
}

.form-select:focus {
  outline: none;
  border-color: var(--color-accent);
}

.refund-notice {
  display: flex;
  gap: 12px;
  padding: 15px;
  background: rgba(255, 0, 102, 0.1);
  border: 2px solid var(--color-accent2);
  margin-top: 20px;
}

.notice-icon {
  font-size: 24px;
  flex-shrink: 0;
}

.notice-text {
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--color-text);
  line-height: 1.6;
}

.dialog-footer {
  display: flex;
  gap: 15px;
  padding: 20px;
  border-top: 3px solid var(--color-border);
  justify-content: flex-end;
}

.btn-cancel,
.btn-submit {
  padding: 12px 24px;
  font-family: var(--font-display);
  font-size: 14px;
  font-weight: bold;
  cursor: pointer;
  border: 3px solid var(--color-text);
}

.btn-cancel {
  background: var(--color-surface);
  color: var(--color-text);
}

.btn-submit {
  background: var(--color-accent);
  color: #000;
}

.btn-submit:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-submit-refund:disabled {
  background: var(--color-surface);
  color: var(--color-text-dim);
}

/* Responsive */
@media (max-width: 768px) {
  .movie-card {
    grid-template-columns: 1fr;
    text-align: center;
  }

  .movie-poster {
    margin: 0 auto;
  }

  .meta-grid {
    grid-template-columns: 1fr;
  }

  .action-buttons {
    flex-direction: column;
  }
}
</style>
