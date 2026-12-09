<script setup lang="ts">
import { nextTick, onBeforeUnmount, ref, watch } from 'vue'
import AppIcon from './AppIcon.vue'

interface Props {
  open: boolean
  title: string
  message: string
  confirmLabel?: string
  cancelLabel?: string
  loadingLabel?: string
  variant?: 'danger' | 'primary'
  loading?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  confirmLabel: 'Confirm',
  cancelLabel: 'Cancel',
  loadingLabel: 'Processing...',
  variant: 'danger',
  loading: false,
})

const emit = defineEmits<{
  confirm: []
  cancel: []
}>()

const cancelButtonRef = ref<HTMLButtonElement | null>(null)
let previouslyFocused: HTMLElement | null = null

function handleCancel() {
  if (props.loading) return
  emit('cancel')
}

function handleConfirm() {
  if (props.loading) return
  emit('confirm')
}

function onKeydown(event: KeyboardEvent) {
  if (event.key === 'Escape' && props.open) {
    event.preventDefault()
    handleCancel()
  }
}

watch(
  () => props.open,
  async (isOpen) => {
    if (isOpen) {
      previouslyFocused = document.activeElement as HTMLElement | null
      window.addEventListener('keydown', onKeydown)
      await nextTick()
      cancelButtonRef.value?.focus()
    } else {
      window.removeEventListener('keydown', onKeydown)
      previouslyFocused?.focus?.()
      previouslyFocused = null
    }
  },
  { immediate: true },
)

onBeforeUnmount(() => {
  window.removeEventListener('keydown', onKeydown)
})
</script>

<template>
  <Teleport to="body">
    <div v-if="open" class="modal-backdrop" @click.self="handleCancel">
      <div
        class="modal-dialog"
        role="dialog"
        aria-modal="true"
        aria-labelledby="confirm-modal-title"
        aria-describedby="confirm-modal-message"
      >
        <div class="modal-head">
          <span class="modal-icon" :class="`icon-${variant}`" aria-hidden="true">
            <AppIcon :name="variant === 'danger' ? 'alert' : 'info'" :size="20" />
          </span>
          <div class="modal-copy">
            <h2 id="confirm-modal-title">{{ title }}</h2>
            <p id="confirm-modal-message">{{ message }}</p>
          </div>
        </div>

        <footer class="modal-actions">
          <button
            ref="cancelButtonRef"
            type="button"
            class="btn-ghost"
            :disabled="loading"
            @click="handleCancel"
          >
            {{ cancelLabel }}
          </button>
          <button
            type="button"
            :class="variant === 'danger' ? 'btn-danger' : 'btn-primary'"
            :disabled="loading"
            :aria-busy="loading"
            @click="handleConfirm"
          >
            <AppIcon v-if="loading" name="refresh" :size="14" class="spin" />
            <span>{{ loading ? loadingLabel : confirmLabel }}</span>
          </button>
        </footer>
      </div>
    </div>
  </Teleport>
</template>

<style scoped>
.modal-backdrop {
  position: fixed;
  inset: 0;
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 1rem;
  background: rgba(15, 23, 42, 0.48);
}

.modal-dialog {
  width: 100%;
  max-width: 440px;
  background: #ffffff;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 20px 45px rgba(15, 23, 42, 0.18);
  color: #1f2937;
  font-family: system-ui, -apple-system, 'Segoe UI', sans-serif;
  font-size: 0.95rem;
}

.modal-head {
  display: flex;
  align-items: flex-start;
  gap: 0.9rem;
}

.modal-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 2.25rem;
  height: 2.25rem;
  border-radius: 999px;
  flex-shrink: 0;
}

.icon-danger {
  background: #fee2e2;
  color: #dc2626;
}

.icon-primary {
  background: #dbeafe;
  color: #2563eb;
}

.modal-copy h2 {
  margin: 0 0 0.4rem;
  font-size: 1.1rem;
  font-weight: 700;
  color: #111827;
}

.modal-copy p {
  margin: 0;
  color: #4b5563;
  line-height: 1.5;
}

.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 0.6rem;
  margin-top: 1.5rem;
}

.btn-ghost,
.btn-danger,
.btn-primary {
  font: inherit;
  border-radius: 7px;
  padding: 0.5rem 1rem;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 0.4rem;
  white-space: nowrap;
}

.btn-ghost {
  border: 1px solid #d1d5db;
  background: #ffffff;
  color: #4b5563;
}

.btn-danger {
  border: 1px solid #dc2626;
  background: #dc2626;
  color: #ffffff;
  font-weight: 600;
}

.btn-primary {
  border: 1px solid #2563eb;
  background: #2563eb;
  color: #ffffff;
  font-weight: 600;
}

.btn-ghost:focus-visible,
.btn-danger:focus-visible,
.btn-primary:focus-visible {
  outline: 2px solid #2563eb;
  outline-offset: 2px;
}

button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.spin {
  animation: spin 0.9s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}
</style>
