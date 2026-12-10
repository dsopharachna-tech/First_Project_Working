<script setup lang="ts">
import { reactive, ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import AppIcon from '../../../components/AppIcon.vue'
import { useLeaveRequestStore } from '../../../store/modules/LeaveRequestModule'
import {
  LEAVE_TYPES,
  LEAVE_TYPE_LABEL_KEYS,
  REASON_MAX,
} from '../../../shared/constants/leave-request'
import type { LeaveType } from '../../../shared/type/leave-request'

interface LeaveFormState {
  employeeName: string
  leaveType: LeaveType | ''
  startDate: string
  endDate: string
  reason: string
}

const router = useRouter()
const store = useLeaveRequestStore()
const { t } = useI18n()

const form = reactive<LeaveFormState>({
  employeeName: '',
  leaveType: '',
  startDate: '',
  endDate: '',
  reason: '',
})

// Client-side errors, keyed by field name
const clientErrors = reactive<Record<string, string>>({})
// Errors returned from the backend, keyed by field name
const serverErrors = reactive<Record<string, string>>({})
const formError = ref('')
const submitting = ref(false)

const reasonLength = computed(() => form.reason.trim().length)

function validate(): boolean {
  Object.keys(clientErrors).forEach((k) => delete clientErrors[k])

  if (!form.employeeName.trim()) clientErrors.employeeName = t('leave.form.errors.employeeName')
  if (!form.leaveType) clientErrors.leaveType = t('leave.form.errors.leaveType')
  if (!form.startDate) clientErrors.startDate = t('leave.form.errors.startDate')
  if (!form.endDate) clientErrors.endDate = t('leave.form.errors.endDate')

  if (form.startDate && form.endDate && form.endDate < form.startDate) {
    clientErrors.endDate = t('leave.form.errors.endBeforeStart')
  }

  if (!form.reason.trim()) {
    clientErrors.reason = t('leave.form.errors.reason')
  } else if (reasonLength.value > REASON_MAX) {
    clientErrors.reason = t('leave.form.errors.reasonMax', { max: REASON_MAX })
  }

  return Object.keys(clientErrors).length === 0
}

function clearServerError(field: string) {
  delete serverErrors[field]
}

function fieldError(field: string): string {
  return clientErrors[field] || serverErrors[field] || ''
}

async function onSubmit() {
  if (submitting.value) return
  formError.value = ''
  Object.keys(serverErrors).forEach((k) => delete serverErrors[k])

  if (!validate()) return

  submitting.value = true
  try {
    await store.createRequest({
      employeeName: form.employeeName.trim(),
      leaveType: form.leaveType as LeaveType,
      startDate: form.startDate,
      endDate: form.endDate,
      reason: form.reason.trim(),
    })
    router.push({ path: '/leave/leave-list', query: { created: '1' } })
  } catch (err) {
    // Store normalizes backend errors to { fieldErrors, message }
    const fieldErrors =
      (err as { fieldErrors?: Record<string, string> })?.fieldErrors || {}
    Object.entries(fieldErrors).forEach(([field, msg]) => {
      serverErrors[field] = msg
    })
    formError.value = Object.keys(fieldErrors).length
      ? t('leave.form.errors.fixFields')
      : (err as Error)?.message || t('leave.form.errors.submitFailed')
  } finally {
    submitting.value = false
  }
}

function onCancel() {
  router.push('/leave/leave-list')
}
</script>

<template>
  <section class="leave-form">
    <header class="page-head">
      <p class="crumb">
        <RouterLink to="/leave/leave-list">{{ $t('leave.form.crumbList') }}</RouterLink>
        <span aria-hidden="true"> / </span>
        {{ $t('leave.form.crumbNew') }}
      </p>
      <h1>{{ $t('leave.form.title') }}</h1>
    </header>

    <p v-if="formError" class="form-error" role="alert">{{ formError }}</p>

    <form novalidate class="card" @submit.prevent="onSubmit">
      <div class="grid">
        <div class="field full" :class="{ invalid: fieldError('employeeName') }">
          <label for="employeeName">{{ $t('leave.form.employeeName') }}</label>
          <input
            id="employeeName"
            v-model="form.employeeName"
            type="text"
            autocomplete="name"
            :aria-invalid="!!fieldError('employeeName')"
            aria-describedby="err-employeeName"
            @input="clearServerError('employeeName')"
          />
          <p v-if="fieldError('employeeName')" id="err-employeeName" class="field-error">
            {{ fieldError('employeeName') }}
          </p>
        </div>

        <div class="field full" :class="{ invalid: fieldError('leaveType') }">
          <label for="leaveType">{{ $t('leave.form.leaveType') }}</label>
          <select
            id="leaveType"
            v-model="form.leaveType"
            :aria-invalid="!!fieldError('leaveType')"
            aria-describedby="err-leaveType"
            @change="clearServerError('leaveType')"
          >
            <option value="" disabled>{{ $t('leave.form.selectType') }}</option>
            <option v-for="type in LEAVE_TYPES" :key="type" :value="type">
              {{ $t(LEAVE_TYPE_LABEL_KEYS[type]) }}
            </option>
          </select>
          <p v-if="fieldError('leaveType')" id="err-leaveType" class="field-error">
            {{ fieldError('leaveType') }}
          </p>
        </div>

        <div class="field" :class="{ invalid: fieldError('startDate') }">
          <label for="startDate">{{ $t('leave.form.startDate') }}</label>
          <input
            id="startDate"
            v-model="form.startDate"
            type="date"
            :aria-invalid="!!fieldError('startDate')"
            aria-describedby="err-startDate"
            @input="clearServerError('startDate')"
          />
          <p v-if="fieldError('startDate')" id="err-startDate" class="field-error">
            {{ fieldError('startDate') }}
          </p>
        </div>

        <div class="field" :class="{ invalid: fieldError('endDate') }">
          <label for="endDate">{{ $t('leave.form.endDate') }}</label>
          <input
            id="endDate"
            v-model="form.endDate"
            type="date"
            :min="form.startDate || undefined"
            :aria-invalid="!!fieldError('endDate')"
            aria-describedby="err-endDate"
            @input="clearServerError('endDate')"
          />
          <p v-if="fieldError('endDate')" id="err-endDate" class="field-error">
            {{ fieldError('endDate') }}
          </p>
        </div>

        <div class="field full" :class="{ invalid: fieldError('reason') }">
          <label for="reason">{{ $t('leave.form.reason') }}</label>
          <textarea
            id="reason"
            v-model="form.reason"
            rows="4"
            :aria-invalid="!!fieldError('reason')"
            aria-describedby="err-reason count-reason"
            @input="clearServerError('reason')"
          />
          <div class="field-foot">
            <p v-if="fieldError('reason')" id="err-reason" class="field-error">
              {{ fieldError('reason') }}
            </p>
            <span id="count-reason" class="count" :class="{ over: reasonLength > REASON_MAX }">
              {{ reasonLength }}/{{ REASON_MAX }}
            </span>
          </div>
        </div>
      </div>

      <footer class="actions">
        <button type="button" class="btn-ghost" :disabled="submitting" @click="onCancel">
          {{ $t('leave.form.cancel') }}
        </button>
        <button type="submit" class="btn-primary" :disabled="submitting" :aria-busy="submitting">
          {{ submitting ? $t('leave.form.submitting') : $t('leave.form.submit') }}
        </button>
      </footer>
    </form>
  </section>
</template>

<style scoped>
.leave-form {
  --ink: #1f2937;
  --muted: #6b7280;
  --paper: #ffffff;
  --rule: #e5e7eb;
  --accent: #2563eb;
  --accent-ink: #ffffff;
  --danger: #991b1b;

  max-width: 680px;
  margin: 0 auto;
  padding: 2.5rem 1.5rem 4rem;
  color: var(--ink);
  font-family: system-ui, -apple-system, 'Segoe UI', sans-serif;
  font-size: 0.95rem;
}

.page-head {
  margin-bottom: 1.75rem;
}

.crumb {
  margin: 0 0 0.25rem;
  color: var(--muted);
  font-size: 0.85rem;
}

.crumb a {
  color: var(--muted);
  text-decoration: none;
  border-bottom: 1px solid transparent;
}

.crumb a:hover {
  color: var(--accent);
  border-bottom-color: var(--accent);
}

h1 {
  margin: 0;
  font-size: 2rem;
  font-weight: 700;
  letter-spacing: -0.025em;
}

.card {
  background: var(--paper);
  border: 1px solid var(--rule);
  border-radius: 12px;
  padding: 1.5rem;
}

.grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1.1rem 1rem;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
}

.field.full {
  grid-column: 1 / -1;
}

label {
  font-weight: 500;
}

input,
select,
textarea {
  font: inherit;
  padding: 0.55rem 0.65rem;
  border: 1px solid var(--rule);
  border-radius: 8px;
  background: #fff;
  color: var(--ink);
}

textarea {
  resize: vertical;
  min-height: 6rem;
}

input:focus-visible,
select:focus-visible,
textarea:focus-visible,
button:focus-visible,
a:focus-visible {
  outline: 3px solid #bfdbfe;
  outline-offset: 2px;
  border-color: var(--accent);
}

.field.invalid input,
.field.invalid select,
.field.invalid textarea {
  border-color: var(--danger);
}

.field-foot {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
}

.field-error {
  margin: 0;
  color: var(--danger);
  font-size: 0.85rem;
}

.count {
  margin-left: auto;
  color: var(--muted);
  font-size: 0.8rem;
  font-variant-numeric: tabular-nums;
}

.count.over {
  color: var(--danger);
}

.actions {
  display: flex;
  justify-content: flex-end;
  gap: 0.6rem;
  margin-top: 1.5rem;
  padding-top: 1.25rem;
  border-top: 1px solid var(--rule);
}

.btn-primary,
.btn-ghost {
  font: inherit;
  padding: 0.55rem 1.1rem;
  border-radius: 7px;
  cursor: pointer;
}

.btn-primary {
  border: 1px solid var(--accent);
  background: var(--accent);
  color: var(--accent-ink);
  font-weight: 700;
}

.btn-ghost {
  border: 1px solid #d1d5db;
  background: #fff;
  color: #4b5563;
}

button:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

.form-error {
  margin: 0 0 1rem;
  padding: 0.7rem 1rem;
  border-radius: 8px;
  background: #fee2e2;
  color: #991b1b;
}

@media (max-width: 560px) {
  .grid {
    grid-template-columns: 1fr;
  }
}
</style>
