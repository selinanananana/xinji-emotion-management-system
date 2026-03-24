import request from '@/utils/request'

// 查询压力自测列表
export function listSurvey(query) {
  return request({
    url: '/stress_survey/survey/list',
    method: 'get',
    params: query
  })
}

// 查询压力自测详细
export function getSurvey(id) {
  return request({
    url: '/stress_survey/survey/' + id,
    method: 'get'
  })
}

// 新增压力自测
export function addSurvey(data) {
  return request({
    url: '/stress_survey/survey',
    method: 'post',
    data: data
  })
}

// 修改压力自测
export function updateSurvey(data) {
  return request({
    url: '/stress_survey/survey',
    method: 'put',
    data: data
  })
}

// 删除压力自测
export function delSurvey(id) {
  return request({
    url: '/stress_survey/survey/' + id,
    method: 'delete'
  })
}
// 查询压力趋势
export function getTrend(query) {
  return request({
    url: '/stress_survey/survey/trend',
    method: 'get',
    params: query
  })
}
