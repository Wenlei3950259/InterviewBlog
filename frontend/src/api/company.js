import http from './http'

export const CompanyApi = {
  list: params => http.get('/companies', { params }),
  detail: id => http.get(`/companies/${id}`),
  create: data => http.post('/companies', data),
  delete: id => http.delete(`/companies/${id}`),
  sync: id => http.post(`/companies/${id}/sync`)
}
