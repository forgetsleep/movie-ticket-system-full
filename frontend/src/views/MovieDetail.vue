<template>
  <div class="movie-detail">
    <!-- Back Button -->
    <button class="back-btn" @click="goBack">
      ← BACK
    </button>

    <!-- Loading State -->
    <div v-if="loading" class="loading-screen">
      <div class="loading-text">LOADING</div>
      <div class="loading-bar"></div>
    </div>

    <div v-else-if="movie" class="detail-container">
      <!-- Movie Info Section -->
      <section class="movie-info-section">
        <div class="poster-wrapper">
          <img :src="movie.poster || 'https://via.placeholder.com/300x450'" class="movie-poster" />
          <div class="poster-overlay"></div>
        </div>

        <div class="info-content">
          <h1 class="movie-title">{{ movie.title }}</h1>

          <div class="rating-badge">
            <span class="rating-score">{{ movie.rating.toFixed(1) }}</span>
            <span class="rating-label">/ 10</span>
          </div>

          <div class="meta-tags">
            <span class="tag">{{ movie.genre }}</span>
            <span class="tag">{{ movie.duration }}分钟</span>
            <span class="tag">{{ formatDate(movie.releaseDate) }}</span>
          </div>

          <div class="info-row">
            <span class="label">DIRECTOR</span>
            <span class="value">{{ movie.director }}</span>
          </div>

          <div class="info-row">
            <span class="label">CAST</span>
            <span class="value">{{ movie.actors }}</span>
          </div>

          <div class="description-box">
            <span class="label">SYNOPSIS</span>
            <p class="description">{{ movie.description }}</p>
          </div>

          <div class="action-buttons">
            <button class="btn-primary" @click="goToSchedule">
              <span class="btn-text">BUY TICKETS</span>
              <span class="btn-arrow">→</span>
            </button>

            <button
              v-if="userStore.isLoggedIn"
              class="btn-secondary"
              :class="{ active: isFavorite }"
              @click="handleToggleFavorite"
            >
              <span class="btn-text">{{ isFavorite ? '★ SAVED' : '☆ SAVE' }}</span>
            </button>
          </div>
        </div>
      </section>

      <!-- Schedules Section -->
      <section id="showtimes" class="schedules-section">
        <div class="section-header">
          <h2 class="section-title">SHOWTIMES</h2>
        </div>

        <!-- Date Selection -->
        <div class="date-selector">
          <button
            v-for="dateOption in dateOptions"
            :key="dateOption.value"
            :class="['date-btn', { active: isSameDate(selectedDate, dateOption.value) }]"
            @click="selectDate(dateOption.value)"
          >
            <div class="date-weekday">{{ dateOption.weekday }}</div>
            <div class="date-day">{{ dateOption.day }}</div>
            <div class="date-month">{{ dateOption.month }}</div>
          </button>
        </div>

        <div v-if="scheduleLoading" class="loading-state">
          <div class="loading-text">LOADING SHOWTIMES...</div>
        </div>

        <div v-else-if="schedules.length === 0" class="empty-state">
          <div class="empty-icon">⊘</div>
          <p>NO SHOWTIMES AVAILABLE FOR THIS DATE</p>
        </div>

        <div v-else class="schedule-grid">
          <div
            v-for="schedule in schedules"
            :key="schedule.id"
            class="schedule-card"
            @click="selectSchedule(schedule)"
          >
            <div class="schedule-time">{{ formatTime(schedule.startTime) }}</div>
            <div class="schedule-divider"></div>
            <div class="schedule-details">
              <div class="cinema-name">{{ schedule.cinemaName }}</div>
              <div class="hall-info">{{ schedule.hallName }} · {{ schedule.hallType }}</div>
            </div>
            <div class="schedule-price-box">
              <span class="price">¥{{ schedule.price }}</span>
              <span class="select-label">SELECT</span>
            </div>
          </div>
        </div>
      </section>

      <!-- Reviews Section -->
      <section class="reviews-section">
        <div class="section-header">
          <h2 class="section-title">REVIEWS ({{ reviews.length }})</h2>
          <button
            v-if="userStore.isLoggedIn && !hasReviewed"
            class="write-review-btn"
            @click="showReviewDialog = true"
          >
            + WRITE REVIEW
          </button>
        </div>

        <div v-if="reviews.length === 0" class="empty-state">
          <div class="empty-icon">⊘</div>
          <p>NO REVIEWS YET - BE FIRST!</p>
        </div>

        <div v-else class="review-grid">
          <div v-for="review in reviews" :key="review.id" class="review-card">
            <div class="review-header">
              <div class="reviewer-avatar">
                <img :src="review.avatar || 'https://via.placeholder.com/40'" />
              </div>
              <div class="reviewer-info">
                <div class="reviewer-name">{{ review.nickname || review.username }}</div>
                <div class="review-rating">
                  <span v-for="i in 5" :key="i" class="star" :class="{ filled: i <= review.rating }">★</span>
                </div>
              </div>
            </div>
            <div class="review-text">{{ review.content }}</div>
            <div class="review-footer">
              <div class="review-date">{{ formatDateTime(review.createTime) }}</div>
              <button
                v-if="userStore.isLoggedIn"
                class="like-btn"
                :class="{ liked: review.isLiked }"
                @click="handleLikeReview(review)"
              >
                <span class="like-icon">{{ review.isLiked ? '♥' : '♡' }}</span>
                <span class="like-count">{{ review.likeCount || 0 }}</span>
              </button>
              <div v-else class="like-count-display">
                <span class="like-icon">♡</span>
                <span class="like-count">{{ review.likeCount || 0 }}</span>
              </div>
            </div>
          </div>
        </div>
      </section>
    </div>

    <!-- Review Dialog -->
    <div v-if="showReviewDialog" class="dialog-overlay" @click.self="showReviewDialog = false">
      <div class="dialog-box">
        <div class="dialog-header">
          <h3>WRITE A REVIEW</h3>
          <button class="dialog-close" @click="showReviewDialog = false">×</button>
        </div>

        <div class="dialog-body">
          <div class="form-group">
            <label class="form-label">RATING</label>
            <div class="rating-input">
              <span
                v-for="i in 5"
                :key="i"
                class="rating-star"
                :class="{ active: i <= reviewForm.rating }"
                @click="reviewForm.rating = i"
              >★</span>
            </div>
          </div>

          <div class="form-group">
            <label class="form-label">YOUR THOUGHTS</label>
            <textarea
              v-model="reviewForm.content"
              class="form-textarea"
              rows="5"
              placeholder="Share your thoughts..."
            ></textarea>
          </div>
        </div>

        <div class="dialog-footer">
          <button class="btn-cancel" @click="showReviewDialog = false">CANCEL</button>
          <button class="btn-submit" @click="submitReview">PUBLISH</button>
        </div>
      </div>
    </div>
  </div>

  <!-- Similar Movies Section -->
  <section class="similar-movies-section" v-if="similarMovies.length > 0">
    <div class="section-header">
      <h2 class="section-title">
        <span class="title-bracket">///</span>
        <span class="title-text">SIMILAR MOVIES</span>
      </h2>
      <div class="section-line"></div>
    </div>

    <div class="similar-movies-grid">
      <div
        v-for="(similar, index) in similarMovies"
        :key="'similar-' + similar.id"
        class="similar-movie-card"
        @click="goToMovieDetail(similar.id)"
        :style="{ '--delay': `${index * 0.1}s` }"
      >
        <div class="similar-poster">
          <img :src="similar.poster" :alt="similar.title" @error="handleImageError" />
          <div class="poster-overlay"></div>
          <div class="similar-rating">{{ similar.rating }}★</div>
        </div>
        <div class="similar-info">
          <h3 class="similar-title">{{ similar.title }}</h3>
          <p class="similar-genre">{{ similar.genre }}</p>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getMovieDetail } from '@/api/movie'
import { getScheduleByMovie } from '@/api/schedule'
import { getMovieReviews, createReview, toggleLikeReview } from '@/api/review'
import { toggleFavorite, getSimilarMovies } from '@/api/recommend'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const movie = ref(null)
const loading = ref(true)
const schedules = ref([])
const reviews = ref([])
const similarMovies = ref([])
const scheduleLoading = ref(false)
// 默认查询今天的场次
const selectedDate = ref(new Date())
const isFavorite = ref(false)
const showReviewDialog = ref(false)

const reviewForm = ref({
  rating: 5,
  content: ''
})

// 生成日期选项（今天及未来6天）
const dateOptions = computed(() => {
  const options = []
  const weekdays = ['SUN', 'MON', 'TUE', 'WED', 'THU', 'FRI', 'SAT']
  const today = new Date()

  for (let i = 0; i < 7; i++) {
    const date = new Date(today)
    date.setDate(today.getDate() + i)

    options.push({
      value: date,
      weekday: weekdays[date.getDay()],
      day: date.getDate(),
      month: date.getMonth() + 1
    })
  }

  return options
})

const hasReviewed = computed(() => {
  if (!userStore.userInfo?.id || !reviews.value) return false
  return reviews.value.some(r => r.userId === userStore.userInfo.id)
})

const loadMovie = async () => {
  const startTime = Date.now()
  try {
    const res = await getMovieDetail(route.params.id)
    movie.value = res.data

    // 确保loading至少显示500ms，避免闪烁
    const elapsedTime = Date.now() - startTime
    const minLoadingTime = 500
    if (elapsedTime < minLoadingTime) {
      await new Promise(resolve => setTimeout(resolve, minLoadingTime - elapsedTime))
    }
  } catch (error) {
    ElMessage.error('电影信息加载失败')
  } finally {
    loading.value = false
  }
}

const loadSimilarMovies = async () => {
  try {
    const res = await getSimilarMovies(route.params.id, { limit: 8 })
    similarMovies.value = res.data || []
  } catch (error) {
    console.error('Failed to load similar movies:', error)
  }
}

const loadSchedules = async () => {
  try {
    scheduleLoading.value = true
    // Format date as YYYY-MM-DD using local timezone (not UTC)
    const year = selectedDate.value.getFullYear()
    const month = String(selectedDate.value.getMonth() + 1).padStart(2, '0')
    const day = String(selectedDate.value.getDate()).padStart(2, '0')
    const date = `${year}-${month}-${day}`
    const startTime = Date.now()

    const res = await getScheduleByMovie(route.params.id, { date })
    const allSchedules = res.data || []

    // 过滤掉已过期的场次（结束时间早于当前时间）
    const now = new Date()
    schedules.value = allSchedules.filter(schedule => {
      const endTime = new Date(schedule.endTime)
      return endTime > now
    })

    // 确保loading至少显示400ms，避免闪烁
    const elapsedTime = Date.now() - startTime
    const minLoadingTime = 400
    if (elapsedTime < minLoadingTime) {
      await new Promise(resolve => setTimeout(resolve, minLoadingTime - elapsedTime))
    }
  } catch (error) {
    console.error('Failed to load schedules:', error)
    schedules.value = []
  } finally {
    scheduleLoading.value = false
  }
}

const loadReviews = async () => {
  try {
    const res = await getMovieReviews(route.params.id, { page: 1, size: 10 })
    reviews.value = res.data.records || []
  } catch (error) {
    console.error('Failed to load reviews:', error)
  }
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN')
}

const formatTime = (datetime) => {
  if (!datetime) return ''
  return new Date(datetime).toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

const formatDateTime = (datetime) => {
  if (!datetime) return ''
  return new Date(datetime).toLocaleString('zh-CN')
}

const isSameDate = (date1, date2) => {
  if (!date1 || !date2) return false
  const d1 = new Date(date1)
  const d2 = new Date(date2)
  return d1.getFullYear() === d2.getFullYear() &&
         d1.getMonth() === d2.getMonth() &&
         d1.getDate() === d2.getDate()
}

const selectDate = (date) => {
  selectedDate.value = date
}

const goBack = () => {
  router.back()
}

const goToSchedule = () => {
  // 平滑滚动到场次列表区域
  const showtimesSection = document.getElementById('showtimes')
  if (showtimesSection) {
    showtimesSection.scrollIntoView({ behavior: 'smooth', block: 'start' })
  }
}

const selectSchedule = (schedule) => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  router.push({
    name: 'SeatSelection',
    query: { scheduleId: schedule.id }
  })
}

const handleToggleFavorite = async () => {
  try {
    const result = await toggleFavorite(movie.value.id)
    const isFavorited = result.data  // Get the actual boolean value from data field
    isFavorite.value = isFavorited
    ElMessage.success(isFavorited ? '收藏成功' : '取消收藏成功')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const submitReview = async () => {
  if (!reviewForm.value.content.trim()) {
    ElMessage.warning('请输入影评内容')
    return
  }

  try {
    await createReview({
      movieId: movie.value.id,
      rating: reviewForm.value.rating,
      content: reviewForm.value.content
    })
    ElMessage.success('影评发布成功')
    showReviewDialog.value = false
    loadReviews()
  } catch (error) {
    ElMessage.error(error.message || '发布失败')
  }
}

const handleLikeReview = async (review) => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }

  try {
    const result = await toggleLikeReview(review.id)
    const isLiked = result.data  // Get the actual boolean value from data field
    review.isLiked = isLiked
    review.likeCount = isLiked ? (review.likeCount || 0) + 1 : Math.max(0, (review.likeCount || 0) - 1)
    ElMessage.success(isLiked ? '点赞成功' : '取消点赞')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

onMounted(() => {
  loadMovie()
  loadSchedules()
  loadReviews()
  loadSimilarMovies()
})

// 监听日期变化，重新加载场次
watch(selectedDate, () => {
  loadSchedules()
})
</script>

<style scoped>
.movie-detail {
  max-width: 1400px;
  margin: 0 auto;
  padding: 40px 20px;
  min-height: 100vh;
  background: var(--color-bg);
}

/* Back Button */
.back-btn {
  background: transparent;
  border: 3px solid var(--color-border);
  color: var(--color-text);
  padding: 12px 24px;
  font-family: var(--font-mono);
  font-size: 14px;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.2s;
  margin-bottom: 30px;
  box-shadow: 4px 4px 0 var(--color-accent);
}

.back-btn:hover {
  transform: translate(-2px, -2px);
  box-shadow: 6px 6px 0 var(--color-accent);
}

.back-btn:active {
  transform: translate(2px, 2px);
  box-shadow: 2px 2px 0 var(--color-accent);
}

/* Loading State */
/* Detail Container */
.detail-container {
  display: flex;
  flex-direction: column;
  gap: 40px;
}

/* Movie Info Section */
.movie-info-section {
  display: grid;
  grid-template-columns: 350px 1fr;
  gap: 40px;
  padding: 40px;
  background: var(--color-surface);
  border: 3px solid var(--color-border);
  box-shadow: 8px 8px 0 var(--color-accent2);
}

.poster-wrapper {
  position: relative;
}

.movie-poster {
  width: 100%;
  height: auto;
  object-fit: cover;
  border: 3px solid var(--color-border);
  box-shadow: 6px 6px 0 var(--color-accent);
}

.poster-overlay {
  position: absolute;
  top: -10px;
  left: -10px;
  right: -10px;
  bottom: -10px;
  border: 3px solid var(--color-accent);
  z-index: -1;
}

.info-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.movie-title {
  font-family: var(--font-display);
  font-size: 48px;
  line-height: 1.1;
  color: var(--color-text);
  margin: 0;
  text-transform: uppercase;
  letter-spacing: -2px;
}

.rating-badge {
  display: inline-flex;
  align-items: baseline;
  background: var(--color-accent);
  padding: 8px 16px;
  border: 3px solid var(--color-text);
  box-shadow: 4px 4px 0 var(--color-text);
  width: fit-content;
}

.rating-score {
  font-family: var(--font-display);
  font-size: 36px;
  color: var(--color-bg);
}

.rating-label {
  font-family: var(--font-mono);
  font-size: 14px;
  color: var(--color-bg);
  margin-left: 4px;
}

.meta-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.tag {
  background: var(--color-surface);
  border: 2px solid var(--color-border);
  padding: 6px 12px;
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--color-text);
  text-transform: uppercase;
  letter-spacing: 1px;
}

.info-row {
  display: flex;
  gap: 15px;
  padding: 12px 0;
  border-bottom: 2px solid var(--color-border);
}

.label {
  font-family: var(--font-mono);
  font-size: 12px;
  font-weight: bold;
  color: var(--color-accent);
  min-width: 100px;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.value {
  font-family: var(--font-mono);
  font-size: 14px;
  color: var(--color-text);
  line-height: 1.6;
}

.description-box {
  background: var(--color-surface);
  padding: 20px;
  border: 3px solid var(--color-border);
}

.description {
  font-family: var(--font-mono);
  font-size: 14px;
  color: var(--color-text);
  line-height: 1.8;
  margin: 10px 0 0 0;
}

/* Action Buttons */
.action-buttons {
  display: flex;
  gap: 15px;
  margin-top: 20px;
}

.btn-primary {
  background: var(--color-accent);
  color: var(--color-bg);
  border: 3px solid var(--color-text);
  padding: 16px 32px;
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: bold;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 10px;
  box-shadow: 6px 6px 0 var(--color-text);
  transition: all 0.2s;
}

.btn-primary:hover {
  transform: translate(-2px, -2px);
  box-shadow: 8px 8px 0 var(--color-text);
}

.btn-primary:active {
  transform: translate(2px, 2px);
  box-shadow: 4px 4px 0 var(--color-text);
}

.btn-secondary {
  background: var(--color-surface);
  color: var(--color-text);
  border: 3px solid var(--color-border);
  padding: 16px 32px;
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: bold;
  cursor: pointer;
  box-shadow: 6px 6px 0 var(--color-border);
  transition: all 0.2s;
}

.btn-secondary:hover {
  transform: translate(-2px, -2px);
  box-shadow: 8px 8px 0 var(--color-border);
}

.btn-secondary.active {
  background: var(--color-accent2);
  color: var(--color-bg);
  border-color: var(--color-text);
}

.btn-arrow {
  font-size: 24px;
}

/* Section Styles */
.schedules-section,
.reviews-section {
  background: var(--color-surface);
  border: 3px solid var(--color-border);
  padding: 40px;
  box-shadow: 8px 8px 0 var(--color-accent);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  flex-wrap: wrap;
  gap: 20px;
}

.section-title {
  font-family: var(--font-display);
  font-size: 36px;
  color: var(--color-text);
  margin: 0;
  text-transform: uppercase;
  letter-spacing: -1px;
}

/* Date Selector */
.date-selector {
  display: flex;
  gap: 12px;
  margin-bottom: 30px;
  overflow-x: auto;
  padding: 4px;
}

.date-btn {
  flex: 0 0 auto;
  min-width: 80px;
  padding: 16px 12px;
  background: var(--color-surface);
  border: 2px solid var(--color-border);
  cursor: pointer;
  transition: all var(--transition-fast);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.date-btn:hover {
  border-color: var(--color-accent);
  transform: translateY(-2px);
}

.date-btn.active {
  background: var(--color-accent);
  border-color: var(--color-accent);
  box-shadow: 0 0 15px var(--color-accent);
}

.date-weekday {
  font-family: var(--font-mono);
  font-size: 10px;
  font-weight: 700;
  color: var(--color-text-dim);
  letter-spacing: 1px;
}

.date-day {
  font-family: var(--font-display);
  font-size: 24px;
  font-weight: 900;
  color: var(--color-text);
  line-height: 1;
}

.date-month {
  font-family: var(--font-mono);
  font-size: 10px;
  color: var(--color-text-dim);
  letter-spacing: 1px;
}

.date-picker {
  background: var(--color-bg);
  border: 3px solid var(--color-border);
  padding: 10px 15px;
  font-family: var(--font-mono);
  font-size: 14px;
  color: var(--color-text);
  cursor: pointer;
}

.date-picker::-webkit-calendar-picker-indicator {
  filter: invert(1);
  cursor: pointer;
}

/* Loading State */
/* Empty State */
.empty-state {
  text-align: center;
  padding: 60px 20px;
}

.empty-icon {
  font-size: 64px;
  color: var(--color-border);
  margin-bottom: 20px;
}

.empty-state p {
  font-family: var(--font-mono);
  font-size: 14px;
  color: var(--color-text);
  letter-spacing: 2px;
}

/* Schedule Grid */
.schedule-grid {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.schedule-card {
  display: grid;
  grid-template-columns: 120px 1fr auto;
  gap: 20px;
  align-items: center;
  background: var(--color-bg);
  border: 3px solid var(--color-border);
  padding: 20px;
  cursor: pointer;
  transition: all 0.2s;
}

.schedule-card:hover {
  border-color: var(--color-accent);
  box-shadow: 6px 6px 0 var(--color-accent);
  transform: translate(-2px, -2px);
}

.schedule-time {
  font-family: var(--font-display);
  font-size: 32px;
  color: var(--color-accent);
}

.schedule-divider {
  width: 2px;
  height: 40px;
  background: var(--color-border);
}

.schedule-details {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.cinema-name {
  font-family: var(--font-display);
  font-size: 18px;
  color: var(--color-text);
}

.hall-info {
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--color-text);
  opacity: 0.7;
  text-transform: uppercase;
}

.schedule-price-box {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 5px;
}

.schedule-price-box .price {
  font-family: var(--font-display);
  font-size: 28px;
  color: var(--color-accent2);
}

.select-label {
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--color-text);
  text-transform: uppercase;
  letter-spacing: 1px;
}

/* Review Grid */
.review-grid {
  display: grid;
  gap: 20px;
}

.review-card {
  background: var(--color-bg);
  border: 3px solid var(--color-border);
  padding: 20px;
}

.review-header {
  display: flex;
  gap: 15px;
  margin-bottom: 15px;
}

.reviewer-avatar {
  width: 50px;
  height: 50px;
  border: 2px solid var(--color-accent);
  flex-shrink: 0;
}

.reviewer-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.reviewer-info {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.reviewer-name {
  font-family: var(--font-mono);
  font-size: 14px;
  font-weight: bold;
  color: var(--color-text);
  text-transform: uppercase;
}

.review-rating {
  display: flex;
  gap: 2px;
}

.review-rating .star {
  color: var(--color-border);
  font-size: 16px;
}

.review-rating .star.filled {
  color: var(--color-accent);
}

.review-text {
  font-family: var(--font-mono);
  font-size: 14px;
  color: var(--color-text);
  line-height: 1.6;
  margin-bottom: 15px;
}

.review-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid var(--color-border);
}

.review-date {
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--color-text);
  opacity: 0.5;
  text-transform: uppercase;
}

.like-btn {
  background: transparent;
  border: 2px solid var(--color-border);
  color: var(--color-text-dim);
  padding: 6px 12px;
  font-family: var(--font-mono);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  gap: 6px;
}

.like-btn:hover {
  border-color: var(--color-accent);
  color: var(--color-accent);
  transform: translate(-1px, -1px);
  box-shadow: 2px 2px 0 var(--color-accent);
}

.like-btn.liked {
  border-color: var(--color-accent2);
  color: var(--color-accent2);
}

.like-btn.liked .like-icon {
  color: var(--color-accent2);
}

.like-icon {
  font-size: 16px;
  transition: all 0.2s;
}

.like-count {
  font-weight: bold;
  min-width: 20px;
  text-align: center;
}

.like-count-display {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--color-text-dim);
  font-family: var(--font-mono);
  font-size: 13px;
}

.like-count-display .like-icon {
  font-size: 16px;
}


.write-review-btn {
  background: var(--color-accent);
  color: var(--color-bg);
  border: 3px solid var(--color-text);
  padding: 12px 24px;
  font-family: var(--font-display);
  font-size: 14px;
  font-weight: bold;
  cursor: pointer;
  box-shadow: 4px 4px 0 var(--color-text);
  transition: all 0.2s;
}

.write-review-btn:hover {
  transform: translate(-2px, -2px);
  box-shadow: 6px 6px 0 var(--color-text);
}

/* Dialog */
.dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(5, 5, 5, 0.9);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 20px;
}

.dialog-box {
  background: var(--color-surface);
  border: 3px solid var(--color-border);
  box-shadow: 12px 12px 0 var(--color-accent);
  max-width: 500px;
  width: 100%;
}

.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 3px solid var(--color-border);
}

.dialog-header h3 {
  font-family: var(--font-display);
  font-size: 24px;
  color: var(--color-text);
  margin: 0;
  text-transform: uppercase;
}

.dialog-close {
  background: transparent;
  border: none;
  color: var(--color-text);
  font-size: 36px;
  cursor: pointer;
  padding: 0;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-family: var(--font-display);
}

.dialog-body {
  padding: 20px;
}

.form-group {
  margin-bottom: 20px;
}

.form-label {
  display: block;
  font-family: var(--font-mono);
  font-size: 12px;
  font-weight: bold;
  color: var(--color-accent);
  text-transform: uppercase;
  letter-spacing: 1px;
  margin-bottom: 10px;
}

.rating-input {
  display: flex;
  gap: 5px;
}

.rating-star {
  font-size: 32px;
  color: var(--color-border);
  cursor: pointer;
  transition: color 0.2s;
}

.rating-star:hover,
.rating-star.active {
  color: var(--color-accent);
}

.form-textarea {
  width: 100%;
  background: var(--color-bg);
  border: 3px solid var(--color-border);
  padding: 15px;
  font-family: var(--font-mono);
  font-size: 14px;
  color: var(--color-text);
  resize: vertical;
  font-family: var(--font-mono);
}

.form-textarea:focus {
  outline: none;
  border-color: var(--color-accent);
}

.dialog-footer {
  display: flex;
  gap: 15px;
  padding: 20px;
  border-top: 3px solid var(--color-border);
  justify-content: flex-end;
}

.btn-cancel,
.btn-submit {
  padding: 12px 24px;
  font-family: var(--font-display);
  font-size: 14px;
  font-weight: bold;
  cursor: pointer;
  border: 3px solid var(--color-text);
}

.btn-cancel {
  background: var(--color-surface);
  color: var(--color-text);
}

.btn-submit {
  background: var(--color-accent);
  color: var(--color-bg);
}

/* Responsive */
@media (max-width: 900px) {
  .movie-info-section {
    grid-template-columns: 1fr;
  }

  .poster-wrapper {
    max-width: 350px;
    margin: 0 auto;
  }

  .schedule-card {
    grid-template-columns: 1fr;
    gap: 10px;
  }

  .schedule-divider {
    display: none;
  }
}

/* SIMILAR MOVIES STYLES */
.similar-movies-section {
  margin-top: 80px;
  padding: 60px 20px;
  max-width: 1400px;
  margin-left: auto;
  margin-right: auto;
}

.section-header {
  display: grid;
  grid-template-columns: auto 1fr;
  gap: 20px;
  align-items: center;
  margin-bottom: 40px;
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

.similar-movies-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 30px;
}

.similar-movie-card {
  cursor: pointer;
  opacity: 0;
  animation: slideIn 0.6s ease forwards;
  animation-delay: var(--delay);
  transition: transform 0.2s;
}

.similar-movie-card:hover {
  transform: translateY(-8px);
}

.similar-poster {
  position: relative;
  width: 100%;
  padding-top: 150%;
  background: var(--color-surface);
  border: 2px solid var(--color-border);
  margin-bottom: 12px;
  overflow: hidden;
}

.similar-poster img {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  filter: grayscale(20%);
  transition: all 0.3s;
}

.similar-movie-card:hover .similar-poster img {
  filter: grayscale(0%);
}

.poster-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(to top, rgba(0,0,0,0.8) 0%, transparent 50%);
  opacity: 0;
  transition: opacity 0.3s;
}

.similar-movie-card:hover .poster-overlay {
  opacity: 1;
}

.similar-rating {
  position: absolute;
  top: 12px;
  right: 12px;
  font-family: var(--font-display);
  font-weight: 900;
  padding: 4px 8px;
  background: var(--color-accent);
  color: #000;
  font-size: 12px;
  letter-spacing: 1px;
}

.similar-title {
  font-family: var(--font-display);
  font-size: 14px;
  font-weight: 900;
  letter-spacing: 1px;
  line-height: 1.3;
  margin-bottom: 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.similar-genre {
  font-family: var(--font-mono);
  font-size: 10px;
  color: var(--color-text-dim);
  letter-spacing: 1px;
  text-transform: uppercase;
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

@media (max-width: 768px) {
  .similar-movies-grid {
    grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
    gap: 20px;
  }

  .title-bracket,
  .title-text {
    font-size: 24px;
  }

  .section-header {
    grid-template-columns: 1fr;
  }
}
</style>
