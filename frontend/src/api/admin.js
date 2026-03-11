import request from '@/utils/request'

/**
 * Admin API
 */

// Statistics
export function getStats() {
  return request({ url: '/admin/stats', method: 'get' })
}

// User Management
export function getUsers(params) {
  return request({ url: '/admin/users', method: 'get', params })
}

export function toggleUserStatus(userId) {
  return request({ url: `/admin/users/${userId}/status`, method: 'put' })
}

// Movie Management
export function getAdminMovies(params) {
  return request({ url: '/admin/movies', method: 'get', params })
}

export function createMovie(data) {
  return request({ url: '/admin/movies', method: 'post', data })
}

export function updateMovie(movieId, data) {
  return request({ url: `/admin/movies/${movieId}`, method: 'put', data })
}

export function deleteMovie(movieId) {
  return request({ url: `/admin/movies/${movieId}`, method: 'delete' })
}

export function updateMovieStatus(movieId, status) {
  return request({ url: `/admin/movies/${movieId}/status`, method: 'put', params: { status } })
}

// Schedule Management
export function getAdminSchedules(params) {
  return request({ url: '/admin/schedules', method: 'get', params })
}

export function createSchedule(data) {
  return request({ url: '/admin/schedules', method: 'post', data })
}

export function deleteSchedule(scheduleId) {
  return request({ url: `/admin/schedules/${scheduleId}`, method: 'delete' })
}

export function updateScheduleStatus(scheduleId, status) {
  return request({ url: `/admin/schedules/${scheduleId}/status`, method: 'put', params: { status } })
}

// Review Management
export function deleteReview(reviewId) {
  return request({ url: `/admin/reviews/${reviewId}`, method: 'delete' })
}

export function updateReviewStatus(reviewId, status) {
  return request({ url: `/admin/reviews/${reviewId}/status`, method: 'put', params: { status } })
}

// Order Management
export function getAdminOrders(params) {
  return request({ url: '/admin/orders', method: 'get', params })
}
