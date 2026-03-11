<template>
  <div class="brutalist-cinema member-page">
    <!-- Navigation -->
    <nav class="navbar">
      <div class="nav-grid">
        <button class="btn-nav" @click="goBack">← BACK</button>
        <div class="brand" @click="goHome">
          <span class="brand-bracket">[</span>
          <span class="brand-name">CINEMA</span>
          <span class="brand-bracket">]</span>
        </div>
        <div class="nav-actions">
          <!-- Message Notification -->
          <MessageNotification />
          <!-- Quick Links -->
          <button class="btn-nav" @click="goToCouponCenter">COUPONS</button>
          <button class="btn-nav" @click="goToUserCenter">ACCOUNT</button>
          <button class="btn-nav" @click="goToMessages">MESSAGES</button>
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
      <button class="btn-brutal" @click="loadMemberData">RETRY</button>
    </div>

    <!-- Main Content -->
    <div v-else class="member-container">
      <!-- VIP Card Section -->
      <section class="vip-card-section">
        <h2 class="brutalist-title">MEMBERSHIP</h2>

        <div class="vip-card" :class="`vip-${vipInfo.vipLevel || 1}`">
          <div class="vip-card-bg"></div>
          <div class="vip-card-content">
            <div class="vip-header">
              <div class="vip-level-icon">
                <span class="vip-star">★</span>
              </div>
              <div class="vip-level-info">
                <div class="vip-level-text">{{ getVipLevelText(vipInfo.vipLevel || 1) }}</div>
                <div class="vip-expire" v-if="vipInfo.expireTime">
                  EXPIRES: {{ formatDate(vipInfo.expireTime) }}
                </div>
              </div>
            </div>

            <div class="vip-stats">
              <div class="stat-item">
                <div class="stat-label">POINTS</div>
                <div class="stat-value">{{ vipInfo.points || 0 }}</div>
              </div>
              <div class="stat-divider"></div>
              <div class="stat-item">
                <div class="stat-label">DISCOUNT</div>
                <div class="stat-value">{{ getVipDiscount(vipInfo.vipLevel || 1) }}% OFF</div>
              </div>
            </div>
          </div>
        </div>

        <!-- Upgrade Button -->
        <div v-if="canUpgrade" class="upgrade-section">
          <button class="btn-brutal btn-upgrade" @click="showUpgradeDialog = true">
            UPGRADE TO NEXT LEVEL
          </button>
        </div>
      </section>

      <!-- Member Benefits -->
      <section class="benefits-section">
        <h2 class="brutalist-title">MEMBER BENEFITS</h2>

        <div class="benefits-grid">
          <div
            v-for="level in 4"
            :key="level"
            :class="['benefit-card', { active: level === (vipInfo.vipLevel || 1), current: level === (vipInfo.vipLevel || 1) }]"
          >
            <div class="benefit-level">{{ getVipLevelText(level) }}</div>
            <div class="benefit-discount">{{ getVipDiscount(level) }}% OFF</div>
            <div class="benefit-features">
              <div class="feature-item">✓ Priority Booking</div>
              <div class="feature-item">✓ {{ level * 500 }} Points/ticket</div>
              <div v-if="level >= 2" class="feature-item">✓ Free Snacks</div>
              <div v-if="level >= 3" class="feature-item">✓ VIP Lounge</div>
              <div v-if="level >= 4" class="feature-item">✓ Private Screening</div>
            </div>
          </div>
        </div>
      </section>

      <!-- Points History -->
      <section class="points-section">
        <h2 class="brutalist-title">POINTS HISTORY</h2>

        <div v-if="!pointsHistory || pointsHistory.length === 0" class="empty-state">
          <div class="empty-icon">NO POINTS HISTORY</div>
          <div class="empty-text">Start purchasing to earn points!</div>
        </div>

        <div v-else class="points-list">
          <div v-for="(record, index) in pointsHistory" :key="index" class="point-record">
            <div class="record-info">
              <div class="record-type">{{ record.type || 'PURCHASE' }}</div>
              <div class="record-time">{{ record.time || '--' }}</div>
            </div>
            <div :class="['record-amount', record.amount > 0 ? 'positive' : 'negative']">
              {{ record.amount > 0 ? '+' : '' }}{{ record.amount }}
            </div>
          </div>
        </div>
      </section>

      <!-- Quick Links -->
      <section class="quick-links-section">
        <h2 class="brutalist-title">QUICK ACCESS</h2>

        <div class="quick-links-grid">
          <button class="quick-link-card" @click="goToUserCenter">
            <div class="link-icon">📋</div>
            <div class="link-title">MY ORDERS</div>
            <div class="link-desc">View order history</div>
          </button>

          <button class="quick-link-card" @click="goToCouponCenter">
            <div class="link-icon">🎟️</div>
            <div class="link-title">MY COUPONS</div>
            <div class="link-desc">View my coupons</div>
          </button>

          <button class="quick-link-card" @click="goToMessages">
            <div class="link-icon">📬</div>
            <div class="link-title">MESSAGES</div>
            <div class="link-desc">View notifications</div>
          </button>
        </div>
      </section>
    </div>

    <!-- Upgrade Dialog -->
    <div v-if="showUpgradeDialog" class="dialog-overlay" @click="showUpgradeDialog = false">
      <div class="dialog-brutalist" @click.stop>
        <div class="dialog-header">
          <h3>UPGRADE MEMBERSHIP</h3>
          <button class="btn-close" @click="showUpgradeDialog = false">×</button>
        </div>
        <div class="dialog-body">
          <div class="upgrade-options">
            <div
              v-for="level in getUpgradeOptions()"
              :key="level.level"
              :class="['upgrade-option', { selected: selectedUpgradeLevel === level.level }]"
              @click="selectedUpgradeLevel = level.level"
            >
              <div class="option-level">{{ level.text }}</div>
              <div class="option-price">¥{{ level.price }}</div>
              <div class="option-features">
                <div>★ {{ level.discount }}% discount on all tickets</div>
                <div>★ {{ level.points }} points per ticket</div>
                <div v-if="level.level >= 2">★ Free popcorn & drink</div>
                <div v-if="level.level >= 3">★ Access to VIP lounge</div>
                <div v-if="level.level >= 4">★ Private screening room</div>
              </div>
            </div>
          </div>
        </div>
        <div class="dialog-footer">
          <button class="btn-brutal" @click="showUpgradeDialog = false">CANCEL</button>
          <button class="btn-brutal btn-primary" @click="handleUpgrade">UPGRADE</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getVipInfo, upgradeVip } from '@/api/vip'
import MessageNotification from '@/components/MessageNotification.vue'

const router = useRouter()

// State
const loading = ref(true)
const error = ref(null)
const vipInfo = ref({})
const pointsHistory = ref([])
const showUpgradeDialog = ref(false)
const selectedUpgradeLevel = ref(null)

// VIP Level Config
const VIP_CONFIG = {
  1: { text: '普通会员', discount: 0, points: 100, price: 0 },
  2: { text: '银卡会员', discount: 5, points: 200, price: 99 },
  3: { text: '金卡会员', discount: 10, points: 300, price: 199 },
  4: { text: '钻石会员', discount: 15, points: 500, price: 499 }
}

// Computed
const canUpgrade = computed(() => {
  return (vipInfo.value.vipLevel || 1) < 4
})

// Methods
const loadMemberData = async () => {
  try {
    loading.value = true
    error.value = null

    // Load VIP info
    const vipRes = await getVipInfo()
    vipInfo.value = vipRes.data

    // Simulate points history (backend API may not have this yet)
    pointsHistory.value = [
      { type: 'Ticket Purchase', amount: 100, time: '2024-01-15 14:30' },
      { type: 'Coupon Used', amount: -50, time: '2024-01-10 10:20' },
      { type: 'Ticket Purchase', amount: 100, time: '2024-01-05 19:00' }
    ]
  } catch (err) {
    console.error('Failed to load member data:', err)
    error.value = 'FAILED TO LOAD MEMBER DATA'
  } finally {
    loading.value = false
  }
}

const getVipLevelText = (level) => {
  return VIP_CONFIG[level]?.text || '普通会员'
}

const getVipDiscount = (level) => {
  return VIP_CONFIG[level]?.discount || 0
}

const formatDate = (dateStr) => {
  if (!dateStr) return '--'
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit'
  })
}

const getUpgradeOptions = () => {
  const currentLevel = vipInfo.value.vipLevel || 1
  const options = []
  for (let i = currentLevel + 1; i <= 4; i++) {
    options.push({
      level: i,
      ...VIP_CONFIG[i]
    })
  }
  return options
}

const handleUpgrade = async () => {
  if (!selectedUpgradeLevel.value) {
    alert('Please select a membership level')
    return
  }

  const config = VIP_CONFIG[selectedUpgradeLevel.value]
  if (!confirm(`Confirm upgrade to ${config.text} for ¥${config.price}?`)) {
    return
  }

  try {
    await upgradeVip(selectedUpgradeLevel.value)
    await loadMemberData()
    showUpgradeDialog.value = false
    selectedUpgradeLevel.value = null
    alert('Membership upgraded successfully!')
  } catch (err) {
    alert('Failed to upgrade membership: ' + (err.message || 'Unknown error'))
  }
}

const goBack = () => {
  router.back()
}

const goHome = () => {
  router.push('/')
}

const goToUserCenter = () => {
  router.push('/user-center')
}

const goToCouponCenter = () => {
  router.push('/coupon-center')
}

const goToMessages = () => {
  router.push('/message-center')
}

// Lifecycle
onMounted(() => {
  loadMemberData()
})
</script>

<style scoped>
@import '@/styles/brutalist.css';

.member-page {
  min-height: 100vh;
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

/* Container */
.member-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: var(--space-xl) var(--space-md);
}

/* Section */
.vip-card-section,
.benefits-section,
.points-section,
.orders-section,
.coupons-section {
  margin-bottom: var(--space-xl);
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

/* VIP Card */
.vip-card {
  position: relative;
  padding: var(--space-xl);
  background: var(--color-surface);
  border: var(--border-thick);
  box-shadow: var(--shadow-hard);
  overflow: hidden;
}

.vip-card-1 {
  border-color: #666;
}

.vip-card-2 {
  border-color: #c0c0c0;
  background: linear-gradient(135deg, #1a1a1a 0%, #2a2a2a 100%);
}

.vip-card-3 {
  border-color: #ffd700;
  background: linear-gradient(135deg, #1a1a00 0%, #2a2a00 100%);
}

.vip-card-4 {
  border-color: #b9f2ff;
  background: linear-gradient(135deg, #001a1a 0%, #002a2a 100%);
}

.vip-card-bg {
  position: absolute;
  top: -50%;
  right: -20%;
  width: 400px;
  height: 400px;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.03) 0%, transparent 70%);
  border-radius: 50%;
}

.vip-card-content {
  position: relative;
  z-index: 1;
}

.vip-header {
  display: flex;
  align-items: center;
  gap: var(--space-lg);
  margin-bottom: var(--space-xl);
}

.vip-level-icon {
  width: 80px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-accent);
  border: var(--border-thick);
}

.vip-star {
  font-size: 48px;
  color: #000;
}

.vip-level-info {
  flex: 1;
}

.vip-level-text {
  font-family: var(--font-display);
  font-size: 32px;
  font-weight: 900;
  color: var(--color-text);
  letter-spacing: 2px;
  margin-bottom: 8px;
}

.vip-expire {
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--color-text-dim);
  letter-spacing: 2px;
}

.vip-stats {
  display: grid;
  grid-template-columns: 1fr auto 1fr;
  gap: var(--space-lg);
  align-items: center;
}

.stat-item {
  text-align: center;
}

.stat-label {
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--color-text-dim);
  letter-spacing: 2px;
  margin-bottom: 8px;
}

.stat-value {
  font-family: var(--font-display);
  font-size: 36px;
  font-weight: 900;
  color: var(--color-accent);
}

.stat-divider {
  width: 2px;
  height: 60px;
  background: var(--color-border);
}

.upgrade-section {
  margin-top: var(--space-lg);
}

.btn-upgrade {
  width: 100%;
  background: linear-gradient(135deg, var(--color-accent) 0%, #00cc6a 100%);
  color: #000;
}

/* Benefits Grid */
.benefits-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: var(--space-md);
}

.benefit-card {
  padding: var(--space-lg);
  background: var(--color-surface);
  border: 2px solid var(--color-border);
  transition: all var(--transition-fast);
}

.benefit-card.active {
  border-color: var(--color-accent);
  background: linear-gradient(135deg, rgba(0, 255, 136, 0.05) 0%, transparent 100%);
}

.benefit-card.current {
  position: relative;
}

.benefit-card.current::after {
  content: 'CURRENT';
  position: absolute;
  top: var(--space-sm);
  right: var(--space-sm);
  font-family: var(--font-mono);
  font-size: 10px;
  font-weight: 700;
  color: var(--color-accent);
  letter-spacing: 2px;
  padding: 4px 8px;
  background: var(--color-bg);
  border: 1px solid var(--color-accent);
}

.benefit-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-hard);
}

.benefit-level {
  font-family: var(--font-display);
  font-size: 20px;
  font-weight: 900;
  color: var(--color-text);
  margin-bottom: var(--space-sm);
}

.benefit-discount {
  font-family: var(--font-display);
  font-size: 32px;
  font-weight: 900;
  color: var(--color-accent);
  margin-bottom: var(--space-md);
}

.benefit-features {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.feature-item {
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--color-text-dim);
  letter-spacing: 1px;
}

/* Points List */
.points-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
}

.point-record {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--space-md);
  background: var(--color-surface);
  border: 2px solid var(--color-border);
}

.record-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.record-type {
  font-family: var(--font-display);
  font-size: 16px;
  font-weight: 700;
  color: var(--color-text);
}

.record-time {
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--color-text-dim);
}

.record-amount {
  font-family: var(--font-display);
  font-size: 24px;
  font-weight: 900;
}

.record-amount.positive {
  color: var(--color-accent);
}

.record-amount.negative {
  color: var(--color-accent2);
}

/* Coupon Tabs */

/* Quick Links Section */
.quick-links-section {
  padding: var(--space-xl) var(--space-md);
}

.quick-links-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: var(--space-md);
}

.quick-link-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-md);
  padding: var(--space-xl);
  background: var(--color-surface);
  border: var(--border-thick);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.quick-link-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-hard);
  border-color: var(--color-accent);
}

.link-icon {
  font-size: 48px;
  line-height: 1;
}

.link-title {
  font-family: var(--font-display);
  font-size: 16px;
  font-weight: 900;
  color: var(--color-text);
  letter-spacing: 2px;
  text-align: center;
}

.link-desc {
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--color-text-dim);
  letter-spacing: 1px;
  text-align: center;
}

/* Order Tabs */
.order-tabs {
  display: flex;
  gap: var(--space-sm);
  margin-bottom: var(--space-lg);
}

/* Orders List */
.orders-list {
  display: grid;
  gap: var(--space-md);
}

.order-card {
  background: var(--color-surface);
  border: var(--border-thick);
  cursor: pointer;
  transition: all var(--transition-fast);
  overflow: hidden;
}

.order-card:hover {
  border-color: var(--color-accent);
  transform: translateY(-4px);
  box-shadow: var(--shadow-hard);
}

.order-countdown {
  padding: var(--space-sm) var(--space-md);
  background: linear-gradient(135deg, #ff0066 0%, #ff3366 100%);
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: var(--space-sm);
}

.countdown-label-small {
  font-family: var(--font-mono);
  font-size: 11px;
  font-weight: 700;
  color: #fff;
  letter-spacing: 1px;
}

.countdown-time-small {
  font-family: var(--font-display);
  font-size: 20px;
  font-weight: 900;
  color: #fff;
  letter-spacing: 2px;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--space-md);
  background: var(--color-bg);
  border-bottom: var(--border-thick);
}

.order-movie {
  font-family: var(--font-display);
  font-size: 20px;
  font-weight: 900;
  color: var(--color-text);
  letter-spacing: 1px;
}

.order-status {
  font-family: var(--font-mono);
  font-size: 12px;
  font-weight: 700;
  padding: 8px 16px;
  letter-spacing: 2px;
  text-transform: uppercase;
  border: 2px solid;
}

.order-status.status-0 {
  background: #ffd700;
  color: #000;
  border-color: #ffd700;
}

.order-status.status-1 {
  background: var(--color-accent);
  color: #000;
  border-color: var(--color-accent);
}

.order-status.status-2,
.order-status.status-3 {
  background: var(--color-accent2);
  color: #fff;
  border-color: var(--color-accent2);
}

.order-info {
  padding: var(--space-md);
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.info-label {
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--color-text-dim);
  letter-spacing: 2px;
  font-weight: 700;
}

.info-value {
  font-family: var(--font-mono);
  font-size: 13px;
  color: var(--color-text);
  letter-spacing: 1px;
}

.info-value.amount {
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 900;
  color: var(--color-accent);
}

/* Coupon Tabs */
.coupon-tabs {
  display: flex;
  gap: var(--space-sm);
  margin-bottom: var(--space-lg);
}

.tab-btn {
  flex: 1;
  font-family: var(--font-mono);
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 2px;
  padding: 12px 20px;
  background: var(--color-surface);
  color: var(--color-text-dim);
  border: 2px solid var(--color-border);
  cursor: pointer;
  transition: all var(--transition-fast);
  text-transform: uppercase;
}

.tab-btn:hover {
  border-color: var(--color-accent);
  color: var(--color-text);
}

.tab-btn.active {
  background: var(--color-accent);
  border-color: var(--color-accent);
  color: #000;
}

/* Coupons Grid */
.coupons-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: var(--space-md);
}

.coupon-card {
  display: flex;
  background: var(--color-surface);
  border: var(--border-thick);
  position: relative;
  overflow: hidden;
}

.coupon-card::before {
  content: '';
  position: absolute;
  left: 100px;
  top: 0;
  bottom: 0;
  width: 2px;
  border-left: 2px dashed var(--color-border);
}

.coupon-card.status-2,
.coupon-card.status-3 {
  opacity: 0.5;
}

.coupon-left {
  flex: 0 0 100px;
  padding: var(--space-md);
  background: var(--color-accent);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.coupon-amount {
  text-align: center;
}

.amount-value {
  display: block;
  font-family: var(--font-display);
  font-size: 32px;
  font-weight: 900;
  color: #000;
  line-height: 1;
}

.amount-unit {
  font-family: var(--font-mono);
  font-size: 11px;
  font-weight: 700;
  color: #000;
  letter-spacing: 2px;
}

.coupon-condition {
  font-family: var(--font-mono);
  font-size: 10px;
  color: #000;
  text-align: center;
}

.coupon-right {
  flex: 1;
  padding: var(--space-md);
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.coupon-name {
  font-family: var(--font-display);
  font-size: 14px;
  font-weight: 700;
  color: var(--color-text);
}

.coupon-expire {
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--color-text-dim);
}

.coupon-status {
  display: inline-block;
  font-family: var(--font-mono);
  font-size: 10px;
  font-weight: 700;
  padding: 4px 8px;
  letter-spacing: 2px;
  text-transform: uppercase;
}

.coupon-status.available {
  background: var(--color-accent);
  color: #000;
}

.coupon-status.used {
  background: #666;
  color: #fff;
}

.coupon-status.expired {
  background: var(--color-accent2);
  color: #fff;
}

/* Empty State */
.empty-state {
  padding: var(--space-xxl);
  text-align: center;
  background: var(--color-surface);
  border: var(--border-thick);
}

.empty-icon {
  font-family: var(--font-display);
  font-size: 32px;
  font-weight: 900;
  color: var(--color-text-dim);
  letter-spacing: 4px;
  margin-bottom: var(--space-md);
}

.empty-text {
  font-family: var(--font-mono);
  font-size: 14px;
  color: var(--color-text-dim);
  letter-spacing: 2px;
}

/* Dialog */
.dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: var(--space-md);
}

.dialog-brutalist {
  background: var(--color-surface);
  border: var(--border-thick);
  box-shadow: var(--shadow-hard);
  max-width: 600px;
  width: 100%;
  max-height: 80vh;
  overflow-y: auto;
}

.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--space-md);
  border-bottom: var(--border-thick);
}

.dialog-header h3 {
  font-family: var(--font-display);
  font-size: 20px;
  font-weight: 900;
  letter-spacing: 2px;
  margin: 0;
}

.btn-close {
  font-size: 32px;
  font-weight: 900;
  background: transparent;
  border: none;
  color: var(--color-text-dim);
  cursor: pointer;
  padding: 0;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  line-height: 1;
}

.btn-close:hover {
  color: var(--color-accent);
}

.dialog-body {
  padding: var(--space-lg);
}

.upgrade-options {
  display: flex;
  flex-direction: column;
  gap: var(--space-md);
}

.upgrade-option {
  padding: var(--space-md);
  background: var(--color-bg);
  border: 2px solid var(--color-border);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.upgrade-option:hover {
  border-color: var(--color-accent);
}

.upgrade-option.selected {
  border-color: var(--color-accent);
  background: rgba(0, 255, 136, 0.05);
}

.option-level {
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 900;
  color: var(--color-text);
  margin-bottom: 8px;
}

.option-price {
  font-family: var(--font-display);
  font-size: 28px;
  font-weight: 900;
  color: var(--color-accent);
  margin-bottom: var(--space-sm);
}

.option-features {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.option-features div {
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--color-text-dim);
}

.dialog-footer {
  display: flex;
  gap: var(--space-md);
  padding: var(--space-md);
  border-top: var(--border-thick);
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

.btn-primary {
  background: var(--color-accent);
  color: #000;
}

/* Responsive */
@media (max-width: 768px) {
  .benefits-grid {
    grid-template-columns: 1fr;
  }

  .coupons-grid {
    grid-template-columns: 1fr;
  }

  .vip-header {
    flex-direction: column;
    text-align: center;
  }

  .vip-stats {
    grid-template-columns: 1fr;
    gap: var(--space-md);
  }

  .stat-divider {
    width: 60px;
    height: 2px;
  }
}
</style>
