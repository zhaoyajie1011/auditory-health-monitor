import request from '@/utils/request'

export function listHearingTest(query) {
  return request({ url: '/auditory/hearingtest/list', method: 'get', params: query })
}
export function getHearingTest(testId) {
  return request({ url: '/auditory/hearingtest/' + testId, method: 'get' })
}
export function getHearingTestByPatient(patientId) {
  return request({ url: '/auditory/hearingtest/byPatient/' + patientId, method: 'get' })
}
export function addHearingTest(data) {
  return request({ url: '/auditory/hearingtest', method: 'post', data: data })
}
export function updateHearingTest(data) {
  return request({ url: '/auditory/hearingtest', method: 'put', data: data })
}
export function delHearingTest(testId) {
  return request({ url: '/auditory/hearingtest/' + testId, method: 'delete' })
}
export function exportHearingTest(query) {
  return request({ url: '/auditory/hearingtest/export', method: 'post', params: query })
}

