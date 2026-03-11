<template>
  <div class="brutalist-cinema seat-selection-page">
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
      <button class="btn-brutal" @click="loadScheduleData">RETRY</button>
    </div>

    <!-- Main Content -->
    <div v-else class="seat-selection-container">
      <!-- Movie Info Header -->
      <section class="movie-header">
        <div class="movie-header-grid">
          <div class="movie-poster-mini" :style="{ backgroundImage: `url(${schedule?.moviePoster})` }"></div>
          <div class="movie-info">
            <h1 class="movie-title">{{ schedule?.movieTitle }}</h1>
            <div class="movie-meta">
              <span class="meta-item">{{ schedule?.cinemaName }}</span>
              <span class="meta-separator">//</span>
              <span class="meta-item">{{ schedule?.hallName }}</span>
              <span class="meta-separator">//</span>
              <span class="meta-item">{{ formatTime(schedule?.startTime) }}</span>
            </div>
          </div>
          <div class="price-display">
            <div class="price-label">TICKET PRICE</div>
            <div class="price-value">¥{{ schedule?.price }}</div>
          </div>
        </div>
      </section>

      <!-- Seat Chart Section -->
      <section class="seat-section">
        <h2 class="brutalist-title">SELECT YOUR SEATS</h2>

        <!-- Seat Chart Component -->
        <SeatChart
          v-model="selectedSeats"
          :rows="hallInfo.rows"
          :cols="hallInfo.cols"
          :available-seats="availableSeats"
        />

        <!-- Selection Summary -->
        <div class="selection-summary">
          <div class="summary-grid">
            <div class="summary-info">
              <div class="summary-label">SELECTED</div>
              <div class="summary-value">{{ selectedSeats.length }} SEATS</div>
            </div>
            <div class="summary-info">
              <div class="summary-label">SELECTED SEATS</div>
              <div class="summary-value seat-list">
                <div v-if="selectedSeats.length === 0" class="no-seats">--</div>
                <div v-else class="selected-seats-container">
                  <span
                    v-for="(seat, index) in selectedSeats"
                    :key="index"
                    class="seat-tag"
                  >
                    {{ String.fromCharCode(64 + seat.row) }}{{ seat.col }}
                    <button
                      class="seat-remove"
                      @click="removeSeat(index)"
                      title="Remove seat"
                    >×</button>
                  </span>
                </div>
              </div>
            </div>
            <div class="summary-info summary-total">
              <div class="summary-label">TOTAL</div>
              <div class="summary-value total-price">¥{{ totalPrice }}</div>
            </div>
          </div>
        </div>

        <!-- Action Buttons -->
        <div class="action-buttons">
          <button
            class="btn-brutal btn-back"
            @click="goBack"
          >
            CANCEL
          </button>
          <button
            class="btn-brutal btn-primary btn-confirm"
            @click="handleConfirm"
            :disabled="selectedSeats.length === 0"
          >
            CONFIRM SELECTION →
          </button>
        </div>

        <!-- Selection Alert -->
        <div v-if="selectedSeats.length >= 6" class="selection-alert">
          ⚠ MAXIMUM 6 SEATS REACHED
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import SeatChart from '@/components/SeatChart.vue'
import { getScheduleDetail, getScheduleSeats } from '@/api/schedule'

const router = useRouter()
const route = useRoute()

// State
const loading = ref(true)
const error = ref(null)
const schedule = ref(null)
const hallInfo = ref({ rows: 8, cols: 10 })
const availableSeats = ref([])
const selectedSeats = ref([])

// Computed
const selectedSeatLabels = computed(() => {
  return selectedSeats.value
    .map(seat => `${String.fromCharCode(64 + seat.row)}排${seat.col}座`)
    .join(', ')
})

const totalPrice = computed(() => {
  if (!schedule.value) return 0
  return (selectedSeats.value.length * schedule.value.price).toFixed(2)
})

// Methods
const loadScheduleData = async () => {
  try {
    loading.value = true
    error.value = null

    const scheduleId = route.query.scheduleId
    if (!scheduleId) {
      error.value = 'MISSING SCHEDULE ID'
      return
    }

    // 并行加载场次详情和座位状态
    const [scheduleData, seatsData] = await Promise.all([
      getScheduleDetail(scheduleId),
      getScheduleSeats(scheduleId)
    ])

    schedule.value = scheduleData.data
    availableSeats.value = seatsData.data || []

    // 从后端获取影厅信息
    hallInfo.value = {
      rows: scheduleData.data.rowCount || 8,
      cols: scheduleData.data.colCount || 10
    }
  } catch (err) {
    console.error('加载场次数据失败:', err)
    error.value = 'FAILED TO LOAD SCHEDULE DATA'
  } finally {
    loading.value = false
  }
}

const formatTime = (timeStr) => {
  if (!timeStr) return '--'
  const date = new Date(timeStr)
  return date.toLocaleTimeString('zh-CN', {
    hour: '2-digit',
    minute: '2-digit'
  })
}

const handleConfirm = () => {
  if (selectedSeats.value.length === 0) {
    alert('请选择座位')
    return
  }

  // 将选座数据存储到 sessionStorage
  sessionStorage.setItem('selectedSeats', JSON.stringify(selectedSeats.value))
  sessionStorage.setItem('scheduleData', JSON.stringify(schedule.value))

  // 跳转到订单确认页
  router.push({
    path: '/order-confirm',
    query: {
      scheduleId: route.query.scheduleId
    }
  })
}

const removeSeat = (index) => {
  selectedSeats.value.splice(index, 1)
}

const goBack = () => {
  router.back()
}

const goHome = () => {
  router.push('/')
}

// Lifecycle
onMounted(() => {
  loadScheduleData()
})
</script>

<style scoped>
@import '@/styles/brutalist.css';

.seat-selection-page {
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

/* Movie Header */
.movie-header {
  padding: var(--space-xl) var(--space-md);
  border-bottom: var(--border-thick);
}

.movie-header-grid {
  max-width: 1400px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: auto 1fr auto;
  gap: var(--space-lg);
  align-items: center;
}

.movie-poster-mini {
  width: 80px;
  height: 120px;
  background-size: cover;
  background-position: center;
  border: var(--border-thick);
}

.movie-info {
  flex: 1;
}

.movie-title {
  font-family: var(--font-display);
  font-size: 32px;
  font-weight: 900;
  letter-spacing: 2px;
  margin-bottom: var(--space-sm);
  line-height: 1.2;
}

.movie-meta {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  flex-wrap: wrap;
}

.meta-item {
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--color-text-dim);
  letter-spacing: 2px;
  text-transform: uppercase;
}

.meta-separator {
  color: var(--color-border);
}

.price-display {
  text-align: center;
  padding: var(--space-md);
  background: var(--color-surface);
  border: var(--border-accent);
  min-width: 150px;
}

.price-label {
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--color-text-dim);
  letter-spacing: 2px;
  margin-bottom: 8px;
}

.price-value {
  font-family: var(--font-display);
  font-size: 36px;
  color: var(--color-accent);
  font-weight: 900;
  letter-spacing: 1px;
}

/* Seat Section */
.seat-section {
  max-width: 1000px;
  margin: 0 auto;
  padding: var(--space-xl) var(--space-md);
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

/* Selection Summary */
.selection-summary {
  margin-top: var(--space-xl);
  padding: var(--space-lg);
  background: var(--color-surface);
  border: var(--border-thick);
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--space-md);
}

.summary-info {
  text-align: center;
  padding: var(--space-md);
  background: var(--color-bg);
  border: 2px solid var(--color-border);
}

.summary-label {
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--color-text-dim);
  letter-spacing: 2px;
  margin-bottom: 8px;
}

.summary-value {
  font-family: var(--font-display);
  font-size: 20px;
  font-weight: 900;
  letter-spacing: 1px;
}

.seat-numbers {
  font-size: 14px;
  color: var(--color-accent);
}

.seat-list {
  text-align: left;
}

.no-seats {
  color: var(--color-text-dim);
  font-size: 14px;
}

.selected-seats-container {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.seat-tag {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 10px;
  background: var(--color-accent);
  color: #000;
  font-family: var(--font-mono);
  font-size: 13px;
  font-weight: 700;
  border: 2px solid var(--color-accent);
  letter-spacing: 1px;
}

.seat-remove {
  background: transparent;
  border: none;
  color: #000;
  font-size: 18px;
  font-weight: bold;
  cursor: pointer;
  padding: 0;
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  line-height: 1;
  transition: all 0.2s;
}

.seat-remove:hover {
  transform: scale(1.2);
  color: var(--color-accent2);
}

.summary-total {
  border-color: var(--color-accent);
  background: var(--color-surface);
}

.total-price {
  font-size: 32px;
  color: var(--color-accent);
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

.btn-brutal:disabled {
  opacity: 0.3;
  cursor: not-allowed;
}

.btn-primary {
  background: var(--color-accent);
  color: #000;
}

.btn-back:hover {
  background: var(--color-accent2);
  border-color: var(--color-accent2);
  box-shadow: 8px 8px 0 var(--color-accent2);
}

/* Selection Alert */
.selection-alert {
  margin-top: var(--space-md);
  padding: 12px 20px;
  background: var(--color-accent2);
  color: #fff;
  font-family: var(--font-mono);
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 2px;
  text-align: center;
  border: var(--border-thick);
}

/* Responsive */
@media (max-width: 1024px) {
  .movie-header-grid {
    grid-template-columns: 1fr;
    text-align: center;
  }

  .movie-poster-mini {
    margin: 0 auto;
  }

  .movie-meta {
    justify-content: center;
  }

  .price-display {
    margin: 0 auto;
  }
}

@media (max-width: 768px) {
  .nav-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }

  .movie-title {
    font-size: 24px;
  }

  .summary-grid {
    grid-template-columns: 1fr;
  }

  .action-buttons {
    flex-direction: column;
  }

  .brutalist-title {
    font-size: 24px;
  }
}
</style>
