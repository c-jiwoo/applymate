<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const form = reactive({
  loginId: '',
  password: '',
})

const errorMessage = ref('')
const isSubmitting = ref(false)

const handleSubmit = async () => {
  errorMessage.value = ''
  isSubmitting.value = true

  try {
    await authStore.login(form)

    const redirectPath = route.query.redirect || '/'
    router.replace(redirectPath)
  } catch (error) {
    errorMessage.value =
      error.response?.data?.message ||
      '아이디 또는 비밀번호를 확인해주세요.'
  } finally {
    isSubmitting.value = false
  }
}
</script>

<template>
  <section class="login-page">
    <div class="auth-panel">
      <div class="auth-header">
        <p>Welcome Back</p>
        <h1>로그인</h1>
      </div>

      <form class="form" @submit.prevent="handleSubmit">
        <label>
          아이디
          <input
            v-model.trim="form.loginId"
            type="text"
            placeholder="아이디를 입력하세요"
            autocomplete="username"
            required
          />
        </label>

        <label>
          비밀번호
          <input
            v-model="form.password"
            type="password"
            placeholder="비밀번호를 입력하세요"
            autocomplete="current-password"
            required
          />
        </label>

        <button type="submit" :disabled="isSubmitting">
          {{ isSubmitting ? '로그인 중...' : '로그인' }}
        </button>

        <p v-if="errorMessage" class="error-message">
          {{ errorMessage }}
        </p>
      </form>
    </div>
  </section>
</template>

<style scoped>
.login-page {
  display: grid;
  place-items: start center;
  min-height: calc(100vh - 96px);
  padding: 48px 16px;
  color: var(--color-text);
}

.auth-panel {
  width: min(100%, 420px);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  background: var(--color-surface);
  box-shadow: var(--shadow-card);
  padding: 28px;
}

.auth-header {
  margin-bottom: 24px;
}

.auth-header p {
  margin: 0 0 6px;
  color: var(--color-primary);
  font-size: 13px;
  font-weight: 800;
}

.auth-header h1 {
  margin: 0;
  font-size: 28px;
  line-height: 1.25;
}

.form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

label {
  display: flex;
  flex-direction: column;
  gap: 8px;
  color: var(--color-text-soft);
  font-size: 14px;
  font-weight: 800;
}

input {
  box-sizing: border-box;
  width: 100%;
  border: 1px solid #d1d5db;
  border-radius: var(--radius-md);
  color: var(--color-text);
  font: inherit;
  padding: 12px;
  transition:
    border-color 160ms ease,
    box-shadow 160ms ease;
}

input:focus {
  outline: none;
  border-color: var(--color-primary);
  box-shadow: 0 0 0 3px rgb(37 99 235 / 14%);
}

button {
  border: 0;
  border-radius: var(--radius-md);
  background: var(--color-primary);
  color: #fff;
  font: inherit;
  font-weight: 800;
  padding: 12px 16px;
  cursor: pointer;
  box-shadow: var(--shadow-action);
  transition:
    background 160ms ease,
    transform 160ms ease,
    box-shadow 160ms ease;
}

button:hover:not(:disabled) {
  background: var(--color-primary-hover);
  transform: translateY(-1px);
  box-shadow: 0 14px 24px rgb(37 99 235 / 22%);
}

button:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.error-message {
  margin: 0;
  border-radius: var(--radius-md);
  background: var(--color-danger-soft);
  color: var(--color-danger);
  font-size: 14px;
  font-weight: 700;
  padding: 10px 12px;
}

@media (max-width: 520px) {
  .auth-panel {
    padding: 22px;
  }
}
</style>
