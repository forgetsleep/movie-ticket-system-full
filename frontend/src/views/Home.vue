<template>
  <div class="brutalist-cinema">
    <!-- Marquee Banner -->
    <div class="marquee-banner">
      <div class="marquee-content">
        <span>🎬 NOW SHOWING</span>
        <span>★ BOOK YOUR SEAT</span>
        <span>🎬 PREMIERE EXPERIENCE</span>
        <span>★ CINEMAPLEX THEATER</span>
        <span>🎬 NOW SHOWING</span>
        <span>★ BOOK YOUR SEAT</span>
      </div>
    </div>

    <!-- Navigation -->
    <nav class="navbar">
      <div class="nav-grid">
        <div class="brand" @click="goHome">
          <span class="brand-bracket">[</span>
          <span class="brand-name">CINEMA</span>
          <span class="brand-bracket">]</span>
        </div>

        <!-- Search Bar -->
        <div class="nav-search">
          <input
            v-model="searchKeyword"
            type="text"
            class="search-input"
            placeholder="SEARCH..."
            @keyup.enter="performSearch"
          />
          <button class="btn-search" @click="performSearch">🔍</button>
        </div>

        <div class="nav-actions">
          <template v-if="userStore.isLoggedIn">
            <!-- Message Notification -->
            <MessageNotification />

            <!-- Quick Links -->
            <button class="btn-nav" @click="goToCouponCenter">COUPONS</button>
            <button class="btn-nav" @click="goToMember">MEMBER</button>

            <!-- User Actions -->
            <button v-if="userStore.isAdmin" class="btn-nav btn-admin" @click="goToAdmin">ADMIN</button>
            <span class="user-label">{{ userStore.userInfo.nickname || userStore.userInfo.username }}</span>
            <button class="btn-nav" @click="goToUserCenter">ACCOUNT</button>
            <button class="btn-nav btn-exit" @click="handleLogout">EXIT</button>
          </template>
          <template v-else>
            <button class="btn-nav btn-primary" @click="goToLogin">LOGIN</button>
            <button class="btn-nav" @click="goToRegister">JOIN</button>
          </template>
        </div>
      </div>
    </nav>

    <!-- Loading State -->
    <div v-if="loading" class="loading-screen">
      <div class="loading-text">LOADING</div>
      <div class="loading-bar"></div>
    </div>

    <!-- Error State -->
    <div v-else-if="error" class="error-screen">
      <div class="error-box">
        <h2 class="error-title">{{ error }}</h2>
        <button class="btn-brutal" @click="loadData">RETRY →</button>
      </div>
    </div>

    <!-- Main Content -->
    <template v-else>
      <!-- Hero Section -->
      <section v-if="nowShowingMovies.length > 0" class="hero">
        <div class="hero-grid">
          <div class="hero-main" @click="goToMovieDetail(nowShowingMovies[0].id)">
            <div class="hero-poster" :style="{ backgroundImage: `url(${nowShowingMovies[0].poster})` }">
              <div class="poster-glitch"></div>
            </div>
            <div class="hero-info">
              <div class="hero-rating">{{ nowShowingMovies[0].rating }}★</div>
              <h1 class="hero-title">{{ nowShowingMovies[0].title }}</h1>
              <p class="hero-genre">{{ nowShowingMovies[0].genre }}</p>
            </div>
          </div>
          <div class="hero-side">
            <div class="side-label">
              <span class="label-number">01</span>
              <span class="label-text">FEATURED</span>
            </div>
            <div class="side-stats">
              <div class="stat-item">
                <span class="stat-value">{{ nowShowingMovies.length }}</span>
                <span class="stat-label">NOW PLAYING</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ comingSoonMovies.length }}</span>
                <span class="stat-label">COMING SOON</span>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- Now Showing -->
      <section class="section">
        <div class="section-header">
          <h2 class="section-title">
            <span class="title-bracket">///</span>
            <span class="title-text">正在热映</span>
          </h2>
          <div class="section-line"></div>
        </div>

        <div class="movie-grid" v-if="nowShowingMovies.length > 1">
          <div
            v-for="(movie, index) in nowShowingMovies.slice(1)"
            :key="movie.id"
            class="movie-item"
            @click="goToMovieDetail(movie.id)"
            :style="{ '--delay': `${index * 0.1}s` }"
          >
            <div class="movie-poster">
              <img :src="movie.poster" :alt="movie.title" @error="handleImageError" />
              <div class="poster-border"></div>
              <div class="movie-rate">{{ movie.rating }}</div>
            </div>
            <div class="movie-details">
              <h3 class="movie-name">{{ movie.title }}</h3>
              <p class="movie-type">{{ movie.genre }}</p>
            </div>
          </div>
        </div>
      </section>

      <!-- Hot Movies -->
      <section class="section">
        <div class="section-header">
          <h2 class="section-title">
            <span class="title-bracket">🔥</span>
            <span class="title-text">HOT THIS WEEK</span>
          </h2>
          <div class="period-tabs">
            <button
              v-for="period in hotPeriods"
              :key="period.value"
              :class="['period-tab', { active: hotPeriod === period.value }]"
              @click="hotPeriod = period.value; loadHotMovies()"
            >
              {{ period.label }}
            </button>
          </div>
          <div class="section-line"></div>
        </div>

        <div class="movie-grid" v-if="hotMovies.length > 0">
          <div
            v-for="(movie, index) in hotMovies"
            :key="'hot-' + movie.id"
            class="movie-item hot-item"
            @click="goToHotMovie(movie.id, index)"
            :style="{ '--delay': `${index * 0.08}s` }"
          >
            <div class="movie-poster">
              <img :src="movie.poster" :alt="movie.title" @error="handleImageError" />
              <div class="poster-border"></div>
              <div class="hot-rank">{{ index + 1 }}</div>
              <div class="movie-rate">{{ movie.rating }}</div>
            </div>
            <div class="movie-details">
              <h3 class="movie-name">{{ movie.title }}</h3>
              <p class="movie-type">{{ movie.genre }}</p>
            </div>
          </div>
        </div>
      </section>

      <!-- Coming Soon -->
      <section class="section">
        <div class="section-header">
          <h2 class="section-title">
            <span class="title-bracket">///</span>
            <span class="title-text">即将上映</span>
          </h2>
          <div class="section-line"></div>
        </div>

        <div class="movie-grid alt" v-if="comingSoonMovies.length > 0">
          <div
            v-for="(movie, index) in comingSoonMovies"
            :key="movie.id"
            class="movie-item"
            @click="goToMovieDetail(movie.id)"
            :style="{ '--delay': `${index * 0.08}s` }"
          >
            <div class="movie-poster">
              <img :src="movie.poster" :alt="movie.title" @error="handleImageError" />
              <div class="poster-border"></div>
              <div class="release-date">{{ formatDate(movie.releaseDate) }}</div>
            </div>
            <div class="movie-details">
              <h3 class="movie-name">{{ movie.title }}</h3>
              <p class="movie-type">{{ movie.genre }}</p>
            </div>
          </div>
        </div>
      </section>

      <!-- Recommended (for logged in users) -->
      <section v-if="userStore.isLoggedIn" class="section">
        <div class="section-header">
          <h2 class="section-title">
            <span class="title-bracket">///</span>
            <span class="title-text">为你推荐</span>
          </h2>
          <button
            v-if="recommendedMovies.length > 0"
            class="btn-refresh"
            @click="refreshRecommendations"
            :disabled="isRefreshingRecommendations"
            :class="{ spinning: isRefreshingRecommendations }"
          >
            {{ isRefreshingRecommendations ? 'REFRESHING...' : '换一换 ⟳' }}
          </button>
          <div class="section-line"></div>
        </div>

        <div v-if="recommendedMovies.length === 0 && !isRefreshingRecommendations" class="empty-recommendations">
          <p>观看更多电影以获得个性化推荐</p>
        </div>

        <div class="movie-grid" v-if="recommendedMovies.length > 0">
          <div
            v-for="(movie, index) in recommendedMovies"
            :key="movie.id"
            class="movie-item"
            @click="goToRecommendedMovie(movie.id, index)"
            :style="{ '--delay': `${index * 0.06}s` }"
          >
            <div class="movie-poster">
              <img :src="movie.poster" :alt="movie.title" @error="handleImageError" />
              <div class="poster-border"></div>
              <div class="movie-rate">{{ movie.rating }}</div>
              <div v-if="movie.recommendationReason" class="recommendation-reason">
                {{ movie.recommendationReason }}
              </div>
            </div>
            <div class="movie-details">
              <h3 class="movie-name">{{ movie.title }}</h3>
              <p class="movie-type">{{ movie.genre }}</p>
            </div>
          </div>
        </div>
      </section>
    </template>

    <!-- Footer -->
    <footer class="footer">
      <div class="footer-grid">
        <div class="footer-brand">[CINEMA]</div>
        <div class="footer-copy">© 2024 — ALL RIGHTS RESERVED</div>
        <div class="footer-mono">MOVIE.TICKET.SYSTEM</div>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getNowShowing, getComingSoon } from '@/api/movie'
import { getRecommendedMovies, getHotMovies as fetchHotMovies, refreshRecommendedMovies } from '@/api/recommend'
import { recordRecommendationClick } from '@/api/recommendStats'
import MessageNotification from '@/components/MessageNotification.vue'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(true)
const error = ref('')
const searchKeyword = ref('')

const nowShowingMovies = ref([])
const comingSoonMovies = ref([])
const recommendedMovies = ref([])
const hotMovies = ref([])
const hotPeriod = ref('weekly')
const isRefreshingRecommendations = ref(false)
const hotPeriods = [
  { label: 'DAY', value: 'daily' },
  { label: 'WEEK', value: 'weekly' },
  { label: 'MONTH', value: 'monthly' }
]

const loadNowShowing = async () => {
  try {
    const res = await getNowShowing({ limit: 10 })
    nowShowingMovies.value = res.data || []
  } catch (err) {
    console.error('Failed to load now showing movies:', err)
    throw err
  }
}

const loadComingSoon = async () => {
  try {
    const res = await getComingSoon({ limit: 8 })
    comingSoonMovies.value = res.data || []
  } catch (err) {
    console.error('Failed to load coming soon movies:', err)
    throw err
  }
}

const loadRecommended = async () => {
  if (!userStore.isLoggedIn) return
  try {
    const res = await getRecommendedMovies({ limit: 8 })
    recommendedMovies.value = res.data || []
  } catch (err) {
    console.error('Failed to load recommended movies:', err)
  }
}

const loadHotMovies = async () => {
  try {
    const res = await fetchHotMovies({ period: hotPeriod.value, limit: 8 })
    hotMovies.value = res.data || []
  } catch (err) {
    console.error('Failed to load hot movies:', err)
  }
}

const refreshRecommendations = async () => {
  if (isRefreshingRecommendations.value) return

  isRefreshingRecommendations.value = true
  try {
    // Use refresh API to bypass cache
    const res = await refreshRecommendedMovies({ limit: 8 })
    recommendedMovies.value = res.data || []
  } catch (err) {
    console.error('Failed to refresh recommendations:', err)
  } finally {
    isRefreshingRecommendations.value = false
  }
}

const loadData = async () => {
  const startTime = Date.now()
  loading.value = true
  error.value = ''
  try {
    await Promise.all([
      loadNowShowing(),
      loadComingSoon(),
      loadRecommended(),
      loadHotMovies()
    ])

    // 确保loading至少显示1000ms，避免闪烁
    const elapsedTime = Date.now() - startTime
    const minLoadingTime = 1000
    if (elapsedTime < minLoadingTime) {
      await new Promise(resolve => setTimeout(resolve, minLoadingTime - elapsedTime))
    }
  } catch (err) {
    console.error('加载数据失败:', err)
    error.value = err.response?.data?.message || err.message || '加载失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

const handleImageError = (event) => {
  console.warn('图片加载失败:', event.target.src)
  const wrapper = event.target.closest('.movie-poster')
  if (wrapper) {
    wrapper.style.background = '#000'
    wrapper.innerHTML = '<div class="error-poster">NO IMAGE</div>'
  }
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' }).toUpperCase()
}

const goToHome = () => router.push('/')
const goToLogin = () => router.push('/login')
const goToRegister = () => router.push('/register')
const goToAdmin = () => router.push('/admin')
const goToUserCenter = () => router.push('/user-center')
const goToCouponCenter = () => router.push('/coupon-center')
const goToMember = () => router.push('/member')
const goToMovieDetail = (id) => router.push(`/movie/${id}`)

// Handle hot movie click with tracking
const goToHotMovie = (movieId, index) => {
  recordRecommendationClick({
    movieId,
    recommendationType: 'hot',
    position: index + 1,
    sourcePage: 'home'
  }).catch(() => {}) // Silently fail tracking
  router.push(`/movie/${movieId}`)
}

// Handle recommended movie click with tracking
const goToRecommendedMovie = (movieId, index) => {
  recordRecommendationClick({
    movieId,
    recommendationType: 'personalized',
    position: index + 1,
    sourcePage: 'home'
  }).catch(() => {}) // Silently fail tracking
  router.push(`/movie/${movieId}`)
}

const performSearch = () => {
  const keyword = searchKeyword.value.trim()
  if (keyword) {
    router.push({
      path: '/search',
      query: { keyword }
    })
  }
}

const handleLogout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
  userStore.logout()
  router.push('/login')
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
/* BRUTALIST DESIGN SYSTEM */

:root {
  --color-bg: #050505;
  --color-surface: #0a0a0a;
  --color-border: #333;
  --color-accent: #00ff88;
  --color-accent2: #ff0066;
  --color-text: #fff;
  --color-text-dim: #888;
  --font-display: 'Arial Black', 'Impact', sans-serif;
  --font-mono: 'Courier New', monospace;
  --font-body: -apple-system, BlinkMacSystemFont, sans-serif;
  --border-thick: 3px solid var(--color-border);
  --border-accent: 3px solid var(--color-accent);
  --shadow-hard: 6px 6px 0 var(--color-accent);
}

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.brutalist-cinema {
  min-height: 100vh;
  background: var(--color-bg);
  color: var(--color-text);
  font-family: var(--font-body);
  overflow-x: hidden;
}

/* MARQUEE BANNER */
.marquee-banner {
  background: var(--color-accent);
  color: #000;
  padding: 8px 0;
  border-bottom: var(--border-thick);
  overflow: hidden;
  position: relative;
}

.marquee-content {
  display: flex;
  white-space: nowrap;
  animation: marquee 20s linear infinite;
}

.marquee-content span {
  font-family: var(--font-display);
  font-size: 14px;
  font-weight: 900;
  padding: 0 40px;
  letter-spacing: 2px;
}

@keyframes marquee {
  from { transform: translateX(0); }
  to { transform: translateX(-50%); }
}

/* NAVIGATION */
.navbar {
  border-bottom: var(--border-thick);
  background: var(--color-bg);
  position: sticky;
  top: 0;
  z-index: 100;
}

.nav-grid {
  max-width: 1800px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: auto 1fr auto;
  gap: 20px;
  padding: 20px 30px;
  align-items: center;
}

.nav-search {
  display: flex;
  gap: 8px;
  max-width: 400px;
}

.search-input {
  flex: 1;
  font-family: var(--font-mono);
  font-size: 13px;
  font-weight: 700;
  letter-spacing: 1px;
  padding: 10px 16px;
  background: var(--color-surface);
  color: var(--color-text);
  border: 2px solid var(--color-border);
  outline: none;
  transition: all var(--transition-fast);
}

.search-input::placeholder {
  color: var(--color-text-dim);
  letter-spacing: 2px;
}

.search-input:focus {
  border-color: var(--color-accent);
}

.btn-search {
  padding: 10px 16px;
  background: var(--color-surface);
  color: var(--color-text);
  border: 2px solid var(--color-border);
  cursor: pointer;
  transition: all var(--transition-fast);
  font-size: 16px;
}

.btn-search:hover {
  background: var(--color-accent);
  color: #000;
  border-color: var(--color-accent);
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
  font-size: 32px;
  color: var(--color-accent);
}

.brand-name {
  font-family: var(--font-display);
  font-size: 32px;
  letter-spacing: 4px;
  font-weight: 900;
}

.nav-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-label {
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--color-text-dim);
  letter-spacing: 1px;
  padding-right: 12px;
  border-right: 2px solid var(--color-border);
}

.btn-nav {
  font-family: var(--font-display);
  font-size: 12px;
  font-weight: 900;
  letter-spacing: 2px;
  padding: 10px 20px;
  background: transparent;
  color: var(--color-text);
  border: var(--border-thick);
  cursor: pointer;
  transition: all 0.1s;
}

.btn-nav:hover {
  background: var(--color-text);
  color: var(--color-bg);
  transform: translate(-2px, -2px);
  box-shadow: 4px 4px 0 var(--color-accent);
}

.btn-nav.btn-primary {
  background: var(--color-accent);
  color: #000;
  border-color: var(--color-accent);
}

.btn-nav.btn-primary:hover {
  background: var(--color-accent2);
  border-color: var(--color-accent2);
  box-shadow: 4px 4px 0 var(--color-text);
}

.btn-nav.btn-exit:hover {
  background: var(--color-accent2);
  border-color: var(--color-accent2);
  color: var(--color-text);
}

.btn-nav.btn-admin {
  background: var(--color-accent2);
  color: #fff;
  border-color: var(--color-accent2);
}

.btn-nav.btn-admin:hover {
  background: var(--color-accent);
  border-color: var(--color-accent);
  box-shadow: 4px 4px 0 #fff;
}

/* REFRESH BUTTON */
.btn-refresh {
  font-family: var(--font-mono);
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 2px;
  padding: 8px 16px;
  background: transparent;
  color: var(--color-accent);
  border: 2px solid var(--color-accent);
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  gap: 6px;
}

.btn-refresh:hover:not(:disabled) {
  background: var(--color-accent);
  color: #000;
  transform: translate(-1px, -1px);
  box-shadow: 3px 3px 0 var(--color-accent2);
}

.btn-refresh:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-refresh.spinning {
  animation: pulse 0.5s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.6; }
}

/* EMPTY RECOMMENDATIONS */
.empty-recommendations {
  text-align: center;
  padding: 40px 20px;
  border: 2px dashed var(--color-border);
}

.empty-recommendations p {
  font-family: var(--font-mono);
  font-size: 13px;
  color: var(--color-text-dim);
  letter-spacing: 2px;
}

/* LOADING SCREEN */
.loading-screen {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  gap: 40px;
}

.loading-text {
  font-family: var(--font-mono);
  font-size: 24px;
  font-weight: bold;
  letter-spacing: 12px;
  animation: blink 1s infinite;
}

@keyframes blink {
  0%, 50% { opacity: 1; }
  51%, 100% { opacity: 0; }
}

.loading-bar {
  width: 400px;
  height: 6px;
  background: var(--color-border);
  position: relative;
  overflow: hidden;
}

.loading-bar::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  height: 100%;
  width: 50%;
  background: var(--color-accent);
  animation: loading 1s ease-in-out infinite;
}

@keyframes loading {
  0% { left: -50%; }
  100% { left: 100%; }
}

/* ERROR SCREEN */
.error-screen {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 80vh;
  padding: 40px;
}

.error-box {
  border: var(--border-accent);
  padding: 40px 60px;
  background: var(--color-surface);
  box-shadow: var(--shadow-hard);
  max-width: 600px;
  text-align: center;
}

.error-title {
  font-family: var(--font-display);
  font-size: 24px;
  letter-spacing: 2px;
  margin-bottom: 30px;
  line-height: 1.4;
}

.btn-brutal {
  font-family: var(--font-display);
  font-size: 16px;
  font-weight: 900;
  letter-spacing: 3px;
  padding: 16px 32px;
  background: var(--color-accent);
  color: #000;
  border: none;
  cursor: pointer;
  box-shadow: var(--shadow-hard);
  transition: all 0.1s;
}

.btn-brutal:hover {
  transform: translate(-2px, -2px);
  box-shadow: 8px 8px 0 var(--color-accent2);
}

.btn-brutal:active {
  transform: translate(2px, 2px);
  box-shadow: 2px 2px 0 var(--color-accent2);
}

/* HERO SECTION */
.hero {
  padding: 60px 30px;
}

.hero-grid {
  max-width: 1800px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: 1fr 300px;
  gap: 40px;
}

.hero-main {
  cursor: pointer;
}

.hero-poster {
  position: relative;
  width: 100%;
  padding-top: 56.25%;
  background: var(--color-surface);
  border: var(--border-thick);
  margin-bottom: 30px;
  background-size: cover;
  background-position: center;
  overflow: hidden;
}

.poster-glitch {
  position: absolute;
  inset: 0;
  background: repeating-linear-gradient(
    0deg,
    transparent,
    transparent 2px,
    rgba(0, 255, 136, 0.03) 2px,
    rgba(0, 255, 136, 0.03) 4px
  );
  pointer-events: none;
}

.hero-main:hover .poster-glitch {
  animation: glitch 0.3s infinite;
}

@keyframes glitch {
  0% { transform: translateX(0); }
  20% { transform: translateX(-2px); }
  40% { transform: translateX(2px); }
  60% { transform: translateX(-1px); }
  80% { transform: translateX(1px); }
  100% { transform: translateX(0); }
}

.hero-info {
  display: grid;
  grid-template-columns: auto 1fr;
  gap: 20px;
  align-items: baseline;
}

.hero-rating {
  font-family: var(--font-display);
  font-size: 48px;
  color: var(--color-accent);
  font-weight: 900;
}

.hero-title {
  font-family: var(--font-display);
  font-size: 56px;
  line-height: 1;
  letter-spacing: -2px;
  font-weight: 900;
  word-break: keep-all;
}

.hero-genre {
  font-family: var(--font-mono);
  font-size: 13px;
  color: var(--color-text-dim);
  letter-spacing: 3px;
  margin-top: 8px;
  text-transform: uppercase;
}

.hero-side {
  display: flex;
  flex-direction: column;
  gap: 30px;
}

.side-label {
  border: var(--border-thick);
  padding: 20px;
  text-align: center;
  background: var(--color-surface);
}

.label-number {
  display: block;
  font-family: var(--font-display);
  font-size: 72px;
  color: var(--color-accent);
  font-weight: 900;
  line-height: 1;
}

.label-text {
  display: block;
  font-family: var(--font-mono);
  font-size: 12px;
  letter-spacing: 4px;
  margin-top: 8px;
  color: var(--color-text-dim);
}

.side-stats {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.stat-item {
  border: var(--border-thick);
  padding: 20px;
  background: var(--color-surface);
  text-align: center;
}

.stat-value {
  display: block;
  font-family: var(--font-display);
  font-size: 42px;
  font-weight: 900;
  color: var(--color-accent2);
}

.stat-label {
  display: block;
  font-family: var(--font-mono);
  font-size: 10px;
  letter-spacing: 2px;
  margin-top: 8px;
  color: var(--color-text-dim);
}

/* SECTION */
.section {
  padding: 60px 30px;
}

.section-header {
  max-width: 1800px;
  margin: 0 auto 40px;
  display: grid;
  grid-template-columns: auto 1fr;
  gap: 20px;
  align-items: center;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 16px;
}

.title-bracket {
  font-family: var(--font-display);
  font-size: 36px;
  color: var(--color-accent);
  font-weight: 900;
  letter-spacing: -2px;
}

.title-text {
  font-family: var(--font-display);
  font-size: 36px;
  font-weight: 900;
  letter-spacing: 4px;
}

.section-line {
  height: 3px;
  background: var(--color-border);
}

/* MOVIE GRID */
.movie-grid {
  max-width: 1800px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 30px;
}

.movie-grid.alt {
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
}

.movie-item {
  opacity: 0;
  animation: slideIn 0.6s ease forwards;
  animation-delay: var(--delay);
  cursor: pointer;
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateY(40px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.movie-poster {
  position: relative;
  width: 100%;
  padding-top: 150%;
  background: var(--color-surface);
  border: var(--border-thick);
  margin-bottom: 16px;
  overflow: hidden;
  transition: all 0.2s;
}

.movie-poster img {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  filter: grayscale(20%);
  transition: all 0.3s;
}

.poster-border {
  position: absolute;
  inset: 6px;
  border: 2px solid var(--color-accent);
  opacity: 0;
  transition: opacity 0.3s;
  pointer-events: none;
}

.movie-item:hover .movie-poster {
  transform: translate(-4px, -4px);
  box-shadow: 8px 8px 0 var(--color-accent);
}

.movie-item:hover .movie-poster img {
  filter: grayscale(0%);
}

.movie-item:hover .poster-border {
  opacity: 1;
}

.movie-rate,
.release-date {
  position: absolute;
  font-family: var(--font-display);
  font-weight: 900;
  padding: 6px 10px;
  background: var(--color-accent);
  color: #000;
  font-size: 14px;
  letter-spacing: 1px;
}

.movie-rate {
  top: 12px;
  right: 12px;
}

.release-date {
  bottom: 12px;
  left: 12px;
  font-family: var(--font-mono);
  font-size: 11px;
  letter-spacing: 2px;
}

/* RECOMMENDATION REASON BADGE */
.recommendation-reason {
  position: absolute;
  bottom: 12px;
  left: 12px;
  right: 12px;
  font-family: var(--font-mono);
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 1px;
  padding: 4px 8px;
  background: rgba(0, 255, 136, 0.95);
  color: #000;
  text-align: center;
  border: 1px solid var(--color-accent);
  backdrop-filter: blur(4px);
  z-index: 3;
}

.movie-details {
  padding: 0 4px;
}

.movie-name {
  font-family: var(--font-display);
  font-size: 16px;
  font-weight: 900;
  letter-spacing: 1px;
  line-height: 1.3;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.movie-type {
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--color-text-dim);
  letter-spacing: 2px;
  text-transform: uppercase;
}

/* HOT MOVIES STYLES */
.period-tabs {
  display: flex;
  gap: 8px;
  align-items: center;
}

.period-tab {
  font-family: var(--font-mono);
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 2px;
  padding: 6px 12px;
  background: transparent;
  color: var(--color-text-dim);
  border: 2px solid var(--color-border);
  cursor: pointer;
  transition: all 0.1s;
}

.period-tab:hover {
  background: var(--color-text);
  color: var(--color-bg);
  transform: translate(-1px, -1px);
  box-shadow: 2px 2px 0 var(--color-accent);
}

.period-tab.active {
  background: var(--color-accent);
  color: #000;
  border-color: var(--color-accent);
}

.hot-item .movie-poster {
  position: relative;
}

.hot-rank {
  position: absolute;
  top: 12px;
  left: 12px;
  font-family: var(--font-display);
  font-size: 32px;
  font-weight: 900;
  color: var(--color-accent2);
  text-shadow: 2px 2px 0 #000;
  z-index: 2;
  line-height: 1;
}

.hot-item:nth-child(1) .hot-rank {
  color: #FFD700;
  font-size: 40px;
}

.hot-item:nth-child(2) .hot-rank {
  color: #C0C0C0;
  font-size: 36px;
}

.hot-item:nth-child(3) .hot-rank {
  color: #CD7F32;
  font-size: 32px;
}

.error-poster {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--color-text-dim);
  letter-spacing: 2px;
  background: var(--color-surface);
}

/* FOOTER */
.footer {
  border-top: var(--border-thick);
  margin-top: 80px;
  padding: 40px 30px;
}

.footer-grid {
  max-width: 1800px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: auto 1fr auto;
  gap: 20px;
  align-items: center;
}

.footer-brand {
  font-family: var(--font-display);
  font-size: 24px;
  font-weight: 900;
  letter-spacing: 2px;
}

.footer-copy {
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--color-text-dim);
  letter-spacing: 2px;
  text-align: center;
}

.footer-mono {
  font-family: var(--font-mono);
  font-size: 10px;
  color: var(--color-text-dim);
  letter-spacing: 3px;
  text-transform: uppercase;
}

/* RESPONSIVE */
@media (max-width: 1024px) {
  .hero-grid {
    grid-template-columns: 1fr;
  }

  .hero-side {
    flex-direction: row;
  }

  .side-label,
  .side-stats {
    flex: 1;
  }

  .footer-grid {
    grid-template-columns: 1fr;
    text-align: center;
  }
}

@media (max-width: 768px) {
  .nav-grid {
    grid-template-columns: 1fr;
    gap: 16px;
    padding: 16px 20px;
  }

  .brand-name,
  .brand-bracket {
    font-size: 24px;
  }

  .nav-actions {
    flex-wrap: wrap;
    justify-content: center;
  }

  .hero {
    padding: 30px 20px;
  }

  .hero-title {
    font-size: 36px;
  }

  .hero-rating {
    font-size: 32px;
  }

  .hero-info {
    grid-template-columns: 1fr;
    gap: 12px;
  }

  .hero-side {
    flex-direction: column;
  }

  .section {
    padding: 40px 20px;
  }

  .title-bracket,
  .title-text {
    font-size: 24px;
  }

  .section-header {
    grid-template-columns: 1fr;
  }

  .movie-grid {
    grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
    gap: 20px;
  }

  .movie-grid.alt {
    grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  }
}
</style>
