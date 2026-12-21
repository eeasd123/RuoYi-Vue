import request from '@/utils/request'

// 查询答题记录列表
export function listRecord(query) {
  return request({
    url: '/system/record/list',
    method: 'get',
    params: query
  })
}
// 查询我的答题记录
export function listMyRecord() {
  return request({
    url: '/system/record/my',
    method: 'get'
  })
}
// 查询答题记录详细
export function getRecord(recordId) {
  return request({
    url: '/system/record/' + recordId,
    method: 'get'
  })
}
// 开始答题
export function startAnswer(quizId) {
  return request({
    url: '/system/record/start/' + quizId,
    method: 'post'
  })
}
// 查询测验题目
export function getQuizQuestions(quizId) {
  return request({
    url: '/system/record/quiz/' + quizId,
    method: 'get'
  })
}
// 提交答卷
export function submitAnswer(data) {
  return request({
    url: '/system/record/submit',
    method: 'post',
    data: data
  })
}
// 查询答卷详情
export function getRecordDetail(recordId) {
  return request({
    url: '/system/record/detail/' + recordId,
    method: 'get'
  })
}
// 删除答题记录
export function delRecord(recordId) {
  return request({
    url: '/system/record/' + recordId,
    method: 'delete'
  })
}
