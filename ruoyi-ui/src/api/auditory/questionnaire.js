import request from '@/utils/request'

export function listQuestionnaire(query) {
  return request({ url: '/auditory/questionnaire/list', method: 'get', params: query })
}
export function getQuestionnaire(qId) {
  return request({ url: '/auditory/questionnaire/' + qId, method: 'get' })
}
export function getQuestionnaireByPatient(patientId) {
  return request({ url: '/auditory/questionnaire/byPatient/' + patientId, method: 'get' })
}
export function addQuestionnaire(data) {
  return request({ url: '/auditory/questionnaire', method: 'post', data: data })
}
export function updateQuestionnaire(data) {
  return request({ url: '/auditory/questionnaire', method: 'put', data: data })
}
export function delQuestionnaire(qId) {
  return request({ url: '/auditory/questionnaire/' + qId, method: 'delete' })
}

