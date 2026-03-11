<template>
  <div class="brutalist-cinema search-page">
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

    <!-- Search Bar -->
    <div class="search-section">
      <div class="search-bar-container">
        <input
          ref="searchInput"
          v-model="searchKeyword"
          type="text"
          class="search-input"
          placeholder="SEARCH MOVIES & CINEMAS..."
          @keyup.enter="performSearch"
        />
        <button class="btn-search" @click="performSearch">
          <span class="search-icon">🔍</span>
        </button>
      </div>
    </div>

    <!-- Loading -->
    <div v-if="loading" class="loading-screen">
      <div class="loading-text">LOADING</div>
      <div class="loading-bar"></div>
    </div>

    <!-- No Results -->
    <div v-else-if="!hasResults" class="no-results">
      <div class="no-results-icon">NO RESULTS</div>
      <div class="no-results-text">
        No matches found for "{{ searchKeyword }}"
      </div>
      <div class="search-tips">
        Try different keywords or check your spelling
      </div>
    </div>

    <!-- Results -->
    <div v-else class="results-container">
      <!-- Movies Section -->
      <section v-if="movies.length > 0" class="results-section">
        <h2 class="section-title">
          <span class="title-icon">🎬</span>
          MOVIES ({{ movies.length }})
        </h2>
        <div class="movies-grid">
          <div
            v-for="movie in movies"
            :key="movie.id"
            class="movie-card"
            @click="viewMovie(movie.id)"
          >
            <div class="movie-poster">
              <img :src="movie.poster || '/placeholder-poster.jpg'" :alt="movie.title" />
              <div class="movie-rating" v-if="movie.rating">
                ⭐ {{ movie.rating }}
              </div>
            </div>
            <div class="movie-info">
              <h3 class="movie-title">{{ movie.title }}</h3>
              <p class="movie-meta">
                {{ movie.genre }} | {{ movie.duration }}min
              </p>
            </div>
          </div>
        </div>
      </section>

      <!-- Cinemas Section -->
      <section v-if="cinemas.length > 0" class="results-section">
        <h2 class="section-title">
          <span class="title-icon">🏢</span>
          CINEMAS ({{ cinemas.length }})
        </h2>
        <div class="cinemas-list">
          <div
            v-for="cinema in cinemas"
            :key="cinema.id"
            class="cinema-card"
            @click="viewCinema(cinema.id)"
          >
            <div class="cinema-info">
              <h3 class="cinema-name">{{ cinema.name }}</h3>
              <p class="cinema-address">
                <span class="address-icon">📍</span>
                {{ cinema.address }}
              </p>
              <div v-if="cinema.facilities" class="cinema-facilities">
                <span class="facility-tag" v-for="(facility, idx) in cinema.facilities.split(',').slice(0, 3)" :key="idx">
                  {{ facility.trim() }}
                </span>
              </div>
            </div>
            <div class="cinema-arrow">→</div>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { searchMovies, searchCinemas } from '@/api/search'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()

const searchKeyword = ref('')
const movies = ref([])
const cinemas = ref([])
const loading = ref(false)
const searchInput = ref(null)

const hasResults = computed(() => {
  return movies.value.length > 0 || cinemas.value.length > 0
})

const performSearch = async () => {
  const keyword = searchKeyword.value.trim()
  if (!keyword) {
    ElMessage.warning('Please enter a search keyword')
    return
  }

  loading.value = true
  try {
    const [moviesRes, cinemasRes] = await Promise.all([
      searchMovies(keyword).catch(() => ({ data: [] })),
      searchCinemas(keyword).catch(() => ({ data: [] }))
    ])

    movies.value = moviesRes.data || []
    cinemas.value = cinemasRes.data || []
  } catch (err) {
    console.error('Search error:', err)
    ElMessage.error('Search failed, please try again')
  } finally {
    loading.value = false
  }
}

const viewMovie = (movieId) => {
  router.push(`/movie/${movieId}`)
}

const viewCinema = (cinemaId) => {
  // Navigate to cinema list (you may want to create a cinema detail page later)
  router.push('/cinemas')
}

const goBack = () => {
  router.back()
}

const goHome = () => {
  router.push('/')
}

onMounted(() => {
  // Get keyword from route query
  const keyword = route.query.keyword || ''
  searchKeyword.value = keyword
  
  if (keyword) {
    performSearch()
  } else {
    // Focus on search input
    setTimeout(() => {
      searchInput.value?.focus()
    }, 100)
  }
})
</script>

<style scoped>
@import '@/styles/brutalist.css';

.search-page {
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

/* Search Section */
.search-section {
  padding: var(--space-xl) var(--space-md);
  border-bottom: var(--border-thick);
}

.search-bar-container {
  max-width: 800px;
  margin: 0 auto;
  display: flex;
  gap: var(--space-sm);
}

.search-input {
  flex: 1;
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 2px;
  padding: 16px 20px;
  background: var(--color-surface);
  color: var(--color-text);
  border: var(--border-thick);
  outline: none;
  transition: all var(--transition-fast);
}

.search-input::placeholder {
  color: var(--color-text-dim);
  letter-spacing: 1px;
}

.search-input:focus {
  border-color: var(--color-accent);
  box-shadow: var(--shadow-hard);
}

.btn-search {
  padding: 16px 24px;
  background: var(--color-accent);
  color: #000;
  border: var(--border-thick);
  cursor: pointer;
  transition: all var(--transition-fast);
  font-size: 24px;
}

.btn-search:hover {
  transform: translate(-2px, -2px);
  box-shadow: 6px 6px 0 var(--color-accent);
}

.search-icon {
  display: block;
}

/* Results Container */
.results-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: var(--space-xl) var(--space-md);
}

.results-section {
  margin-bottom: var(--space-xxl);
}

.section-title {
  font-family: var(--font-display);
  font-size: 32px;
  font-weight: 900;
  letter-spacing: 2px;
  margin-bottom: var(--space-lg);
  display: flex;
  align-items: center;
  gap: var(--space-md);
  color: var(--color-text);
}

.title-icon {
  font-size: 40px;
}

/* Movies Grid */
.movies-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: var(--space-md);
}

.movie-card {
  background: var(--color-surface);
  border: var(--border-thick);
  cursor: pointer;
  transition: all var(--transition-fast);
  overflow: hidden;
}

.movie-card:hover {
  border-color: var(--color-accent);
  transform: translateY(-8px);
  box-shadow: var(--shadow-hard);
}

.movie-poster {
  position: relative;
  width: 100%;
  padding-top: 150%;
  overflow: hidden;
  background: #000;
}

.movie-poster img {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.movie-card:hover .movie-poster img {
  transform: scale(1.05);
}

.movie-rating {
  position: absolute;
  top: 10px;
  right: 10px;
  background: var(--color-accent);
  color: #000;
  padding: 6px 12px;
  font-family: var(--font-display);
  font-size: 14px;
  font-weight: 900;
  border: 2px solid #000;
}

.movie-info {
  padding: var(--space-md);
}

.movie-title {
  font-family: var(--font-display);
  font-size: 16px;
  font-weight: 900;
  color: var(--color-text);
  margin: 0 0 8px 0;
  letter-spacing: 1px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.movie-meta {
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--color-text-dim);
  margin: 0;
  letter-spacing: 1px;
}

/* Cinemas List */
.cinemas-list {
  display: grid;
  gap: var(--space-md);
}

.cinema-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--space-lg);
  background: var(--color-surface);
  border: var(--border-thick);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.cinema-card:hover {
  border-color: var(--color-accent);
  transform: translateX(8px);
  box-shadow: var(--shadow-hard);
}

.cinema-info {
  flex: 1;
}

.cinema-name {
  font-family: var(--font-display);
  font-size: 20px;
  font-weight: 900;
  color: var(--color-text);
  margin: 0 0 8px 0;
  letter-spacing: 1px;
}

.cinema-address {
  font-family: var(--font-mono);
  font-size: 13px;
  color: var(--color-text-dim);
  margin: 0 0 var(--space-sm) 0;
  display: flex;
  align-items: center;
  gap: 6px;
}

.address-icon {
  font-size: 16px;
}

.cinema-facilities {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.facility-tag {
  font-family: var(--font-mono);
  font-size: 11px;
  padding: 4px 10px;
  background: var(--color-bg);
  color: var(--color-text);
  border: 1px solid var(--color-border);
  letter-spacing: 1px;
}

.cinema-arrow {
  font-family: var(--font-display);
  font-size: 32px;
  color: var(--color-accent);
  font-weight: 900;
}

/* No Results */
.no-results {
  max-width: 600px;
  margin: var(--space-xxl) auto;
  padding: var(--space-xxl);
  text-align: center;
  background: var(--color-surface);
  border: var(--border-thick);
}

.no-results-icon {
  font-family: var(--font-display);
  font-size: 48px;
  font-weight: 900;
  color: var(--color-text-dim);
  margin-bottom: var(--space-lg);
}

.no-results-text {
  font-family: var(--font-display);
  font-size: 20px;
  color: var(--color-text);
  margin-bottom: var(--space-md);
}

.search-tips {
  font-family: var(--font-mono);
  font-size: 13px;
  color: var(--color-text-dim);
  letter-spacing: 1px;
}

/* Responsive */
@media (max-width: 768px) {
  .movies-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .section-title {
    font-size: 24px;
  }

  .title-icon {
    font-size: 32px;
  }
}
</style>
