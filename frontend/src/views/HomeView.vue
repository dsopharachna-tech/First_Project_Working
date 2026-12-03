<script setup>
import { onMounted } from 'vue'
import { storeToRefs } from 'pinia'
import { useLeaveRequestStore } from '../stores/leaveRequestStore'

const store = useLeaveRequestStore()
const { requests, loading, error } = storeToRefs(store)

onMounted(() => {
  store.fetchRequests()
})
</script>

<template>
  <section class="dashboard">
    <div class="toolbar">
      <h2>Leave Requests</h2>
      <!-- TODO: Add "+ New Request" link to /new and status filter tabs (All, Pending, Approved, Rejected) -->
    </div>

    <p v-if="loading">Loading leave requests...</p>
    <p v-else-if="error" class="error">{{ error }}</p>
    <p v-else-if="requests.length === 0">No leave requests found.</p>

    <table v-else class="requests-table">
      <thead>
        <tr>
          <th>Employee</th>
          <th>Type</th>
          <th>Dates</th>
          <th>Reason</th>
          <th>Status</th>
          <!-- TODO: Add Actions column (Approve / Reject) -->
        </tr>
      </thead>
      <tbody>
        <tr v-for="item in requests" :key="item.id">
          <td>{{ item.employeeName }}</td>
          <td>{{ item.leaveType }}</td>
          <td>{{ item.startDate }} → {{ item.endDate }}</td>
          <td>{{ item.reason }}</td>
          <td>
            <span class="badge" :class="item.status.toLowerCase()">
              {{ item.status }}
            </span>
          </td>
        </tr>
      </tbody>
    </table>
  </section>
</template>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.requests-table {
  width: 100%;
  border-collapse: collapse;
}

.requests-table th,
.requests-table td {
  text-align: left;
  padding: 0.75rem;
  border-bottom: 1px solid #e5e7eb;
}

.badge {
  display: inline-block;
  padding: 0.2rem 0.5rem;
  border-radius: 9999px;
  font-size: 0.75rem;
  font-weight: 600;
}

.badge.pending {
  background-color: #fef3c7;
  color: #92400e;
}

.badge.approved {
  background-color: #d1fae5;
  color: #065f46;
}

.badge.rejected {
  background-color: #fee2e2;
  color: #991b1b;
}

.error {
  color: #dc2626;
}
</style>
