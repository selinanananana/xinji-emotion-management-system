import request from '@/utils/request'

// 查询私人陪伴师列表
export function listChat(query) {
  return request({
    url: '/chat/chat/list',
    method: 'get',
    params: query
  })
}

// 查询私人陪伴师详细
export function getChat(memoryId) {
  return request({
    url: '/chat/chat/' + memoryId,
    method: 'get'
  })
}

// 新增私人陪伴师
export function addChat(data) {
  return request({
    url: '/chat/chat',
    method: 'post',
    data: data
  })
}

// 修改私人陪伴师
export function updateChat(data) {
  return request({
    url: '/chat/chat',
    method: 'put',
    data: data
  })
}

// 删除私人陪伴师
export function delChat(memoryId) {
  return request({
    url: '/chat/chat/' + memoryId,
    method: 'delete'
  })
}
export function talk(data) {
  return request({
    url: '/emotion/chat/talk',
    method: 'post',
    data
  })
}
