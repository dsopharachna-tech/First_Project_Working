import { defineStore } from 'pinia'
import { ref } from 'vue'
import { leaveRequestsApi } from '../api/leaveRequests'

export const useLeaveRequestStore = defineStore('leaveRequests', () => {
  const requests = ref([])
  const selectedRequest = ref(null)
  const loading = ref(false)
  const error = ref(null)

  // Sample 1 of 5: Fetch paginated/filtered list
  async function fetchRequests(params = {}) {
    loading.value = true
    error.value = null
    try {
      const { data } = await leaveRequestsApi.getAll(params)
      requests.value = data.content ?? data
    } catch (err) {
      error.value = err.response?.data?.message || 'Failed to load leave requests'
    } finally {
      loading.value = false
    }
  }

  // TODO (2 of 5): fetchRequestById(id)

  // TODO (3 of 5): createRequest(payload)

  // TODO (4 of 5): approveRequest(id)

  // TODO (5 of 5): rejectRequest(id)

  return {
    requests,
    selectedRequest,
    loading,
    error,
    fetchRequests
  }
})
