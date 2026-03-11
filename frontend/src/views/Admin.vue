<template>
  <div class="admin-container">
    <!-- Sidebar -->
    <div class="admin-sidebar">
      <div class="sidebar-header">
        <h2>管理后台</h2>
      </div>
      <nav class="sidebar-nav">
        <button
          v-for="tab in tabs"
          :key="tab.key"
          class="nav-item"
          :class="{ active: currentTab === tab.key }"
          @click="currentTab = tab.key"
        >
          <span class="nav-icon">{{ tab.icon }}</span>
          <span class="nav-text">{{ tab.label }}</span>
        </button>
      </nav>
      <div class="sidebar-footer">
        <button class="back-btn" @click="router.push('/')">
          <span>← 返回前台</span>
        </button>
      </div>
    </div>

    <!-- Main Content -->
    <div class="admin-main">
      <!-- Dashboard -->
      <div v-if="currentTab === 'dashboard'" class="content-section">
        <h1 class="section-title">数据概览</h1>
        <div v-if="loading" class="loading-state">加载中...</div>
        <div v-else class="stats-grid">
          <div class="stat-card">
            <div class="stat-icon">👥</div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.totalUsers }}</div>
              <div class="stat-label">总用户数</div>
              <div class="stat-sub">活跃: {{ stats.activeUsers }}</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon">🎬</div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.totalMovies }}</div>
              <div class="stat-label">总电影数</div>
              <div class="stat-sub">上映中: {{ stats.showingMovies }}</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon">🎫</div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.totalOrders }}</div>
              <div class="stat-label">总订单数</div>
              <div class="stat-sub">今日: {{ stats.todayOrders }}</div>
            </div>
          </div>
        </div>
      </div>

      <!-- User Management -->
      <div v-if="currentTab === 'users'" class="content-section">
        <h1 class="section-title">用户管理</h1>
        <div v-if="loading" class="loading-state">加载中...</div>
        <div v-else class="table-container">
          <table class="admin-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>用户名</th>
                <th>昵称</th>
                <th>角色</th>
                <th>状态</th>
                <th>注册时间</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="user in users" :key="user.id">
                <td>{{ user.id }}</td>
                <td>{{ user.username }}</td>
                <td>{{ user.nickname || '-' }}</td>
                <td>
                  <span class="badge" :class="user.role === 'ADMIN' ? 'badge-admin' : 'badge-user'">
                    {{ user.role === 'ADMIN' ? '管理员' : '用户' }}
                  </span>
                </td>
                <td>
                  <span class="badge" :class="user.status === 1 ? 'badge-active' : 'badge-inactive'">
                    {{ user.status === 1 ? '正常' : '禁用' }}
                  </span>
                </td>
                <td>{{ formatDateTime(user.createTime) }}</td>
                <td>
                  <button class="action-btn" @click="handleToggleUserStatus(user)">
                    {{ user.status === 1 ? '禁用' : '启用' }}
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
          <div class="pagination">
            <button :disabled="userPage <= 1" @click="loadUsers(userPage - 1)">上一页</button>
            <span>第 {{ userPage }} / {{ userTotalPages || 1 }} 页</span>
            <button :disabled="userPage >= userTotalPages" @click="loadUsers(userPage + 1)">下一页</button>
          </div>
        </div>
      </div>

      <!-- Movie Management -->
      <div v-if="currentTab === 'movies'" class="content-section">
        <div class="section-header">
          <h1 class="section-title">电影管理</h1>
          <button class="primary-btn" @click="showMovieModal = true; editingMovie = null">+ 添加电影</button>
        </div>
        <div v-if="loading" class="loading-state">加载中...</div>
        <div v-else class="table-container">
          <table class="admin-table">
            <thead>
              <tr>
                <th>海报</th>
                <th>电影名称</th>
                <th>导演</th>
                <th>类型</th>
                <th>时长</th>
                <th>评分</th>
                <th>状态</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="movie in movies" :key="movie.id">
                <td>
                  <img v-if="movie.poster" :src="movie.poster" class="movie-poster-sm" />
                  <span v-else>-</span>
                </td>
                <td>{{ movie.title }}</td>
                <td>{{ movie.director }}</td>
                <td>{{ movie.genre || '-' }}</td>
                <td>{{ movie.duration }}分钟</td>
                <td>{{ movie.rating || '-' }}</td>
                <td>
                  <span class="badge" :class="movie.status === 1 ? 'badge-active' : 'badge-inactive'">
                    {{ movie.status === 1 ? '上映中' : '已下架' }}
                  </span>
                </td>
                <td>
                  <button class="action-btn" @click="editMovie(movie)">编辑</button>
                  <button class="action-btn danger" @click="handleDeleteMovie(movie.id)">删除</button>
                  <button class="action-btn" @click="handleToggleMovieStatus(movie)">
                    {{ movie.status === 1 ? '下架' : '上架' }}
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
          <div class="pagination">
            <button :disabled="moviePage <= 1" @click="loadMovies(moviePage - 1)">上一页</button>
            <span>第 {{ moviePage }} / {{ movieTotalPages || 1 }} 页</span>
            <button :disabled="moviePage >= movieTotalPages" @click="loadMovies(moviePage + 1)">下一页</button>
          </div>
        </div>
      </div>

      <!-- Schedule Management -->
      <div v-if="currentTab === 'schedules'" class="content-section">
        <div class="section-header">
          <h1 class="section-title">场次管理</h1>
          <button class="primary-btn" @click="showScheduleModal = true; editingSchedule = null">+ 添加场次</button>
        </div>
        <div v-if="loading" class="loading-state">加载中...</div>
        <div v-else class="table-container">
          <table class="admin-table">
            <thead>
              <tr>
                <th>电影</th>
                <th>影厅</th>
                <th>开始时间</th>
                <th>结束时间</th>
                <th>价格</th>
                <th>余座</th>
                <th>状态</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="schedule in schedules" :key="schedule.id">
                <td>{{ schedule.movieTitle }}</td>
                <td>{{ schedule.hallName }}</td>
                <td>{{ formatDateTime(schedule.startTime) }}</td>
                <td>{{ formatDateTime(schedule.endTime) }}</td>
                <td>¥{{ schedule.price }}</td>
                <td>{{ schedule.availableSeats }}</td>
                <td>
                  <span class="badge" :class="schedule.status === 1 ? 'badge-active' : 'badge-inactive'">
                    {{ schedule.status === 1 ? '可售' : '不可售' }}
                  </span>
                </td>
                <td>
                  <button class="action-btn" @click="handleDeleteSchedule(schedule.id)">删除</button>
                  <button class="action-btn" @click="handleToggleScheduleStatus(schedule)">
                    {{ schedule.status === 1 ? '禁用' : '启用' }}
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
          <div class="pagination">
            <button :disabled="schedulePage <= 1" @click="loadSchedules(schedulePage - 1)">上一页</button>
            <span>第 {{ schedulePage }} / {{ scheduleTotalPages || 1 }} 页</span>
            <button :disabled="schedulePage >= scheduleTotalPages" @click="loadSchedules(schedulePage + 1)">下一页</button>
          </div>
        </div>
      </div>

      <!-- Order Management -->
      <div v-if="currentTab === 'orders'" class="content-section">
        <h1 class="section-title">订单管理</h1>
        <div v-if="loading" class="loading-state">加载中...</div>
        <div v-else class="table-container">
          <table class="admin-table">
            <thead>
              <tr>
                <th>订单号</th>
                <th>用户ID</th>
                <th>场次ID</th>
                <th>座位</th>
                <th>金额</th>
                <th>状态</th>
                <th>创建时间</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="order in orders" :key="order.id">
                <td>{{ order.orderNo }}</td>
                <td>{{ order.userId }}</td>
                <td>{{ order.scheduleId }}</td>
                <td class="seats-cell">{{ formatSeats(order.seats) }}</td>
                <td>¥{{ order.finalAmount }}</td>
                <td>
                  <span class="badge" :class="getOrderStatusClass(order.status)">
                    {{ getOrderStatusText(order.status) }}
                  </span>
                </td>
                <td>{{ formatDateTime(order.createTime) }}</td>
              </tr>
            </tbody>
          </table>
          <div class="pagination">
            <button :disabled="orderPage <= 1" @click="loadOrders(orderPage - 1)">上一页</button>
            <span>第 {{ orderPage }} / {{ orderTotalPages || 1 }} 页</span>
            <button :disabled="orderPage >= orderTotalPages" @click="loadOrders(orderPage + 1)">下一页</button>
          </div>
        </div>
      </div>
    </div>

    <!-- Movie Modal -->
    <div v-if="showMovieModal" class="modal-overlay" @click.self="showMovieModal = false">
      <div class="modal-content">
        <h2>{{ editingMovie ? '编辑电影' : '添加电影' }}</h2>
        <form @submit.prevent="handleSaveMovie">
          <div class="form-group">
            <label>电影名称 *</label>
            <input v-model="movieForm.title" required />
          </div>
          <div class="form-group">
            <label>海报URL</label>
            <input v-model="movieForm.poster" />
          </div>
          <div class="form-group">
            <label>导演 *</label>
            <input v-model="movieForm.director" required />
          </div>
          <div class="form-group">
            <label>主演</label>
            <input v-model="movieForm.actors" />
          </div>
          <div class="form-group">
            <label>类型</label>
            <input v-model="movieForm.genre" />
          </div>
          <div class="form-group">
            <label>时长（分钟）*</label>
            <input v-model.number="movieForm.duration" type="number" required />
          </div>
          <div class="form-group">
            <label>上映日期</label>
            <input v-model="movieForm.releaseDate" />
          </div>
          <div class="form-group">
            <label>简介</label>
            <textarea v-model="movieForm.description" rows="4"></textarea>
          </div>
          <div class="form-actions">
            <button type="button" class="cancel-btn" @click="showMovieModal = false">取消</button>
            <button type="submit" class="primary-btn">保存</button>
          </div>
        </form>
      </div>
    </div>

    <!-- Schedule Modal -->
    <div v-if="showScheduleModal" class="modal-overlay" @click.self="showScheduleModal = false">
      <div class="modal-content">
        <h2>添加场次</h2>
        <form @submit.prevent="handleSaveSchedule">
          <div class="form-group">
            <label>电影ID *</label>
            <input v-model.number="scheduleForm.movieId" type="number" required />
          </div>
          <div class="form-group">
            <label>影厅ID *</label>
            <input v-model.number="scheduleForm.hallId" type="number" required />
          </div>
          <div class="form-group">
            <label>开始时间 *</label>
            <input v-model="scheduleForm.startTime" placeholder="yyyy-MM-dd HH:mm:ss" required />
          </div>
          <div class="form-group">
            <label>结束时间 *</label>
            <input v-model="scheduleForm.endTime" placeholder="yyyy-MM-dd HH:mm:ss" required />
          </div>
          <div class="form-group">
            <label>价格 *</label>
            <input v-model.number="scheduleForm.price" type="number" step="0.01" required />
          </div>
          <div class="form-actions">
            <button type="button" class="cancel-btn" @click="showScheduleModal = false">取消</button>
            <button type="submit" class="primary-btn">保存</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getStats,
  getUsers,
  toggleUserStatus,
  getAdminMovies,
  createMovie,
  updateMovie,
  deleteMovie,
  updateMovieStatus,
  getAdminSchedules,
  createSchedule,
  deleteSchedule,
  updateScheduleStatus,
  getAdminOrders
} from '@/api/admin'

const router = useRouter()
const userStore = useUserStore()

// Check if user is admin
if (!userStore.isAdmin) {
  ElMessage.error('需要管理员权限')
  router.push('/')
}

const tabs = [
  { key: 'dashboard', label: '数据概览', icon: '📊' },
  { key: 'users', label: '用户管理', icon: '👥' },
  { key: 'movies', label: '电影管理', icon: '🎬' },
  { key: 'schedules', label: '场次管理', icon: '🎞️' },
  { key: 'orders', label: '订单管理', icon: '🎫' }
]

const currentTab = ref('dashboard')
const loading = ref(false)

// Stats
const stats = reactive({
  totalUsers: 0,
  activeUsers: 0,
  totalMovies: 0,
  showingMovies: 0,
  totalOrders: 0,
  todayOrders: 0
})

// Users
const users = ref([])
const userPage = ref(1)
const userTotal = ref(0)
const userTotalPages = ref(0)

// Movies
const movies = ref([])
const moviePage = ref(1)
const movieTotal = ref(0)
const movieTotalPages = ref(0)
const showMovieModal = ref(false)
const editingMovie = ref(null)
const movieForm = reactive({
  title: '',
  poster: '',
  director: '',
  actors: '',
  genre: '',
  duration: null,
  releaseDate: '',
  description: '',
  status: 1
})

// Schedules
const schedules = ref([])
const schedulePage = ref(1)
const scheduleTotal = ref(0)
const scheduleTotalPages = ref(0)
const showScheduleModal = ref(false)
const editingSchedule = ref(null)
const scheduleForm = reactive({
  movieId: null,
  hallId: null,
  startTime: '',
  endTime: '',
  price: null
})

// Orders
const orders = ref([])
const orderPage = ref(1)
const orderTotal = ref(0)
const orderTotalPages = ref(0)

// Load Functions
const loadStats = async () => {
  try {
    loading.value = true
    const res = await getStats()
    Object.assign(stats, res.data)
  } catch (error) {
    ElMessage.error('加载统计数据失败')
  } finally {
    loading.value = false
  }
}

const loadUsers = async (page = 1) => {
  try {
    loading.value = true
    const res = await getUsers({ page, size: 10 })
    users.value = res.data.records
    userPage.value = page
    userTotal.value = res.data.total
    userTotalPages.value = Math.ceil(res.data.total / 10)
  } catch (error) {
    ElMessage.error('加载用户列表失败')
  } finally {
    loading.value = false
  }
}

const loadMovies = async (page = 1) => {
  try {
    loading.value = true
    const res = await getAdminMovies({ page, size: 10 })
    movies.value = res.data.records
    moviePage.value = page
    movieTotal.value = res.data.total
    movieTotalPages.value = Math.ceil(res.data.total / 10)
  } catch (error) {
    ElMessage.error('加载电影列表失败')
  } finally {
    loading.value = false
  }
}

const loadSchedules = async (page = 1) => {
  try {
    loading.value = true
    const res = await getAdminSchedules({ page, size: 10 })
    schedules.value = res.data.records
    schedulePage.value = page
    scheduleTotal.value = res.data.total
    scheduleTotalPages.value = Math.ceil(res.data.total / 10)
  } catch (error) {
    ElMessage.error('加载场次列表失败')
  } finally {
    loading.value = false
  }
}

const loadOrders = async (page = 1) => {
  try {
    loading.value = true
    const res = await getAdminOrders({ page, size: 10 })
    orders.value = res.data.records
    orderPage.value = page
    orderTotal.value = res.data.total
    orderTotalPages.value = Math.ceil(res.data.total / 10)
  } catch (error) {
    ElMessage.error('加载订单列表失败')
  } finally {
    loading.value = false
  }
}

// Actions
const handleToggleUserStatus = async (user) => {
  try {
    await ElMessageBox.confirm(
      `确定要${user.status === 1 ? '禁用' : '启用'}用户 ${user.username} 吗？`,
      '确认操作',
      { type: 'warning' }
    )
    await toggleUserStatus(user.id)
    ElMessage.success('操作成功')
    loadUsers(userPage.value)
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const editMovie = (movie) => {
  editingMovie.value = movie
  Object.assign(movieForm, {
    title: movie.title,
    poster: movie.poster || '',
    director: movie.director,
    actors: movie.actors || '',
    genre: movie.genre || '',
    duration: movie.duration,
    releaseDate: movie.releaseDate || '',
    description: movie.description || '',
    status: movie.status
  })
  showMovieModal.value = true
}

const handleSaveMovie = async () => {
  try {
    if (editingMovie.value) {
      await updateMovie(editingMovie.value.id, movieForm)
      ElMessage.success('电影更新成功')
    } else {
      await createMovie(movieForm)
      ElMessage.success('电影添加成功')
    }
    showMovieModal.value = false
    loadMovies(moviePage.value)
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const handleDeleteMovie = async (movieId) => {
  try {
    await ElMessageBox.confirm('确定要删除这部电影吗？', '确认删除', { type: 'warning' })
    await deleteMovie(movieId)
    ElMessage.success('删除成功')
    loadMovies(moviePage.value)
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleToggleMovieStatus = async (movie) => {
  try {
    const newStatus = movie.status === 1 ? 0 : 1
    await updateMovieStatus(movie.id, newStatus)
    ElMessage.success('操作成功')
    loadMovies(moviePage.value)
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleSaveSchedule = async () => {
  try {
    await createSchedule(scheduleForm)
    ElMessage.success('场次添加成功')
    showScheduleModal.value = false
    loadSchedules(schedulePage.value)
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const handleDeleteSchedule = async (scheduleId) => {
  try {
    await ElMessageBox.confirm('确定要删除这个场次吗？', '确认删除', { type: 'warning' })
    await deleteSchedule(scheduleId)
    ElMessage.success('删除成功')
    loadSchedules(schedulePage.value)
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleToggleScheduleStatus = async (schedule) => {
  try {
    const newStatus = schedule.status === 1 ? 0 : 1
    await updateScheduleStatus(schedule.id, newStatus)
    ElMessage.success('操作成功')
    loadSchedules(schedulePage.value)
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

// Helpers
const formatDateTime = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

const getOrderStatusText = (status) => {
  const map = { 0: '待支付', 1: '已支付', 2: '已取消', 3: '已退款' }
  return map[status] || '未知'
}

const getOrderStatusClass = (status) => {
  const map = { 0: 'badge-pending', 1: 'badge-success', 2: 'badge-inactive', 3: 'badge-warning' }
  return map[status] || ''
}

// Format seats for better readability
const formatSeats = (seatsStr) => {
  if (!seatsStr) return '-'
  try {
    const seats = JSON.parse(seatsStr)
    if (Array.isArray(seats)) {
      return seats.map(s => `${s.row}排${s.col}座`).join(', ')
    }
    return seatsStr
  } catch {
    return seatsStr
  }
}

// Watch current tab changes
watch(currentTab, (newTab) => {
  if (newTab === 'dashboard') {
    loadStats()
  } else if (newTab === 'users') {
    loadUsers(1)
  } else if (newTab === 'movies') {
    loadMovies(1)
  } else if (newTab === 'schedules') {
    loadSchedules(1)
  } else if (newTab === 'orders') {
    loadOrders(1)
  }
})

// Initial load
onMounted(() => {
  loadStats()
})
</script>

<style scoped>
.admin-container {
  display: flex;
  min-height: 100vh;
  background: var(--color-bg);
}

/* Sidebar */
.admin-sidebar {
  width: 240px;
  background: var(--color-surface);
  border-right: 3px solid var(--color-border);
  display: flex;
  flex-direction: column;
  position: fixed;
  height: 100vh;
}

.sidebar-header {
  padding: 24px;
  border-bottom: 3px solid var(--color-border);
}

.sidebar-header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 700;
  color: var(--color-text);
  text-transform: uppercase;
  letter-spacing: 2px;
}

.sidebar-nav {
  flex: 1;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  background: transparent;
  border: 2px solid transparent;
  color: var(--color-text-dim);
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  text-align: left;
}

.nav-item:hover {
  border-color: var(--color-border);
  color: var(--color-text);
  transform: translateX(2px);
}

.nav-item.active {
  background: var(--color-accent);
  border-color: var(--color-accent);
  color: #fff;
}

.nav-icon {
  font-size: 18px;
}

.nav-text {
  flex: 1;
}

.sidebar-footer {
  padding: 16px;
  border-top: 3px solid var(--color-border);
}

.back-btn {
  width: 100%;
  padding: 10px;
  background: transparent;
  border: 2px solid var(--color-border);
  color: var(--color-text-dim);
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.back-btn:hover {
  border-color: var(--color-accent);
  color: var(--color-accent);
}

/* Main Content */
.admin-main {
  flex: 1;
  margin-left: 240px;
  padding: 32px;
}

.content-section {
  width: 100%;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.section-title {
  margin: 0 0 24px 0;
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text);
  text-transform: uppercase;
  letter-spacing: 1px;
}

/* Stats Grid */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 20px;
}

.stat-card {
  background: var(--color-surface);
  border: 3px solid var(--color-border);
  padding: 24px;
  display: flex;
  gap: 16px;
  transition: all 0.2s;
}

.stat-card:hover {
  border-color: var(--color-accent);
  transform: translate(-2px, -2px);
  box-shadow: 4px 4px 0 var(--color-accent);
}

.stat-icon {
  font-size: 48px;
  line-height: 1;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 36px;
  font-weight: 700;
  color: var(--color-text);
  line-height: 1;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 13px;
  color: var(--color-text-dim);
  text-transform: uppercase;
  letter-spacing: 1px;
  margin-bottom: 4px;
}

.stat-sub {
  font-size: 12px;
  color: var(--color-accent);
}

/* Table */
.table-container {
  background: var(--color-surface);
  border: 3px solid var(--color-border);
  overflow: hidden;
}

.admin-table {
  width: 100%;
  border-collapse: collapse;
}

.admin-table th,
.admin-table td {
  padding: 12px 16px;
  text-align: left;
  border-bottom: 2px solid var(--color-border);
}

.admin-table th {
  background: var(--color-bg);
  font-size: 12px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 1px;
  color: var(--color-text-dim);
}

.admin-table tr:hover {
  background: var(--color-bg);
}

.admin-table tr:last-child td {
  border-bottom: none;
}

.movie-poster-sm {
  width: 40px;
  height: 60px;
  object-fit: cover;
  border: 2px solid var(--color-border);
}

.seats-cell {
  max-width: 300px;
  font-size: 12px;
  line-height: 1.6;
  word-break: break-word;
}

/* Badges */
.badge {
  display: inline-block;
  padding: 4px 8px;
  font-size: 11px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  border: 2px solid;
}

.badge-admin {
  background: var(--color-accent2);
  border-color: var(--color-accent2);
  color: #fff;
}

.badge-user {
  background: transparent;
  border-color: var(--color-border);
  color: var(--color-text-dim);
}

.badge-active {
  background: #10b981;
  border-color: #10b981;
  color: #fff;
}

.badge-inactive {
  background: transparent;
  border-color: var(--color-border);
  color: var(--color-text-dim);
}

.badge-pending {
  background: #f59e0b;
  border-color: #f59e0b;
  color: #fff;
}

.badge-success {
  background: #10b981;
  border-color: #10b981;
  color: #fff;
}

.badge-warning {
  background: #ef4444;
  border-color: #ef4444;
  color: #fff;
}

/* Buttons */
.action-btn {
  padding: 6px 10px;
  background: transparent;
  border: 2px solid var(--color-border);
  color: var(--color-text);
  font-size: 11px;
  font-weight: 600;
  cursor: pointer;
  margin-right: 6px;
  transition: all 0.2s;
}

.action-btn:hover {
  border-color: var(--color-accent);
  color: var(--color-accent);
  transform: translate(-1px, -1px);
  box-shadow: 2px 2px 0 var(--color-accent);
}

.action-btn.danger:hover {
  border-color: #ef4444;
  color: #ef4444;
  box-shadow: 2px 2px 0 #ef4444;
}

.primary-btn {
  padding: 10px 20px;
  background: var(--color-accent);
  border: 3px solid var(--color-accent);
  color: #fff;
  font-size: 13px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 1px;
  cursor: pointer;
  transition: all 0.2s;
}

.primary-btn:hover {
  background: transparent;
  color: var(--color-accent);
  transform: translate(-2px, -2px);
  box-shadow: 4px 4px 0 var(--color-accent);
}

.cancel-btn {
  padding: 10px 20px;
  background: transparent;
  border: 3px solid var(--color-border);
  color: var(--color-text);
  font-size: 13px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 1px;
  cursor: pointer;
  transition: all 0.2s;
}

.cancel-btn:hover {
  border-color: var(--color-text-dim);
  color: var(--color-text-dim);
}

/* Pagination */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
  padding: 16px;
  border-top: 3px solid var(--color-border);
}

.pagination button {
  padding: 8px 16px;
  background: transparent;
  border: 2px solid var(--color-border);
  color: var(--color-text);
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.pagination button:hover:not(:disabled) {
  border-color: var(--color-accent);
  color: var(--color-accent);
}

.pagination button:disabled {
  opacity: 0.3;
  cursor: not-allowed;
}

.pagination span {
  font-size: 13px;
  font-weight: 600;
  color: var(--color-text-dim);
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
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background: var(--color-surface);
  border: 3px solid var(--color-border);
  padding: 32px;
  width: 90%;
  max-width: 500px;
  max-height: 90vh;
  overflow-y: auto;
}

.modal-content h2 {
  margin: 0 0 24px 0;
  font-size: 20px;
  font-weight: 700;
  color: var(--color-text);
  text-transform: uppercase;
}

.form-group {
  margin-bottom: 16px;
}

.form-group label {
  display: block;
  margin-bottom: 6px;
  font-size: 12px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 1px;
  color: var(--color-text-dim);
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 10px 12px;
  background: var(--color-bg);
  border: 2px solid var(--color-border);
  color: var(--color-text);
  font-size: 14px;
  font-family: inherit;
}

.form-group input:focus,
.form-group textarea:focus {
  outline: none;
  border-color: var(--color-accent);
}

.form-actions {
  display: flex;
  gap: 12px;
  margin-top: 24px;
}

.form-actions button {
  flex: 1;
}

.loading-state {
  text-align: center;
  padding: 48px;
  color: var(--color-text-dim);
  font-size: 14px;
}
</style>
