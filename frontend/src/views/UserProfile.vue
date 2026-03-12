<template>
  <div class="user-profile-container">
    <!-- Header Section -->
    <header class="profile-header">
      <div class="header-content">
        <div class="user-avatar-section">
          <div class="avatar-wrapper">
            <img v-if="profile.avatar" :src="profile.avatar" alt="Avatar" class="avatar-image" />
            <div v-else class="avatar-placeholder">{{ profile.nickname?.charAt(0) || '?' }}</div>
          </div>
          <div class="user-info">
            <h1 class="user-name">{{ profile.nickname || profile.username }}</h1>
            <p class="user-meta">{{ profile.memberLevel || '普通会员' }}</p>
          </div>
        </div>
        <div class="header-actions">
          <button @click="showPreferenceModal = true" class="btn-settings">
            <span>偏好设置</span>
          </button>
        </div>
      </div>
    </header>

    <!-- Stats Grid -->
    <section class="stats-grid">
      <div class="stat-card primary">
        <div class="stat-label">TOTAL VIEWINGS</div>
        <div class="stat-value">{{ profile.totalViewings || 0 }}</div>
        <div class="stat-unit">次观影</div>
      </div>

      <div class="stat-card secondary">
        <div class="stat-label">TOTAL SPENDING</div>
        <div class="stat-value">¥{{ (profile.totalSpending || 0).toFixed(0) }}</div>
        <div class="stat-unit">累计消费</div>
      </div>

      <div class="stat-card accent">
        <div class="stat-label">VIEWING HOURS</div>
        <div class="stat-value">{{ profile.totalViewingHours || 0 }}</div>
        <div class="stat-unit">小时</div>
      </div>

      <div class="stat-card">
        <div class="stat-label">REVIEWS</div>
        <div class="stat-value">{{ profile.reviewCount || 0 }}</div>
        <div class="stat-unit">条评论</div>
      </div>

      <div class="stat-card">
        <div class="stat-label">FAVORITES</div>
        <div class="stat-value">{{ profile.favoriteCount || 0 }}</div>
        <div class="stat-unit">部收藏</div>
      </div>

      <div class="stat-card highlight">
        <div class="stat-label">FAVORITE GENRE</div>
        <div class="stat-value genre">{{ profile.favoriteGenre || '未设定' }}</div>
        <div class="stat-unit">最爱类型</div>
      </div>
    </section>

    <!-- Genre Preference Distribution -->
    <section class="genre-section">
      <h2 class="section-title">类型偏好分布</h2>
      <div class="genre-chart">
        <div
          v-for="(count, genre) in profile.genrePreference"
          :key="genre"
          class="genre-bar"
        >
          <div class="genre-label">{{ genre }}</div>
          <div class="bar-wrapper">
            <div
              class="bar-fill"
              :style="{ width: getGenrePercentage(count) + '%' }"
            ></div>
          </div>
          <div class="genre-count">{{ count }}次</div>
        </div>
        <div v-if="!profile.genrePreference || Object.keys(profile.genrePreference).length === 0" class="empty-state">
          <p>暂无观影数据</p>
        </div>
      </div>
    </section>

    <!-- Monthly Trend -->
    <section class="trend-section">
      <h2 class="section-title">观影趋势</h2>
      <div class="trend-chart">
        <div
          v-for="monthly in profile.monthlyTrend"
          :key="monthly.yearMonth.toString()"
          class="trend-bar"
        >
          <div class="trend-value">{{ monthly.viewingCount }}</div>
          <div class="trend-bar-wrapper">
            <div
              class="trend-bar-fill"
              :style="{ height: getTrendHeight(monthly.viewingCount) + '%' }"
            ></div>
          </div>
          <div class="trend-label">{{ formatMonth(monthly.yearMonth) }}</div>
        </div>
        <div v-if="!profile.monthlyTrend || profile.monthlyTrend.length === 0" class="empty-state">
          <p>暂无趋势数据</p>
        </div>
      </div>
    </section>

    <!-- Viewing History -->
    <section class="history-section">
      <div class="section-header">
        <h2 class="section-title">观影历史</h2>
        <div class="pagination">
          <button
            @click="prevPage"
            :disabled="currentPage === 1"
            class="btn-page"
          >
            ←
          </button>
          <span class="page-info">{{ currentPage }} / {{ totalPages }}</span>
          <button
            @click="nextPage"
            :disabled="currentPage >= totalPages"
            class="btn-page"
          >
            →
          </button>
        </div>
      </div>

      <div class="history-list">
        <div
          v-for="item in viewingHistory"
          :key="item.orderId"
          class="history-item"
        >
          <div class="history-poster">
            <img v-if="item.moviePoster" :src="item.moviePoster" :alt="item.movieName" />
            <div v-else class="poster-placeholder">{{ item.movieName?.charAt(0) }}</div>
          </div>

          <div class="history-info">
            <h3 class="movie-title">{{ item.movieName }}</h3>
            <div class="movie-meta">
              <span class="meta-item">{{ item.cinemaName }}</span>
              <span class="separator">•</span>
              <span class="meta-item">{{ formatDate(item.viewingDate) }} {{ item.showTime }}</span>
            </div>
            <div class="movie-genre">{{ item.genre }}</div>
            <div class="history-actions">
              <span class="history-price">¥{{ item.amount?.toFixed(2) || '0.00' }}</span>
              <span
                v-if="!item.hasReviewed"
                class="review-badge"
              >
                待评论
              </span>
            </div>
          </div>
        </div>

        <div v-if="!viewingHistory || viewingHistory.length === 0" class="empty-state large">
          <p>暂无观影记录</p>
          <router-link to="/" class="btn-link">去选座 →</router-link>
        </div>
      </div>
    </section>

    <!-- Preference Modal -->
    <div v-if="showPreferenceModal" class="modal-overlay" @click.self="showPreferenceModal = false">
      <div class="modal-content">
        <div class="modal-header">
          <h2>偏好设置</h2>
          <button @click="showPreferenceModal = false" class="btn-close">×</button>
        </div>

        <form @submit.prevent="savePreference" class="preference-form">
          <div class="form-group">
            <label>喜爱类型</label>
            <div class="genre-tags">
              <label v-for="genre in allGenres" :key="genre" class="genre-tag">
                <input
                  type="checkbox"
                  :value="genre"
                  v-model="preferenceForm.favoriteGenres"
                />
                <span>{{ genre }}</span>
              </label>
            </div>
          </div>

          <div class="form-group">
            <label>座位偏好</label>
            <div class="seat-options">
              <label class="seat-option">
                <input type="radio" value="1" v-model="preferenceForm.seatPreference" />
                <span>中间</span>
              </label>
              <label class="seat-option">
                <input type="radio" value="2" v-model="preferenceForm.seatPreference" />
                <span>后排</span>
              </label>
              <label class="seat-option">
                <input type="radio" value="3" v-model="preferenceForm.seatPreference" />
                <span>前排</span>
              </label>
              <label class="seat-option">
                <input type="radio" value="4" v-model="preferenceForm.seatPreference" />
                <span>无偏好</span>
              </label>
            </div>
          </div>

          <div class="form-group">
            <label>通知设置</label>
            <div class="notification-toggles">
              <label class="toggle-item">
                <input type="checkbox" v-model="preferenceForm.movieReminder" />
                <span>电影上映提醒</span>
              </label>
              <label class="toggle-item">
                <input type="checkbox" v-model="preferenceForm.couponReminder" />
                <span>优惠券过期提醒</span>
              </label>
              <label class="toggle-item">
                <input type="checkbox" v-model="preferenceForm.notificationEnabled" />
                <span>开启通知</span>
              </label>
            </div>
          </div>

          <div class="form-actions">
            <button type="button" @click="showPreferenceModal = false" class="btn-cancel">
              取消
            </button>
            <button type="submit" class="btn-submit">
              保存设置
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getUserProfile, getViewingHistory, updateUserPreference, getUserPreference } from '@/api/userprofile'
import { ElMessage } from 'element-plus'

const profile = ref({})
const viewingHistory = ref([])
const totalCount = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const showPreferenceModal = ref(false)

const preferenceForm = ref({
  favoriteGenres: [],
  seatPreference: 1,
  movieReminder: true,
  couponReminder: true,
  notificationEnabled: true
})

const allGenres = ['动作', '喜剧', '剧情', '科幻', '爱情', '动画', '悬疑', '恐怖', '纪录片', '战争']

const totalPages = computed(() => Math.ceil(totalCount.value / pageSize.value))

const loadProfile = async () => {
  try {
    const { data } = await getUserProfile()
    profile.value = data || {}
  } catch (error) {
    ElMessage.error('加载个人资料失败')
  }
}

const loadViewingHistory = async () => {
  try {
    const { data } = await getViewingHistory(currentPage.value, pageSize.value)
    viewingHistory.value = data || []
  } catch (error) {
    ElMessage.error('加载观影历史失败')
  }
}

const loadTotalCount = async () => {
  try {
    const { data } = await getViewingHistoryCount()
    totalCount.value = data || 0
  } catch (error) {
    console.error('Failed to load total count:', error)
  }
}

const loadPreference = async () => {
  try {
    const { data } = await getUserPreference()
    if (data) {
      preferenceForm.value = {
        favoriteGenres: data.favoriteGenres || [],
        seatPreference: data.seatPreference || 1,
        movieReminder: data.movieReminder ?? true,
        couponReminder: data.couponReminder ?? true,
        notificationEnabled: data.notificationEnabled ?? true
      }
    }
  } catch (error) {
    console.error('Failed to load preference:', error)
  }
}

const savePreference = async () => {
  try {
    await updateUserPreference(preferenceForm.value)
    ElMessage.success('偏好设置已保存')
    showPreferenceModal.value = false
    await loadProfile()
  } catch (error) {
    ElMessage.error('保存失败，请重试')
  }
}

const prevPage = () => {
  if (currentPage.value > 1) {
    currentPage.value--
    loadViewingHistory()
  }
}

const nextPage = () => {
  if (currentPage.value < totalPages.value) {
    currentPage.value++
    loadViewingHistory()
  }
}

const getGenrePercentage = (count) => {
  const total = Object.values(profile.value.genrePreference || {}).reduce((sum, val) => sum + val, 0)
  return total > 0 ? Math.round((count / total) * 100) : 0
}

const getTrendHeight = (count) => {
  const max = Math.max(...(profile.value.monthlyTrend || []).map(m => m.viewingCount || 0))
  return max > 0 ? Math.round((count / max) * 100) : 0
}

const formatMonth = (yearMonth) => {
  if (!yearMonth) return ''
  const [year, month] = yearMonth.toString().split('-')
  return `${month}月`
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN')
}

onMounted(() => {
  loadProfile()
  loadViewingHistory()
  loadTotalCount()
  loadPreference()
})
</script>

<style scoped>
.user-profile-container {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 2rem;
  font-family: 'Helvetica Neue', Arial, sans-serif;
}

/* Header */
.profile-header {
  background: #000;
  color: #fff;
  padding: 2rem;
  margin-bottom: 2rem;
  border: 4px solid #000;
  box-shadow: 8px 8px 0 rgba(0, 255, 136, 0.3);
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.user-avatar-section {
  display: flex;
  align-items: center;
  gap: 1.5rem;
}

.avatar-wrapper {
  width: 80px;
  height: 80px;
  border: 3px solid #00ff88;
  box-shadow: 4px 4px 0 #00ff88;
  overflow: hidden;
  background: #fff;
}

.avatar-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 2.5rem;
  font-weight: bold;
  color: #000;
  background: #00ff88;
}

.user-name {
  font-size: 2rem;
  font-weight: 900;
  margin: 0;
  text-transform: uppercase;
  letter-spacing: -1px;
}

.user-meta {
  font-family: 'Courier New', monospace;
  color: #00ff88;
  font-size: 0.9rem;
  margin: 0.5rem 0 0 0;
  text-transform: uppercase;
}

.btn-settings {
  background: #00ff88;
  color: #000;
  border: 3px solid #00ff88;
  padding: 0.75rem 2rem;
  font-weight: 700;
  font-size: 0.9rem;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 4px 4px 0 #fff;
  text-transform: uppercase;
}

.btn-settings:hover {
  transform: translate(-2px, -2px);
  box-shadow: 6px 6px 0 #fff;
}

/* Stats Grid */
.stats-grid {
  max-width: 1200px;
  margin: 0 auto 3rem;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 1.5rem;
}

.stat-card {
  background: #fff;
  border: 4px solid #000;
  padding: 1.5rem;
  box-shadow: 6px 6px 0 #000;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translate(-3px, -3px);
  box-shadow: 9px 9px 0 #000;
}

.stat-card.primary {
  background: #00ff88;
}

.stat-card.secondary {
  background: #000;
  color: #fff;
}

.stat-card.accent {
  background: #fff;
  border-color: #00ff88;
  box-shadow: 6px 6px 0 #00ff88;
}

.stat-card.highlight {
  background: linear-gradient(135deg, #00ff88 0%, #00cc6a 100%);
}

.stat-label {
  font-family: 'Courier New', monospace;
  font-size: 0.7rem;
  color: #666;
  margin-bottom: 0.5rem;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.stat-card.primary .stat-label,
.stat-card.highlight .stat-label {
  color: #000;
}

.stat-card.secondary .stat-label {
  color: #00ff88;
}

.stat-value {
  font-size: 2.5rem;
  font-weight: 900;
  line-height: 1;
  margin-bottom: 0.25rem;
}

.stat-value.genre {
  font-size: 1.5rem;
}

.stat-unit {
  font-family: 'Courier New', monospace;
  font-size: 0.65rem;
  opacity: 0.7;
  text-transform: uppercase;
}

/* Sections */
.genre-section,
.trend-section,
.history-section {
  max-width: 1200px;
  margin: 0 auto 3rem;
  background: #fff;
  border: 4px solid #000;
  box-shadow: 8px 8px 0 #000;
  padding: 2rem;
}

.section-title {
  font-size: 1.5rem;
  font-weight: 900;
  margin: 0 0 2rem 0;
  text-transform: uppercase;
  letter-spacing: -1px;
  border-bottom: 4px solid #000;
  padding-bottom: 1rem;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
  border-bottom: 4px solid #000;
  padding-bottom: 1rem;
}

/* Genre Chart */
.genre-chart {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.genre-bar {
  display: grid;
  grid-template-columns: 100px 1fr 60px;
  align-items: center;
  gap: 1rem;
}

.genre-label {
  font-weight: 700;
  font-size: 0.9rem;
}

.bar-wrapper {
  height: 30px;
  background: #f0f0f0;
  border: 2px solid #000;
  position: relative;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  background: #00ff88;
  transition: width 0.5s ease;
  position: relative;
}

.bar-fill::after {
  content: '';
  position: absolute;
  top: 0;
  right: 0;
  width: 3px;
  height: 100%;
  background: #000;
}

.genre-count {
  font-family: 'Courier New', monospace;
  font-weight: 700;
  text-align: right;
}

/* Trend Chart */
.trend-chart {
  display: flex;
  align-items: flex-end;
  gap: 2rem;
  height: 200px;
  padding-top: 2rem;
}

.trend-bar {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
}

.trend-value {
  font-family: 'Courier New', monospace;
  font-weight: 900;
  font-size: 1.25rem;
}

.trend-bar-wrapper {
  flex: 1;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: flex-end;
  border-left: 2px solid #000;
  border-bottom: 2px solid #000;
  background: #f9f9f9;
}

.trend-bar-fill {
  width: 100%;
  background: linear-gradient(180deg, #00ff88 0%, #00cc6a 100%);
  border: 2px solid #000;
  border-bottom: none;
  transition: height 0.5s ease;
}

.trend-label {
  font-family: 'Courier New', monospace;
  font-size: 0.75rem;
  margin-top: 0.5rem;
}

/* History List */
.history-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.history-item {
  display: grid;
  grid-template-columns: 80px 1fr;
  gap: 1.5rem;
  padding: 1.5rem;
  border: 3px solid #000;
  box-shadow: 4px 4px 0 #000;
  transition: all 0.2s;
  cursor: pointer;
}

.history-item:hover {
  transform: translate(-2px, -2px);
  box-shadow: 6px 6px 0 #000;
  background: #fafafa;
}

.history-poster {
  width: 80px;
  height: 120px;
  border: 2px solid #000;
  overflow: hidden;
  background: #f0f0f0;
}

.history-poster img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.poster-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 2rem;
  font-weight: bold;
  color: #999;
}

.history-info {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.movie-title {
  font-size: 1.25rem;
  font-weight: 900;
  margin: 0;
  text-transform: uppercase;
}

.movie-meta {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.85rem;
  color: #666;
  font-family: 'Courier New', monospace;
}

.separator {
  color: #00ff88;
}

.movie-genre {
  font-size: 0.8rem;
  color: #999;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.history-actions {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-top: auto;
}

.history-price {
  font-family: 'Courier New', monospace;
  font-weight: 900;
  font-size: 1.25rem;
  color: #000;
}

.review-badge {
  background: #00ff88;
  color: #000;
  padding: 0.25rem 0.75rem;
  font-size: 0.75rem;
  font-weight: 700;
  border: 2px solid #000;
  text-transform: uppercase;
}

/* Pagination */
.pagination {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.btn-page {
  background: #fff;
  border: 3px solid #000;
  padding: 0.5rem 1rem;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-page:hover:not(:disabled) {
  background: #00ff88;
}

.btn-page:disabled {
  opacity: 0.3;
  cursor: not-allowed;
}

.page-info {
  font-family: 'Courier New', monospace;
  font-weight: 700;
}

/* Empty State */
.empty-state {
  text-align: center;
  padding: 3rem;
  color: #999;
}

.empty-state.large {
  padding: 5rem;
}

.empty-state p {
  font-family: 'Courier New', monospace;
  font-size: 1.25rem;
  margin-bottom: 1.5rem;
}

.btn-link {
  color: #00ff88;
  font-weight: 700;
  text-decoration: none;
  font-size: 1.25rem;
}

.btn-link:hover {
  text-decoration: underline;
}

/* Modal */
.modal-overlay {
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
  padding: 2rem;
}

.modal-content {
  background: #fff;
  border: 4px solid #000;
  box-shadow: 12px 12px 0 #00ff88;
  max-width: 600px;
  width: 100%;
  max-height: 90vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 2rem;
  border-bottom: 4px solid #000;
}

.modal-header h2 {
  margin: 0;
  font-size: 1.5rem;
  font-weight: 900;
  text-transform: uppercase;
}

.btn-close {
  background: none;
  border: none;
  font-size: 2.5rem;
  cursor: pointer;
  line-height: 1;
  padding: 0;
  width: 40px;
  height: 40px;
  color: #000;
  font-weight: 900;
}

/* Preference Form */
.preference-form {
  padding: 2rem;
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.form-group > label {
  font-weight: 900;
  font-size: 0.9rem;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.genre-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 0.75rem;
}

.genre-tag {
  cursor: pointer;
}

.genre-tag input {
  display: none;
}

.genre-tag span {
  display: inline-block;
  padding: 0.5rem 1rem;
  border: 2px solid #000;
  background: #fff;
  font-size: 0.85rem;
  font-weight: 600;
  transition: all 0.2s;
}

.genre-tag input:checked + span {
  background: #00ff88;
  box-shadow: 3px 3px 0 #000;
  transform: translate(-2px, -2px);
}

.seat-options {
  display: flex;
  gap: 1rem;
}

.seat-option {
  flex: 1;
  cursor: pointer;
}

.seat-option input {
  display: none;
}

.seat-option span {
  display: block;
  text-align: center;
  padding: 0.75rem;
  border: 2px solid #000;
  background: #fff;
  font-weight: 600;
  transition: all 0.2s;
}

.seat-option input:checked + span {
  background: #00ff88;
  box-shadow: 3px 3px 0 #000;
  transform: translate(-2px, -2px);
}

.notification-toggles {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.toggle-item {
  display: flex;
  align-items: center;
  gap: 1rem;
  cursor: pointer;
  padding: 0.75rem;
  border: 2px solid #000;
  background: #fff;
  transition: all 0.2s;
}

.toggle-item input {
  width: 20px;
  height: 20px;
  cursor: pointer;
}

.toggle-item span {
  font-weight: 600;
}

.toggle-item:has(input:checked) {
  background: #00ff88;
  box-shadow: 3px 3px 0 #000;
}

.form-actions {
  display: flex;
  gap: 1rem;
  margin-top: 1rem;
}

.btn-cancel,
.btn-submit {
  flex: 1;
  padding: 1rem;
  font-weight: 700;
  font-size: 1rem;
  cursor: pointer;
  border: 3px solid #000;
  transition: all 0.2s;
  text-transform: uppercase;
}

.btn-cancel {
  background: #fff;
}

.btn-submit {
  background: #00ff88;
  box-shadow: 4px 4px 0 #000;
}

.btn-submit:hover {
  transform: translate(-2px, -2px);
  box-shadow: 6px 6px 0 #000;
}

/* Responsive */
@media (max-width: 768px) {
  .user-profile-container {
    padding: 1rem;
  }

  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .header-content {
    flex-direction: column;
    gap: 1rem;
    text-align: center;
  }

  .history-item {
    grid-template-columns: 60px 1fr;
  }

  .history-poster {
    width: 60px;
    height: 90px;
  }

  .trend-chart {
    gap: 1rem;
  }

  .genre-bar {
    grid-template-columns: 1fr;
    gap: 0.5rem;
  }
}
</style>
