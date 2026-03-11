<template>
  <div class="brutalist-cinema coupon-page">
    <!-- Navigation -->
    <nav class="navbar">
      <div class="nav-grid">
        <button class="btn-nav" @click="goBack">← BACK</button>
        <div class="brand" @click="goHome">
          <span class="brand-bracket">[</span>
          <span class="brand-name">COUPON CENTER</span>
          <span class="brand-bracket">]</span>
        </div>
      </div>
    </nav>

    <!-- Loading State -->
    <div v-if="loading" class="loading-screen">
      <div class="loading-text">LOADING COUPONS</div>
      <div class="loading-bar"></div>
    </div>

    <!-- Error State -->
    <div v-else-if="error" class="brutalist-error">
      <div class="brutalist-error-title">{{ error }}</div>
      <button class="btn-brutal" @click="loadData">RETRY</button>
    </div>

    <!-- Main Content -->
    <div v-else class="coupon-container">
      <!-- Available Coupons Section -->
      <section class="available-section">
        <h2 class="brutalist-title">AVAILABLE COUPONS</h2>

        <div v-if="availableTemplates.length === 0" class="empty-state">
          <div class="empty-icon">NO COUPONS AVAILABLE</div>
          <div class="empty-text">Check back later for new promotions!</div>
        </div>

        <div v-else class="templates-grid">
          <div
            v-for="template in availableTemplates"
            :key="template.id"
            :class="['coupon-template-card', { claimed: isClaimed(template.id) }]"
          >
            <div class="coupon-template-left">
              <div class="coupon-amount">
                <span class="amount-value">¥{{ template.discountValue }}</span>
                <span class="amount-unit">OFF</span>
              </div>
              <div class="coupon-condition">
                {{ template.minAmount ? `Over ¥${template.minAmount}` : 'No minimum' }}
              </div>
            </div>

            <div class="coupon-template-right">
              <div class="coupon-name">{{ template.name }}</div>
              <div class="coupon-info">
                <div class="info-item">
                  <span class="info-label">STOCK:</span>
                  <span class="info-value">{{ template.remainingStock }}/{{ template.totalStock || '∞' }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">VALID:</span>
                  <span class="info-value">{{ template.validDays }} days</span>
                </div>
                <div v-if="template.vipLevel > 1" class="vip-badge">
                  VIP {{ template.vipLevel }} ONLY
                </div>
              </div>

              <button
                :class="['btn-claim', { disabled: isClaimed(template.id) || template.remainingStock === 0 }]"
                :disabled="isClaimed(template.id) || template.remainingStock === 0"
                @click="handleClaim(template.id)"
              >
                {{ getClaimButtonText(template.id, template.remainingStock) }}
              </button>
            </div>
          </div>
        </div>
      </section>

      <!-- My Coupons Section -->
      <section class="my-coupons-section">
        <h2 class="brutalist-title">MY COUPONS</h2>

        <div class="coupon-tabs">
          <button
            v-for="tab in couponTabs"
            :key="tab.value"
            :class="['tab-btn', { active: activeTab === tab.value }]"
            @click="activeTab = tab.value"
          >
            {{ tab.label }}
          </button>
        </div>

        <div v-if="filteredCoupons.length === 0" class="empty-state">
          <div class="empty-icon">{{ getEmptyIcon() }}</div>
          <div class="empty-text">{{ getEmptyText() }}</div>
        </div>

        <div v-else class="coupons-grid">
          <div
            v-for="coupon in filteredCoupons"
            :key="coupon.id"
            :class="['coupon-card', `status-${coupon.status}`]"
            @click="showCouponDetail(coupon)"
          >
            <div class="coupon-left">
              <div class="coupon-amount">
                <span class="amount-value">¥{{ coupon.discountValue }}</span>
                <span class="amount-unit">OFF</span>
              </div>
              <div class="coupon-condition">
                {{ coupon.minAmount ? `Over ¥${coupon.minAmount}` : 'No minimum' }}
              </div>
            </div>

            <div class="coupon-right">
              <div class="coupon-name">{{ coupon.couponName }}</div>
              <div class="coupon-expire">
                Expires: {{ formatDate(coupon.expireTime) }}
              </div>
              <div class="coupon-status">
                <span v-if="coupon.status === 0" class="status-badge available">AVAILABLE</span>
                <span v-else-if="coupon.status === 1" class="status-badge used">USED</span>
                <span v-else class="status-badge expired">EXPIRED</span>
              </div>
            </div>
          </div>
        </div>
      </section>
    </div>

    <!-- Toast Notification -->
    <div v-if="toast.show" :class="['toast', toast.type]">
      {{ toast.message }}
    </div>

    <!-- Coupon Detail Dialog -->
    <div v-if="showDetailDialog && selectedCoupon" class="dialog-overlay" @click="showDetailDialog = false">
      <div class="dialog-brutalist coupon-detail-dialog" @click.stop>
        <div class="dialog-header">
          <h3>COUPON DETAILS</h3>
          <button class="btn-close" @click="showDetailDialog = false">×</button>
        </div>
        <div class="dialog-body">
          <div class="coupon-detail-amount">
            <div class="amount-big">¥{{ selectedCoupon.discountValue }}</div>
            <div class="amount-label">DISCOUNT VALUE</div>
          </div>

          <div class="coupon-detail-info">
            <div class="detail-row">
              <span class="detail-label">COUPON NAME</span>
              <span class="detail-value">{{ selectedCoupon.couponName }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">TYPE</span>
              <span class="detail-value">{{ getCouponTypeText(selectedCoupon.type) }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">MINIMUM AMOUNT</span>
              <span class="detail-value">
                {{ selectedCoupon.minAmount ? `¥${selectedCoupon.minAmount}` : 'No minimum' }}
              </span>
            </div>
            <div class="detail-row">
              <span class="detail-label">DISCOUNT</span>
              <span class="detail-value highlight">¥{{ selectedCoupon.discountValue }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">MAX DISCOUNT</span>
              <span class="detail-value">
                {{ selectedCoupon.maxDiscount ? `¥${selectedCoupon.maxDiscount}` : 'No limit' }}
              </span>
            </div>
            <div class="detail-row">
              <span class="detail-label">STATUS</span>
              <span :class="['detail-value', 'status-badge', getStatusClass(selectedCoupon.status)]">
                {{ getStatusText(selectedCoupon.status) }}
              </span>
            </div>
            <div class="detail-row">
              <span class="detail-label">EXPIRE DATE</span>
              <span class="detail-value">{{ formatDate(selectedCoupon.expireTime) }}</span>
            </div>
          </div>

          <div v-if="selectedCoupon.status === 0" class="coupon-detail-tip">
            💡 Use this coupon at checkout to get your discount!
          </div>
        </div>
        <div class="dialog-footer">
          <button class="btn-brutal" @click="showDetailDialog = false">CLOSE</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getCouponTemplates, claimCoupon, getUserCoupons } from '@/api/coupon'

const router = useRouter()

// State
const loading = ref(true)
const error = ref(null)
const availableTemplates = ref([])
const userCoupons = ref([])
const activeTab = ref('available')
const claimedTemplateIds = ref(new Set())
const showDetailDialog = ref(false)
const selectedCoupon = ref(null)

// Toast
const toast = ref({
  show: false,
  message: '',
  type: 'success'
})

const couponTabs = [
  { label: 'AVAILABLE', value: 'available' },
  { label: 'USED', value: 'used' },
  { label: 'EXPIRED', value: 'expired' }
]

// Computed
const filteredCoupons = computed(() => {
  if (activeTab.value === 'available') return userCoupons.value.filter(c => c.status === 0)
  if (activeTab.value === 'used') return userCoupons.value.filter(c => c.status === 1)
  if (activeTab.value === 'expired') return userCoupons.value.filter(c => c.status === 2)
  return userCoupons.value
})

// Methods
const loadData = async () => {
  try {
    loading.value = true
    error.value = null

    // Load available templates
    const templatesRes = await getCouponTemplates()
    availableTemplates.value = templatesRes.data || []

    // Load user coupons
    const couponsRes = await getUserCoupons()
    userCoupons.value = couponsRes.data || []

    // Track claimed templates
    claimedTemplateIds.value = new Set(
      userCoupons.value
        .filter(c => c.status !== 2)
        .map(c => c.templateId)
    )
  } catch (err) {
    console.error('Failed to load coupon data:', err)
    error.value = 'FAILED TO LOAD COUPONS'
  } finally {
    loading.value = false
  }
}

const isClaimed = (templateId) => {
  return claimedTemplateIds.value.has(templateId)
}

const getClaimButtonText = (templateId, stock) => {
  if (stock === 0) return 'SOLD OUT'
  if (isClaimed(templateId)) return 'CLAIMED'
  return 'CLAIM'
}

const handleClaim = async (templateId) => {
  if (isClaimed(templateId)) {
    showToast('You already claimed this coupon', 'error')
    return
  }

  try {
    await claimCoupon(templateId)
    claimedTemplateIds.value.add(templateId)
    showToast('Coupon claimed successfully!', 'success')

    // Reload data to get updated user coupon
    await loadData()
  } catch (err) {
    console.error('Failed to claim coupon:', err)
    showToast(err.message || 'Failed to claim coupon', 'error')
  }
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

const getEmptyIcon = () => {
  if (activeTab.value === 'available') return 'NO AVAILABLE COUPONS'
  if (activeTab.value === 'used') return 'NO USED COUPONS'
  if (activeTab.value === 'expired') return 'NO EXPIRED COUPONS'
  return 'NO COUPONS'
}

const getEmptyText = () => {
  if (activeTab.value === 'available') return 'Claim some coupons from above!'
  if (activeTab.value === 'used') return 'No used coupons yet'
  if (activeTab.value === 'expired') return 'No expired coupons'
  return 'No coupons'
}

const showCouponDetail = (coupon) => {
  selectedCoupon.value = coupon
  showDetailDialog.value = true
}

const getCouponTypeText = (type) => {
  const typeMap = {
    1: 'Money Off',
    2: 'Discount',
    3: 'Instant'
  }
  return typeMap[type] || 'Unknown'
}

const getStatusClass = (status) => {
  if (status === 0) return 'available'
  if (status === 1) return 'used'
  return 'expired'
}

const getStatusText = (status) => {
  const statusMap = {
    0: 'AVAILABLE',
    1: 'USED',
    2: 'EXPIRED'
  }
  return statusMap[status] || 'UNKNOWN'
}

const showToast = (message, type = 'success') => {
  toast.value = {
    show: true,
    message,
    type
  }
  setTimeout(() => {
    toast.value.show = false
  }, 3000)
}

const goBack = () => {
  router.back()
}

const goHome = () => {
  router.push('/')
}

// Lifecycle
onMounted(() => {
  loadData()
})
</script>

<style scoped>
@import '@/styles/brutalist.css';

.coupon-page {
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
.coupon-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: var(--space-xl) var(--space-md);
}

/* Section */
.available-section,
.my-coupons-section {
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

/* Templates Grid */
.templates-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
  gap: var(--space-md);
}

.coupon-template-card {
  display: flex;
  background: var(--color-surface);
  border: var(--border-thick);
  position: relative;
  overflow: hidden;
  transition: all var(--transition-fast);
}

.coupon-template-card::before {
  content: '';
  position: absolute;
  left: 100px;
  top: 0;
  bottom: 0;
  width: 2px;
  border-left: 2px dashed var(--color-border);
}

.coupon-template-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-hard);
}

.coupon-template-card.claimed {
  opacity: 0.6;
}

.coupon-template-left {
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

.coupon-template-right {
  flex: 1;
  padding: var(--space-md);
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
}

.coupon-name {
  font-family: var(--font-display);
  font-size: 16px;
  font-weight: 700;
  color: var(--color-text);
}

.coupon-info {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-sm);
}

.info-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.info-label {
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--color-text-dim);
  font-weight: 700;
}

.info-value {
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--color-accent);
  font-weight: 700;
}

.vip-badge {
  font-family: var(--font-mono);
  font-size: 10px;
  font-weight: 700;
  padding: 4px 8px;
  background: linear-gradient(135deg, #ffd700 0%, #ffed4e 100%);
  color: #000;
  letter-spacing: 1px;
}

.btn-claim {
  margin-top: auto;
  font-family: var(--font-mono);
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 2px;
  padding: 12px 20px;
  background: var(--color-accent);
  color: #000;
  border: 2px solid var(--color-accent);
  cursor: pointer;
  transition: all var(--transition-fast);
  text-transform: uppercase;
}

.btn-claim:hover:not(.disabled) {
  background: #00cc6a;
  border-color: #00cc6a;
  transform: translate(-2px, -2px);
  box-shadow: 4px 4px 0 var(--color-accent);
}

.btn-claim.disabled {
  background: var(--color-border);
  border-color: var(--color-border);
  color: var(--color-text-dim);
  cursor: not-allowed;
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
  cursor: pointer;
  transition: all var(--transition-fast);
}

.coupon-card:hover {
  border-color: var(--color-accent);
  transform: translateY(-2px);
  box-shadow: var(--shadow-hard);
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

.coupon-card.status-1,
.coupon-card.status-2 {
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

.coupon-right {
  flex: 1;
  padding: var(--space-md);
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.coupon-expire {
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--color-text-dim);
}

.coupon-status {
  margin-top: auto;
}

.status-badge {
  display: inline-block;
  font-family: var(--font-mono);
  font-size: 10px;
  font-weight: 700;
  padding: 4px 8px;
  letter-spacing: 2px;
  text-transform: uppercase;
}

.status-badge.available {
  background: var(--color-accent);
  color: #000;
}

.status-badge.used {
  background: #666;
  color: #fff;
}

.status-badge.expired {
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

/* Loading Screen */
.loading-screen {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  gap: var(--space-md);
}

.loading-text {
  font-family: var(--font-mono);
  font-size: 14px;
  font-weight: 700;
  letter-spacing: 4px;
  color: var(--color-text);
  animation: blink 1s infinite;
}

@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.loading-bar {
  width: 200px;
  height: 4px;
  background: var(--color-border);
  position: relative;
  overflow: hidden;
}

.loading-bar::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 50%;
  height: 100%;
  background: var(--color-accent);
  animation: loading 1s infinite;
}

@keyframes loading {
  0% { left: -50%; }
  100% { left: 100%; }
}

/* Brutalist Error */
.brutalist-error {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  gap: var(--space-md);
}

.brutalist-error-title {
  font-family: var(--font-display);
  font-size: 24px;
  font-weight: 900;
  color: var(--color-accent2);
  letter-spacing: 2px;
}

/* Toast */
.toast {
  position: fixed;
  top: 80px;
  right: 20px;
  font-family: var(--font-mono);
  font-size: 13px;
  font-weight: 700;
  letter-spacing: 1px;
  padding: 16px 24px;
  background: var(--color-surface);
  border: var(--border-thick);
  box-shadow: var(--shadow-hard);
  z-index: 1000;
  animation: slideIn 0.3s ease;
}

.toast.success {
  border-color: var(--color-accent);
  color: var(--color-accent);
}

.toast.error {
  border-color: var(--color-accent2);
  color: var(--color-accent2);
}

@keyframes slideIn {
  from {
    transform: translateX(100%);
    opacity: 0;
  }
  to {
    transform: translateX(0);
    opacity: 1;
  }
}

/* Coupon Detail Dialog */
.coupon-detail-dialog {
  max-width: 500px;
  width: 90%;
}

.coupon-detail-amount {
  text-align: center;
  padding: var(--space-xl);
  background: var(--color-accent);
  border: var(--border-thick);
  margin-bottom: var(--space-lg);
}

.amount-big {
  font-family: var(--font-display);
  font-size: 48px;
  font-weight: 900;
  color: #000;
  letter-spacing: 2px;
  line-height: 1;
  margin-bottom: var(--space-sm);
}

.amount-label {
  font-family: var(--font-mono);
  font-size: 12px;
  color: #000;
  letter-spacing: 2px;
}

.coupon-detail-info {
  background: var(--color-surface);
  border: var(--border-thick);
  padding: var(--space-lg);
}

.detail-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--space-md) 0;
  border-bottom: 1px solid var(--color-border);
}

.detail-row:last-child {
  border-bottom: none;
}

.detail-label {
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--color-text-dim);
  letter-spacing: 2px;
  font-weight: 700;
}

.detail-value {
  font-family: var(--font-display);
  font-size: 14px;
  color: var(--color-text);
  font-weight: 700;
  letter-spacing: 1px;
}

.detail-value.highlight {
  color: var(--color-accent);
  font-size: 18px;
}

.coupon-detail-tip {
  margin-top: var(--space-lg);
  padding: var(--space-md);
  background: #fff8e1;
  border: 2px solid #ffd700;
  font-family: var(--font-mono);
  font-size: 12px;
  color: #000;
  letter-spacing: 1px;
  text-align: center;
}

/* Responsive */
@media (max-width: 768px) {
  .templates-grid {
    grid-template-columns: 1fr;
  }

  .coupons-grid {
    grid-template-columns: 1fr;
  }

  .brand-name {
    font-size: 20px;
  }

  .brand-bracket {
    font-size: 20px;
  }
}
</style>
