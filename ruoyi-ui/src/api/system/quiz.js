import request from '@/utils/request'

// 查询测验列表
export function listQuiz(query) {
  return request({
    url: '/system/quiz/list',
    method: 'get',
    params: query
  })
}
// 查询测验详细
export function getQuiz(quizId) {
  return request({
    url: '/system/quiz/' + quizId,
    method: 'get'
  })
}
// 新增测验
export function addQuiz(data) {
  return request({
    url: '/system/quiz',
    method: 'post',
    data: data
  })
}
// 修改测验
export function updateQuiz(data) {
  return request({
    url: '/system/quiz',
    method: 'put',
    data: data
  })
}
// 删除测验
export function delQuiz(quizId) {
  return request({
    url: '/system/quiz/' + quizId,
    method: 'delete'
  })
}
// 随机组卷
export function generateQuiz(data) {
  return request({
    url: '/system/quiz/generate',
    method: 'post',
    data: data
  })
}
