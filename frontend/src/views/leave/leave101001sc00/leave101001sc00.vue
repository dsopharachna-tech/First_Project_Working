<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { storeToRefs } from 'pinia'
import { useI18n } from 'vue-i18n'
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
    load()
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

function formatRange(item) {
  return `${item.startDate} - ${item.endDate}`
}

function formatDate(value) {
  if (!value) return '-'
  const date = new Date(value)
  return Number.isNaN(date.getTime()) ? value : date.toLocaleDateString(locale.value)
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

async function openDetail(item) {
  detailError.value = ''
  detailLoading.value = true
  selected.value = { ...item }
  try {
    selected.value = await getLeaveRequest(item.id)
  } catch (err) {
    detailError.value = err?.message || t('leave.detail.error')
  } finally {
    detailLoading.value = false
  }
}

function closeDetail() {
  selected.value = null
  detailError.value = ''
}

watch([status, page], load)

onMounted(() => {
  load()
  if (route.query.created) {
    // Clear the flag so a refresh does not repeat the banner
    router.replace({ path: route.path })
    setTimeout(() => (banner.value = ''), 4000)
  }
})
</script>

<template>
  <section class="leave-list">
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
        <input
          id="employee-search"
          v-model="employeeName"
          class="search-input"
          type="search"
          :placeholder="$t('leave.list.searchPlaceholder')"
          @input="onSearchInput"
        />
        <button
          v-if="employeeName"
          type="button"
          class="btn-ghost btn-clear"
          @click="clearSearch"
        >
          {{ $t('leave.list.clear') }}
        </button>
      </div>
    </div>

    <div class="panel" aria-live="polite">
      <p v-if="loading" class="state">{{ $t('leave.list.loading') }}</p>

      <div v-else-if="error" class="state state-error">
        <p>{{ error }}</p>
        <button type="button" class="btn-ghost" @click="load">{{ $t('leave.list.retry') }}</button>
      </div>

      <div v-else-if="requests.length === 0" class="state">
        <p>{{ $t(emptyMessageKey, { query: employeeName.trim() }) }}</p>
        <RouterLink v-if="!employeeName.trim()" to="/leave/new" class="link">{{ $t('leave.list.emptyCta') }}</RouterLink>
        <button v-else type="button" class="btn-ghost" @click="clearSearch">{{ $t('leave.list.clear') }}</button>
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
            <td class="strong">{{ item.employeeName }}</td>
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
                  {{ isBusy(item.id) ? $t('leave.list.processing') : $t('leave.list.approve') }}
                </button>
                <button
                  type="button"
                  class="btn-reject"
                  :disabled="isBusy(item.id)"
                  @click.stop="decide(item, 'REJECTED')"
                >
                  {{ isBusy(item.id) ? $t('leave.list.processing') : $t('leave.list.reject') }}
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
        {{ $t('leave.list.previous') }}
      </button>
      <span class="page-count">
        {{ $t('leave.list.page', { current: page, total: totalPages || 1 }) }}
      </span>
      <button type="button" class="btn-ghost" :disabled="isLastPage" @click="goPage(page + 1)">
        {{ $t('leave.list.next') }}
      </button>
    </footer>

    <section v-if="selected" class="detail-panel" aria-live="polite">
      <header class="detail-head">
        <div>
          <p class="crumb">{{ $t('leave.detail.crumbDetail') }}</p>
          <h2 class="detail-title">{{ $t('leave.detail.title') }}</h2>
        </div>
        <button type="button" class="btn-ghost" @click="closeDetail">
          {{ $t('leave.detail.back') }}
        </button>
      </header>

      <p v-if="detailLoading" class="state">{{ $t('leave.detail.loading') }}</p>
      <p v-else-if="detailError" class="state state-error">{{ detailError }}</p>

      <div v-else class="detail-body">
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
            @click="decide(selected, 'REJECTED')"
          >
            {{ isBusy(selected.id) ? $t('leave.list.processing') : $t('leave.list.reject') }}
          </button>
          <button
            type="button"
            class="btn-approve"
            :disabled="isBusy(selected.id)"
            @click="decide(selected, 'APPROVED')"
          >
            {{ isBusy(selected.id) ? $t('leave.list.processing') : $t('leave.list.approve') }}
          </button>
        </div>
      </div>
    </section>
  </section>
</template>

<style scoped>
.leave-list {
  --ink: #1d2320;
  --muted: #6b716d;
  --paper: #fbfaf7;
  --rule: #e4e1d9;
  --accent: #2f5d50;
  --accent-ink: #ffffff;
  --danger: #9b2c2c;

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
  font-family: Georgia, 'Iowan Old Style', 'Palatino Linotype', serif;
  font-size: 2rem;
  font-weight: 500;
  letter-spacing: -0.01em;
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

.search-input {
  font: inherit;
  min-width: 240px;
  padding: 0.45rem 0.65rem;
  border: 1px solid var(--rule);
  border-radius: 4px;
  background: #fff;
  color: var(--ink);
}

.search-input:focus-visible {
  outline: 2px solid var(--accent);
  outline-offset: 2px;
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
  color: var(--ink);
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
  background: var(--paper);
  border: 1px solid var(--rule);
  border-radius: 6px;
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
  font-weight: 500;
  color: var(--muted);
  font-size: 0.85rem;
}

.requests tbody tr:last-child td {
  border-bottom: none;
}

.strong {
  font-weight: 600;
}

.nowrap {
  white-space: nowrap;
}

.reason {
  max-width: 280px;
  color: #3d4541;
}

.badge {
  display: inline-block;
  padding: 0.2rem 0.6rem;
  border-radius: 999px;
  font-size: 0.78rem;
  font-weight: 600;
}

.badge.pending { background: #f6ecd2; color: #6b4a0b; }
.badge.approved { background: #dcebe5; color: #1f5042; }
.badge.rejected { background: #f5dede; color: var(--danger); }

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
  border-radius: 4px;
  padding: 0.4rem 0.85rem;
  cursor: pointer;
  text-decoration: none;
  display: inline-block;
}

.btn-approve {
  border: 1px solid var(--accent);
  background: var(--accent);
  color: var(--accent-ink);
}

.btn-reject {
  border: 1px solid #cfa3a3;
  background: #fff;
  color: var(--danger);
}

.btn-ghost {
  border: 1px solid var(--rule);
  background: #fff;
  color: var(--ink);
}

.btn-primary {
  border: 1px solid var(--accent);
  background: var(--accent);
  color: var(--accent-ink);
  padding: 0.55rem 1rem;
  font-weight: 500;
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

.banner {
  margin: 0 0 1rem;
  padding: 0.7rem 1rem;
  border-radius: 4px;
  background: #dcebe5;
  color: #1f5042;
}

.banner-error {
  background: #f5dede;
  color: var(--danger);
}

.pager {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 0.75rem;
  margin-top: 1rem;
}

.page-count {
  color: var(--muted);
  font-size: 0.9rem;
}

.row {
  cursor: pointer;
}

/* Subtle highlight for requests still waiting on an Approve/Reject decision. */
.row-pending {
  background: #fbf4e3;
}

.row-pending td:first-child {
  box-shadow: inset 3px 0 0 #d9b45b;
}

.row:hover {
  background: #f3f1ea;
}

.row-pending:hover {
  background: #f6ecd2;
}

.row-selected td {
  background: #eef4f1;
}

.detail-panel {
  margin-top: 1.25rem;
  background: var(--paper);
  border: 1px solid var(--rule);
  border-radius: 6px;
  padding: 1.25rem 1rem;
}

.detail-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 1rem;
  margin-bottom: 1rem;
  padding-bottom: 0.75rem;
  border-bottom: 1px solid var(--rule);
}

.detail-title {
  margin: 0;
  font-family: Georgia, 'Iowan Old Style', 'Palatino Linotype', serif;
  font-size: 1.35rem;
  font-weight: 500;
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