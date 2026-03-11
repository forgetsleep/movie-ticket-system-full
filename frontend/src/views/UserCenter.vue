<template>
  <div class="brutalist-cinema user-center-page">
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
          <button class="btn-nav" @click="goToMember">MEMBER</button>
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
      <button class="btn-brutal" @click="loadUserData">RETRY</button>
    </div>

    <!-- Main Content -->
    <div v-else class="user-center-container">
      <!-- User Info Section -->
      <section class="user-info-section">
        <h2 class="brutalist-title">USER PROFILE</h2>

        <div class="user-card">
          <div class="user-avatar">
            <div class="avatar-placeholder">
              {{ userInfo.nickname?.charAt(0)?.toUpperCase() || 'U' }}
            </div>
          </div>

          <div class="user-details">
            <div class="detail-row">
              <div class="detail-label">NICKNAME</div>
              <div class="detail-value">{{ userInfo.nickname || '--' }}</div>
            </div>
            <div class="detail-row">
              <div class="detail-label">PHONE</div>
              <div class="detail-value">{{ userInfo.phone || '--' }}</div>
            </div>
            <div class="detail-row">
              <div class="detail-label">EMAIL</div>
              <div class="detail-value">{{ userInfo.email || '--' }}</div>
            </div>
            <div class="detail-row">
              <div class="detail-label">MEMBER LEVEL</div>
              <div class="detail-value vip-badge" :class="`vip-${userInfo.vipLevel || 1}`">
                {{ getVipLevelText(userInfo.vipLevel || 1) }}
              </div>
            </div>
          </div>
        </div>

        <!-- Action Buttons -->
        <div class="action-buttons">
          <button class="btn-brutal btn-primary" @click="showEditDialog = true">
            EDIT PROFILE
          </button>
          <button class="btn-brutal btn-secondary" @click="showPasswordDialog = true">
            CHANGE PASSWORD
          </button>
        </div>
      </section>

      <!-- Orders Section -->
      <section class="orders-section">
        <h2 class="brutalist-title">MY ORDERS</h2>

        <!-- Order Status Tabs -->
        <div class="order-tabs">
          <button
            v-for="tab in orderTabs"
            :key="tab.value"
            :class="['tab-btn', { active: activeTab === tab.value }]"
            @click="activeTab = tab.value"
          >
            {{ tab.label }}
          </button>
        </div>

        <!-- Orders List -->
        <div v-if="filteredOrders.length === 0" class="empty-state">
          <div class="empty-icon">NO ORDERS</div>
          <div class="empty-text">{{ getEmptyText() }}</div>
        </div>

        <div v-else class="orders-list">
          <div
            v-for="order in filteredOrders"
            :key="order.id"
            class="order-card"
            @click="viewOrderDetail(order.id)"
          >
            <div class="order-header">
              <div class="order-number">ORDER #{{ order.orderNo }}</div>
              <div :class="['order-status', `status-${order.status}`]">
                {{ getStatusText(order.status) }}
              </div>
            </div>

            <div class="order-body">
              <div class="order-movie">
                <div class="movie-label">MOVIE</div>
                <div class="movie-title">{{ order.movieTitle }}</div>
              </div>

              <div class="order-info">
                <div class="info-item">
                  <span class="info-label">CINEMA</span>
                  <span class="info-value">{{ order.cinemaName }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">HALL</span>
                  <span class="info-value">{{ order.hallName }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">TIME</span>
                  <span class="info-value">{{ formatTime(order.startTime) }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">SEATS</span>
                  <span class="info-value seats">{{ formatSeats(order.seats) }}</span>
                </div>
              </div>

              <div class="order-footer">
                <div class="order-amount">¥{{ order.finalAmount }}</div>
                <div class="order-actions">
                  <button
                    v-if="order.status === 0"
                    class="btn-order btn-cancel"
                    @click.stop="cancelOrder(order.id)"
                  >
                    CANCEL
                  </button>
                  <button
                    v-if="order.status === 0"
                    class="btn-order btn-pay"
                    @click.stop="goToPayment(order.id)"
                  >
                    PAY NOW
                  </button>
                  <button
                    v-else
                    class="btn-order btn-view"
                    @click.stop="viewOrderDetail(order.id)"
                  >
                    VIEW DETAILS
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Pagination -->
        <div v-if="totalPages > 1" class="pagination">
          <button
            class="btn-page"
            :disabled="currentPage === 1"
            @click="changePage(currentPage - 1)"
          >
            PREV
          </button>
          <span class="page-info">{{ currentPage }} / {{ totalPages }}</span>
          <button
            class="btn-page"
            :disabled="currentPage === totalPages"
            @click="changePage(currentPage + 1)"
          >
            NEXT
          </button>
        </div>
      </section>

      <!-- Logout Button -->
      <div class="logout-section">
        <button class="btn-brutal btn-logout" @click="handleLogout">
          LOGOUT
        </button>
      </div>
    </div>

    <!-- Edit Profile Dialog -->
    <div v-if="showEditDialog" class="dialog-overlay" @click="showEditDialog = false">
      <div class="dialog-brutalist" @click.stop>
        <div class="dialog-header">
          <h3>EDIT PROFILE</h3>
          <button class="btn-close" @click="showEditDialog = false">×</button>
        </div>
        <div class="dialog-body">
          <div class="form-group">
            <label>NICKNAME</label>
            <input
              v-model="editForm.nickname"
              type="text"
              class="input-brutalist"
              placeholder="Enter nickname"
            />
          </div>
          <div class="form-group">
            <label>PHONE</label>
            <input
              v-model="editForm.phone"
              type="tel"
              class="input-brutalist"
              placeholder="Enter phone number"
            />
          </div>
          <div class="form-group">
            <label>EMAIL</label>
            <input
              v-model="editForm.email"
              type="email"
              class="input-brutalist"
              placeholder="Enter email"
            />
          </div>
        </div>
        <div class="dialog-footer">
          <button class="btn-brutal" @click="showEditDialog = false">CANCEL</button>
          <button class="btn-brutal btn-primary" @click="handleUpdateProfile">SAVE</button>
        </div>
      </div>
    </div>

    <!-- Change Password Dialog -->
    <div v-if="showPasswordDialog" class="dialog-overlay" @click="showPasswordDialog = false">
      <div class="dialog-brutalist" @click.stop>
        <div class="dialog-header">
          <h3>CHANGE PASSWORD</h3>
          <button class="btn-close" @click="showPasswordDialog = false">×</button>
        </div>
        <div class="dialog-body">
          <div class="form-group">
            <label>CURRENT PASSWORD</label>
            <input
              v-model="passwordForm.oldPassword"
              type="password"
              class="input-brutalist"
              placeholder="Enter current password"
            />
          </div>
          <div class="form-group">
            <label>NEW PASSWORD</label>
            <input
              v-model="passwordForm.newPassword"
              type="password"
              class="input-brutalist"
              placeholder="Enter new password"
            />
          </div>
          <div class="form-group">
            <label>CONFIRM PASSWORD</label>
            <input
              v-model="passwordForm.confirmPassword"
              type="password"
              class="input-brutalist"
              placeholder="Confirm new password"
            />
          </div>
        </div>
        <div class="dialog-footer">
          <button class="btn-brutal" @click="showPasswordDialog = false">CANCEL</button>
          <button class="btn-brutal btn-primary" @click="handleChangePassword">CHANGE</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getUserInfo, updateUserInfo, changePassword } from '@/api/user'
import { getUserOrders, cancelOrder as cancelOrderApi } from '@/api/order'
import { ElMessage } from 'element-plus'
import MessageNotification from '@/components/MessageNotification.vue'

const router = useRouter()
const userStore = useUserStore()

// State
const loading = ref(true)
const error = ref(null)
const userInfo = ref({})
const orders = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const activeTab = ref('all')
const showEditDialog = ref(false)
const showPasswordDialog = ref(false)

const editForm = ref({
  nickname: '',
  phone: '',
  email: ''
})

const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const orderTabs = [
  { label: 'ALL', value: 'all' },
  { label: 'PENDING', value: 'pending' },
  { label: 'PAID', value: 'paid' },
  { label: 'CANCELLED', value: 'cancelled' }
]

// Computed
const filteredOrders = computed(() => {
  if (activeTab.value === 'all') return orders.value
  return orders.value.filter(order => {
    if (activeTab.value === 'pending') return order.status === 0
    if (activeTab.value === 'paid') return order.status === 1
    if (activeTab.value === 'cancelled') return order.status === 2
    return true
  })
})

const totalPages = computed(() => Math.ceil(total.value / pageSize.value))

// Methods
const loadUserData = async () => {
  try {
    loading.value = true
    error.value = null

    // Load user info
    const userRes = await getUserInfo()
    userInfo.value = userRes.data

    // Initialize edit form
    editForm.value = {
      nickname: userInfo.value.nickname || '',
      phone: userInfo.value.phone || '',
      email: userInfo.value.email || ''
    }

    // Load orders
    await loadOrders()
  } catch (err) {
    console.error('Failed to load user data:', err)
    error.value = 'FAILED TO LOAD USER DATA'
  } finally {
    loading.value = false
  }
}

const loadOrders = async () => {
  try {
    const res = await getUserOrders({
      page: currentPage.value,
      size: pageSize.value
    })
    orders.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (err) {
    console.error('Failed to load orders:', err)
  }
}

const getVipLevelText = (level) => {
  const levels = {
    1: '普通会员',
    2: '银卡会员',
    3: '金卡会员',
    4: '钻石会员'
  }
  return levels[level] || '普通会员'
}

const getStatusText = (status) => {
  const texts = {
    0: 'PENDING',
    1: 'PAID',
    2: 'CANCELLED',
    3: 'REFUNDED'
  }
  return texts[status] || 'UNKNOWN'
}

const getEmptyText = () => {
  if (activeTab.value === 'pending') return 'No pending orders'
  if (activeTab.value === 'paid') return 'No paid orders'
  if (activeTab.value === 'cancelled') return 'No cancelled orders'
  return 'No orders yet'
}

const formatTime = (timeStr) => {
  if (!timeStr) return '--'
  const date = new Date(timeStr)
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

const changePage = (page) => {
  currentPage.value = page
  loadOrders()
}

const handleUpdateProfile = async () => {
  try {
    await updateUserInfo(editForm.value)
    userInfo.value = { ...userInfo.value, ...editForm.value }
    showEditDialog.value = false
    alert('Profile updated successfully')
  } catch (err) {
    alert('Failed to update profile: ' + (err.message || 'Unknown error'))
  }
}

const handleChangePassword = async () => {
  if (!passwordForm.value.oldPassword || !passwordForm.value.newPassword) {
    ElMessage.error('请填写所有字段')
    return
  }

  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    ElMessage.error('两次输入的新密码不一致')
    return
  }

  if (passwordForm.value.newPassword.length < 6) {
    ElMessage.error('新密码长度不能少于6位')
    return
  }

  try {
    await changePassword({
      oldPassword: passwordForm.value.oldPassword,
      newPassword: passwordForm.value.newPassword
    })
    showPasswordDialog.value = false
    passwordForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
    ElMessage.success('密码修改成功')
  } catch (err) {
    console.error('Change password error:', err)
    if (err.response?.data?.code === 1003) {
      ElMessage.error('当前密码错误，请重新输入')
    } else {
      ElMessage.error(err.response?.data?.message || '密码修改失败，请检查当前密码是否正确')
    }
  }
}

const cancelOrder = async (orderId) => {
  if (!confirm('Are you sure you want to cancel this order?')) return

  try {
    await cancelOrderApi(orderId)
    await loadOrders()
    alert('Order cancelled successfully')
  } catch (err) {
    alert('Failed to cancel order: ' + (err.message || 'Unknown error'))
  }
}

const viewOrderDetail = (orderId) => {
  router.push({ path: '/order-detail', query: { orderId } })
}

const goToPayment = (orderId) => {
  const order = orders.value.find(o => o.id === orderId)
  if (order) {
    router.push({
      path: '/payment',
      query: {
        orderId: order.id,
        orderNo: order.orderNo
      }
    })
  }
}

const handleLogout = () => {
  if (!confirm('Are you sure you want to logout?')) return
  userStore.logout()
  router.push('/login')
}

const goBack = () => {
  router.back()
}

const goHome = () => {
  router.push('/')
}

const goToCouponCenter = () => {
  router.push('/coupon-center')
}

const goToMember = () => {
  router.push('/member')
}

const goToMessages = () => {
  router.push('/message-center')
}

// Lifecycle
onMounted(() => {
  loadUserData()
})
</script>

<style scoped>
@import '@/styles/brutalist.css';

.user-center-page {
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
.user-center-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: var(--space-xl) var(--space-md);
}

/* Section */
.user-info-section,
.orders-section {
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

/* User Card */
.user-card {
  display: grid;
  grid-template-columns: auto 1fr;
  gap: var(--space-lg);
  padding: var(--space-xl);
  background: var(--color-surface);
  border: var(--border-thick);
  box-shadow: var(--shadow-hard);
}

.user-avatar {
  width: 120px;
  height: 120px;
}

.avatar-placeholder {
  width: 100%;
  height: 100%;
  background: var(--color-accent);
  color: #000;
  font-family: var(--font-display);
  font-size: 48px;
  font-weight: 900;
  display: flex;
  align-items: center;
  justify-content: center;
  border: var(--border-thick);
}

.user-details {
  display: flex;
  flex-direction: column;
  gap: var(--space-md);
  justify-content: center;
}

.detail-row {
  display: grid;
  grid-template-columns: 140px 1fr;
  gap: var(--space-md);
  align-items: center;
}

.detail-label {
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--color-text-dim);
  letter-spacing: 2px;
  text-transform: uppercase;
}

.detail-value {
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 700;
  color: var(--color-text);
}

.vip-badge {
  display: inline-block;
  padding: 6px 16px;
  background: var(--color-bg);
  border: 2px solid var(--color-accent);
  color: var(--color-accent);
  font-family: var(--font-mono);
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 2px;
}

.vip-badge.vip-2 {
  border-color: #c0c0c0;
  color: #c0c0c0;
}

.vip-badge.vip-3 {
  border-color: #ffd700;
  color: #ffd700;
}

.vip-badge.vip-4 {
  border-color: #b9f2ff;
  color: #b9f2ff;
}

/* Action Buttons */
.action-buttons {
  display: flex;
  gap: var(--space-md);
  margin-top: var(--space-lg);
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

.btn-brutal:hover:not(:disabled) {
  background: var(--color-accent);
  color: #000;
  transform: translate(-2px, -2px);
  box-shadow: 8px 8px 0 var(--color-accent);
}

.btn-brutal:active:not(:disabled) {
  transform: translate(2px, 2px);
  box-shadow: 2px 2px 0 var(--color-accent);
}

.btn-primary {
  background: var(--color-accent);
  color: #000;
}

.btn-secondary {
  border-color: var(--color-accent);
}

/* Order Tabs */
.order-tabs {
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

/* Orders List */
.orders-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-md);
}

.empty-state {
  padding: var(--space-xxl);
  text-align: center;
  background: var(--color-surface);
  border: var(--border-thick);
}

.empty-icon {
  font-family: var(--font-display);
  font-size: 48px;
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

/* Order Card */
.order-card {
  background: var(--color-surface);
  border: var(--border-thick);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.order-card:hover {
  transform: translate(-4px, -4px);
  box-shadow: var(--shadow-hard);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--space-md);
  border-bottom: 2px solid var(--color-border);
}

.order-number {
  font-family: var(--font-mono);
  font-size: 12px;
  font-weight: 700;
  color: var(--color-text-dim);
  letter-spacing: 2px;
}

.order-status {
  font-family: var(--font-mono);
  font-size: 11px;
  font-weight: 700;
  padding: 4px 12px;
  letter-spacing: 2px;
  text-transform: uppercase;
}

.order-status.status-0 {
  background: var(--color-accent);
  color: #000;
}

.order-status.status-1 {
  background: #4ade80;
  color: #000;
}

.order-status.status-2,
.order-status.status-3 {
  background: var(--color-accent2);
  color: #fff;
}

.order-body {
  padding: var(--space-md);
}

.order-movie {
  margin-bottom: var(--space-md);
}

.movie-label {
  font-family: var(--font-mono);
  font-size: 10px;
  color: var(--color-text-dim);
  letter-spacing: 2px;
  margin-bottom: 4px;
}

.movie-title {
  font-family: var(--font-display);
  font-size: 20px;
  font-weight: 900;
  color: var(--color-text);
}

.order-info {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: var(--space-sm);
  margin-bottom: var(--space-md);
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-family: var(--font-mono);
  font-size: 10px;
  color: var(--color-text-dim);
  letter-spacing: 2px;
}

.info-value {
  font-family: var(--font-mono);
  font-size: 13px;
  color: var(--color-text);
}

.info-value.seats {
  color: var(--color-accent);
  font-weight: 700;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: var(--space-md);
  border-top: 2px solid var(--color-border);
}

.order-amount {
  font-family: var(--font-display);
  font-size: 28px;
  font-weight: 900;
  color: var(--color-accent);
}

.order-actions {
  display: flex;
  gap: var(--space-sm);
}

.btn-order {
  font-family: var(--font-mono);
  font-size: 11px;
  font-weight: 700;
  padding: 10px 20px;
  border: 2px solid;
  cursor: pointer;
  transition: all var(--transition-fast);
  letter-spacing: 2px;
  text-transform: uppercase;
}

.btn-cancel {
  background: var(--color-bg);
  border-color: var(--color-accent2);
  color: var(--color-accent2);
}

.btn-cancel:hover {
  background: var(--color-accent2);
  color: #fff;
}

.btn-pay {
  background: var(--color-accent);
  border-color: var(--color-accent);
  color: #000;
}

.btn-pay:hover {
  background: #000;
  color: var(--color-accent);
}

.btn-view {
  background: var(--color-surface);
  border-color: var(--color-border);
  color: var(--color-text);
}

.btn-view:hover {
  background: var(--color-accent);
  border-color: var(--color-accent);
  color: #000;
}

/* Pagination */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: var(--space-md);
  margin-top: var(--space-lg);
}

.btn-page {
  font-family: var(--font-mono);
  font-size: 12px;
  font-weight: 700;
  padding: 10px 20px;
  background: var(--color-surface);
  border: 2px solid var(--color-border);
  cursor: pointer;
  letter-spacing: 2px;
}

.btn-page:hover:not(:disabled) {
  background: var(--color-accent);
  border-color: var(--color-accent);
  color: #000;
}

.btn-page:disabled {
  opacity: 0.3;
  cursor: not-allowed;
}

.page-info {
  font-family: var(--font-mono);
  font-size: 13px;
  color: var(--color-text-dim);
  letter-spacing: 2px;
}

/* Logout */
.logout-section {
  margin-top: var(--space-xxl);
  padding-top: var(--space-xl);
  border-top: var(--border-thick);
}

.btn-logout {
  width: 100%;
  background: var(--color-accent2);
  color: #fff;
  border-color: var(--color-accent2);
}

.btn-logout:hover {
  background: #000;
  color: var(--color-accent2);
  box-shadow: 8px 8px 0 var(--color-accent2);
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
  max-width: 500px;
  width: 100%;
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

.form-group {
  margin-bottom: var(--space-md);
}

.form-group label {
  display: block;
  font-family: var(--font-mono);
  font-size: 11px;
  font-weight: 700;
  color: var(--color-text-dim);
  letter-spacing: 2px;
  margin-bottom: 8px;
  text-transform: uppercase;
}

.input-brutalist {
  width: 100%;
  font-family: var(--font-mono);
  font-size: 14px;
  padding: 12px 16px;
  background: var(--color-bg);
  border: 2px solid var(--color-border);
  color: var(--color-text);
  box-sizing: border-box;
}

.input-brutalist:focus {
  outline: none;
  border-color: var(--color-accent);
}

.dialog-footer {
  display: flex;
  gap: var(--space-md);
  padding: var(--space-md);
  border-top: var(--border-thick);
}

.dialog-footer .btn-brutal {
  margin-top: 0;
  padding: 12px 24px;
  font-size: 12px;
}

/* Responsive */
@media (max-width: 768px) {
  .user-card {
    grid-template-columns: 1fr;
    text-align: center;
  }

  .user-avatar {
    margin: 0 auto;
  }

  .detail-row {
    grid-template-columns: 1fr;
    gap: var(--space-xs);
  }

  .order-info {
    grid-template-columns: 1fr;
  }

  .action-buttons {
    flex-direction: column;
  }

  .order-tabs {
    flex-wrap: wrap;
  }

  .tab-btn {
    flex: 1 1 calc(50% - 8px);
    min-width: 120px;
  }

  .order-footer {
    flex-direction: column;
    gap: var(--space-md);
    align-items: stretch;
  }

  .order-actions {
    justify-content: stretch;
  }

  .btn-order {
    flex: 1;
  }
}
</style>
