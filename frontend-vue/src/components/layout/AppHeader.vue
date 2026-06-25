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
    </nav>

    <div class="auth-area">
      <template v-if="authStore.isLoggedIn">
        <RouterLink v-if="isAdmin" class="admin-link" to="/admin/jobs">
          공고관리
        </RouterLink>
        <RouterLink v-if="isAdmin" class="admin-link" to="/admin/users">
          회원관리
        </RouterLink>
        <RouterLink class="user-name" to="/mypage">
          <span>{{ authStore.user?.name || '사용자' }}님</span>
          <span aria-hidden="true">›</span>
        </RouterLink>
        <button type="button" class="logout-button" @click="handleLogout">
          로그아웃
        </button>
      </template>

      <template v-else>
        <RouterLink class="auth-link secondary" to="/login">로그인</RouterLink>
        <RouterLink class="auth-link primary" to="/signup">회원가입</RouterLink>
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

.nav a {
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

.auth-area a {
  text-decoration: none;
}

.admin-link,
.auth-link,
.logout-button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-height: 34px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 800;
  line-height: 1;
  padding: 0 12px;
  transition:
    background 160ms ease,
    border-color 160ms ease,
    color 160ms ease,
    transform 160ms ease;
}

.admin-link,
.auth-link.secondary {
  border: 1px solid #dbeafe;
  background: #eff6ff;
  color: #1d4ed8;
}

.auth-link.primary {
  border: 1px solid #2563eb;
  background: #2563eb;
  color: #fff;
  box-shadow: 0 8px 18px rgb(37 99 235 / 18%);
}

.logout-button {
  border: 1px solid #e5e7eb;
  background: #fff;
  color: #374151;
  font: inherit;
  cursor: pointer;
}

.admin-link:hover,
.auth-link:hover,
.logout-button:hover {
  transform: translateY(-1px);
}

.admin-link:hover,
.auth-link.secondary:hover {
  border-color: #bfdbfe;
  background: #dbeafe;
}

.auth-link.primary:hover {
  background: #1d4ed8;
}

.logout-button:hover {
  border-color: #cbd5e1;
  background: #f8fafc;
}

.user-name {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  min-height: 34px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
  color: #374151;
  font-size: 14px;
  font-weight: 800;
  line-height: 1;
  padding: 0 12px;
  text-decoration: none;
  transition:
    background 160ms ease,
    border-color 160ms ease,
    color 160ms ease,
    transform 160ms ease;
}

.user-name:hover {
  border-color: #bfdbfe;
  background: #eff6ff;
  color: #2563eb;
  transform: translateY(-1px);
}

button {
  cursor: pointer;
}

@media (max-width: 860px) {
  .header {
    align-items: flex-start;
    flex-direction: column;
  }

  .auth-area {
    flex-wrap: wrap;
  }
}
</style>
