<template>
  <div class="brutalist-cinema cinema-list-page">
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
      <button class="btn-brutal" @click="loadCinemas">RETRY</button>
    </div>

    <!-- Main Content -->
    <div v-else class="cinema-list-container">
      <!-- Movie Info Header -->
      <section class="movie-header" v-if="movieInfo">
        <div class="movie-header-grid">
          <div class="movie-poster-mini" :style="{ backgroundImage: `url(${movieInfo.poster})` }"></div>
          <div class="movie-info">
            <h1 class="movie-title">{{ movieInfo.title }}</h1>
            <div class="movie-meta">
              <span class="meta-item">{{ movieInfo.duration }}min</span>
              <span class="meta-separator">//</span>
              <span class="meta-item">{{ movieInfo.genre }}</span>
              <span class="meta-separator">//</span>
              <span class="meta-item">{{ movieInfo.rating }}★</span>
            </div>
          </div>
        </div>
      </section>

      <!-- Search Bar -->
      <section class="search-section">
        <div class="search-bar">
          <input
            v-model="searchKeyword"
            type="text"
            class="input-brutalist"
            placeholder="Search cinemas by name or address..."
            @keyup.enter="handleSearch"
          />
          <button class="btn-brutal btn-search" @click="handleSearch">SEARCH</button>
        </div>
      </section>

      <!-- Cinema List -->
      <section class="cinemas-section">
        <h2 class="brutalist-title">AVAILABLE CINEMAS</h2>

        <div v-if="filteredCinemas.length === 0" class="empty-state">
          <div class="empty-icon">NO CINEMAS</div>
          <div class="empty-text">No cinemas found</div>
        </div>

        <div v-else class="cinemas-list">
          <div
            v-for="cinema in filteredCinemas"
            :key="cinema.id"
            class="cinema-card"
            @click="viewCinemaDetail(cinema.id)"
          >
            <div class="cinema-header">
              <div class="cinema-name">{{ cinema.name }}</div>
              <div class="cinema-distance">{{ cinema.distance || '--' }} km</div>
            </div>

            <div class="cinema-address">
              <span class="address-icon">📍</span>
              <span class="address-text">{{ cinema.address }}</span>
            </div>

            <div v-if="cinema.facilities" class="cinema-facilities">
              <span
                v-for="(facility, index) in parseFacilities(cinema.facilities)"
                :key="index"
                class="facility-tag"
              >
                {{ facility }}
              </span>
            </div>

            <div class="cinema-schedules" v-if="cinema.schedules && cinema.schedules.length > 0">
              <div class="schedules-label">TODAY'S SHOWTIMES</div>
              <div class="schedules-grid">
                <div
                  v-for="schedule in cinema.schedules.slice(0, 6)"
                  :key="schedule.id"
                  class="schedule-slot"
                  @click.stop="goToSeatSelection(schedule.id)"
                >
                  <div class="schedule-time">{{ formatTime(schedule.startTime) }}</div>
                  <div class="schedule-hall">{{ schedule.hallName }}</div>
                  <div class="schedule-price">¥{{ schedule.price }}</div>
                </div>
              </div>
            </div>

            <div class="cinema-action">
              <button class="btn-brutal btn-view-cinema">
                VIEW DETAILS →
              </button>
            </div>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getAllCinemas, searchCinemas } from '@/api/cinema'
import { getMovieDetail, getSchedulesByMovie } from '@/api/movie'

const router = useRouter()
const route = useRoute()

// State
const loading = ref(true)
const error = ref(null)
const cinemas = ref([])
const movieInfo = ref(null)
const searchKeyword = ref('')

// Computed
const filteredCinemas = computed(() => {
  if (!searchKeyword.value) return cinemas.value
  const keyword = searchKeyword.value.toLowerCase()
  return cinemas.value.filter(cinema =>
    cinema.name?.toLowerCase().includes(keyword) ||
    cinema.address?.toLowerCase().includes(keyword)
  )
})

// Methods
const loadCinemas = async () => {
  try {
    loading.value = true
    error.value = null

    const movieId = route.query.movieId
    if (movieId) {
      // Load movie info
      const movieRes = await getMovieDetail(movieId)
      movieInfo.value = movieRes.data

      // Load schedules for this movie
      const scheduleRes = await getSchedulesByMovie(movieId)
      const schedules = scheduleRes.data || []

      // Group schedules by cinema
      const cinemaMap = new Map()
      schedules.forEach(schedule => {
        if (!cinemaMap.has(schedule.cinemaId)) {
          cinemaMap.set(schedule.cinemaId, {
            id: schedule.cinemaId,
            name: schedule.cinemaName,
            address: schedule.cinemaAddress,
            facilities: null,
            schedules: []
          })
        }
        cinemaMap.get(schedule.cinemaId).schedules.push(schedule)
      })

      cinemas.value = Array.from(cinemaMap.values())
    } else {
      // Load all cinemas
      const cinemaRes = await getAllCinemas()
      cinemas.value = cinemaRes.data || []
    }
  } catch (err) {
    console.error('Failed to load cinemas:', err)
    error.value = 'FAILED TO LOAD CINEMAS'
  } finally {
    loading.value = false
  }
}

const handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    await loadCinemas()
    return
  }

  try {
    loading.value = true
    const res = await searchCinemas(searchKeyword.value)
    cinemas.value = res.data || []
  } catch (err) {
    console.error('Search failed:', err)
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

const parseFacilities = (facilities) => {
  if (!facilities) return []
  if (typeof facilities === 'string') {
    return facilities.split(',').map(f => f.trim()).filter(f => f)
  }
  return facilities
}

const viewCinemaDetail = (cinemaId) => {
  router.push({ path: '/cinema-detail', query: { cinemaId } })
}

const goToSeatSelection = (scheduleId) => {
  router.push({
    path: '/seat-selection',
    query: { scheduleId }
  })
}

const goBack = () => {
  router.back()
}

const goHome = () => {
  router.push('/')
}

// Lifecycle
onMounted(() => {
  loadCinemas()
})
</script>

<style scoped>
@import '@/styles/brutalist.css';

.cinema-list-page {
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
.cinema-list-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: var(--space-xl) var(--space-md);
}

/* Movie Header */
.movie-header {
  padding: var(--space-xl) 0;
  border-bottom: var(--border-thick);
  margin-bottom: var(--space-xl);
}

.movie-header-grid {
  display: grid;
  grid-template-columns: auto 1fr;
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

/* Search Section */
.search-section {
  margin-bottom: var(--space-xl);
}

.search-bar {
  display: flex;
  gap: var(--space-md);
}

.input-brutalist {
  flex: 1;
  font-family: var(--font-mono);
  font-size: 14px;
  padding: 16px 20px;
  background: var(--color-bg);
  border: var(--border-thick);
  color: var(--color-text);
}

.input-brutalist:focus {
  outline: none;
  border-color: var(--color-accent);
}

.btn-search {
  flex: 0 0 auto;
  background: var(--color-accent);
  color: #000;
}

/* Cinemas Section */
.cinemas-section {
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

/* Cinemas List */
.cinemas-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-lg);
}

/* Cinema Card */
.cinema-card {
  background: var(--color-surface);
  border: var(--border-thick);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.cinema-card:hover {
  transform: translate(-4px, -4px);
  box-shadow: var(--shadow-hard);
}

.cinema-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--space-lg);
  border-bottom: 2px solid var(--color-border);
}

.cinema-name {
  font-family: var(--font-display);
  font-size: 24px;
  font-weight: 900;
  color: var(--color-text);
  letter-spacing: 1px;
}

.cinema-distance {
  font-family: var(--font-mono);
  font-size: 14px;
  color: var(--color-accent);
  font-weight: 700;
}

.cinema-address {
  padding: var(--space-md) var(--space-lg);
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.address-icon {
  font-size: 16px;
}

.address-text {
  font-family: var(--font-mono);
  font-size: 13px;
  color: var(--color-text-dim);
  letter-spacing: 1px;
}

.cinema-facilities {
  padding: 0 var(--space-lg) var(--space-md);
  display: flex;
  gap: var(--space-xs);
  flex-wrap: wrap;
}

.facility-tag {
  font-family: var(--font-mono);
  font-size: 10px;
  padding: 4px 10px;
  background: var(--color-bg);
  border: 1px solid var(--color-border);
  color: var(--color-text-dim);
  letter-spacing: 1px;
  text-transform: uppercase;
}

/* Schedules */
.cinema-schedules {
  padding: var(--space-lg);
  border-top: 2px solid var(--color-border);
}

.schedules-label {
  font-family: var(--font-mono);
  font-size: 11px;
  font-weight: 700;
  color: var(--color-text-dim);
  letter-spacing: 2px;
  margin-bottom: var(--space-md);
  text-transform: uppercase;
}

.schedules-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
  gap: var(--space-sm);
}

.schedule-slot {
  padding: var(--space-md);
  background: var(--color-bg);
  border: 2px solid var(--color-border);
  cursor: pointer;
  transition: all var(--transition-fast);
  text-align: center;
}

.schedule-slot:hover {
  background: var(--color-accent);
  border-color: var(--color-accent);
  transform: translateY(-2px);
}

.schedule-time {
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 900;
  color: var(--color-text);
  margin-bottom: 4px;
}

.schedule-hall {
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--color-text-dim);
  letter-spacing: 1px;
  margin-bottom: 8px;
}

.schedule-price {
  font-family: var(--font-display);
  font-size: 16px;
  font-weight: 900;
  color: var(--color-accent);
}

.cinema-action {
  padding: var(--space-md) var(--space-lg);
  border-top: 2px solid var(--color-border);
}

.btn-view-cinema {
  width: 100%;
  padding: 12px 24px;
  font-size: 13px;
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

/* Common Brutalist Button */
.btn-brutal {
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

/* Responsive */
@media (max-width: 768px) {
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

  .search-bar {
    flex-direction: column;
  }

  .btn-search {
    width: 100%;
  }

  .cinema-header {
    flex-direction: column;
    gap: var(--space-sm);
    text-align: center;
  }

  .schedules-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
