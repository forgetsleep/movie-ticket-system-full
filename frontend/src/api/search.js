import request from '@/utils/request'

/**
 * 搜索电影
 */
export function searchMovies(keyword) {
  return request({
    url: '/movies/search',
    method: 'get',
    params: { keyword }
  })
}

/**
 * 搜索影院
 */
export function searchCinemas(keyword) {
  return request({
    url: '/cinemas/search',
    method: 'get',
    params: { keyword }
  })
}

/**
 * 综合搜索（同时搜索电影和影院）
 */
export function searchAll(keyword) {
  return Promise.all([
    searchMovies(keyword),
    searchCinemas(keyword)
  ])
}
