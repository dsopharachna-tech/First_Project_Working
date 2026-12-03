import apiClient from './client'

export const leaveRequestsApi = {
  // Sample 1 of 5: GET list (with optional status filter & pagination)
  getAll({ status, page = 0, size = 10 } = {}) {
    return apiClient.get('/leave-requests', {
      params: {
        ...(status ? { status } : {}),
        page,
        size
      }
    })
  }

  // TODO (2 of 5): getById(id) -> GET /leave-requests/{id}

  // TODO (3 of 5): create(payload) -> POST /leave-requests

  // TODO (4 of 5): approve(id) -> PATCH /leave-requests/{id}/approve

  // TODO (5 of 5): reject(id) -> PATCH /leave-requests/{id}/reject
}
