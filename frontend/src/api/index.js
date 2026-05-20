import http from './http'

export const PostApi = {
  list: params => http.get('/posts', { params }),
  detail: id => http.get(`/posts/${id}`),
  like: id => http.post(`/posts/${id}/like`),
  hot: () => http.get('/posts/hot'),
  archive: () => http.get('/posts/archive'),
  create: data => http.post('/posts', data),
  update: (id, data) => http.put(`/posts/${id}`, data),
  delete: id => http.delete(`/posts/${id}`)
}

export const CategoryApi = {
  list: () => http.get('/categories'),
  create: data => http.post('/categories', data),
  delete: id => http.delete(`/categories/${id}`)
}

export const TagApi = {
  list: () => http.get('/tags'),
  create: data => http.post('/tags', data),
  delete: id => http.delete(`/tags/${id}`)
}

export const CommentApi = {
  listByPost: postId => http.get(`/comments/post/${postId}`),
  create: (postId, data) => http.post(`/comments/post/${postId}`, data)
}

export const AuthApi = {
  login: data => http.post('/auth/login', data),
  register: data => http.post('/auth/register', data)
}

export const StatsApi = {
  get: () => http.get('/stats')
}
