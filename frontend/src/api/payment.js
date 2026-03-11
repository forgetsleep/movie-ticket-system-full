import request from '@/utils/request'

/**
 * 创建支付订单
 */
export function createPayment(data) {
  return request({
    url: '/payment/create',
    method: 'post',
    data
  })
}

/**
 * 查询支付状态
 */
export function getPaymentStatus(orderNo) {
  return request({
    url: `/payment/status/${orderNo}`,
    method: 'get'
  })
}

/**
 * 取消支付
 */
export function cancelPayment(orderId) {
  return request({
    url: `/payment/cancel/${orderId}`,
    method: 'post'
  })
}

/**
 * 模拟支付成功（测试用）
 */
export function mockPaymentSuccess(orderNo) {
  return request({
    url: `/payment/mock-success/${orderNo}`,
    method: 'post'
  })
}
