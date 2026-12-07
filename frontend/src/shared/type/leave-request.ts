export type LeaveType = "ANNUAL" | "SICK" | "PERSONAL";

export type LeaveStatus = "PENDING" | "APPROVED" | "REJECTED";

export type LeaveFilter = LeaveStatus | "ALL";

export type ViewState = "loading" | "success" | "empty" | "error";

export interface LeaveRequest {
  id: number;
  employeeName: string;
  leaveType: LeaveType;
  startDate: string;
  endDate: string;
  reason: string;
  status: LeaveStatus;
  createdAt: string;
  updatedAt: string;
}

export interface CreateLeaveRequestPayload {
  employeeName: string;
  leaveType: LeaveType;
  startDate: string;
  endDate: string;
  reason: string;
}

export interface LeaveRequestPage {
  items: LeaveRequest[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface ListLeaveRequestsParams {
  status?: LeaveStatus;
  employeeName?: string;
  page?: number;
  size?: number;
}
