import request from '@/utils/request'

export function getRecommendedMovies(params) {
  return request({ url: '/recommend/movies', method: 'get', params })
}

export function toggleFavorite(movieId) {
  return request({ url: `/recommend/favorite/${movieId}`, method: 'post' })
}

export function getUserFavorites() {
  return request({ url: '/recommend/favorites', method: 'get' })
}
