<script setup>
import { useAuthStore } from '@/stores/auth'
import { useRouter } from 'vue-router'

const router = useRouter()
const authStore = useAuthStore()

const handleLogout = async () => {
  await authStore.logout()
  router.replace('/login')
}
</script>

<template>
  <header class="header">
    <RouterLink to="/" class="logo">ApplyMate</RouterLink>

    <nav class="nav">
      <RouterLink to="/jobs">채용공고</RouterLink>
      <RouterLink to="/experiences">경험관리</RouterLink>
      <RouterLink to="/mypage">마이페이지</RouterLink>
    </nav>

    <div class="auth-area">
      <template v-if="authStore.isLoggedIn">
        <span>{{ authStore.user?.name || '사용자' }}님</span>
        <button type="button" @click="handleLogout">로그아웃</button>
      </template>

      <template v-else>
        <RouterLink to="/login">로그인</RouterLink>
        <RouterLink to="/signup">회원가입</RouterLink>
      </template>
    </div>
  </header>
</template>

<style scoped>
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 40px;
  border-bottom: 1px solid #e5e5e5;
}

.logo {
  font-size: 24px;
  font-weight: 700;
  text-decoration: none;
  color: #222;
}

.nav {
  display: flex;
  gap: 20px;
}

.nav a,
.auth-area a {
  text-decoration: none;
  color: #333;
}

.auth-area {
  display: flex;
  align-items: center;
  gap: 12px;
}

button {
  cursor: pointer;
}
</style>