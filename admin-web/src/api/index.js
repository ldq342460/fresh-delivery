import request from './request'

export const authAPI = {
  login: data => request.post('/auth/login', data),
}

export const dashboardAPI = {
  stats: () => request.get('/admin/dashboard'),
}

export const userAPI = {
  list: params => request.get('/admin/users', { params }),
  update: (id, data) => request.put(`/admin/users/${id}/status`, data),
  disable: id => request.put(`/admin/users/${id}/status`, { status: 0 }),
  enable: id => request.put(`/admin/users/${id}/status`, { status: 1 }),
  delete: id => request.delete(`/admin/users/${id}`),
}

export const merchantAPI = {
  list: params => request.get('/admin/merchants', { params }),
  approve: id => request.put(`/admin/merchants/${id}/status`, { status: 1 }),
  reject: id => request.put(`/admin/merchants/${id}/status`, { status: 2 }),
  disable: id => request.put(`/admin/merchants/${id}/status`, { status: 3 }),
  enable: id => request.put(`/admin/merchants/${id}/status`, { status: 1 }),
  add: data => request.post('/admin/merchants', data),
  delete: id => request.delete(`/admin/merchants/${id}`),
}

export const riderAPI = {
  list: params => request.get('/admin/riders', { params }),
  approve: id => request.put(`/admin/riders/${id}/status`, { status: 1 }),
  disable: id => request.put(`/admin/riders/${id}/status`, { status: 0 }),
  enable: id => request.put(`/admin/riders/${id}/status`, { status: 1 }),
  add: data => request.post('/admin/riders', data),
  delete: id => request.delete(`/admin/riders/${id}`),
}

export const userAPI_extra = {
  disable: id => request.put(`/admin/users/${id}/status`, { status: 0 }),
  enable: id => request.put(`/admin/users/${id}/status`, { status: 1 }),
}

export const orderAPI = {
  list: params => request.get('/admin/orders', { params }),
  detail: id => request.get(`/admin/orders/${id}`),
  cancel: (id, reason) => request.put(`/admin/orders/${id}/cancel`, { reason }),
}

export const productAPI = {
  list: params => request.get('/admin/products', { params }),
  delete: id => request.delete(`/admin/products/${id}`),
  toggleStatus: (id, status) => request.put(`/admin/products/${id}/status`, { status }),
  inventoryLogs: id => request.get(`/admin/products/${id}/inventory-logs`),
}

export const systemAPI = {
  configs: () => request.get('/admin/config'),
  updateConfig: (key, value) => request.put(`/admin/config/${key}`, { configValue: value }),
  backupList: () => request.get('/admin/backup/list'),
  backup: () => request.post('/admin/backup'),
  restore: filename => request.post('/admin/backup/restore', { filename }),
  logs: params => request.get('/admin/logs', { params }),
  apiStats: () => request.get('/admin/api-stats'),
}
