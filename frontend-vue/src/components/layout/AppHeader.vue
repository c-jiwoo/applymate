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
    <RouterLink to="/" class="logo">
      <span class="logo-mark" aria-hidden="true">
        <span class="briefcase-icon">
          <span></span>
        </span>
      </span>
      <span class="logo-word">
        <span>Apply</span><span>Mate</span>
      </span>
    </RouterLink>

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
  background: var(--color-surface);
  padding: 20px 40px;
  border-bottom: 1px solid var(--color-border);
}

.logo {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  flex: 0 0 auto;
  font-size: 24px;
  font-weight: 900;
  text-decoration: none;
  color: #2f55d4;
  letter-spacing: 0;
}

.logo-mark {
  position: relative;
  display: grid;
  width: 34px;
  height: 34px;
  place-items: center;
  border-radius: 8px;
  background:
    linear-gradient(135deg, rgb(255 255 255 / 16%), transparent 42%),
    #4169e1;
  box-shadow: 0 10px 22px rgb(37 99 235 / 24%);
}

.briefcase-icon {
  position: relative;
  display: block;
  width: 22px;
  height: 16px;
  border-radius: 4px;
  background: #fff;
  box-shadow: inset 0 -5px 0 rgb(255 255 255 / 78%);
}

.briefcase-icon::before {
  position: absolute;
  top: -6px;
  left: 50%;
  width: 10px;
  height: 7px;
  border: 3px solid #fff;
  border-bottom: 0;
  border-radius: 4px 4px 0 0;
  content: '';
  transform: translateX(-50%);
}

.briefcase-icon::after {
  position: absolute;
  top: 7px;
  left: 0;
  width: 22px;
  height: 2px;
  background: #4169e1;
  opacity: 0.28;
  content: '';
}

.briefcase-icon span {
  position: absolute;
  z-index: 1;
  top: 6px;
  left: 50%;
  width: 6px;
  height: 4px;
  border-radius: 0 0 2px 2px;
  background: #4169e1;
  opacity: 0.82;
  transform: translateX(-50%);
}

.logo-word span:first-child {
  color: #2f55d4;
}

.logo-word span:last-child {
  color: #2f55d4;
}

.nav {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}

.nav a {
  text-decoration: none;
  color: var(--color-text-soft);
}

.nav a.router-link-active {
  color: var(--color-primary);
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
  border: 1px solid var(--color-primary-border);
  background: var(--color-primary-soft);
  color: var(--color-primary-hover);
}

.auth-link.primary {
  border: 1px solid var(--color-primary);
  background: var(--color-primary);
  color: #fff;
  box-shadow: var(--shadow-action);
}

.logout-button {
  border: 1px solid var(--color-border);
  background: var(--color-surface);
  color: var(--color-text-soft);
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
  border-color: var(--color-primary-border);
  background: #dbeafe;
}

.auth-link.primary:hover {
  background: var(--color-primary-hover);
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
  border: 1px solid var(--color-border);
  border-radius: 8px;
  background: var(--color-surface);
  color: var(--color-text-soft);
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
  border-color: var(--color-primary-border);
  background: var(--color-primary-soft);
  color: var(--color-primary);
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
