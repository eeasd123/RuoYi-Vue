import request from '@/utils/request'

// 查询测验成绩统计
export function quizStatistics(quizId) {
  return request({
    url: '/system/statistics/quiz',
    method: 'get',
    params: { quizId }
  })
}
