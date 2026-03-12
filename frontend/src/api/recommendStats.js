import request from '@/utils/request'

/**
 * 推荐统计API
 */

/**
 * 记录推荐点击
 * @param {Object} data - { movieId, recommendationType, position, sourcePage, exposureId }
 */
export function recordRecommendationClick(data) {
  return request({
    url: '/recommend/stats/click',
    method: 'post',
    params: data
  })
}

/**
 * 获取整体推荐统计（管理员）
 */
export function getOverallStatistics() {
  return request({
    url: '/recommend/stats/overall',
    method: 'get'
  })
}

/**
 * 获取按类型统计的推荐数据（管理员）
 * @param {String} type - 推荐类型: personalized, similar, hot
 */
export function getStatisticsByType(type) {
  return request({
    url: `/recommend/stats/type/${type}`,
    method: 'get'
  })
}
