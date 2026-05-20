import http from './http'

export const InterviewApi = {
  mine: params => http.get('/interviews/mine', { params }),
  myStats: () => http.get('/interviews/mine/stats'),
  publicList: params => http.get('/interviews/public', { params }),
  detail: id => http.get(`/interviews/${id}`),
  create: data => http.post('/interviews', data),
  update: (id, data) => http.put(`/interviews/${id}`, data),
  delete: id => http.delete(`/interviews/${id}`)
}
