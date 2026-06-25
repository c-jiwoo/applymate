<script setup>
import { RouterView } from 'vue-router'
import AppHeader from '@/components/layout/AppHeader.vue'
</script>

<template>
  <AppHeader />

  <main class="main">
    <RouterView />
  </main>
</template>

<style scoped>
.main {
  max-width: 1080px;
  margin: 0 auto;
  padding: 40px 24px;
  color: var(--color-text);
}
</style>
