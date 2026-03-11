<template>
  <div class="brutalist-cinema message-page">
    <!-- Navigation -->
    <nav class="navbar">
      <div class="nav-grid">
        <button class="btn-nav" @click="goBack">← BACK</button>
        <div class="brand" @click="goHome">
          <span class="brand-bracket">[</span>
          <span class="brand-name">MESSAGE CENTER</span>
          <span class="brand-bracket">]</span>
        </div>
        <div class="nav-actions">
          <button class="btn-mark-read" @click="handleMarkAllRead" :disabled="allRead">
            MARK ALL READ
          </button>
        </div>
      </div>
    </nav>

    <!-- Loading State -->
    <div v-if="loading" class="loading-screen">
      <div class="loading-text">LOADING MESSAGES</div>
      <div class="loading-bar"></div>
    </div>

    <!-- Error State -->
    <div v-else-if="error" class="brutalist-error">
      <div class="brutalist-error-title">{{ error }}</div>
      <button class="btn-brutal" @click="loadData">RETRY</button>
    </div>

    <!-- Main Content -->
    <div v-else class="message-container">
      <!-- Message Statistics -->
      <section class="stats-section">
        <h2 class="brutalist-title">STATISTICS</h2>
        <div class="stats-grid">
          <div class="stat-card" @click="filterByType(null, false)">
            <div class="stat-value">{{ statistics.totalCount }}</div>
            <div class="stat-label">TOTAL</div>
          </div>
          <div class="stat-card unread" @click="filterByType(null, false)">
            <div class="stat-value">{{ statistics.unreadCount }}</div>
            <div class="stat-label">UNREAD</div>
          </div>
          <div class="stat-card" @click="filterByType(1, false)">
            <div class="stat-value">{{ statistics.orderCount }}</div>
            <div class="stat-label">ORDERS</div>
          </div>
          <div class="stat-card" @click="filterByType(2, false)">
            <div class="stat-value">{{ statistics.couponCount }}</div>
            <div class="stat-label">COUPONS</div>
          </div>
          <div class="stat-card" @click="filterByType(3, false)">
            <div class="stat-value">{{ statistics.systemCount }}</div>
            <div class="stat-label">SYSTEM</div>
          </div>
          <div class="stat-card" @click="filterByType(4, false)">
            <div class="stat-value">{{ statistics.promotionCount }}</div>
            <div class="stat-label">PROMOTION</div>
          </div>
        </div>
      </section>

      <!-- Filter Section -->
      <section class="filter-section">
        <div class="filter-tabs">
          <button
            v-for="tab in filterTabs"
            :key="tab.value"
            :class="['tab-btn', { active: activeFilter === tab.value }]"
            @click="activeFilter = tab.value"
          >
            {{ tab.label }}
          </button>
        </div>
        <div class="read-toggle">
          <button
            :class="['toggle-btn', { active: showUnreadOnly }]"
            @click="showUnreadOnly = !showUnreadOnly"
          >
            {{ showUnreadOnly ? 'SHOW UNREAD ONLY' : 'SHOW ALL' }}
          </button>
        </div>
      </section>

      <!-- Messages List -->
      <section class="messages-section">
        <div v-if="filteredMessages.length === 0" class="empty-state">
          <div class="empty-icon">NO MESSAGES</div>
          <div class="empty-text">{{ getEmptyText() }}</div>
        </div>

        <div v-else class="messages-list">
          <div
            v-for="message in filteredMessages"
            :key="message.id"
            :class="['message-item', { unread: !message.isRead }]"
            @click="handleMessageClick(message)"
          >
            <div class="message-icon">
              <span class="icon">{{ getTypeIcon(message.type) }}</span>
            </div>

            <div class="message-content">
              <div class="message-header">
                <div class="message-type">{{ message.typeText }}</div>
                <div class="message-time">{{ message.timeAgo }}</div>
              </div>

              <div class="message-title">{{ message.title }}</div>
              <div class="message-text">{{ message.content }}</div>

              <div class="message-actions">
                <button
                  v-if="!message.isRead"
                  class="btn-action"
                  @click.stop="handleMarkAsRead(message.id)"
                >
                  MARK READ
                </button>
                <button
                  class="btn-action delete"
                  @click.stop="handleDelete(message.id)"
                >
                  DELETE
                </button>
              </div>
            </div>

            <div v-if="!message.isRead" class="unread-indicator"></div>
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
    </div>

    <!-- Toast Notification -->
    <div v-if="toast.show" :class="['toast', toast.type]">
      {{ toast.message }}
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getMessages, getMessageStatistics, markMessageAsRead, markAllAsRead, deleteMessage } from '@/api/message'

const router = useRouter()
const userStore = useUserStore()

// State
const loading = ref(true)
const error = ref(null)
const messages = ref([])
const statistics = ref({
  totalCount: 0,
  unreadCount: 0,
  orderCount: 0,
  couponCount: 0,
  systemCount: 0,
  promotionCount: 0
})
const activeFilter = ref(null)
const showUnreadOnly = ref(false)
const currentPage = ref(1)
const pageSize = ref(20)
const totalPages = ref(1)

// Toast
const toast = ref({
  show: false,
  message: '',
  type: 'success'
})

const filterTabs = [
  { label: 'ALL', value: null },
  { label: 'ORDER', value: 1 },
  { label: 'COUPON', value: 2 },
  { label: 'SYSTEM', value: 3 },
  { label: 'PROMOTION', value: 4 }
]

// Computed
const filteredMessages = computed(() => {
  let result = messages.value

  if (activeFilter.value !== null) {
    result = result.filter(m => m.type === activeFilter.value)
  }

  if (showUnreadOnly.value) {
    result = result.filter(m => !m.isRead)
  }

  return result
})

const allRead = computed(() => {
  return statistics.value.unreadCount === 0
})

// Methods
const loadData = async () => {
  try {
    loading.value = true
    error.value = null

    const statsRes = await getMessageStatistics()
    statistics.value = statsRes.data || statistics.value

    await loadMessages(currentPage.value)

    userStore.unreadMessageCount = statistics.value.unreadCount
  } catch (err) {
    console.error('Failed to load messages:', err)
    error.value = 'FAILED TO LOAD MESSAGES'
  } finally {
    loading.value = false
  }
}

const loadMessages = async (page) => {
  try {
    const params = {
      page,
      size: pageSize.value
    }

    if (activeFilter.value !== null) {
      params.type = activeFilter.value
    }

    if (showUnreadOnly.value) {
      params.isRead = false
    }

    const res = await getMessages(params)
    messages.value = res.data.records || []
    totalPages.value = res.data.pages || 1
  } catch (err) {
    console.error('Failed to load messages:', err)
    throw err
  }
}

const filterByType = (type, unreadOnly = false) => {
  activeFilter.value = type
  showUnreadOnly.value = unreadOnly
  currentPage.value = 1
  loadMessages(1)
}

const handleMessageClick = async (message) => {
  if (!message.isRead) {
    await handleMarkAsRead(message.id)
  }

  if (message.relatedId) {
    if (message.type === 1) {
      router.push({ name: 'OrderDetail', query: { orderId: message.relatedId } })
    } else if (message.type === 2) {
      router.push({ name: 'CouponCenter' })
    }
  }
}

const handleMarkAsRead = async (messageId) => {
  try {
    await markMessageAsRead(messageId)

    const message = messages.value.find(m => m.id === messageId)
    if (message) {
      message.isRead = true
      statistics.value.unreadCount--
      userStore.decrementUnreadCount()
    }

    showToast('Message marked as read', 'success')
  } catch (err) {
    console.error('Failed to mark message as read:', err)
    showToast('Failed to mark message as read', 'error')
  }
}

const handleMarkAllRead = async () => {
  try {
    await markAllAsRead()

    messages.value.forEach(m => m.isRead = true)
    statistics.value.unreadCount = 0
    userStore.clearUnreadCount()

    showToast('All messages marked as read', 'success')
  } catch (err) {
    console.error('Failed to mark all as read:', err)
    showToast('Failed to mark all as read', 'error')
  }
}

const handleDelete = async (messageId) => {
  if (!confirm('Are you sure you want to delete this message?')) return

  try {
    await deleteMessage(messageId)

    const index = messages.value.findIndex(m => m.id === messageId)
    if (index > -1) {
      const message = messages.value[index]
      if (!message.isRead) {
        statistics.value.unreadCount--
        userStore.decrementUnreadCount()
      }
      messages.value.splice(index, 1)
    }

    showToast('Message deleted', 'success')
  } catch (err) {
    console.error('Failed to delete message:', err)
    showToast('Failed to delete message', 'error')
  }
}

const changePage = (page) => {
  currentPage.value = page
  loadMessages(page)
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const getTypeIcon = (type) => {
  const icons = {
    1: '🎫',
    2: '🎟️',
    3: '📢',
    4: '🎁'
  }
  return icons[type] || '📬'
}

const getEmptyText = () => {
  if (showUnreadOnly.value) return 'No unread messages'
  if (activeFilter.value !== null) return `No ${filterTabs.find(t => t.value === activeFilter.value)?.label} messages`
  return 'No messages yet'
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

watch([activeFilter, showUnreadOnly], () => {
  currentPage.value = 1
  loadMessages(1)
})

onMounted(() => {
  loadData()
})
</script>

<style scoped>
@import '@/styles/brutalist.css';

.message-page {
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

.nav-actions {
  display: flex;
  gap: 12px;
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

.btn-nav,
.btn-mark-read {
  font-family: var(--font-mono);
  font-size: 12px;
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

.btn-nav:hover,
.btn-mark-read:hover:not(:disabled) {
  background: var(--color-accent);
  color: #000;
  border-color: var(--color-accent);
}

.btn-mark-read:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* Container */
.message-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: var(--space-xl) var(--space-md);
}

/* Statistics */
.stats-section {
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

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: var(--space-md);
}

.stat-card {
  background: var(--color-surface);
  border: var(--border-thick);
  padding: var(--space-lg);
  text-align: center;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-hard);
}

.stat-card.unread {
  background: var(--color-accent);
}

.stat-value {
  font-family: var(--font-display);
  font-size: 32px;
  font-weight: 900;
  color: var(--color-text);
  margin-bottom: 8px;
}

.stat-card.unread .stat-value {
  color: #000;
}

.stat-label {
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--color-text-dim);
  letter-spacing: 2px;
}

/* Filter */
.filter-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-lg);
  gap: var(--space-md);
  flex-wrap: wrap;
}

.filter-tabs {
  display: flex;
  gap: var(--space-sm);
  flex: 1;
  flex-wrap: wrap;
}

.tab-btn {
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

.read-toggle {
  flex-shrink: 0;
}

.toggle-btn {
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

.toggle-btn:hover,
.toggle-btn.active {
  background: var(--color-accent);
  border-color: var(--color-accent);
  color: #000;
}

/* Messages */
.messages-section {
  min-height: 400px;
}

.messages-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-md);
}

.message-item {
  display: flex;
  background: var(--color-surface);
  border: var(--border-thick);
  padding: var(--space-md);
  cursor: pointer;
  transition: all var(--transition-fast);
  position: relative;
}

.message-item:hover {
  transform: translateX(4px);
  box-shadow: var(--shadow-hard);
}

.message-item.unread {
  border-left: 6px solid var(--color-accent);
}

.message-icon {
  flex-shrink: 0;
  width: 60px;
  display: flex;
  align-items: flex-start;
  justify-content: center;
  padding-top: 8px;
}

.icon {
  font-size: 32px;
}

.message-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.message-type {
  font-family: var(--font-mono);
  font-size: 11px;
  font-weight: 700;
  color: var(--color-accent);
  letter-spacing: 2px;
  text-transform: uppercase;
  padding: 4px 8px;
  background: var(--color-bg);
  display: inline-block;
}

.message-time {
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--color-text-dim);
}

.message-title {
  font-family: var(--font-display);
  font-size: 16px;
  font-weight: 700;
  color: var(--color-text);
}

.message-text {
  font-family: var(--font-mono);
  font-size: 13px;
  color: var(--color-text-dim);
  line-height: 1.6;
}

.message-actions {
  display: flex;
  gap: 8px;
  margin-top: 8px;
}

.btn-action {
  font-family: var(--font-mono);
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 1px;
  padding: 8px 16px;
  background: var(--color-bg);
  color: var(--color-text);
  border: 2px solid var(--color-border);
  cursor: pointer;
  transition: all var(--transition-fast);
  text-transform: uppercase;
}

.btn-action:hover {
  border-color: var(--color-accent);
  color: var(--color-accent);
}

.btn-action.delete:hover {
  border-color: var(--color-accent2);
  color: var(--color-accent2);
}

.unread-indicator {
  position: absolute;
  right: 16px;
  top: 50%;
  transform: translateY(-50%);
  width: 10px;
  height: 10px;
  background: var(--color-accent);
  border-radius: 50%;
}

/* Empty */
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

/* Pagination */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: var(--space-md);
  margin-top: var(--space-xl);
}

.btn-page {
  font-family: var(--font-mono);
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 2px;
  padding: 12px 24px;
  background: var(--color-surface);
  color: var(--color-text);
  border: var(--border-thick);
  cursor: pointer;
  transition: all var(--transition-fast);
  text-transform: uppercase;
}

.btn-page:hover:not(:disabled) {
  background: var(--color-accent);
  color: #000;
  border-color: var(--color-accent);
}

.btn-page:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-info {
  font-family: var(--font-mono);
  font-size: 13px;
  font-weight: 700;
  color: var(--color-text);
  letter-spacing: 2px;
}

/* Loading */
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

/* Error */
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

/* Responsive */
@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .filter-section {
    flex-direction: column;
    align-items: stretch;
  }

  .filter-tabs {
    justify-content: center;
  }

  .brand-name {
    font-size: 20px;
  }

  .brand-bracket {
    font-size: 20px;
  }
}
</style>
