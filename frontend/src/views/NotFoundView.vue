<script setup>
import { computed } from 'vue'
import { RouterLink } from 'vue-router'
import AppIcon from '../components/AppIcon.vue'

const props = defineProps({
  /**
   * - "page": unknown URL
   * - "request": a request id that the backend reported as missing
   * - "invalid": a request id that is not a valid number (no backend call)
   */
  variant: {
    type: String,
    default: 'page',
  },
  /** Request id, used by the "request" variant in the message. */
  id: {
    type: [Number, String],
    default: null,
  },
})

const titleKey = computed(() => {
  if (props.variant === 'request') {
    return props.id != null ? 'notFound.requestTitleWithId' : 'notFound.requestTitle'
  }
  if (props.variant === 'invalid') return 'notFound.invalidTitle'
  return 'notFound.title'
})

const titleParams = computed(() => ({ id: props.id }))

const messageKey = computed(() => {
  if (props.variant === 'request') return 'notFound.requestMessage'
  if (props.variant === 'invalid') return 'notFound.invalidMessage'
  return 'notFound.message'
})
</script>

<template>
  <section class="not-found">
    <div class="panel">
      <p class="code" aria-hidden="true">404</p>
      <h1>{{ $t(titleKey, titleParams) }}</h1>
      <p class="message">{{ $t(messageKey) }}</p>
      <RouterLink to="/leave/leave-list" class="btn-primary">
        <AppIcon name="arrow-left" :size="16" />
        <span>{{ $t('notFound.back') }}</span>
      </RouterLink>
    </div>
  </section>
</template>

<style scoped>
.not-found {
  --ink: #1f2937;
  --muted: #6b7280;
  --paper: #ffffff;
  --rule: #e5e7eb;
  --accent: #2563eb;
  --accent-ink: #ffffff;

  max-width: 680px;
  margin: 0 auto;
  padding: 2.5rem 1.5rem 4rem;
  color: var(--ink);
  font-family: system-ui, -apple-system, 'Segoe UI', sans-serif;
  font-size: 0.95rem;
}

.panel {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  background: var(--paper);
  border: 1px solid var(--rule);
  border-radius: 12px;
  padding: 3.5rem 2rem;
}

.code {
  margin: 0;
  font-size: 4rem;
  font-weight: 700;
  line-height: 1;
  letter-spacing: -0.04em;
  color: var(--accent);
}

h1 {
  margin: 0.75rem 0 0;
  font-size: 1.75rem;
  font-weight: 700;
  letter-spacing: -0.025em;
  color: var(--ink);
}

.message {
  margin: 0.65rem 0 1.75rem;
  max-width: 30rem;
  color: var(--muted);
  line-height: 1.5;
}

.btn-primary {
  font: inherit;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 0.4rem;
  border: 1px solid var(--accent);
  border-radius: 7px;
  padding: 0.55rem 1.1rem;
  background: var(--accent);
  color: var(--accent-ink);
  font-weight: 700;
  text-decoration: none;
  cursor: pointer;
}

.btn-primary:hover {
  opacity: 0.92;
}

.btn-primary:focus-visible {
  outline: 2px solid var(--accent);
  outline-offset: 2px;
}

@media (max-width: 640px) {
  .not-found {
    padding: 1.5rem 1rem 3rem;
  }

  .panel {
    padding: 2.5rem 1.25rem;
  }

  .code {
    font-size: 3.25rem;
  }

  h1 {
    font-size: 1.5rem;
  }
}
</style>
