import request from '@/utils/request'

export function getMovieList(params) {
  return request({ url: '/movies', method: 'get', params })
}

export function getMovieDetail(id) {
  return request({ url: `/movies/${id}`, method: 'get' })
}

export function getNowShowing(params) {
  return request({ url: '/movies/now-showing', method: 'get', params })
}

export function getComingSoon(params) {
  return request({ url: '/movies/coming-soon', method: 'get', params })
}

export function searchMovies(keyword) {
  return request({ url: '/movies/search', method: 'get', params: { keyword } })
}

export function getSchedulesByMovie(movieId) {
  return request({ url: `/movies/${movieId}/schedules`, method: 'get' })
}
