<template>
  <div class="brutalist-cinema ticket-page">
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
      <button class="btn-brutal" @click="loadTicket">RETRY</button>
    </div>

    <!-- Ticket Content -->
    <div v-else class="ticket-container">
      <!-- Ticket Header -->
      <div class="ticket-header">
        <div class="ticket-label">MOVIE TICKET</div>
        <div class="ticket-status success">PAID</div>
      </div>

      <!-- Movie Section -->
      <div class="ticket-movie">
        <div class="movie-poster" :style="{ backgroundImage: `url(${ticket.moviePoster})` }"></div>
        <div class="movie-info">
          <h1 class="movie-title">{{ ticket.movieTitle }}</h1>
          <div class="movie-meta">
            <span class="meta-item">{{ ticket.cinemaName }}</span>
            <span class="separator">|</span>
            <span class="meta-item">{{ ticket.hallName }}</span>
            <span v-if="ticket.hallType" class="meta-tag">{{ ticket.hallType }}</span>
          </div>
        </div>
      </div>

      <!-- Showtime Section -->
      <div class="ticket-section">
        <div class="section-label">SHOWTIME</div>
        <div class="showtime-info">
          <div class="showtime-date">{{ formatDate(ticket.startTime) }}</div>
          <div class="showtime-time">{{ formatTime(ticket.startTime) }}</div>
        </div>
      </div>

      <!-- Seats Section -->
      <div class="ticket-section">
        <div class="section-label">SEATS</div>
        <div class="seats-info">
          <div class="seats-list">{{ formatSeats(ticket.seats) }}</div>
          <div class="seats-count">{{ ticket.ticketCount }} Ticket(s)</div>
        </div>
      </div>

      <!-- Ticket Number Section -->
      <div class="ticket-section ticket-number-section">
        <div class="section-label">TICKET NUMBER</div>
        <div class="ticket-number">{{ ticket.ticketNo }}</div>
        <div class="ticket-notice">Present this number at the cinema counter</div>
      </div>

      <!-- QR Code Section -->
      <div class="ticket-section qr-section">
        <div class="qr-placeholder">
          <div class="qr-pattern">
            <div class="qr-code">
              <div class="qr-text">TICKET</div>
              <div class="ticket-no-small">{{ ticket.ticketNo }}</div>
            </div>
          </div>
        </div>
        <div class="qr-notice">Scan or show this code at cinema</div>
      </div>

      <!-- Order Info -->
      <div class="ticket-footer">
        <div class="order-info">
          <span class="order-label">ORDER NO:</span>
          <span class="order-value">{{ ticket.orderNo }}</span>
        </div>
        <div class="order-info">
          <span class="order-label">PAID:</span>
          <span class="order-value">{{ formatDateTime(ticket.payTime) }}</span>
        </div>
      </div>

      <!-- Actions -->
      <div class="ticket-actions">
        <button class="btn-brutal" @click="goBack">BACK TO ORDER</button>
        <button class="btn-brutal btn-primary" @click="saveTicket">SAVE TICKET</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getOrderDetail } from '@/api/order'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()

// State
const loading = ref(true)
const error = ref(null)
const ticket = ref({})

// Methods
const loadTicket = async () => {
  try {
    loading.value = true
    error.value = null

    const orderId = route.query.orderId
    if (!orderId) {
      error.value = 'MISSING ORDER ID'
      return
    }

    const res = await getOrderDetail(orderId)
    ticket.value = res.data

    // Check if order is paid
    if (ticket.value.status !== 1) {
      error.value = 'ORDER NOT PAID'
      return
    }
  } catch (err) {
    console.error('Failed to load ticket:', err)
    error.value = 'FAILED TO LOAD TICKET'
  } finally {
    loading.value = false
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return '--'
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'long'
  })
}

const formatTime = (dateStr) => {
  if (!dateStr) return '--'
  const date = new Date(dateStr)
  return date.toLocaleTimeString('zh-CN', {
    hour: '2-digit',
    minute: '2-digit'
  })
}

const formatDateTime = (dateStr) => {
  if (!dateStr) return '--'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

const formatSeats = (seats) => {
  if (!seats) return '--'
  try {
    const seatsArray = typeof seats === 'string' ? JSON.parse(seats) : seats
    return seatsArray.map(s => {
      const row = String.fromCharCode(64 + (s.row || s.seatRow))
      const col = s.col || s.seatCol
      return `${row}${col}`
    }).join(', ')
  } catch {
    return seats
  }
}

const goBack = () => {
  router.back()
}

const goHome = () => {
  router.push('/')
}

const saveTicket = () => {
  ElMessage.success('Screenshot this page to save your ticket')
}

// Lifecycle
onMounted(() => {
  loadTicket()
})
</script>

<style scoped>
@import '@/styles/brutalist.css';

.ticket-page {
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

/* Ticket Container */
.ticket-container {
  max-width: 700px;
  margin: 40px auto;
  background: var(--color-surface);
  border: var(--border-thick);
  box-shadow: 12px 12px 0 var(--color-accent);
}

/* Ticket Header */
.ticket-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 30px 40px;
  border-bottom: var(--border-thick);
  background: linear-gradient(135deg, var(--color-accent) 0%, #00cc6a 100%);
}

.ticket-label {
  font-family: var(--font-display);
  font-size: 24px;
  font-weight: 900;
  color: #000;
  letter-spacing: 3px;
}

.ticket-status {
  font-family: var(--font-mono);
  font-size: 12px;
  font-weight: 700;
  padding: 8px 16px;
  background: #000;
  color: #fff;
  letter-spacing: 2px;
  text-transform: uppercase;
}

/* Movie Section */
.ticket-movie {
  display: grid;
  grid-template-columns: 120px 1fr;
  gap: 30px;
  padding: 40px;
  border-bottom: 2px solid var(--color-border);
}

.movie-poster {
  width: 120px;
  height: 180px;
  background-size: cover;
  background-position: center;
  border: var(--border-thick);
  box-shadow: 6px 6px 0 var(--color-accent);
}

.movie-info {
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 15px;
}

.movie-title {
  font-family: var(--font-display);
  font-size: 32px;
  font-weight: 900;
  color: var(--color-text);
  line-height: 1.2;
  margin: 0;
  text-transform: uppercase;
  letter-spacing: -1px;
}

.movie-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.meta-item {
  font-family: var(--font-mono);
  font-size: 14px;
  color: var(--color-text-dim);
}

.separator {
  color: var(--color-border);
}

.meta-tag {
  font-family: var(--font-mono);
  font-size: 11px;
  padding: 4px 8px;
  background: var(--color-accent);
  color: #000;
  font-weight: 700;
  letter-spacing: 1px;
  text-transform: uppercase;
}

/* Ticket Section */
.ticket-section {
  padding: 30px 40px;
  border-bottom: 2px solid var(--color-border);
}

.section-label {
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--color-text-dim);
  letter-spacing: 2px;
  text-transform: uppercase;
  margin-bottom: 12px;
}

/* Showtime */
.showtime-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.showtime-date {
  font-family: var(--font-display);
  font-size: 20px;
  font-weight: 700;
  color: var(--color-text);
}

.showtime-time {
  font-family: var(--font-display);
  font-size: 32px;
  font-weight: 900;
  color: var(--color-accent);
}

/* Seats */
.seats-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.seats-list {
  font-family: var(--font-mono);
  font-size: 18px;
  font-weight: 700;
  color: var(--color-accent);
  letter-spacing: 2px;
}

.seats-count {
  font-family: var(--font-mono);
  font-size: 14px;
  color: var(--color-text-dim);
}

/* Ticket Number */
.ticket-number-section {
  text-align: center;
  background: rgba(0, 255, 136, 0.05);
}

.ticket-number {
  font-family: var(--font-mono);
  font-size: 20px;
  font-weight: 700;
  color: var(--color-accent);
  letter-spacing: 2px;
  margin: 15px 0;
  word-break: break-all;
  line-height: 1.4;
}

.ticket-notice {
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--color-text-dim);
  letter-spacing: 1px;
}

/* QR Code */
.qr-section {
  text-align: center;
  padding: 40px;
  background: #fff;
}

.qr-placeholder {
  display: flex;
  justify-content: center;
  margin-bottom: 20px;
}

.qr-pattern {
  width: 200px;
  height: 200px;
  background: #000;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.qr-code {
  text-align: center;
  color: #fff;
}

.qr-text {
  font-family: var(--font-display);
  font-size: 14px;
  font-weight: 900;
  letter-spacing: 2px;
  margin-bottom: 8px;
}

.ticket-no-small {
  font-family: var(--font-mono);
  font-size: 10px;
  letter-spacing: 1px;
  opacity: 0.8;
}

.qr-notice {
  font-family: var(--font-mono);
  font-size: 11px;
  color: #000;
  letter-spacing: 1px;
}

/* Ticket Footer */
.ticket-footer {
  display: flex;
  justify-content: space-between;
  padding: 20px 40px;
  background: rgba(0, 0, 0, 0.3);
}

.order-info {
  display: flex;
  gap: 8px;
}

.order-label {
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--color-text-dim);
  letter-spacing: 1px;
}

.order-value {
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--color-text);
  letter-spacing: 1px;
}

/* Actions */
.ticket-actions {
  display: flex;
  gap: 15px;
  padding: 30px 40px;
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

.btn-brutal.btn-primary {
  background: var(--color-accent);
  color: #000;
}

/* Responsive */
@media (max-width: 768px) {
  .ticket-movie {
    grid-template-columns: 1fr;
    text-align: center;
  }

  .movie-poster {
    margin: 0 auto;
  }

  .ticket-footer {
    flex-direction: column;
    gap: 10px;
    text-align: center;
  }

  .ticket-actions {
    flex-direction: column;
  }
}
</style>
