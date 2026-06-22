<script setup>
import { computed, reactive, ref, watch } from 'vue'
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
const loginIdCheckMessage = ref('')
const emailCheckMessage = ref('')
const isCheckingLoginId = ref(false)
const isCheckingEmail = ref(false)
const isLoginIdAvailable = ref(false)
const isEmailAvailable = ref(false)

const getErrorMessage = (error, fallbackMessage) =>
  error.response?.data?.message || fallbackMessage

const canSubmit = computed(
  () =>
    isLoginIdAvailable.value &&
    isEmailAvailable.value &&
    !isCheckingLoginId.value &&
    !isCheckingEmail.value &&
    !isSubmitting.value,
)

watch(
  () => form.loginId,
  () => {
    isLoginIdAvailable.value = false
    loginIdCheckMessage.value = ''
  },
)

watch(
  () => form.email,
  () => {
    isEmailAvailable.value = false
    emailCheckMessage.value = ''
  },
)

const checkLoginId = async () => {
  loginIdCheckMessage.value = ''
  errorMessage.value = ''

  if (!form.loginId) {
    loginIdCheckMessage.value = '아이디를 입력해주세요.'
    return
  }

  isCheckingLoginId.value = true

  try {
    const isDuplicate = await authStore.checkLoginIdDuplicate(form.loginId)
    isLoginIdAvailable.value = !isDuplicate
    loginIdCheckMessage.value = isDuplicate
      ? '이미 사용 중인 아이디입니다.'
      : '사용 가능한 아이디입니다.'
  } catch (error) {
    isLoginIdAvailable.value = false
    loginIdCheckMessage.value = getErrorMessage(
      error,
      '아이디 중복 확인에 실패했습니다.',
    )
  } finally {
    isCheckingLoginId.value = false
  }
}

const checkEmail = async () => {
  emailCheckMessage.value = ''
  errorMessage.value = ''

  if (!form.email) {
    emailCheckMessage.value = '이메일을 입력해주세요.'
    return
  }

  isCheckingEmail.value = true

  try {
    const isDuplicate = await authStore.checkEmailDuplicate(form.email)
    isEmailAvailable.value = !isDuplicate
    emailCheckMessage.value = isDuplicate
      ? '이미 사용 중인 이메일입니다.'
      : '사용 가능한 이메일입니다.'
  } catch (error) {
    isEmailAvailable.value = false
    emailCheckMessage.value = getErrorMessage(
      error,
      '이메일 중복 확인에 실패했습니다.',
    )
  } finally {
    isCheckingEmail.value = false
  }
}

const handleSubmit = async () => {
  errorMessage.value = ''

  if (!isLoginIdAvailable.value || !isEmailAvailable.value) {
    errorMessage.value = '아이디와 이메일 중복 확인을 완료해주세요.'
    return
  }

  isSubmitting.value = true

  try {
    await authStore.signup(form)
    alert('회원가입이 완료되었습니다.')
    router.replace('/login')
  } catch (error) {
    errorMessage.value = getErrorMessage(error, '회원가입에 실패했습니다.')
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
        <div class="check-row">
          <input v-model.trim="form.loginId" required />
          <button
            type="button"
            class="secondary-button"
            :disabled="isCheckingLoginId || !form.loginId"
            @click="checkLoginId"
          >
            {{ isCheckingLoginId ? '확인 중...' : '중복 체크' }}
          </button>
        </div>
        <span
          v-if="loginIdCheckMessage"
          :class="[
            'check-message',
            isLoginIdAvailable ? 'success-message' : 'error-message',
          ]"
        >
          {{ loginIdCheckMessage }}
        </span>
      </label>

      <label>
        이메일
        <div class="check-row">
          <input v-model.trim="form.email" type="email" required />
          <button
            type="button"
            class="secondary-button"
            :disabled="isCheckingEmail || !form.email"
            @click="checkEmail"
          >
            {{ isCheckingEmail ? '확인 중...' : '중복 체크' }}
          </button>
        </div>
        <span
          v-if="emailCheckMessage"
          :class="[
            'check-message',
            isEmailAvailable ? 'success-message' : 'error-message',
          ]"
        >
          {{ emailCheckMessage }}
        </span>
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

      <button type="submit" :disabled="!canSubmit">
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

input {
  box-sizing: border-box;
  width: 100%;
}

button {
  cursor: pointer;
}

.check-row {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 104px;
  gap: 8px;
}

.secondary-button {
  background: #374151;
  color: #fff;
  border: 0;
}

.check-message {
  font-size: 13px;
}

button:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.error-message,
.success-message {
  margin: 0;
}

.error-message {
  color: #d32f2f;
}

.success-message {
  color: #047857;
}

@media (max-width: 520px) {
  .check-row {
    grid-template-columns: 1fr;
  }
}
</style>
