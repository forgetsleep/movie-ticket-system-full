<template>
  <div class="brutalist-analytics">
    <!-- Header -->
    <div class="analytics-header">
      <div class="header-brand">[ANALYTICS]</div>
      <h1 class="header-title">数据监控面板</h1>
      <div class="header-actions">
        <button
          v-for="period in periods"
          :key="period.value"
          :class="['period-btn', { active: selectedPeriod === period.value }]"
          @click="changePeriod(period.value)"
        >
          {{ period.label }}
        </button>
      </div>
    </div>

    <!-- Loading State -->
    <div v-if="loading" class="loading-state">
      <div class="loading-text">LOADING DATA...</div>
      <div class="loading-bar"></div>
    </div>

    <!-- Error State -->
    <div v-else-if="error" class="error-state">
      <div class="error-box">
        <h2 class="error-title">{{ error }}</h2>
        <button class="btn-brutal" @click="loadData">RETRY →</button>
      </div>
    </div>

    <!-- Dashboard Content -->
    <div v-else class="dashboard-content">
      <!-- Key Metrics -->
      <section class="metrics-grid">
        <div class="metric-card">
          <div class="metric-label">系统健康度</div>
          <div class="metric-value" :class="getHealthClass(dashboard.systemHealthScore)">
            {{ dashboard.systemHealthScore?.toFixed(1) || '0.0' }}
          </div>
          <div class="metric-unit">/ 100</div>
        </div>

        <div class="metric-card">
          <div class="metric-label">活跃用户</div>
          <div class="metric-value">{{ dashboard.userBehaviorStats?.activeUsers || 0 }}</div>
          <div class="metric-unit">/ {{ dashboard.userBehaviorStats?.totalUsers || 0 }} 总用户</div>
        </div>

        <div class="metric-card">
          <div class="metric-label">推荐点击率</div>
          <div class="metric-value metric-accent">
            {{ dashboard.recommendationStats?.clickRate || '0.00' }}%
          </div>
          <div class="metric-unit">周平均</div>
        </div>

        <div class="metric-card">
          <div class="metric-label">推荐转化率</div>
          <div class="metric-value metric-warning">
            {{ dashboard.recommendationStats?.conversionRate || '0.00' }}%
          </div>
          <div class="metric-unit">购买转化</div>
        </div>
      </section>

      <!-- Charts Row 1 -->
      <section class="charts-row">
        <!-- Trend Chart -->
        <div class="chart-card">
          <h3 class="chart-title">/// 推荐趋势（最近7天）</h3>
          <div ref="trendChart" class="chart-container"></div>
        </div>

        <!-- Genre Distribution -->
        <div class="chart-card">
          <h3 class="chart-title">/// 用户类型偏好</h3>
          <div ref="genreChart" class="chart-container"></div>
        </div>
      </section>

      <!-- Charts Row 2 -->
      <section class="charts-row">
        <!-- Genre Rankings -->
        <div class="chart-card chart-card-wide">
          <h3 class="chart-title">/// 类型热度排行</h3>
          <div ref="genreRankChart" class="chart-container"></div>
        </div>
      </section>

      <!-- Suggestions -->
      <section class="suggestions-section">
        <h3 class="section-title">
          <span class="title-bracket">///</span>
          <span class="title-text">优化建议</span>
        </h3>
        <div class="suggestions-list">
          <div
            v-for="(suggestion, index) in dashboard.optimizationSuggestions"
            :key="index"
            class="suggestion-item"
          >
            <span class="suggestion-number">{{ String(index + 1).padStart(2, '0') }}</span>
            <span class="suggestion-text">{{ suggestion }}</span>
          </div>
        </div>
      </section>

      <!-- Detailed Stats -->
      <section class="detailed-stats">
        <h3 class="section-title">
          <span class="title-bracket">///</span>
          <span class="title-text">详细统计</span>
        </h3>

        <div class="stats-grid">
          <div class="stat-box">
            <div class="stat-label">总展示次数</div>
            <div class="stat-value">{{ formatNumber(dashboard.recommendationStats?.totalExposures) }}</div>
          </div>

          <div class="stat-box">
            <div class="stat-label">总点击次数</div>
            <div class="stat-value">{{ formatNumber(dashboard.recommendationStats?.totalClicks) }}</div>
          </div>

          <div class="stat-box">
            <div class="stat-label">总转化次数</div>
            <div class="stat-value">{{ formatNumber(dashboard.recommendationStats?.totalConversions) }}</div>
          </div>

          <div class="stat-box">
            <div class="stat-label">VIP用户占比</div>
            <div class="stat-value">{{ dashboard.userBehaviorStats?.vipUserRatio || '0.00' }}%</div>
          </div>

          <div class="stat-box">
            <div class="stat-label">人均观影数</div>
            <div class="stat-value">{{ dashboard.userBehaviorStats?.avgMoviesPerUser || '0.0' }}</div>
          </div>

          <div class="stat-box">
            <div class="stat-label">人均评论数</div>
            <div class="stat-value">{{ dashboard.userBehaviorStats?.avgReviewsPerUser || '0.0' }}</div>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getAnalyticsDashboard, getAnalyticsDashboardByDays } from '@/api/analytics'
import * as echarts from 'echarts'

const router = useRouter()
const userStore = useUserStore()

// Check admin permission
if (!userStore.isAdmin) {
  router.push('/')
}

const loading = ref(true)
const error = ref('')
const selectedPeriod = ref(7)
const dashboard = ref({
  systemHealthScore: 0,
  userBehaviorStats: {},
  recommendationStats: {},
  weeklyTrend: [],
  genrePreferenceDistribution: {},
  topGenres: [],
  optimizationSuggestions: []
})

const periods = [
  { label: '7天', value: 7 },
  { label: '30天', value: 30 },
  { label: '90天', value: 90 }
]

// Chart refs
const trendChart = ref(null)
const genreChart = ref(null)
const genreRankChart = ref(null)

let trendChartInstance = null
let genreChartInstance = null
let genreRankChartInstance = null

const loadData = async () => {
  loading.value = true
  error.value = ''

  try {
    const res = await getAnalyticsDashboardByDays(selectedPeriod.value)
    dashboard.value = res.data || {}

    await nextTick()
    initCharts()
  } catch (err) {
    console.error('Failed to load analytics data:', err)
    error.value = err.response?.data?.message || err.message || '加载失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

const changePeriod = (period) => {
  selectedPeriod.value = period
  loadData()
}

const getHealthClass = (score) => {
  if (score >= 80) return 'metric-good'
  if (score >= 60) return 'metric-medium'
  return 'metric-poor'
}

const formatNumber = (num) => {
  if (!num) return '0'
  return num.toLocaleString()
}

const initCharts = () => {
  initTrendChart()
  initGenreChart()
  initGenreRankChart()
}

const initTrendChart = () => {
  if (!trendChart.value) return

  trendChartInstance = echarts.init(trendChart.value)

  const dates = dashboard.value.weeklyTrend?.map(t => t.date) || []
  const exposures = dashboard.value.weeklyTrend?.map(t => t.exposures) || []
  const clicks = dashboard.value.weeklyTrend?.map(t => t.clicks) || []
  const conversions = dashboard.value.weeklyTrend?.map(t => t.conversions) || []

  const option = {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    legend: {
      data: ['展示', '点击', '转化'],
      textStyle: { color: '#fff', fontFamily: 'Courier New' }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: dates.map(d => d.toString().substring(5)),
      axisLine: { lineStyle: { color: '#333' } },
      axisLabel: { color: '#888', fontFamily: 'Courier New' }
    },
    yAxis: {
      type: 'value',
      axisLine: { lineStyle: { color: '#333' } },
      axisLabel: { color: '#888', fontFamily: 'Courier New' },
      splitLine: { lineStyle: { color: '#222' } }
    },
    series: [
      {
        name: '展示',
        type: 'bar',
        data: exposures,
        itemStyle: { color: '#00ff88' }
      },
      {
        name: '点击',
        type: 'line',
        data: clicks,
        itemStyle: { color: '#ff0066' },
        lineStyle: { color: '#ff0066', width: 3 }
      },
      {
        name: '转化',
        type: 'line',
        data: conversions,
        itemStyle: { color: '#ffff00' },
        lineStyle: { color: '#ffff00', width: 3 }
      }
    ]
  }

  trendChartInstance.setOption(option)
}

const initGenreChart = () => {
  if (!genreChart.value) return

  genreChartInstance = echarts.init(genreChart.value)

  const data = Object.entries(dashboard.value.genrePreferenceDistribution || {}) || []

  const option = {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left',
      textStyle: { color: '#fff', fontFamily: 'Courier New' }
    },
    series: [
      {
        name: '类型偏好',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#000',
          borderWidth: 3
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 20,
            fontWeight: 'bold',
            fontFamily: 'Arial Black',
            color: '#fff'
          }
        },
        labelLine: {
          show: false
        },
        data: data.map(([name, value]) => ({
          value,
          name,
          itemStyle: {
            color: ['#00ff88', '#ff0066', '#ffff00', '#00ffff', '#ff9900'][data.indexOf([name, value]) % 5]
          }
        }))
      }
    ]
  }

  genreChartInstance.setOption(option)
}

const initGenreRankChart = () => {
  if (!genreRankChart.value) return

  genreRankChartInstance = echarts.init(genreRankChart.value)

  const genres = dashboard.value.topGenres || []
  const genreNames = genres.map(g => g.genre)
  const orderCounts = genres.map(g => g.orderCount || 0)
  const avgRatings = genres.map(g => g.avgRating || 0)

  const option = {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: genreNames,
      axisLine: { lineStyle: { color: '#333' } },
      axisLabel: {
        color: '#fff',
        fontFamily: 'Arial Black',
        fontSize: 12
      }
    },
    yAxis: [
      {
        type: 'value',
        name: '订单数',
        position: 'left',
        axisLine: { lineStyle: { color: '#333' } },
        axisLabel: { color: '#888', fontFamily: 'Courier New' },
        splitLine: { lineStyle: { color: '#222' } }
      },
      {
        type: 'value',
        name: '平均评分',
        position: 'right',
        max: 10,
        axisLine: { lineStyle: { color: '#333' } },
        axisLabel: { color: '#888', fontFamily: 'Courier New' },
        splitLine: { show: false }
      }
    ],
    series: [
      {
        name: '订单数',
        type: 'bar',
        data: orderCounts,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#00ff88' },
            { offset: 1, color: '#00cc66' }
          ])
        }
      },
      {
        name: '平均评分',
        type: 'line',
        yAxisIndex: 1,
        data: avgRatings,
        itemStyle: { color: '#ffff00' },
        lineStyle: { color: '#ffff00', width: 3 }
      }
    ]
  }

  genreRankChartInstance.setOption(option)
}

onMounted(() => {
  loadData()

  // Resize charts on window resize
  window.addEventListener('resize', () => {
    trendChartInstance?.resize()
    genreChartInstance?.resize()
    genreRankChartInstance?.resize()
  })
})
</script>

<style scoped>
/* BRUTALIST ANALYTICS DESIGN */
:root {
  --color-bg: #050505;
  --color-surface: #0a0a0a;
  --color-border: #333;
  --color-accent: #00ff88;
  --color-accent2: #ff0066;
  --color-accent3: #ffff00;
  --color-text: #fff;
  --color-text-dim: #888;
  --font-display: 'Arial Black', 'Impact', sans-serif;
  --font-mono: 'Courier New', monospace;
}

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.brutalist-analytics {
  min-height: 100vh;
  background: var(--color-bg);
  color: var(--color-text);
  font-family: -apple-system, BlinkMacSystemFont, sans-serif;
}

/* HEADER */
.analytics-header {
  border-bottom: 4px solid var(--color-border);
  padding: 30px;
  background: var(--color-surface);
}

.header-brand {
  font-family: var(--font-display);
  font-size: 14px;
  color: var(--color-accent);
  letter-spacing: 2px;
  margin-bottom: 10px;
}

.header-title {
  font-family: var(--font-display);
  font-size: 48px;
  letter-spacing: 4px;
  font-weight: 900;
  margin-bottom: 20px;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.period-btn {
  font-family: var(--font-mono);
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 2px;
  padding: 10px 20px;
  background: transparent;
  color: var(--color-text-dim);
  border: 3px solid var(--color-border);
  cursor: pointer;
  transition: all 0.1s;
}

.period-btn:hover {
  background: var(--color-text);
  color: var(--color-bg);
  transform: translate(-2px, -2px);
  box-shadow: 4px 4px 0 var(--color-accent);
}

.period-btn.active {
  background: var(--color-accent);
  color: #000;
  border-color: var(--color-accent);
}

/* LOADING STATE */
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 80vh;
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

/* ERROR STATE */
.error-state {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 80vh;
  padding: 40px;
}

.error-box {
  border: 4px solid var(--color-accent2);
  padding: 40px 60px;
  background: var(--color-surface);
  box-shadow: 8px 8px 0 var(--color-accent);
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
  box-shadow: 6px 6px 0 var(--color-accent2);
  transition: all 0.1s;
}

.btn-brutal:hover {
  transform: translate(-2px, -2px);
  box-shadow: 8px 8px 0 var(--color-accent2);
}

/* DASHBOARD CONTENT */
.dashboard-content {
  padding: 40px 30px;
}

/* METRICS GRID */
.metrics-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 40px;
}

.metric-card {
  border: 3px solid var(--color-border);
  padding: 25px;
  background: var(--color-surface);
  text-align: center;
}

.metric-label {
  font-family: var(--font-mono);
  font-size: 11px;
  letter-spacing: 2px;
  color: var(--color-text-dim);
  margin-bottom: 15px;
  text-transform: uppercase;
}

.metric-value {
  font-family: var(--font-display);
  font-size: 48px;
  font-weight: 900;
  letter-spacing: -2px;
  margin-bottom: 5px;
}

.metric-value.metric-good {
  color: var(--color-accent);
}

.metric-value.metric-accent {
  color: var(--color-accent2);
}

.metric-value.metric-warning {
  color: var(--color-accent3);
}

.metric-value.metric-poor {
  color: #ff4444;
}

.metric-unit {
  font-family: var(--font-mono);
  font-size: 10px;
  color: var(--color-text-dim);
  letter-spacing: 1px;
}

/* CHARTS ROW */
.charts-row {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(500px, 1fr));
  gap: 20px;
  margin-bottom: 40px;
}

.chart-card {
  border: 3px solid var(--color-border);
  background: var(--color-surface);
  padding: 25px;
}

.chart-card-wide {
  grid-column: 1 / -1;
}

.chart-title {
  font-family: var(--font-mono);
  font-size: 14px;
  font-weight: 700;
  letter-spacing: 2px;
  margin-bottom: 20px;
}

.chart-container {
  width: 100%;
  height: 350px;
}

/* SUGGESTIONS */
.suggestions-section {
  margin-bottom: 40px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 20px;
}

.title-bracket {
  font-family: var(--font-display);
  font-size: 36px;
  color: var(--color-accent);
  font-weight: 900;
}

.title-text {
  font-family: var(--font-display);
  font-size: 36px;
  font-weight: 900;
  letter-spacing: 4px;
}

.suggestions-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.suggestion-item {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px;
  border: 3px solid var(--color-border);
  background: var(--color-surface);
  transition: all 0.2s;
}

.suggestion-item:hover {
  border-color: var(--color-accent);
  transform: translateX(5px);
}

.suggestion-number {
  font-family: var(--font-display);
  font-size: 24px;
  color: var(--color-accent2);
  min-width: 50px;
}

.suggestion-text {
  flex: 1;
  font-family: var(--font-mono);
  font-size: 13px;
  line-height: 1.6;
  color: var(--color-text-dim);
}

/* DETAILED STATS */
.detailed-stats {
  margin-bottom: 40px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 15px;
}

.stat-box {
  border: 2px solid var(--color-border);
  padding: 20px;
  background: var(--color-surface);
  text-align: center;
}

.stat-label {
  font-family: var(--font-mono);
  font-size: 10px;
  letter-spacing: 2px;
  color: var(--color-text-dim);
  margin-bottom: 10px;
  text-transform: uppercase;
}

.stat-value {
  font-family: var(--font-display);
  font-size: 28px;
  font-weight: 900;
  color: var(--color-text);
}

/* RESPONSIVE */
@media (max-width: 768px) {
  .analytics-header {
    padding: 20px;
  }

  .header-title {
    font-size: 32px;
  }

  .metrics-grid {
    grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
    gap: 15px;
  }

  .metric-value {
    font-size: 32px;
  }

  .charts-row {
    grid-template-columns: 1fr;
    gap: 15px;
  }

  .chart-container {
    height: 250px;
  }

  .stats-grid {
    grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
    gap: 10px;
  }
}
</style>
