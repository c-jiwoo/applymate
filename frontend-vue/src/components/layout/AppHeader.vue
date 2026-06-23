<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()
const isAdmin = computed(() => authStore.role === 'ADMIN')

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
      <RouterLink to="/cover-letters">자기소개서</RouterLink>
      <RouterLink to="/applications">지원내역</RouterLink>
      <RouterLink to="/resumes">이력관리</RouterLink>
      <RouterLink to="/files">파일관리</RouterLink>
      <RouterLink to="/mypage">마이페이지</RouterLink>
    </nav>

    <div class="auth-area">
      <template v-if="authStore.isLoggedIn">
        <RouterLink v-if="isAdmin" class="admin-link" to="/admin/jobs">
          공고관리
        </RouterLink>
        <RouterLink v-if="isAdmin" class="admin-link" to="/admin/users">
          회원관리
        </RouterLink>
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
  gap: 24px;
  padding: 20px 40px;
  border-bottom: 1px solid #e5e5e5;
}

.logo {
  flex: 0 0 auto;
  font-size: 24px;
  font-weight: 700;
  text-decoration: none;
  color: #222;
}

.nav {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}

.nav a,
.auth-area a {
  text-decoration: none;
  color: #333;
}

.nav a.router-link-active {
  color: #2563eb;
  font-weight: 800;
}

.auth-area {
  display: flex;
  align-items: center;
  flex: 0 0 auto;
  gap: 12px;
}

.admin-link {
  border-radius: 6px;
  background: #eff6ff;
  color: #1d4ed8;
  padding: 7px 10px;
  font-weight: 800;
}

button {
  cursor: pointer;
}

@media (max-width: 860px) {
  .header {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
