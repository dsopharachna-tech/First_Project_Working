import type {
  LeaveFilter,
  LeaveStatus,
  LeaveType,
} from "../type/leave-request";

/** Rows per page in the dashboard. */
export const PAGE_SIZE = 10;

/** Fetch a large window so the dashboard can filter/search client-side. */
export const ALL_FETCH_SIZE = 1000;

/** Max characters for the leave reason (matches backend validation). */
export const REASON_MAX = 500;

export const LEAVE_TYPES: LeaveType[] = ["ANNUAL", "SICK", "PERSONAL"];

export const LEAVE_STATUSES: LeaveStatus[] = [
  "PENDING",
  "APPROVED",
  "REJECTED",
];

export const LEAVE_FILTERS: Array<{ value: LeaveFilter; labelKey: string }> = [
  { value: "ALL", labelKey: "leave.filters.all" },
  { value: "PENDING", labelKey: "leave.filters.pending" },
  { value: "APPROVED", labelKey: "leave.filters.approved" },
  { value: "REJECTED", labelKey: "leave.filters.rejected" },
];

export const LEAVE_TYPE_LABEL_KEYS: Record<LeaveType, string> = {
  ANNUAL: "leaveType.ANNUAL",
  SICK: "leaveType.SICK",
  PERSONAL: "leaveType.PERSONAL",
};

export const LEAVE_STATUS_LABEL_KEYS: Record<LeaveStatus, string> = {
  PENDING: "leaveStatus.PENDING",
  APPROVED: "leaveStatus.APPROVED",
  REJECTED: "leaveStatus.REJECTED",
};
