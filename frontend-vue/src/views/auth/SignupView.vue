<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const form = reactive({
  loginId: '',
  email: '',
  password: '',
  name: '',
  phone: '',
  preferredJob: '',
  role: 'USER',
})

const errorMessage = ref('')
const isSubmitting = ref(false)

const handleSubmit = async () => {
  errorMessage.value = ''
  isSubmitting.value = true

  try {
    await authStore.signup(form)
    alert('회원가입이 완료되었습니다.')
    router.replace('/login')
  } catch (error) {
    errorMessage.value =
      error.response?.data?.message || '회원가입에 실패했습니다.'
  } finally {
    isSubmitting.value = false
  }
}
</script>

<template>
  <section class="signup-page">
    <h1>회원가입</h1>

    <form class="form" @submit.prevent="handleSubmit">
      <label>
        아이디
        <input v-model.trim="form.loginId" required />
      </label>

      <label>
        이메일
        <input v-model.trim="form.email" type="email" required />
      </label>

      <label>
        비밀번호
        <input
          v-model="form.password"
          type="password"
          autocomplete="new-password"
          required
        />
      </label>

      <label>
        이름
        <input v-model.trim="form.name" required />
      </label>

      <label>
        전화번호
        <input
          v-model.trim="form.phone"
          type="tel"
          placeholder="010-1234-5678"
        />
      </label>

      <label>
        희망 직무
        <input v-model.trim="form.preferredJob" placeholder="백엔드" />
      </label>

      <button type="submit" :disabled="isSubmitting">
        {{ isSubmitting ? '가입 중...' : '회원가입' }}
      </button>

      <p v-if="errorMessage" class="error-message">
        {{ errorMessage }}
      </p>
    </form>
  </section>
</template>

<style scoped>
.signup-page {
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

input,
button {
  padding: 10px;
}

button {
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