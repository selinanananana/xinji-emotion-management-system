import request from '@/utils/request'

// 查询我的标签列表
export function listTag(query) {
  return request({
    url: '/tag/tag/list',
    method: 'get',
    params: query
  })
}

// 查询我的标签详细
export function getTag(tagId) {
  return request({
    url: '/tag/tag/' + tagId,
    method: 'get'
  })
}

// 新增我的标签
export function addTag(data) {
  return request({
    url: '/tag/tag',
    method: 'post',
    data: data
  })
}

// 修改我的标签
export function updateTag(data) {
  return request({
    url: '/tag/tag',
    method: 'put',
    data: data
  })
}

// 删除我的标签
export function delTag(tagId) {
  return request({
    url: '/tag/tag/' + tagId,
    method: 'delete'
  })
}
