import request from '@/utils/request'

/**
 * 管理员数据分析API
 */

/**
 * 获取数据分析面板
 */
export function getAnalyticsDashboard() {
  return request({
    url: '/admin/analytics/dashboard',
    method: 'get'
  })
}

/**
 * 获取指定时间范围的数据分析
 * @param {Number} days - 时间范围（1-90天）
 */
export function getAnalyticsDashboardByDays(days) {
  return request({
    url: `/admin/analytics/dashboard/${days}`,
    method: 'get'
  })
}
