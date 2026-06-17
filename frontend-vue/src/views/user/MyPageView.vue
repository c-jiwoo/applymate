<script setup>
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
</script>

<template>
  <section>
    <h1>마이페이지</h1>

    <div class="card">
      <p><strong>이름</strong> {{ authStore.user?.name }}</p>
      <p><strong>회원 ID</strong> {{ authStore.user?.userId }}</p>
      <p><strong>권한</strong> {{ authStore.user?.role }}</p>
    </div>
  </section>
</template>

<style scoped>
.card {
  padding: 20px;
  border: 1px solid #ddd;
  border-radius: 12px;
}
</style>
