import request from '@/utils/request'

export function getMovieReviews(movieId, params) {
  return request({ url: `/reviews/movie/${movieId}`, method: 'get', params })
}

export function getUserReviews(params) {
  return request({ url: '/reviews/my', method: 'get', params })
}

export function createReview(data) {
  return request({ url: '/reviews', method: 'post', data })
}

export function deleteReview(id) {
  return request({ url: `/reviews/${id}`, method: 'delete' })
}

export function toggleLikeReview(id) {
  return request({ url: `/reviews/${id}/like`, method: 'post' })
}
