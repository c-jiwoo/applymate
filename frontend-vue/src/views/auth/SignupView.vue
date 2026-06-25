<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import NotificationModal from '@/components/common/NotificationModal.vue'
import { useNotification } from '@/composables/useNotification'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()
const { notification, notify, closeNotification } = useNotification()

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
const shouldRedirectAfterNotification = ref(false)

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
    shouldRedirectAfterNotification.value = true
    notify('회원가입이 완료되었습니다.', '가입 완료')
  } catch (error) {
    errorMessage.value = getErrorMessage(error, '회원가입에 실패했습니다.')
  } finally {
    isSubmitting.value = false
  }
}

const closeSignupNotification = () => {
  closeNotification()

  if (shouldRedirectAfterNotification.value) {
    shouldRedirectAfterNotification.value = false
    router.replace('/login')
  }
}
</script>

<template>
  <section class="signup-page">
    <div class="auth-panel">
      <div class="auth-header">
        <p>Join ApplyMate</p>
        <h1>회원가입</h1>
      </div>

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

        <button class="submit-button" type="submit" :disabled="!canSubmit">
          {{ isSubmitting ? '가입 중...' : '회원가입' }}
        </button>

        <p v-if="errorMessage" class="error-message form-message">
          {{ errorMessage }}
        </p>
      </form>
    </div>

    <NotificationModal
      :open="notification.open"
      :title="notification.title"
      :message="notification.message"
      @close="closeSignupNotification"
    />
  </section>
</template>

<style scoped>
.signup-page {
  display: grid;
  place-items: start center;
  min-height: calc(100vh - 96px);
  padding: 48px 16px;
  color: var(--color-text);
}

.auth-panel {
  width: min(100%, 460px);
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
  font: inherit;
  font-weight: 800;
  padding: 12px 14px;
  cursor: pointer;
  transition:
    background 160ms ease,
    border-color 160ms ease,
    color 160ms ease,
    transform 160ms ease,
    box-shadow 160ms ease;
}

button:hover:not(:disabled) {
  transform: translateY(-1px);
}

.check-row {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 108px;
  gap: 8px;
}

.secondary-button {
  border: 1px solid var(--color-primary-border);
  background: var(--color-primary-soft);
  color: var(--color-primary-hover);
}

.secondary-button:hover:not(:disabled) {
  border-color: var(--color-primary-border);
  background: #dbeafe;
}

.submit-button {
  background: var(--color-primary);
  color: #fff;
  box-shadow: var(--shadow-action);
}

.submit-button:hover:not(:disabled) {
  background: var(--color-primary-hover);
  box-shadow: 0 14px 24px rgb(37 99 235 / 22%);
}

.check-message {
  font-size: 13px;
  font-weight: 700;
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
  color: var(--color-danger);
}

.success-message {
  color: var(--color-success);
}

.form-message {
  border-radius: var(--radius-md);
  background: var(--color-danger-soft);
  font-size: 14px;
  font-weight: 700;
  padding: 10px 12px;
}

@media (max-width: 520px) {
  .auth-panel {
    padding: 22px;
  }

  .check-row {
    grid-template-columns: 1fr;
  }
}
</style>
