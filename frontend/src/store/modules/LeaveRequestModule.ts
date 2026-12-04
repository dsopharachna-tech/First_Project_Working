import { defineStore } from "pinia";
import { ref } from "vue";
import type {
  CreateLeaveRequestPayload,
  LeaveRequest,
  LeaveStatus,
  ListLeaveRequestsParams,
} from "../../shared/type/leave-request";
import {
  approveLeaveRequest,
  createLeaveRequest,
  getLeaveRequest,
  getLeaveRequests,
  rejectLeaveRequest,
  toApiError,
} from "../../shared/services/leave-request.service";

export interface NormalizedError extends Error {
  fieldErrors: Record<string, string>;
  status?: number;
}

function normalizeError(error: unknown): NormalizedError {
  const api = toApiError(error);
  const normalized = new Error(api.message) as NormalizedError;
  normalized.fieldErrors = api.fieldErrors;
  normalized.status = api.status;
  return normalized;
}

export const useLeaveRequestStore = defineStore("leaveRequests", () => {
  const requests = ref<LeaveRequest[]>([]);
  const selectedRequest = ref<LeaveRequest | null>(null);
  const loading = ref(false);
  const error = ref<string | null>(null);
  const fieldErrors = ref<Record<string, string>>({});
  const page = ref(0);
  const totalElements = ref(0);
  const totalPages = ref(0);

  function replaceRequest(updated: LeaveRequest) {
    const index = requests.value.findIndex((item) => item.id === updated.id);
    if (index !== -1) {
      requests.value[index] = updated;
    }
    if (selectedRequest.value?.id === updated.id) {
      selectedRequest.value = updated;
    }
  }

  async function fetchRequests(params: ListLeaveRequestsParams = {}) {
    loading.value = true;
    error.value = null;
    try {
      const result = await getLeaveRequests(params);
      requests.value = result.items;
      page.value = result.page;
      totalElements.value = result.totalElements;
      totalPages.value = result.totalPages;
      return result;
    } catch (err) {
      const normalized = normalizeError(err);
      error.value = normalized.message;
      throw normalized;
    } finally {
      loading.value = false;
    }
  }

  async function fetchRequestById(id: number) {
    loading.value = true;
    error.value = null;
    selectedRequest.value = null;
    try {
      selectedRequest.value = await getLeaveRequest(id);
      return selectedRequest.value;
    } catch (err) {
      const normalized = normalizeError(err);
      error.value = normalized.message;
      throw normalized;
    } finally {
      loading.value = false;
    }
  }

  async function createRequest(payload: CreateLeaveRequestPayload) {
    loading.value = true;
    error.value = null;
    fieldErrors.value = {};
    try {
      const created = await createLeaveRequest(payload);
      requests.value = [created, ...requests.value];
      return created;
    } catch (err) {
      const normalized = normalizeError(err);
      error.value = normalized.message;
      fieldErrors.value = normalized.fieldErrors;
      throw normalized;
    } finally {
      loading.value = false;
    }
  }

  async function approveRequest(id: number) {
    loading.value = true;
    error.value = null;
    try {
      const updated = await approveLeaveRequest(id);
      replaceRequest(updated);
      return updated;
    } catch (err) {
      const normalized = normalizeError(err);
      error.value = normalized.message;
      throw normalized;
    } finally {
      loading.value = false;
    }
  }

  async function rejectRequest(id: number) {
    loading.value = true;
    error.value = null;
    try {
      const updated = await rejectLeaveRequest(id);
      replaceRequest(updated);
      return updated;
    } catch (err) {
      const normalized = normalizeError(err);
      error.value = normalized.message;
      throw normalized;
    } finally {
      loading.value = false;
    }
  }

  /** Convenience action used by the dashboard: APPROVED / REJECTED. */
  async function updateStatus(id: number, status: LeaveStatus) {
    if (status === "APPROVED") return approveRequest(id);
    if (status === "REJECTED") return rejectRequest(id);
    throw new Error(`Unsupported status transition: ${status}`);
  }

  function clearSelectedRequest() {
    selectedRequest.value = null;
  }

  return {
    requests,
    selectedRequest,
    loading,
    error,
    fieldErrors,
    page,
    totalElements,
    totalPages,
    fetchRequests,
    fetchRequestById,
    createRequest,
    approveRequest,
    rejectRequest,
    updateStatus,
    clearSelectedRequest,
  };
});
