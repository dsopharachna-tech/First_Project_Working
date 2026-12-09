<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { storeToRefs } from 'pinia'
import { useI18n } from 'vue-i18n'
import AppIcon from '../../../components/AppIcon.vue'
import ConfirmModal from '../../../components/ConfirmModal.vue'
import { useLeaveRequestStore } from '../../../stores/leaveRequestStore'
import {
  LEAVE_STATUS_LABEL_KEYS,
  LEAVE_TYPE_LABEL_KEYS,
} from '../../../shared/constants/leave-request'
import { getLeaveRequest, isConflictError } from '../../../shared/services/leave-request.service'

const route = useRoute()
const router = useRouter()
const store = useLeaveRequestStore()
const { locale, t } = useI18n()
const { requests, loading, error, totalPages } = storeToRefs(store)

const PAGE_SIZE = 10
const STATUS_TABS = [
  { labelKey: 'leave.filters.all', value: null },
  { labelKey: 'leave.filters.pending', value: 'PENDING' },
  { labelKey: 'leave.filters.approved', value: 'APPROVED' },
  { labelKey: 'leave.filters.rejected', value: 'REJECTED' },
]

const status = ref(null)
const page = ref(1)
const employeeName = ref('')
const actionError = ref('')
const pendingIds = ref(new Set())
const rejectTarget = ref(null)
const banner = ref(route.query.created ? 'leave.list.toastCreated' : '')
let searchTimer

// Detail panel state (keeps the "detail" flow inside the list screen)
const selected = ref(null)
const detailLoading = ref(false)
const detailError = ref('')

const isFirstPage = computed(() => page.value <= 1)
const isLastPage = computed(() => page.value >= (totalPages.value || 1))
const emptyMessageKey = computed(() => {
  if (employeeName.value.trim()) return 'leave.list.noResults'
  const messages = {
    PENDING: 'leave.list.emptyPending',
    APPROVED: 'leave.list.emptyApproved',
    REJECTED: 'leave.list.emptyRejected',
  }
  return messages[status.value] || 'leave.list.emptyAll'
})

function load() {
  // Backend pages are 0-based; the UI tracks 1-based pages.
  store
    .fetchRequests({
      status: status.value,
      employeeName: employeeName.value.trim() || undefined,
      page: page.value - 1,
      size: PAGE_SIZE,
    })
    .catch(() => {
      /* error is exposed through store.error */
    })
}

function selectTab(value) {
  if (status.value === value) return
  status.value = value
  page.value = 1
}

function goPage(next) {
  if (next < 1 || next > (totalPages.value || 1)) return
  page.value = next
}

function onSearchInput() {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    if (page.value === 1) load()
    else page.value = 1 // watcher triggers load
  }, 300)
}

function clearSearch() {
  clearTimeout(searchTimer)
  employeeName.value = ''
  if (page.value === 1) load()
  else page.value = 1 // watcher triggers load
}

async function decide(item, nextStatus) {
  actionError.value = ''
  pendingIds.value = new Set([...pendingIds.value, item.id])
  try {
    const updated = await store.updateStatus(item.id, nextStatus)
    if (selected.value?.id === updated.id) selected.value = updated
    if (route.params.id === undefined) load()
  } catch (err) {
    actionError.value = isConflictError(err) ? 'leave.list.toastAlreadyProcessed' : 'leave.list.toastError'
    if (isConflictError(err)) await refreshSelected(item.id)
  } finally {
    const next = new Set(pendingIds.value)
    next.delete(item.id)
    pendingIds.value = next
  }
}

function isBusy(id) {
  return pendingIds.value.has(id)
}

function openRejectModal(item) {
  if (!item || isBusy(item.id)) return
  rejectTarget.value = item
}

function closeRejectModal() {
  if (rejectTarget.value && isBusy(rejectTarget.value.id)) return
  rejectTarget.value = null
}

async function confirmReject() {
  const item = rejectTarget.value
  if (!item || isBusy(item.id)) return
  await decide(item, 'REJECTED')
  rejectTarget.value = null
}

function formatRange(item) {
  return `${item.startDate} - ${item.endDate}`
}

function formatDateTime(value) {
  if (!value) return '-'
  const date = new Date(value)
  return Number.isNaN(date.getTime()) ? value : date.toLocaleString(locale.value)
}

async function refreshSelected(id) {
  if (!selected.value || selected.value.id !== id) return
  try {
    selected.value = await getLeaveRequest(id)
  } catch {
    /* keep current detail */
  }
}

let detailLoadId = 0

async function loadSelected(id) {
  const loadId = ++detailLoadId
  rejectTarget.value = null
  selected.value = null
  detailError.value = ''

  if (id === undefined) {
    detailLoading.value = false
    return
  }

  const requestId = Number(id)
  if (!Number.isInteger(requestId) || requestId <= 0) {
    detailLoading.value = false
    detailError.value = t('leave.detail.error')
    return
  }

  detailLoading.value = true
  try {
    selected.value = await getLeaveRequest(requestId)
  } catch {
    if (loadId === detailLoadId) detailError.value = t('leave.detail.error')
  } finally {
    if (loadId === detailLoadId) detailLoading.value = false
  }
}

function openDetail(item) {
  router.push(`/leave/detail/${item.id}`)
}

watch([status, page], load)
watch(() => route.params.id, loadSelected, { immediate: true })

onMounted(() => {
  if (route.params.id === undefined) load()
  if (route.query.created) {
    // Clear the flag so a refresh does not repeat the banner
    router.replace({ path: route.path })
    setTimeout(() => (banner.value = ''), 4000)
  }
})
</script>

<template>
  <section class="leave-list">
    <template v-if="route.params.id">
      <header class="page-head">
        <div>
          <p class="crumb">
            <RouterLink to="/leave/leave-list">{{ $t('leave.detail.crumbList') }}</RouterLink>
            <span aria-hidden="true"> / </span>
            {{ $t('leave.detail.crumbDetail') }}
          </p>
          <h1>{{ $t('leave.detail.title') }}</h1>
        </div>
        <RouterLink to="/leave/leave-list" class="btn-ghost">
          <AppIcon name="arrow-left" :size="16" />
          <span>{{ $t('leave.detail.back') }}</span>
        </RouterLink>
      </header>

      <p v-if="actionError" class="banner banner-error" role="alert">{{ $t(actionError) }}</p>

      <div class="detail-panel" aria-live="polite">
        <p v-if="detailLoading" class="state">{{ $t('leave.detail.loading') }}</p>
        <div v-else-if="detailError" class="state state-error">
          <p>{{ detailError }}</p>
          <button type="button" class="btn-ghost" @click="loadSelected(route.params.id)">
            <AppIcon name="refresh" :size="15" />
            <span>{{ $t('leave.detail.retry') }}</span>
          </button>
        </div>

        <div v-else-if="selected" class="detail-body">
          <div class="detail-top">
            <p class="detail-name">{{ selected.employeeName }}</p>
            <span class="badge" :class="selected.status.toLowerCase()">
              {{ $t(LEAVE_STATUS_LABEL_KEYS[selected.status] || selected.status) }}
            </span>
          </div>

          <dl class="detail-grid">
            <div>
              <dt>{{ $t('leave.detail.leaveType') }}</dt>
              <dd>{{ $t(LEAVE_TYPE_LABEL_KEYS[selected.leaveType] || selected.leaveType) }}</dd>
            </div>
            <div>
              <dt>{{ $t('leave.detail.dateRange') }}</dt>
              <dd>{{ formatRange(selected) }}</dd>
            </div>
            <div>
              <dt>{{ $t('leave.detail.createdAt') }}</dt>
              <dd>{{ formatDateTime(selected.createdAt) }}</dd>
            </div>
            <div>
              <dt>{{ $t('leave.detail.updatedAt') }}</dt>
              <dd>{{ formatDateTime(selected.updatedAt) }}</dd>
            </div>
            <div class="detail-full">
              <dt>{{ $t('leave.detail.reason') }}</dt>
              <dd class="detail-reason">{{ selected.reason }}</dd>
            </div>
          </dl>

          <div v-if="selected.status === 'PENDING'" class="detail-actions">
            <button
              type="button"
              class="btn-reject"
              :disabled="isBusy(selected.id)"
              @click="openRejectModal(selected)"
            >
              <AppIcon :name="isBusy(selected.id) ? 'refresh' : 'x'" :size="14" :class="{ spin: isBusy(selected.id) }" />
              <span>{{ isBusy(selected.id) ? $t('leave.list.processing') : $t('leave.list.reject') }}</span>
            </button>
            <button
              type="button"
              class="btn-approve"
              :disabled="isBusy(selected.id)"
              @click="decide(selected, 'APPROVED')"
            >
              <AppIcon :name="isBusy(selected.id) ? 'refresh' : 'check'" :size="14" :class="{ spin: isBusy(selected.id) }" />
              <span>{{ isBusy(selected.id) ? $t('leave.list.processing') : $t('leave.list.approve') }}</span>
            </button>
          </div>
        </div>
      </div>
    </template>

    <template v-else>
    <header class="page-head">
      <div>
        <p class="crumb">{{ $t('leave.list.crumb') }}</p>
        <h1>{{ $t('leave.list.title') }}</h1>
      </div>
    </header>

    <p v-if="banner" class="banner" role="status">{{ $t(banner) }}</p>
    <p v-if="actionError" class="banner banner-error" role="alert">{{ $t(actionError) }}</p>

    <div class="toolbar">
      <nav class="tabs" role="tablist" :aria-label="$t('leave.list.filterLabel')">
        <button
          v-for="tab in STATUS_TABS"
          :key="tab.value || 'all'"
          type="button"
          role="tab"
          class="tab"
          :class="{ active: status === tab.value }"
          :aria-selected="status === tab.value"
          @click="selectTab(tab.value)"
        >
          {{ $t(tab.labelKey) }}
        </button>
      </nav>

      <div class="search">
        <label class="sr-only" for="employee-search">{{ $t('leave.list.searchLabel') }}</label>
        <div class="search-field">
          <AppIcon name="search" :size="16" class="search-icon" />
          <input
            id="employee-search"
            v-model="employeeName"
            class="search-input"
            type="search"
            :placeholder="$t('leave.list.searchPlaceholder')"
            @input="onSearchInput"
          />
        </div>
        <button
          v-if="employeeName"
          type="button"
          class="btn-ghost btn-clear"
          @click="clearSearch"
        >
          <AppIcon name="x" :size="14" />
          <span>{{ $t('leave.list.clear') }}</span>
        </button>
      </div>
    </div>

    <div class="panel" aria-live="polite">
      <p v-if="loading" class="state">{{ $t('leave.list.loading') }}</p>

      <div v-else-if="error" class="state state-error">
        <p>{{ error }}</p>
        <button type="button" class="btn-ghost" @click="load">
          <AppIcon name="refresh" :size="15" />
          <span>{{ $t('leave.list.retry') }}</span>
        </button>
      </div>

      <div v-else-if="requests.length === 0" class="state">
        <p>{{ $t(emptyMessageKey, { query: employeeName.trim() }) }}</p>
        <RouterLink v-if="!employeeName.trim()" to="/leave/new" class="link link-cta">
          <AppIcon name="plus" :size="15" />
          <span>{{ $t('leave.list.emptyCta') }}</span>
        </RouterLink>
        <button v-else type="button" class="btn-ghost" @click="clearSearch">
          <AppIcon name="x" :size="14" />
          <span>{{ $t('leave.list.clear') }}</span>
        </button>
      </div>

      <table v-else class="requests">
        <thead>
          <tr>
            <th scope="col">{{ $t('leave.list.employee') }}</th>
            <th scope="col">{{ $t('leave.list.leaveType') }}</th>
            <th scope="col">{{ $t('leave.list.dateRange') }}</th>
            <th scope="col">{{ $t('leave.list.reason') }}</th>
            <th scope="col">{{ $t('leave.list.status') }}</th>
            <th scope="col"><span class="sr-only">{{ $t('leave.list.actions') }}</span></th>
          </tr>
        </thead>
        <tbody>
          <tr
            v-for="item in requests"
            :key="item.id"
            class="row"
            :class="{
              'row-selected': selected?.id === item.id,
              'row-pending': item.status === 'PENDING',
            }"
            tabindex="0"
            @click="openDetail(item)"
            @keydown.enter="openDetail(item)"
          >
            <td class="strong">
              <RouterLink :to="`/leave/detail/${item.id}`" class="employee-link" @click.stop>
                {{ item.employeeName }}
              </RouterLink>
            </td>
            <td>{{ $t(LEAVE_TYPE_LABEL_KEYS[item.leaveType] || item.leaveType) }}</td>
            <td class="nowrap">{{ formatRange(item) }}</td>
            <td class="reason">{{ item.reason }}</td>
            <td>
              <span class="badge" :class="item.status.toLowerCase()">
                {{ $t(LEAVE_STATUS_LABEL_KEYS[item.status] || item.status) }}
              </span>
            </td>
            <td class="actions">
              <template v-if="item.status === 'PENDING'">
                <button
                  type="button"
                  class="btn-approve"
                  :disabled="isBusy(item.id)"
                  @click.stop="decide(item, 'APPROVED')"
                >
                  <AppIcon :name="isBusy(item.id) ? 'refresh' : 'check'" :size="14" :class="{ spin: isBusy(item.id) }" />
                  <span>{{ isBusy(item.id) ? $t('leave.list.processing') : $t('leave.list.approve') }}</span>
                </button>
                <button
                  type="button"
                  class="btn-reject"
                  :disabled="isBusy(item.id)"
                  @click.stop="openRejectModal(item)"
                >
                  <AppIcon :name="isBusy(item.id) ? 'refresh' : 'x'" :size="14" :class="{ spin: isBusy(item.id) }" />
                  <span>{{ isBusy(item.id) ? $t('leave.list.processing') : $t('leave.list.reject') }}</span>
                </button>
              </template>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <footer
      v-if="!loading && !error && requests.length"
      class="pager"
      :aria-label="$t('leave.list.pagination')"
    >
      <button type="button" class="btn-ghost" :disabled="isFirstPage" @click="goPage(page - 1)">
        <AppIcon name="chevron-left" :size="16" />
        <span>{{ $t('leave.list.previous') }}</span>
      </button>
      <span class="page-count">
        {{ $t('leave.list.page', { current: page, total: totalPages || 1 }) }}
      </span>
      <button type="button" class="btn-ghost" :disabled="isLastPage" @click="goPage(page + 1)">
        <span>{{ $t('leave.list.next') }}</span>
        <AppIcon name="chevron-right" :size="16" />
      </button>
    </footer>

    </template>

    <ConfirmModal
      :open="Boolean(rejectTarget)"
      :title="$t('leave.list.rejectTitle')"
      :message="rejectTarget ? $t('leave.list.rejectConfirm', { name: rejectTarget.employeeName }) : ''"
      :confirm-label="$t('leave.list.reject')"
      :cancel-label="$t('leave.list.cancel')"
      :loading-label="$t('leave.list.processing')"
      :loading="Boolean(rejectTarget && isBusy(rejectTarget.id))"
      variant="danger"
      @confirm="confirmReject"
      @cancel="closeRejectModal"
    />
  </section>
</template>

<style scoped>
.leave-list {
  --ink: #1f2937;
  --muted: #6b7280;
  --paper: #ffffff;
  --rule: #e5e7eb;
  --accent: #2563eb;
  --accent-ink: #ffffff;
  --danger: #991b1b;

  max-width: 1080px;
  margin: 0 auto;
  padding: 2.5rem 1.5rem 4rem;
  color: var(--ink);
  font-family: system-ui, -apple-system, 'Segoe UI', sans-serif;
  font-size: 0.95rem;
}

.page-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 1rem;
  margin-bottom: 1.75rem;
}

.crumb {
  margin: 0 0 0.25rem;
  color: var(--muted);
  font-size: 0.85rem;
}

h1 {
  margin: 0;
  font-size: 2rem;
  font-weight: 700;
  letter-spacing: -0.025em;
}

.toolbar {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 1rem;
  margin-bottom: 1rem;
  border-bottom: 1px solid var(--rule);
  flex-wrap: wrap;
}

.tabs {
  display: flex;
  gap: 1.25rem;
}

.search {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding-bottom: 0.45rem;
}

.search-field {
  position: relative;
  display: flex;
  align-items: center;
}

.search-icon {
  position: absolute;
  left: 0.7rem;
  color: var(--muted);
  pointer-events: none;
}

.search-input {
  font: inherit;
  min-width: 260px;
  padding: 0.5rem 0.7rem 0.5rem 2.1rem;
  border: 1px solid var(--rule);
  border-radius: 8px;
  background: #fff;
  color: var(--ink);
}

.search-input:focus-visible {
  outline: 3px solid #bfdbfe;
  border-color: var(--accent);
}

.btn-clear {
  padding: 0.45rem 0.75rem;
}

.tab {
  background: none;
  border: none;
  padding: 0.6rem 0;
  margin-bottom: -1px;
  color: var(--muted);
  font: inherit;
  cursor: pointer;
  border-bottom: 2px solid transparent;
}

.tab.active {
  color: var(--accent);
  border-bottom-color: var(--accent);
  font-weight: 600;
}

.tab:focus-visible,
button:focus-visible,
a:focus-visible {
  outline: 2px solid var(--accent);
  outline-offset: 2px;
}

.panel {
  background: #fff;
  border: 1px solid var(--rule);
  border-radius: 12px;
  overflow-x: auto;
}

.requests {
  width: 100%;
  border-collapse: collapse;
}

.requests th,
.requests td {
  text-align: left;
  padding: 0.8rem 1rem;
  border-bottom: 1px solid var(--rule);
  vertical-align: middle;
}

.requests th {
  font-weight: 600;
  color: var(--muted);
  font-size: 0.72rem;
  letter-spacing: 0.07em;
  text-transform: uppercase;
}

.requests tbody tr:last-child td {
  border-bottom: none;
}

.strong {
  font-weight: 600;
}

.employee-link {
  color: inherit;
  text-decoration: none;
  border-bottom: 1px solid transparent;
}

.employee-link:hover {
  color: var(--accent);
  border-bottom-color: var(--accent);
}

.nowrap {
  white-space: nowrap;
}

.reason {
  max-width: 280px;
  color: #4b5563;
}

.badge {
  display: inline-block;
  padding: 0.2rem 0.6rem;
  border-radius: 999px;
  font-size: 0.78rem;
  font-weight: 600;
}

.badge.pending { background: #fef3c7; color: #92400e; }
.badge.approved { background: #dcfce7; color: #166534; }
.badge.rejected { background: #fee2e2; color: #991b1b; }

.actions {
  white-space: nowrap;
  text-align: right;
}

.actions button + button {
  margin-left: 0.5rem;
}

.btn-approve,
.btn-reject,
.btn-ghost,
.btn-primary {
  font: inherit;
  border-radius: 7px;
  padding: 0.4rem 0.85rem;
  cursor: pointer;
  text-decoration: none;
  display: inline-flex;
  align-items: center;
  gap: 0.4rem;
  white-space: nowrap;
}

.btn-approve {
  border: 1px solid #16a34a;
  background: #16a34a;
  color: #fff;
  font-weight: 600;
}

.btn-reject {
  border: 1px solid #dc2626;
  background: #dc2626;
  color: #fff;
  font-weight: 600;
}

.btn-ghost {
  border: 1px solid #d1d5db;
  background: #fff;
  color: #4b5563;
}

.btn-primary {
  border: 1px solid #2563eb;
  background: #2563eb;
  color: var(--accent-ink);
  padding: 0.55rem 1rem;
  font-weight: 700;
}

button:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

.state {
  padding: 2.5rem 1rem;
  text-align: center;
  color: var(--muted);
}

.state-error {
  color: var(--danger);
}

.state p {
  margin: 0 0 0.75rem;
}

.link {
  color: var(--accent);
}

.link-cta {
  display: inline-flex;
  align-items: center;
  gap: 0.4rem;
  font-weight: 500;
}

.spin {
  animation: spin 0.9s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.banner {
  margin: 0 0 1rem;
  padding: 0.7rem 1rem;
  border-radius: 4px;
  background: #dcfce7;
  color: #166534;
}

.banner-error {
  background: #fee2e2;
  color: #991b1b;
}

.pager {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 1rem;
  margin-top: 1rem;
}

.page-count {
  color: var(--muted);
  font-size: 0.9rem;
}

.row {
  cursor: pointer;
}

.row-pending {
  background: #f3f4f6;
  font-weight: 600;
}

.row:hover {
  background: #f9fafb;
}

.row-pending:hover {
  background: #e5e7eb;
}

.detail-panel {
  margin-top: 1.25rem;
  background: #fff;
  border: 1px solid var(--rule);
  border-radius: 12px;
  padding: 1.25rem 1rem;
}

.detail-top {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin-bottom: 1rem;
}

.detail-name {
  margin: 0;
  font-size: 1.05rem;
  font-weight: 600;
}

.detail-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem 1.5rem;
  margin: 0;
}

.detail-grid dt {
  color: var(--muted);
  font-size: 0.75rem;
  text-transform: uppercase;
  letter-spacing: 0.03em;
}

.detail-grid dd {
  margin: 0.2rem 0 0;
}

.detail-full {
  grid-column: 1 / -1;
}

.detail-reason {
  white-space: pre-wrap;
}

.detail-actions {
  display: flex;
  justify-content: flex-end;
  gap: 0.5rem;
  margin-top: 1.25rem;
  padding-top: 1rem;
  border-top: 1px solid var(--rule);
}

.sr-only {
  position: absolute;
  width: 1px;
  height: 1px;
  overflow: hidden;
  clip: rect(0 0 0 0);
  white-space: nowrap;
}

@media (max-width: 640px) {
  .page-head {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>