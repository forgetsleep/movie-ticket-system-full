import request from '@/utils/request'

/**
 * Request refund
 */
export function requestRefund(data) {
  return request({
    url: '/orders/refund',
    method: 'post',
    data
  })
}
