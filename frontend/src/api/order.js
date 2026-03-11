import request from '@/utils/request'

/**
 * 创建订单
 */
export function createOrder(data) {
  return request({
    url: '/orders',
    method: 'post',
    data
  })
}

/**
 * 获取订单详情
 */
export function getOrderDetail(orderId) {
  return request({
    url: `/orders/${orderId}`,
    method: 'get'
  })
}

/**
 * 获取用户订单列表
 */
export function getUserOrders(params) {
  return request({
    url: '/orders/my',
    method: 'get',
    params
  })
}

/**
 * 取消订单
 */
export function cancelOrder(orderId) {
  return request({
    url: `/orders/${orderId}/cancel`,
    method: 'post'
  })
}

/**
 * 获取订单支付状态
 */
export function getOrderStatus(orderNo) {
  return request({
    url: `/orders/status/${orderNo}`,
    method: 'get'
  })
}
