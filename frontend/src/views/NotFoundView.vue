<script setup>
import { computed } from 'vue'
import { RouterLink } from 'vue-router'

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
    <p class="code" aria-hidden="true">404</p>
    <h1>{{ $t(titleKey, titleParams) }}</h1>
    <p class="message">{{ $t(messageKey) }}</p>
    <RouterLink to="/leave/leave-list" class="btn">
      {{ $t('notFound.back') }}
    </RouterLink>
  </section>
</template>

<style scoped>
.not-found {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  padding: 5rem 1.5rem;
  color: var(--ink, #1d2320);
}

.code {
  margin: 0;
  font-family: Georgia, 'Iowan Old Style', 'Palatino Linotype', serif;
  font-size: 4rem;
  line-height: 1;
  color: #2f5d50;
  opacity: 0.35;
}

h1 {
  margin: 0.5rem 0 0;
  font-family: Georgia, 'Iowan Old Style', 'Palatino Linotype', serif;
  font-size: 1.6rem;
  font-weight: 500;
}

.message {
  margin: 0.75rem 0 1.5rem;
  max-width: 32rem;
  color: #6b716d;
}

.btn {
  font: inherit;
  border: 1px solid #2f5d50;
  border-radius: 4px;
  padding: 0.5rem 1rem;
  background: #2f5d50;
  color: #fff;
  text-decoration: none;
}

.btn:focus-visible {
  outline: 2px solid #2f5d50;
  outline-offset: 2px;
}
</style>
