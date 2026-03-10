<template>
  <div class="movie-detail">
    <div class="back-header">
      <el-button link @click="goBack">
        <el-icon><Back /></el-icon>
        返回
      </el-button>
    </div>

    <div v-if="loading" class="loading">
      <el-skeleton :rows="5" animated />
    </div>

    <div v-else-if="movie" class="detail-container">
      <!-- Movie Info Section -->
      <el-card class="movie-info-card">
        <div class="movie-info">
          <img :src="movie.poster || 'https://via.placeholder.com/300x450'" class="movie-poster" />
          <div class="info-content">
            <h1 class="movie-title">{{ movie.title }}</h1>
            <div class="movie-meta">
              <el-rate v-model="displayRating" disabled show-score text-color="#ff9900" />
              <span class="meta-item">{{ movie.genre }}</span>
              <span class="meta-item">{{ movie.duration }}分钟</span>
              <span class="meta-item">{{ formatDate(movie.releaseDate) }}</span>
            </div>
            <div class="movie-director">
              <span class="label">导演：</span>
              <span>{{ movie.director }}</span>
            </div>
            <div class="movie-actors">
              <span class="label">主演：</span>
              <span>{{ movie.actors }}</span>
            </div>
            <div class="movie-description">
              <span class="label">简介：</span>
              <p>{{ movie.description }}</p>
            </div>
            <div class="action-buttons">
              <el-button type="primary" size="large" @click="goToSchedule">
                立即购票
              </el-button>
              <el-button
                v-if="userStore.isLoggedIn"
                :type="isFavorite ? 'warning' : 'default'"
                size="large"
                @click="handleToggleFavorite"
              >
                {{ isFavorite ? '已收藏' : '收藏' }}
              </el-button>
            </div>
          </div>
        </div>
      </el-card>

      <!-- Schedules Section -->
      <el-card class="schedules-card">
        <template #header>
          <h3>场次列表</h3>
        </template>
        <el-date-picker
          v-model="selectedDate"
          type="date"
          placeholder="选择日期"
          @change="loadSchedules"
        />
        <div v-if="schedules.length === 0" class="empty-schedules">
          <el-empty description="暂无场次" />
        </div>
        <div v-else class="schedule-list">
          <div
            v-for="schedule in schedules"
            :key="schedule.id"
            class="schedule-item"
            @click="selectSchedule(schedule)"
          >
            <div class="schedule-info">
              <div class="schedule-time">{{ formatTime(schedule.startTime) }}</div>
              <div class="schedule-cinema">{{ schedule.cinemaName }}</div>
              <div class="schedule-hall">{{ schedule.hallName }} ({{ schedule.hallType }})</div>
            </div>
            <div class="schedule-price">
              <span class="price">¥{{ schedule.price }}</span>
              <el-button type="primary" size="small">选座</el-button>
            </div>
          </div>
        </div>
      </el-card>

      <!-- Reviews Section -->
      <el-card class="reviews-card">
        <template #header>
          <div class="reviews-header">
            <h3>影评 ({{ reviews.length }})</h3>
            <el-button
              v-if="userStore.isLoggedIn && !hasReviewed"
              type="primary"
              size="small"
              @click="showReviewDialog = true"
            >
              写影评
            </el-button>
          </div>
        </template>
        <div v-if="reviews.length === 0" class="empty-reviews">
          <el-empty description="暂无影评，快来抢沙发吧！" />
        </div>
        <div v-else class="review-list">
          <div v-for="review in reviews" :key="review.id" class="review-item">
            <div class="review-user">
              <img :src="review.avatar || 'https://via.placeholder.com/40'" class="user-avatar" />
              <div class="user-info">
                <div class="username">{{ review.nickname || review.username }}</div>
                <el-rate v-model="review.rating" disabled size="small" />
              </div>
            </div>
            <div class="review-content">{{ review.content }}</div>
            <div class="review-time">{{ formatDateTime(review.createTime) }}</div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- Review Dialog -->
    <el-dialog v-model="showReviewDialog" title="写影评" width="500px">
      <el-form :model="reviewForm" :rules="reviewRules" ref="reviewFormRef" label-width="60px">
        <el-form-item label="评分" prop="rating">
          <el-rate v-model="reviewForm.rating" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="reviewForm.content"
            type="textarea"
            :rows="4"
            placeholder="说说你的看法..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showReviewDialog = false">取消</el-button>
        <el-button type="primary" @click="submitReview">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getMovieDetail, getNowShowing } from '@/api/movie'
import { getScheduleByMovie } from '@/api/schedule'
import { getMovieReviews, createReview } from '@/api/review'
import { toggleFavorite } from '@/api/recommend'
import { ElMessage } from 'element-plus'
import { Back } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const movie = ref(null)
const loading = ref(true)
const schedules = ref([])
const reviews = ref([])
const selectedDate = ref(new Date())
const isFavorite = ref(false)
const showReviewDialog = ref(false)
const reviewFormRef = ref(null)

const reviewForm = ref({
  rating: 5,
  content: ''
})

const reviewRules = {
  rating: [{ required: true, message: '请选择评分', trigger: 'change' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

const displayRating = computed(() => {
  return movie.value ? movie.value.rating / 2 : 0
})

const hasReviewed = computed(() => {
  if (!userStore.userInfo.id || !reviews.value) return false
  return reviews.value.some(r => r.userId === userStore.userInfo.id)
})

const loadMovie = async () => {
  try {
    const res = await getMovieDetail(route.params.id)
    movie.value = res.data
  } catch (error) {
    ElMessage.error('电影信息加载失败')
  } finally {
    loading.value = false
  }
}

const loadSchedules = async () => {
  try {
    const date = selectedDate.value.toISOString().split('T')[0]
    const res = await getScheduleByMovie(route.params.id, { date })
    schedules.value = res.data || []
  } catch (error) {
    console.error('Failed to load schedules:', error)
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

const goBack = () => {
  router.back()
}

const goToSchedule = () => {
  router.push({ name: 'CinemaList', query: { movieId: movie.value.id } })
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
    await toggleFavorite(movie.value.id)
    isFavorite.value = !isFavorite.value
    ElMessage.success(isFavorite.value ? '收藏成功' : '取消收藏成功')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const submitReview = async () => {
  await reviewFormRef.value.validate()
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

onMounted(() => {
  loadMovie()
  loadSchedules()
  loadReviews()
})
</script>

<style scoped>
.movie-detail {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
}

.back-header {
  margin-bottom: 20px;
}

.detail-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.movie-info-card {
  margin-bottom: 20px;
}

.movie-info {
  display: flex;
  gap: 30px;
}

.movie-poster {
  width: 300px;
  height: 450px;
  object-fit: cover;
  border-radius: 8px;
}

.info-content {
  flex: 1;
}

.movie-title {
  font-size: 32px;
  margin: 0 0 20px 0;
  color: #303133;
}

.movie-meta {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 20px;
}

.meta-item {
  color: #606266;
}

.movie-director,
.movie-actors,
.movie-description {
  margin-bottom: 15px;
  color: #606266;
}

.label {
  font-weight: bold;
  margin-right: 5px;
}

.movie-description p {
  margin: 5px 0 0 0;
  line-height: 1.6;
}

.action-buttons {
  display: flex;
  gap: 15px;
  margin-top: 20px;
}

.schedules-card,
.reviews-card {
  margin-bottom: 20px;
}

.schedule-list {
  margin-top: 20px;
}

.schedule-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.3s;
}

.schedule-item:hover {
  border-color: #409eff;
  box-shadow: 0 2px 12px rgba(64, 158, 255, 0.2);
}

.schedule-info {
  display: flex;
  gap: 20px;
  align-items: center;
}

.schedule-time {
  font-size: 20px;
  font-weight: bold;
  color: #409eff;
  min-width: 80px;
}

.schedule-cinema {
  font-weight: bold;
}

.schedule-hall {
  color: #909399;
}

.schedule-price {
  display: flex;
  align-items: center;
  gap: 15px;
}

.price {
  font-size: 24px;
  font-weight: bold;
  color: #f56c6c;
}

.reviews-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.review-list {
  margin-top: 20px;
}

.review-item {
  padding: 15px 0;
  border-bottom: 1px solid #ebeef5;
}

.review-item:last-child {
  border-bottom: none;
}

.review-user {
  display: flex;
  gap: 10px;
  margin-bottom: 10px;
}

.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
}

.user-info {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.username {
  font-weight: bold;
}

.review-content {
  margin: 10px 0;
  line-height: 1.6;
}

.review-time {
  color: #909399;
  font-size: 14px;
}

.loading {
  padding: 20px;
}

.empty-schedules,
.empty-reviews {
  padding: 40px 0;
  text-align: center;
}
</style>
