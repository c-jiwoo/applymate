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
    <h1>로그인</h1>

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
  </section>
</template>

<style scoped>
.login-page {
  max-width: 400px;
  margin: 0 auto;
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
}

input {
  padding: 10px;
}

button {
  padding: 10px;
  cursor: pointer;
}

button:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.error-message {
  margin: 0;
  color: #d32f2f;
}
</style>
