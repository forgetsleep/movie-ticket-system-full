import request from '@/utils/request'

/**
 * 获取个性化推荐电影
 * @param {Object} params - { limit: number, refresh: boolean }
 */
export function getRecommendedMovies(params) {
  return request({ url: '/recommend/movies', method: 'get', params })
}

/**
 * 刷新个性化推荐
 * @param {Object} params - { limit: number }
 */
export function refreshRecommendedMovies(params) {
  return request({
    url: '/recommend/movies',
    method: 'get',
    params: { ...params, refresh: true }
  })
}

/**
 * 获取相似电影推荐
 * @param {Number} movieId - 电影ID
 * @param {Object} params - { limit: number }
 */
export function getSimilarMovies(movieId, params) {
  return request({ url: `/recommend/similar/${movieId}`, method: 'get', params })
}

/**
 * 获取热门电影排行
 * @param {Object} params - { period: 'daily' | 'weekly' | 'monthly', limit: number }
 */
export function getHotMovies(params) {
  return request({ url: '/recommend/hot', method: 'get', params })
}

/**
 * 切换收藏状态
 * @param {Number} movieId - 电影ID
 */
export function toggleFavorite(movieId) {
  return request({ url: `/recommend/favorite/${movieId}`, method: 'post' })
}

/**
 * 获取用户收藏列表
 */
export function getUserFavorites() {
  return request({ url: '/recommend/favorites', method: 'get' })
}
