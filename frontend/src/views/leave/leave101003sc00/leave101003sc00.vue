<script setup lang="ts">
import { computed, onMounted, ref, watch } from "vue";
import { RouterLink, useRoute } from "vue-router";
import { useI18n } from "vue-i18n";
import { useLeaveRequestStore } from "../../../store/modules/LeaveRequestModule";
import {
  LEAVE_STATUS_LABEL_KEYS,
  LEAVE_TYPE_LABEL_KEYS,
} from "../../../shared/constants/leave-request";
import { isConflictError } from "../../../shared/services/leave-request.service";
import type { LeaveStatus, LeaveType } from "../../../shared/type/leave-request";

type ActionType = "approve" | "reject";

const route = useRoute();
const store = useLeaveRequestStore();
const { t, locale } = useI18n();

const pendingAction = ref<ActionType | null>(null);
const toastMessage = ref<string | null>(null);

const item = computed(() => store.selectedRequest);
const requestId = computed(() => Number(route.params.id));
const isLoading = computed(() => store.loading && !item.value);
const hasError = computed(() => !!store.error && !item.value);

async function load() {
  try {
    await store.fetchRequestById(requestId.value);
  } catch {
    /* error surfaced through store.error */
  }
}

watch(requestId, load);
onMounted(load);

function leaveTypeLabel(type: LeaveType): string {
  return t(LEAVE_TYPE_LABEL_KEYS[type] ?? type);
}

function statusLabel(status: LeaveStatus): string {
  return t(LEAVE_STATUS_LABEL_KEYS[status] ?? status);
}

function formatDate(value?: string | null): string {
  if (!value) return "—";
  const date = new Date(value);
  return Number.isNaN(date.getTime()) ? value : date.toLocaleDateString(locale.value);
}

function formatDateTime(value?: string | null): string {
  if (!value) return "—";
  const date = new Date(value);
  return Number.isNaN(date.getTime()) ? value : date.toLocaleString(locale.value);
}

async function runAction(type: ActionType) {
  if (!item.value || pendingAction.value) return;
  pendingAction.value = type;
  try {
    if (type === "approve") {
      await store.approveRequest(item.value.id);
    } else {
      await store.rejectRequest(item.value.id);
    }
    toastMessage.value = t(
      type === "approve"
        ? "leave.detail.toastApproved"
        : "leave.detail.toastRejected",
    );
  } catch (error) {
    if (isConflictError(error)) {
      toastMessage.value = t("leave.detail.toastAlreadyProcessed");
      await load();
    } else {
      toastMessage.value = t("leave.detail.toastError");
    }
  } finally {
    pendingAction.value = null;
  }
}
</script>

<template>
  <main class="page">
    <p class="crumb">
      <RouterLink to="/leave/leave-list">{{ $t("leave.detail.crumbList") }}</RouterLink>
      <span aria-hidden="true"> / </span>
      {{ $t("leave.detail.crumbDetail") }}
    </p>

    <div v-if="isLoading" class="state" role="status">
      <span class="spinner" aria-hidden="true"></span>
      <span>{{ $t("leave.detail.loading") }}</span>
    </div>

    <div v-else-if="hasError" class="state state--error" role="alert">
      <p>{{ $t("leave.detail.error") }}</p>
      <button type="button" class="btn btn--secondary" @click="load">
        {{ $t("leave.detail.retry") }}
      </button>
    </div>

    <section v-else-if="item" class="card">
      <header class="card__header">
        <h1>{{ item.employeeName }}</h1>
        <span class="status-badge" :class="`status-badge--${item.status.toLowerCase()}`">
          {{ statusLabel(item.status) }}
        </span>
      </header>

      <dl class="details">
        <div>
          <dt>{{ $t("leave.detail.leaveType") }}</dt>
          <dd>{{ leaveTypeLabel(item.leaveType) }}</dd>
        </div>
        <div>
          <dt>{{ $t("leave.detail.dateRange") }}</dt>
          <dd>{{ formatDate(item.startDate) }} – {{ formatDate(item.endDate) }}</dd>
        </div>
        <div>
          <dt>{{ $t("leave.detail.createdAt") }}</dt>
          <dd>{{ formatDateTime(item.createdAt) }}</dd>
        </div>
        <div>
          <dt>{{ $t("leave.detail.updatedAt") }}</dt>
          <dd>{{ formatDateTime(item.updatedAt) }}</dd>
        </div>
        <div class="details__full">
          <dt>{{ $t("leave.detail.reason") }}</dt>
          <dd class="reason">{{ item.reason }}</dd>
        </div>
      </dl>

      <footer class="actions">
        <RouterLink to="/leave/leave-list" class="btn btn--secondary">
          {{ $t("leave.detail.back") }}
        </RouterLink>
        <template v-if="item.status === 'PENDING'">
          <button
            type="button"
            class="btn btn--danger"
            :disabled="!!pendingAction"
            @click="runAction('reject')"
          >
            {{ pendingAction === "reject" ? $t("leave.detail.processing") : $t("leave.detail.reject") }}
          </button>
          <button
            type="button"
            class="btn btn--success"
            :disabled="!!pendingAction"
            @click="runAction('approve')"
          >
            {{ pendingAction === "approve" ? $t("leave.detail.processing") : $t("leave.detail.approve") }}
          </button>
        </template>
      </footer>
    </section>

    <div v-if="toastMessage" class="toast" role="status">
      <span>{{ toastMessage }}</span>
      <button type="button" class="toast__close" :aria-label="$t('leave.list.dismiss')" @click="toastMessage = null">
        ×
      </button>
    </div>
  </main>
</template>

<style scoped>
.page {
  --ink: #1d2320;
  --muted: #6b716d;
  --paper: #fbfaf7;
  --rule: #d9d6cc;
  --accent: #2f5d50;
  --danger: #9b2c2c;

  max-width: 720px;
  margin: 0 auto;
  padding: 2.5rem 1.5rem 4rem;
  color: var(--ink);
  font-family: system-ui, -apple-system, 'Segoe UI', sans-serif;
  font-size: 0.95rem;
}

.crumb {
  margin: 0 0 1rem;
  color: var(--muted);
  font-size: 0.85rem;
}

.crumb a {
  color: var(--muted);
}

.card {
  background: var(--paper);
  border: 1px solid var(--rule);
  border-radius: 6px;
  padding: 1.5rem;
}

.card__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
  margin-bottom: 1.25rem;
}

h1 {
  margin: 0;
  font-family: Georgia, 'Iowan Old Style', 'Palatino Linotype', serif;
  font-size: 1.7rem;
  font-weight: 500;
}

.details {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem 1.5rem;
  margin: 0 0 1.5rem;
}

.details__full {
  grid-column: 1 / -1;
}

.details dt {
  color: var(--muted);
  font-size: 0.75rem;
  text-transform: uppercase;
  letter-spacing: 0.03em;
}

.details dd {
  margin: 0.2rem 0 0;
}

.reason {
  white-space: pre-wrap;
}

.status-badge {
  display: inline-block;
  padding: 0.25rem 0.6rem;
  border-radius: 9999px;
  font-size: 0.75rem;
  font-weight: 600;
}

.status-badge--pending {
  background-color: #fef3c7;
  color: #92400e;
}

.status-badge--approved {
  background-color: #d1fae5;
  color: #065f46;
}

.status-badge--rejected {
  background-color: #fee2e2;
  color: #991b1b;
}

.actions {
  display: flex;
  justify-content: flex-end;
  flex-wrap: wrap;
  gap: 0.6rem;
  margin-top: 1.5rem;
  padding-top: 1.25rem;
  border-top: 1px solid var(--rule);
}

.btn {
  font: inherit;
  padding: 0.55rem 1.1rem;
  border-radius: 4px;
  border: 1px solid var(--rule);
  background: #fff;
  color: var(--ink);
  text-decoration: none;
  cursor: pointer;
}

.btn--secondary {
  border-color: var(--rule);
  background: #fff;
}

.btn--success {
  border-color: var(--accent);
  background: var(--accent);
  color: #fff;
}

.btn--danger {
  border-color: var(--danger);
  background: var(--danger);
  color: #fff;
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.75rem;
  padding: 3rem 1rem;
  text-align: center;
  color: var(--muted);
}

.state--error {
  color: var(--danger);
}

.spinner {
  display: inline-block;
  width: 24px;
  height: 24px;
  border: 3px solid currentColor;
  border-right-color: transparent;
  border-radius: 50%;
  animation: spin 0.7s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.toast {
  position: fixed;
  right: 20px;
  bottom: 20px;
  z-index: 60;
  display: flex;
  align-items: center;
  gap: 12px;
  max-width: min(360px, calc(100vw - 40px));
  padding: 12px 16px;
  border-radius: 8px;
  background: var(--accent);
  color: #fff;
  box-shadow: 0 10px 20px rgba(17, 24, 39, 0.2);
}

.toast__close {
  padding: 0;
  border: none;
  background: none;
  color: inherit;
  font-size: 1.25rem;
  line-height: 1;
  cursor: pointer;
}

@media (max-width: 560px) {
  .details {
    grid-template-columns: 1fr;
  }
}
</style>
