import apiClient from "../../api/client";
import type {
  CreateLeaveRequestPayload,
  LeaveRequest,
  LeaveRequestPage,
  ListLeaveRequestsParams,
} from "../type/leave-request";

/** Shape of a Spring Data `Page<T>` response. */
interface SpringPage<T> {
  content: T[];
  number: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface ApiError {
  message: string;
  fieldErrors: Record<string, string>;
  status?: number;
}

/**
 * Backend error payload is `{ message, errors: { field: message } }`.
 * Normalize axios errors into a predictable shape for the UI.
 */
export function toApiError(error: unknown): ApiError {
  const err = error as {
    response?: {
      status?: number;
      data?: {
        message?: string;
        errors?: Record<string, string>;
        fieldErrors?: Record<string, string>;
      };
    };
  };

  const data = err?.response?.data;
  return {
    message: data?.message || "Something went wrong. Please try again.",
    fieldErrors: data?.errors || data?.fieldErrors || {},
    status: err?.response?.status,
  };
}

export function isConflictError(error: unknown): boolean {
  const err = error as {
    response?: { status?: number };
    status?: number;
  };
  return (err?.response?.status ?? err?.status) === 409;
}

/** GET /api/leave-requests?status=&employeeName=&page=&size= */
export async function getLeaveRequests(
  params: ListLeaveRequestsParams = {},
): Promise<LeaveRequestPage> {
  const { status, employeeName, page = 0, size = 10 } = params;
  const trimmedName = employeeName?.trim();
  const { data } = await apiClient.get<SpringPage<LeaveRequest>>(
    "/leave-requests",
    {
      params: {
        ...(status ? { status } : {}),
        ...(trimmedName ? { employeeName: trimmedName } : {}),
        page,
        size,
      },
    },
  );

  return {
    items: data.content ?? [],
    page: data.number ?? page,
    size: data.size ?? size,
    totalElements: data.totalElements ?? 0,
    totalPages: data.totalPages ?? 0,
  };
}

/** GET /api/leave-requests/{id} */
export async function getLeaveRequest(id: number): Promise<LeaveRequest> {
  const { data } = await apiClient.get<LeaveRequest>(`/leave-requests/${id}`);
  return data;
}

/** POST /api/leave-requests */
export async function createLeaveRequest(
  payload: CreateLeaveRequestPayload,
): Promise<LeaveRequest> {
  const { data } = await apiClient.post<LeaveRequest>(
    "/leave-requests",
    payload,
  );
  return data;
}

/** PATCH /api/leave-requests/{id}/approve */
export async function approveLeaveRequest(id: number): Promise<LeaveRequest> {
  const { data } = await apiClient.patch<LeaveRequest>(
    `/leave-requests/${id}/approve`,
  );
  return data;
}

/** PATCH /api/leave-requests/{id}/reject */
export async function rejectLeaveRequest(id: number): Promise<LeaveRequest> {
  const { data } = await apiClient.patch<LeaveRequest>(
    `/leave-requests/${id}/reject`,
  );
  return data;
}
