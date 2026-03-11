import request from '@/utils/request'

/**
 * 获取所有影院
 */
export function getAllCinemas() {
  return request({
    url: '/cinemas',
    method: 'get'
  })
}

/**
 * 根据ID获取影院详情
 */
export function getCinemaById(id) {
  return request({
    url: `/cinemas/${id}`,
    method: 'get'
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
