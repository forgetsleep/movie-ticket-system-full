import request from '@/utils/request'

/**
 * 获取用户会员信息
 */
export function getVipInfo() {
  return request({
    url: '/vip/info',
    method: 'get'
  })
}

/**
 * 升级会员等级
 */
export function upgradeVip(level) {
  return request({
    url: '/vip/upgrade',
    method: 'post',
    params: { level }
  })
}
