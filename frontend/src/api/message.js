import request from '@/utils/request'

/**
 * 获取用户消息列表
 */
export function getMessages(params) {
  return request({
    url: '/messages',
    method: 'get',
    params
  })
}

/**
 * 获取消息统计
 */
export function getMessageStatistics() {
  return request({
    url: '/messages/statistics',
    method: 'get'
  })
}

/**
 * 获取未读消息数量
 */
export function getUnreadCount() {
  return request({
    url: '/messages/unread-count',
    method: 'get'
  })
}

/**
 * 标记消息为已读
 */
export function markMessageAsRead(messageId) {
  return request({
    url: `/messages/${messageId}/read`,
    method: 'put'
  })
}

/**
 * 标记所有消息为已读
 */
export function markAllAsRead() {
  return request({
    url: '/messages/read-all',
    method: 'put'
  })
}

/**
 * 删除消息
 */
export function deleteMessage(messageId) {
  return request({
    url: `/messages/${messageId}`,
    method: 'delete'
  })
}

/**
 * 发送系统通知 (管理员)
 */
export function sendSystemNotification(data) {
  return request({
    url: '/messages/admin/send',
    method: 'post',
    data
  })
}
