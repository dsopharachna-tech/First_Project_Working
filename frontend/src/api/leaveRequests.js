import apiClient from './client'

export const leaveRequestsApi = {
  // GET list (with optional status filter & pagination)
  getAll({ status, employeeName, page = 0, size = 10 } = {}) {
    return apiClient.get('/leave-requests', {
      params: {
        ...(status ? { status } : {}),
        ...(employeeName ? { employeeName } : {}),
        page,
        size
      }
    })
  },

  // GET /leave-requests/{id}
  getById(id) {
    return apiClient.get(`/leave-requests/${id}`)
  },

  // POST /leave-requests
  create(payload) {
    return apiClient.post('/leave-requests', payload)
  },

  // PATCH /leave-requests/{id}/approve
  approve(id) {
    return apiClient.patch(`/leave-requests/${id}/approve`)
  },

  // PATCH /leave-requests/{id}/reject
  reject(id) {
    return apiClient.patch(`/leave-requests/${id}/reject`)
  }
}
