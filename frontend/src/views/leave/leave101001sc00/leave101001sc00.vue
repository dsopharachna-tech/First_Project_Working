<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { storeToRefs } from 'pinia'
import { useLeaveRequestStore } from '../../../stores/leaveRequestStore'
import {
  LEAVE_STATUS_LABEL_KEYS,
  LEAVE_TYPE_LABEL_KEYS,
} from '../../../shared/constants/leave-request'

const route = useRoute()
const router = useRouter()
const store = useLeaveRequestStore()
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
const actionError = ref('')
const pendingIds = ref(new Set())
const banner = ref(route.query.created ? 'leave.list.toastCreated' : '')

const isFirstPage = computed(() => page.value <= 1)
const isLastPage = computed(() => page.value >= (totalPages.value || 1))
const emptyMessageKey = computed(() => {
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
    .fetchRequests({ status: status.value, page: page.value - 1, size: PAGE_SIZE })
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

async function decide(item, nextStatus) {
  actionError.value = ''
  pendingIds.value = new Set([...pendingIds.value, item.id])
  try {
    await store.updateStatus(item.id, nextStatus)
    load()
  } catch {
    actionError.value = 'leave.list.toastError'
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
  return `${item.startDate} – ${item.endDate}`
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

    <div class="panel" aria-live="polite">
      <p v-if="loading" class="state">{{ $t('leave.list.loading') }}</p>

      <div v-else-if="error" class="state state-error">
        <p>{{ error }}</p>
        <button type="button" class="btn-ghost" @click="load">{{ $t('leave.list.retry') }}</button>
      </div>

      <div v-else-if="requests.length === 0" class="state">
        <p>{{ $t(emptyMessageKey) }}</p>
        <RouterLink to="/leave/new" class="link">{{ $t('leave.list.emptyCta') }}</RouterLink>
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
          <tr v-for="item in requests" :key="item.id">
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
                  @click="decide(item, 'APPROVED')"
                >
                  {{ isBusy(item.id) ? $t('leave.list.processing') : $t('leave.list.approve') }}
                </button>
                <button
                  type="button"
                  class="btn-reject"
                  :disabled="isBusy(item.id)"
                  @click="decide(item, 'REJECTED')"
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

.tabs {
  display: flex;
  gap: 1.25rem;
  border-bottom: 1px solid var(--rule);
  margin-bottom: 1rem;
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