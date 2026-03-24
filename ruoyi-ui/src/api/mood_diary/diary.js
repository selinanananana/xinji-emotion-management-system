import request from '@/utils/request'
// 查询标签使用频率
export function tagCount() {
  return request({
    url: '/mood_diary/diary/countTags',
    method: 'get'
  })
}

// 查询新增日记列表
export function listDiary(query) {
  return request({
    url: '/mood_diary/diary/list',
    method: 'get',
    params: query,
    timeout: 30000 // 超时 30 秒
  })
}

// 查询新增日记详细
export function getDiary(id) {
  return request({
    url: '/mood_diary/diary/' + id,
    method: 'get',
    timeout: 30000
  })
}

// 新增新增日记
export function addDiary(data) {
  return request({
    url: '/mood_diary/diary',
    method: 'post',
    data: data,
    timeout: 30000
  })
}

// 修改新增日记
export function updateDiary(data) {
  return request({
    url: '/mood_diary/diary',
    method: 'put',
    data: data,
    timeout: 30000
  })
}

// 删除新增日记
export function delDiary(id) {
  return request({
    url: '/mood_diary/diary/' + id,
    method: 'delete',
    timeout: 30000
  })
}
