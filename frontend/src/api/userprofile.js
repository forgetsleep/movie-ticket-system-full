import request from '@/utils/request'

/**
 * User Profile API
 * 用户个人资料API
 */

/**
 * 获取用户个人资料统计
 */
export function getUserProfile() {
  return request({
    url: '/user/profile',
    method: 'get'
  })
}

/**
 * 获取用户观影历史
 * @param {Number} page - 页码（从1开始）
 * @param {Number} pageSize - 每页大小
 */
export function getViewingHistory(page = 1, pageSize = 10) {
  return request({
    url: '/user/profile/history',
    method: 'get',
    params: { page, pageSize }
  })
}

/**
 * 获取用户观影历史总数
 */
export function getViewingHistoryCount() {
  return request({
    url: '/user/profile/history/count',
    method: 'get'
  })
}

/**
 * 获取用户类型偏好分布
 */
export function getGenrePreference() {
  return request({
    url: '/user/profile/genre-preference',
    method: 'get'
  })
}

/**
 * 获取用户月度观影趋势
 * @param {Number} months - 月数（最多12个月）
 */
export function getMonthlyViewingTrend(months = 6) {
  return request({
    url: '/user/profile/monthly-trend',
    method: 'get',
    params: { months }
  })
}

/**
 * 获取用户观影统计数据
 */
export function getViewingStats() {
  return request({
    url: '/user/profile/stats',
    method: 'get'
  })
}

/**
 * 获取用户偏好设置
 */
export function getUserPreference() {
  return request({
    url: '/user/profile/preference',
    method: 'get'
  })
}

/**
 * 更新用户偏好设置
 * @param {Object} data - 偏好设置数据
 */
export function updateUserPreference(data) {
  return request({
    url: '/user/profile/preference',
    method: 'put',
    data
  })
}
