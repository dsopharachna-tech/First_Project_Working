<script setup>
import { useI18n } from 'vue-i18n'
import { RouterLink, RouterView } from 'vue-router'
import AppIcon from './components/AppIcon.vue'
import { SUPPORTED_LOCALES, setLocale } from './i18n'

const { locale } = useI18n()

function onLocaleChange(event) {
  setLocale(event.target.value)
}
</script>

<template>
  <div class="app-shell">
    <header class="app-header">
      <div class="brand">
        <span class="brand-mark" aria-hidden="true"></span>
        <h1>{{ $t('app.title') }}</h1>
      </div>
      <div class="app-nav">
        <nav class="app-nav__links" :aria-label="$t('app.mainNavigation')">
          <RouterLink to="/leave/leave-list" class="nav-link">
            <AppIcon name="list" :size="16" />
            <span>{{ $t('app.nav.list') }}</span>
          </RouterLink>
          <RouterLink to="/leave/new" class="nav-link nav-cta">
            <AppIcon name="plus" :size="16" />
            <span>{{ $t('app.nav.new') }}</span>
          </RouterLink>
        </nav>
        <label class="lang">
          <span class="sr-only">{{ $t('app.language') }}</span>
          <select :value="locale" @change="onLocaleChange">
            <option v-for="item in SUPPORTED_LOCALES" :key="item.value" :value="item.value">
              {{ item.label }}
            </option>
          </select>
        </label>
      </div>
    </header>

    <main class="app-main">
      <RouterView />
    </main>
  </div>
</template>

<style scoped>
.app-shell {
  --ink: #1d2320;
  --muted: #6b716d;
  --rule: #e4e1d9;
  --accent: #2f5d50;

  min-height: 100vh;
  background: #f5f3ee;
  color: var(--ink);
  font-family: system-ui, -apple-system, 'Segoe UI', sans-serif;
}

.app-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 1rem;
  max-width: 1080px;
  margin: 0 auto;
  padding: 1.25rem 1.5rem;
  border-bottom: 1px solid var(--rule);
}

.brand {
  display: flex;
  align-items: center;
  gap: 0.6rem;
}

.brand-mark {
  width: 0.7rem;
  height: 0.7rem;
  border-radius: 50%;
  background: var(--accent);
}

.brand h1 {
  margin: 0;
  font-family: Georgia, 'Iowan Old Style', 'Palatino Linotype', serif;
  font-size: 1.35rem;
  font-weight: 500;
}

.app-nav {
  display: flex;
  align-items: center;
  gap: 1.25rem;
}

.app-nav__links {
  display: flex;
  align-items: center;
  gap: 1.25rem;
}

.lang select {
  font: inherit;
  padding: 0.35rem 0.5rem;
  border: 1px solid var(--rule);
  border-radius: 4px;
  background: #fff;
  color: var(--ink);
}

.sr-only {
  position: absolute;
  width: 1px;
  height: 1px;
  padding: 0;
  margin: -1px;
  overflow: hidden;
  clip: rect(0, 0, 0, 0);
  white-space: nowrap;
  border: 0;
}

.nav-link {
  display: inline-flex;
  align-items: center;
  gap: 0.45rem;
  color: var(--muted);
  text-decoration: none;
  font-weight: 500;
  padding: 0.3rem 0;
  border-bottom: 2px solid transparent;
}

.nav-link:hover {
  color: var(--ink);
}

.nav-link.router-link-active {
  color: var(--ink);
  border-bottom-color: var(--accent);
}

.nav-cta {
  color: #fff;
  background: var(--accent);
  padding: 0.45rem 0.9rem;
  border-radius: 4px;
  border-bottom: none;
}

.nav-cta:hover,
.nav-cta.router-link-active {
  color: #fff;
  opacity: 0.92;
  border-bottom: none;
}

.nav-link:focus-visible {
  outline: 2px solid var(--accent);
  outline-offset: 3px;
  border-radius: 2px;
}

.app-main {
  max-width: 1080px;
  margin: 0 auto;
}
</style>