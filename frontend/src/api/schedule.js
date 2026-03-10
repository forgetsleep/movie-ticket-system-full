import request from '@/utils/request'

export function getScheduleByMovie(movieId, params) {
  return request({ url: `/schedules/movie/${movieId}`, method: 'get', params })
}

export function getScheduleByCinema(cinemaId, params) {
  return request({ url: `/schedules/cinema/${cinemaId}`, method: 'get', params })
}

export function getScheduleDetail(id) {
  return request({ url: `/schedules/${id}`, method: 'get' })
}

export function getScheduleSeats(id) {
  return request({ url: `/schedules/${id}/seats`, method: 'get' })
}
