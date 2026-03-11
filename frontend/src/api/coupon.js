import request from '@/utils/request'

/**
 * 获取用户优惠券列表
 */
export function getUserCoupons() {
  return request({
    url: '/coupons/my',
    method: 'get'
  })
}

/**
 * 获取可用优惠券（根据订单金额）
 */
export function getAvailableCoupons(orderAmount) {
  return request({
    url: '/coupons/available',
    method: 'get',
    params: { orderAmount }
  })
}

/**
 * 领取优惠券
 */
export function claimCoupon(templateId) {
  return request({
    url: `/coupons/claim/${templateId}`,
    method: 'post'
  })
}

/**
 * 获取优惠券模板列表
 */
export function getCouponTemplates() {
  return request({
    url: '/coupons/templates',
    method: 'get'
  })
}
