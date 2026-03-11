<template>
  <div class="brutalist-cinema order-confirm-page">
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
      <button class="btn-brutal" @click="loadOrderData">RETRY</button>
    </div>

    <!-- Main Content -->
    <div v-else class="order-confirm-container">
      <!-- Order Summary -->
      <section class="order-section">
        <h2 class="brutalist-title">ORDER SUMMARY</h2>

        <div class="movie-info-card">
          <div class="movie-poster-side" :style="{ backgroundImage: `url(${scheduleData?.moviePoster})` }"></div>
          <div class="movie-details-side">
            <h3 class="movie-title-confirm">{{ scheduleData?.movieTitle }}</h3>
            <div class="info-grid">
              <div class="info-item">
                <span class="info-label">CINEMA</span>
                <span class="info-value">{{ scheduleData?.cinemaName }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">HALL</span>
                <span class="info-value">{{ scheduleData?.hallName }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">TIME</span>
                <span class="info-value">{{ formatDateTime(scheduleData?.startTime) }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">SEATS</span>
                <span class="info-value seat-list">{{ selectedSeatLabels }}</span>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- Price Breakdown -->
      <section class="order-section">
        <h2 class="brutalist-title">PRICE DETAILS</h2>

        <div class="price-breakdown">
          <div class="price-row">
            <span class="price-label">TICKETS ({{ selectedSeats.length }})</span>
            <span class="price-value">¥{{ originalPrice }}</span>
          </div>

          <div v-if="vipInfo && vipInfo.vipLevel > 1" class="price-row discount">
            <span class="price-label">VIP DISCOUNT ({{ getVipDiscount() }}%)</span>
            <span class="price-value">-¥{{ vipDiscount }}</span>
          </div>

          <div v-if="selectedCoupon" class="price-row discount">
            <span class="price-label">COUPON</span>
            <span class="price-value">-¥{{ couponDiscount }}</span>
          </div>

          <div v-if="pointsUsed > 0" class="price-row discount">
            <span class="price-label">POINTS ({{ pointsUsed }})</span>
            <span class="price-value">-¥{{ pointsDiscount }}</span>
          </div>

          <div class="price-row total">
            <span class="price-label">TOTAL</span>
            <span class="price-value total-price">¥{{ finalPrice }}</span>
          </div>
        </div>
      </section>

      <!-- VIP & Points -->
      <section v-if="vipInfo" class="order-section">
        <h2 class="brutalist-title">MEMBER BENEFITS</h2>

        <div class="member-card">
          <div class="member-info">
            <div class="member-level">{{ getVipLevelText(vipInfo.vipLevel) }}</div>
            <div class="member-points">
              <span class="points-value">{{ vipInfo.points }}</span>
              <span class="points-label">POINTS AVAILABLE</span>
            </div>
          </div>

          <div class="points-section">
            <label class="checkbox-label">
              <input type="checkbox" v-model="usePoints" @change="calculatePrice" :disabled="vipInfo.points < 100">
              <span>USE POINTS (100 PTS = ¥1)</span>
            </label>

            <div v-if="usePoints" class="points-input">
              <span>MAX USABLE: {{ maxUsablePoints }} PTS</span>
              <input
                type="number"
                v-model.number="pointsUsed"
                @input="validatePoints"
                class="brutalist-input"
                min="0"
                :max="maxUsablePoints"
              >
            </div>
          </div>
        </div>
      </section>

      <!-- Coupons -->
      <section class="order-section">
        <h2 class="brutalist-title">COUPONS</h2>

        <div v-if="loadingCoupons" class="brutalist-loading">
          <div class="brutalist-loading-text">LOADING COUPONS</div>
        </div>

        <div v-else-if="availableCoupons.length === 0" class="empty-state">
          <div class="empty-text">NO AVAILABLE COUPONS</div>
        </div>

        <div v-else class="coupons-list">
          <label
            v-for="coupon in availableCoupons"
            :key="coupon.id"
            class="coupon-item"
            :class="{ 'coupon-selected': selectedCoupon && selectedCoupon.id === coupon.id }"
          >
            <input type="radio" :value="coupon" v-model="selectedCoupon" @change="calculatePrice">
            <div class="coupon-content">
              <div class="coupon-amount">¥{{ coupon.discountValue }}</div>
              <div class="coupon-info">
                <div class="coupon-name">{{ coupon.name }}</div>
                <div class="coupon-desc">{{ getCouponDesc(coupon) }}</div>
              </div>
            </div>
          </label>
        </div>
      </section>

      <!-- Submit Button -->
      <section class="order-section action-section">
        <div class="final-summary">
          <div class="final-label">TOTAL AMOUNT</div>
          <div class="final-price">¥{{ finalPrice }}</div>
        </div>

        <button class="btn-brutal btn-primary btn-submit" @click="handleSubmit" :disabled="submitting">
          <span v-if="submitting">PROCESSING...</span>
          <span v-else>SUBMIT ORDER →</span>
        </button>

        <div class="order-note">
          By submitting this order, you agree to our Terms of Service
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { createOrder } from '@/api/order'
import { getAvailableCoupons } from '@/api/coupon'
import { getVipInfo } from '@/api/vip'

const router = useRouter()
const route = useRoute()

// State
const loading = ref(true)
const loadingCoupons = ref(false)
const submitting = ref(false)
const error = ref(null)

const scheduleData = ref(null)
const selectedSeats = ref([])
const vipInfo = ref(null)
const availableCoupons = ref([])
const selectedCoupon = ref(null)

const usePoints = ref(false)
const pointsUsed = ref(0)

// Computed
const selectedSeatLabels = computed(() => {
  if (!selectedSeats.value || selectedSeats.value.length === 0) {
    return '--'
  }

  return selectedSeats.value
    .map(seat => {
      // 确保座位数据格式正确
      const row = seat.row || seat.seatRow
      const col = seat.col || seat.seatCol
      const rowLabel = String.fromCharCode(64 + (parseInt(row) || 1))
      return `${rowLabel}${col}`
    })
    .join(', ')
})

const originalPrice = computed(() => {
  if (!scheduleData.value) return 0
  return (selectedSeats.value.length * scheduleData.value.price).toFixed(2)
})

const vipDiscount = computed(() => {
  if (!vipInfo.value || vipInfo.value.vipLevel <= 1) return '0.00'
  const discountPercent = getVipDiscount()
  const discount = (parseFloat(originalPrice.value) * discountPercent / 100).toFixed(2)
  return discount
})

const couponDiscount = computed(() => {
  if (!selectedCoupon.value) return '0.00'
  let price = parseFloat(originalPrice.value) - parseFloat(vipDiscount.value)
  return selectedCoupon.value.type === 2
    ? (price * selectedCoupon.value.discountValue / 100).toFixed(2)
    : selectedCoupon.value.discountValue
})

const maxUsablePoints = computed(() => {
  if (!vipInfo.value) return 0
  let price = parseFloat(originalPrice.value) - parseFloat(vipDiscount.value) - parseFloat(couponDiscount.value)
  const maxByPoints = Math.min(vipInfo.value.points, Math.floor(price))
  return Math.floor(maxByPoints / 100) * 100
})

const pointsDiscount = computed(() => {
  if (!usePoints.value || pointsUsed.value === 0) return '0.00'
  return (pointsUsed.value / 100).toFixed(2)
})

const finalPrice = computed(() => {
  let price = parseFloat(originalPrice.value)
  price -= parseFloat(vipDiscount.value)
  price -= parseFloat(couponDiscount.value)
  price -= parseFloat(pointsDiscount.value)
  return Math.max(0, price).toFixed(2)
})

// Methods
const loadOrderData = async () => {
  try {
    loading.value = true
    error.value = null

    // 从sessionStorage读取数据
    const seatsStr = sessionStorage.getItem('selectedSeats')
    const scheduleStr = sessionStorage.getItem('scheduleData')

    if (!seatsStr || !scheduleStr) {
      error.value = 'MISSING ORDER DATA'
      return
    }

    selectedSeats.value = JSON.parse(seatsStr)
    scheduleData.value = JSON.parse(scheduleStr)

    // 并行加载会员信息和优惠券
    await Promise.all([
      loadVipInfo(),
      loadCoupons()
    ])

    calculatePrice()
  } catch (err) {
    console.error('加载订单数据失败:', err)
    error.value = 'FAILED TO LOAD ORDER DATA'
  } finally {
    loading.value = false
  }
}

const loadVipInfo = async () => {
  try {
    const res = await getVipInfo()
    vipInfo.value = res.data
  } catch (err) {
    console.error('加载会员信息失败:', err)
  }
}

const loadCoupons = async () => {
  try {
    loadingCoupons.value = true
    const orderAmount = parseFloat(originalPrice.value)
    const res = await getAvailableCoupons(orderAmount)
    availableCoupons.value = res.data
  } catch (err) {
    console.error('加载优惠券失败:', err)
    availableCoupons.value = []
  } finally {
    loadingCoupons.value = false
  }
}

const calculatePrice = () => {
  // 当积分使用开关变化时，计算最大可用积分
  if (usePoints.value) {
    pointsUsed.value = maxUsablePoints.value
  } else {
    pointsUsed.value = 0
  }
}

const validatePoints = () => {
  // 确保积分使用量是100的倍数，且不超过最大值
  if (pointsUsed.value < 0) pointsUsed.value = 0
  pointsUsed.value = Math.min(pointsUsed.value, maxUsablePoints.value)
  pointsUsed.value = Math.floor(pointsUsed.value / 100) * 100
}

const getVipDiscount = () => {
  const levelMap = { 2: 5, 3: 10, 4: 15 }
  return levelMap[vipInfo.value?.vipLevel] || 0
}

const getVipLevelText = (level) => {
  const levelMap = { 1: 'NORMAL', 2: 'SILVER', 3: 'GOLD', 4: 'DIAMOND' }
  return levelMap[level] || 'NORMAL'
}

const getCouponDesc = (coupon) => {
  if (coupon.type === 1) {
    return `满¥${coupon.minAmount}减¥${coupon.discountValue}`
  } else if (coupon.type === 2) {
    return `${coupon.discountValue}折优惠券`
  } else {
    return `立减¥${coupon.discountValue}`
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

const handleSubmit = async () => {
  try {
    submitting.value = true

    const orderData = {
      scheduleId: route.query.scheduleId,
      seats: selectedSeats.value.map(s => ({
        row: s.row,
        col: s.col,
        seatCode: `${s.row}-${s.col}`  // 生成座位代码
      })),
      couponId: selectedCoupon.value?.id,
      pointsUsed: pointsUsed.value
    }

    const res = await createOrder(orderData)

    // 跳转到支付页面，使用 OrderVO 的 id 和 orderNo
    router.push({
      path: '/payment',
      query: {
        orderId: res.data.id,
        orderNo: res.data.orderNo
      }
    })
  } catch (err) {
    console.error('创建订单失败:', err)
    alert(err.response?.data?.message || err.message || '订单创建失败')
  } finally {
    submitting.value = false
  }
}

const goBack = () => {
  router.back()
}

const goHome = () => {
  router.push('/')
}

// Lifecycle
onMounted(() => {
  loadOrderData()
})
</script>

<style scoped>
@import '@/styles/brutalist.css';

.order-confirm-page {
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
  background: var(--color-accent);
  color: #000;
  border-color: var(--color-accent);
}

/* Order Section */
.order-confirm-container {
  max-width: 1000px;
  margin: 0 auto;
}

.order-section {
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

/* Movie Info Card */
.movie-info-card {
  display: grid;
  grid-template-columns: auto 1fr;
  gap: var(--space-lg);
  padding: var(--space-lg);
  background: var(--color-surface);
  border: var(--border-thick);
}

.movie-poster-side {
  width: 120px;
  height: 180px;
  background-size: cover;
  background-position: center;
  border: var(--border-thick);
}

.movie-details-side {
  display: flex;
  flex-direction: column;
  gap: var(--space-md);
}

.movie-title-confirm {
  font-family: var(--font-display);
  font-size: 28px;
  font-weight: 900;
  letter-spacing: 1px;
  line-height: 1.2;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: var(--space-md);
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.info-label {
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--color-text-dim);
  letter-spacing: 2px;
  text-transform: uppercase;
}

.info-value {
  font-family: var(--font-display);
  font-size: 16px;
  font-weight: 700;
  letter-spacing: 1px;
}

.seat-list {
  color: var(--color-accent);
}

/* Price Breakdown */
.price-breakdown {
  padding: var(--space-lg);
  background: var(--color-surface);
  border: var(--border-thick);
}

.price-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid var(--color-border);
}

.price-row:last-child {
  border-bottom: none;
}

.price-label {
  font-family: var(--font-mono);
  font-size: 14px;
  letter-spacing: 1px;
  color: var(--color-text-dim);
}

.price-value {
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 700;
}

.price-row.discount .price-value {
  color: var(--color-accent);
}

.price-row.total {
  padding-top: 20px;
  border-top: var(--border-thick);
  margin-top: 8px;
}

.total-price {
  font-size: 32px;
  color: var(--color-accent);
}

/* Member Card */
.member-card {
  padding: var(--space-lg);
  background: var(--color-surface);
  border: var(--border-thick);
}

.member-info {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--space-md);
  margin-bottom: var(--space-md);
  padding: var(--space-md);
  background: var(--color-bg);
  border: 2px solid var(--color-accent);
}

.member-level {
  font-family: var(--font-display);
  font-size: 24px;
  font-weight: 900;
  color: var(--color-accent);
  letter-spacing: 2px;
}

.member-points {
  text-align: right;
}

.points-value {
  display: block;
  font-family: var(--font-display);
  font-size: 32px;
  font-weight: 900;
  color: var(--color-accent2);
}

.points-label {
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--color-text-dim);
  letter-spacing: 2px;
}

.points-section {
  margin-top: var(--space-md);
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 12px;
  font-family: var(--font-mono);
  font-size: 14px;
  cursor: pointer;
  user-select: none;
}

.checkbox-label input[type="checkbox"] {
  width: 20px;
  height: 20px;
  cursor: pointer;
}

.points-input {
  margin-top: var(--space-md);
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: var(--space-md);
  font-family: var(--font-mono);
  font-size: 12px;
}

.points-input input {
  width: 120px;
  padding: 8px 12px;
  font-family: var(--font-mono);
  font-size: 14px;
}

/* Coupons */
.empty-state {
  padding: 40px 20px;
  text-align: center;
}

.empty-text {
  font-family: var(--font-mono);
  font-size: 14px;
  color: var(--color-text-dim);
  letter-spacing: 2px;
}

.coupons-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-md);
}

.coupon-item {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  padding: var(--space-md);
  background: var(--color-surface);
  border: var(--border-thick);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.coupon-item:hover {
  border-color: var(--color-accent);
}

.coupon-item.coupon-selected {
  border-color: var(--color-accent);
  background: var(--color-bg);
  box-shadow: 0 0 10px rgba(0, 255, 136, 0.3);
}

.coupon-item input[type="radio"] {
  display: none;
}

.coupon-content {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  flex: 1;
}

.coupon-amount {
  font-family: var(--font-display);
  font-size: 28px;
  font-weight: 900;
  color: var(--color-accent2);
  min-width: 80px;
}

.coupon-info {
  flex: 1;
}

.coupon-name {
  font-family: var(--font-display);
  font-size: 16px;
  font-weight: 700;
  margin-bottom: 6px;
}

.coupon-desc {
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--color-text-dim);
  letter-spacing: 1px;
}

/* Action Section */
.action-section {
  border-bottom: none;
}

.final-summary {
  text-align: center;
  margin-bottom: var(--space-lg);
  padding: var(--space-lg);
  background: var(--color-surface);
  border: var(--border-accent);
}

.final-label {
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--color-text-dim);
  letter-spacing: 3px;
  margin-bottom: 8px;
}

.final-price {
  font-family: var(--font-display);
  font-size: 48px;
  font-weight: 900;
  color: var(--color-accent);
  letter-spacing: 2px;
}

.btn-submit {
  width: 100%;
  padding: 20px;
  font-size: 16px;
}

.order-note {
  margin-top: var(--space-md);
  text-align: center;
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--color-text-dim);
  letter-spacing: 1px;
}

/* Responsive */
@media (max-width: 768px) {
  .movie-info-card {
    grid-template-columns: 1fr;
    text-align: center;
  }

  .movie-poster-side {
    margin: 0 auto;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }

  .member-info {
    grid-template-columns: 1fr;
    text-align: center;
  }

  .member-points {
    text-align: center;
  }

  .points-input {
    flex-direction: column;
  }

  .brutalist-title {
    font-size: 24px;
  }
}
</style>
