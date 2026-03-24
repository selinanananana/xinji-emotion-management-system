import request from '@/utils/request'

// 查询情绪知识列表
export function listKnowledge(query) {
  return request({
    url: '/knowledge/knowledge/list',
    method: 'get',
    params: query
  })
}

// 查询情绪知识详细
export function getKnowledge(id) {
  return request({
    url: '/knowledge/knowledge/' + id,
    method: 'get'
  })
}

// 新增情绪知识
export function addKnowledge(data) {
  return request({
    url: '/knowledge/knowledge',
    method: 'post',
    data: data
  })
}

// 修改情绪知识
export function updateKnowledge(data) {
  return request({
    url: '/knowledge/knowledge',
    method: 'put',
    data: data
  })
}

// 删除情绪知识
export function delKnowledge(id) {
  return request({
    url: '/knowledge/knowledge/' + id,
    method: 'delete'
  })
}
