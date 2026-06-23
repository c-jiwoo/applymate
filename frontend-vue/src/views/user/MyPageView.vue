<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import ConfirmModal from '@/components/common/ConfirmModal.vue'
import NotificationModal from '@/components/common/NotificationModal.vue'
import { useConfirm } from '@/composables/useConfirm'
import { useNotification } from '@/composables/useNotification'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const isLoading = ref(true)
const isSavingProfile = ref(false)
const isCheckingEmail = ref(false)
const isChangingPassword = ref(false)
const isDeletingAccount = ref(false)
const errorMessage = ref('')
const profileMessage = ref('')
const emailCheckMessage = ref('')
const passwordMessage = ref('')
const passwordErrorMessage = ref('')
const originalEmail = ref('')
const originalProfile = ref(null)
const checkedEmail = ref('')
const isEmailChecked = ref(false)
const { confirmation, confirm, confirmAction, cancelConfirm } = useConfirm()
const { notification, notify, closeNotification } = useNotification()

const profileForm = reactive({
  email: '',
  name: '',
  phone: '',
  preferredJob: '',
})

const passwordForm = reactive({
  currentPassword: '',
  newPassword: '',
  newPasswordConfirm: '',
})

const userInitial = computed(() => authStore.user?.name?.charAt(0) || 'U')
const isEmailChanged = computed(() => profileForm.email !== originalEmail.value)
const profilePayload = computed(() => ({
  email: profileForm.email,
  name: profileForm.name,
  phone: profileForm.phone || null,
  preferredJob: profileForm.preferredJob || null,
}))
const hasProfileChanges = computed(() => {
  if (!originalProfile.value) return false

  return Object.entries(profilePayload.value).some(
    ([key, value]) => value !== originalProfile.value[key],
  )
})
const canSaveProfile = computed(
  () =>
    !isSavingProfile.value &&
    hasProfileChanges.value &&
    (!isEmailChanged.value ||
      (isEmailChecked.value && checkedEmail.value === profileForm.email)),
)

const syncProfileForm = () => {
  const user = authStore.user

  if (!user) return

  profileForm.email = user.email || ''
  profileForm.name = user.name || ''
  profileForm.phone = user.phone || ''
  profileForm.preferredJob = user.preferredJob || ''
  originalEmail.value = profileForm.email
  originalProfile.value = { ...profilePayload.value }
  checkedEmail.value = profileForm.email
  isEmailChecked.value = true
}

const getErrorMessage = (error, fallbackMessage) =>
  error.response?.data?.message || fallbackMessage

watch(
  () => profileForm.email,
  (email) => {
    profileMessage.value = ''

    if (email === checkedEmail.value) return

    isEmailChecked.value = false
    emailCheckMessage.value = ''
  },
)

watch([profileMessage, passwordMessage], ([profile, password]) => {
  const message = profile || password
  if (message) notify(message)
})

onMounted(async () => {
  try {
    await authStore.fetchMyInfo()
    syncProfileForm()
  } catch (error) {
    errorMessage.value = getErrorMessage(
      error,
      '회원 정보를 불러오지 못했습니다.',
    )
  } finally {
    isLoading.value = false
  }
})

const handleEmailDuplicateCheck = async () => {
  errorMessage.value = ''
  profileMessage.value = ''
  emailCheckMessage.value = ''

  if (!profileForm.email) {
    errorMessage.value = '이메일을 입력해 주세요.'
    return
  }

  if (profileForm.email === originalEmail.value) {
    checkedEmail.value = profileForm.email
    isEmailChecked.value = true
    emailCheckMessage.value = '현재 사용 중인 이메일입니다.'
    return
  }

  isCheckingEmail.value = true

  try {
    const isDuplicate = await authStore.checkEmailDuplicate(profileForm.email)

    if (isDuplicate) {
      isEmailChecked.value = false
      checkedEmail.value = ''
      errorMessage.value = '이미 사용 중인 이메일입니다.'
      return
    }

    checkedEmail.value = profileForm.email
    isEmailChecked.value = true
    emailCheckMessage.value = '사용 가능한 이메일입니다.'
  } catch (error) {
    isEmailChecked.value = false
    checkedEmail.value = ''
    errorMessage.value = getErrorMessage(
      error,
      '이메일 중복 확인에 실패했습니다.',
    )
  } finally {
    isCheckingEmail.value = false
  }
}

const handleProfileSubmit = async () => {
  errorMessage.value = ''
  profileMessage.value = ''

  if (!hasProfileChanges.value) {
    profileMessage.value = '변경된 회원 정보가 없습니다.'
    return
  }

  if (
    isEmailChanged.value &&
    (!isEmailChecked.value || checkedEmail.value !== profileForm.email)
  ) {
    errorMessage.value = '이메일 중복 확인을 완료해 주세요.'
    return
  }

  isSavingProfile.value = true

  try {
    await authStore.updateMyInfo(profilePayload.value)

    syncProfileForm()
    profileMessage.value = '회원 정보가 저장되었습니다.'
    emailCheckMessage.value = ''
  } catch (error) {
    errorMessage.value = getErrorMessage(
      error,
      '회원 정보 저장에 실패했습니다.',
    )
  } finally {
    isSavingProfile.value = false
  }
}

const handlePasswordSubmit = async () => {
  errorMessage.value = ''
  passwordMessage.value = ''
  passwordErrorMessage.value = ''

  if (passwordForm.newPassword !== passwordForm.newPasswordConfirm) {
    passwordErrorMessage.value = '새 비밀번호와 확인 값이 일치하지 않습니다.'
    return
  }

  isChangingPassword.value = true

  try {
    await authStore.updateMyPassword({
      currentPassword: passwordForm.currentPassword,
      newPassword: passwordForm.newPassword,
    })
    passwordForm.currentPassword = ''
    passwordForm.newPassword = ''
    passwordForm.newPasswordConfirm = ''
    passwordMessage.value = '비밀번호가 변경되었습니다.'
  } catch (error) {
    passwordErrorMessage.value = getErrorMessage(
      error,
      '비밀번호 변경에 실패했습니다.',
    )
  } finally {
    isChangingPassword.value = false
  }
}

const handleDeleteAccount = async () => {
  const confirmed = await confirm({
    title: '회원 탈퇴',
    message: '회원 탈퇴 후에는 계정을 복구할 수 없습니다. 정말 탈퇴하시겠습니까?',
    confirmText: '탈퇴',
    danger: true,
  })

  if (!confirmed) return

  errorMessage.value = ''
  isDeletingAccount.value = true

  try {
    await authStore.deleteMyAccount()
    router.replace('/signup')
  } catch (error) {
    errorMessage.value = getErrorMessage(error, '회원 탈퇴에 실패했습니다.')
  } finally {
    isDeletingAccount.value = false
  }
}
</script>

<template>
  <section class="mypage">
    <div class="page-header">
      <div>
        <p class="eyebrow">My Page</p>
        <h1>마이페이지</h1>
      </div>
      <p class="header-description">
        내 계정 정보를 확인하고 최신 지원 정보에 맞게 관리하세요.
      </p>
    </div>

    <p v-if="isLoading" class="status-message">회원 정보를 불러오는 중...</p>

    <p v-else-if="errorMessage && !authStore.user" class="error-message">
      {{ errorMessage }}
    </p>

    <div v-else-if="authStore.user" class="mypage-grid">
      <aside class="summary-panel">
        <div class="avatar" aria-hidden="true">{{ userInitial }}</div>
        <h2>{{ authStore.user.name }}</h2>
        <p>{{ authStore.user.email }}</p>

        <dl class="summary-list">
          <div>
            <dt>아이디</dt>
            <dd>{{ authStore.user.loginId }}</dd>
          </div>
          <div>
            <dt>희망 직무</dt>
            <dd>{{ authStore.user.preferredJob || '-' }}</dd>
          </div>
          <div>
            <dt>권한</dt>
            <dd>{{ authStore.user.role }}</dd>
          </div>
        </dl>
      </aside>

      <div class="content-panel">
        <p v-if="errorMessage" class="error-message">{{ errorMessage }}</p>

        <form class="form-section" @submit.prevent="handleProfileSubmit">
          <div class="section-title">
            <h2>회원 정보</h2>
            <p>이메일, 이름, 연락처, 희망 직무를 수정할 수 있습니다.</p>
          </div>

          <div class="form-grid">
            <label class="email-field">
              이메일
              <div class="input-with-button">
                <input
                  v-model.trim="profileForm.email"
                  type="email"
                  autocomplete="email"
                  required
                />
                <button
                  class="secondary-button"
                  type="button"
                  :disabled="isCheckingEmail || !profileForm.email"
                  @click="handleEmailDuplicateCheck"
                >
                  {{ isCheckingEmail ? '확인 중...' : '중복 체크' }}
                </button>
              </div>
              <span
                v-if="emailCheckMessage"
                class="field-message success-message"
              >
                {{ emailCheckMessage }}
              </span>
              <span
                v-else-if="isEmailChanged"
                class="field-message helper-message"
              >
                이메일 변경 후에는 중복 체크를 완료해야 저장할 수 있습니다.
              </span>
            </label>

            <label>
              이름
              <input
                v-model.trim="profileForm.name"
                type="text"
                autocomplete="name"
                required
              />
            </label>

            <label>
              전화번호
              <input
                v-model.trim="profileForm.phone"
                type="tel"
                placeholder="010-1234-5678"
                autocomplete="tel"
              />
            </label>

            <label>
              희망 직무
              <input
                v-model.trim="profileForm.preferredJob"
                type="text"
                placeholder="백엔드 개발"
              />
            </label>
          </div>

          <div class="actions">
            <button type="submit" :disabled="!canSaveProfile">
              {{ isSavingProfile ? '저장 중...' : '회원 정보 저장' }}
            </button>
          </div>
        </form>

        <form class="form-section" @submit.prevent="handlePasswordSubmit">
          <div class="section-title">
            <h2>비밀번호 변경</h2>
            <p>현재 비밀번호를 확인한 뒤 새 비밀번호로 변경합니다.</p>
          </div>

          <div class="form-grid">
            <label>
              현재 비밀번호
              <input
                v-model="passwordForm.currentPassword"
                type="password"
                autocomplete="current-password"
                required
              />
            </label>

            <label>
              새 비밀번호
              <input
                v-model="passwordForm.newPassword"
                type="password"
                autocomplete="new-password"
                required
              />
            </label>

            <label>
              새 비밀번호 확인
              <input
                v-model="passwordForm.newPasswordConfirm"
                type="password"
                autocomplete="new-password"
                required
              />
            </label>
          </div>

          <div class="actions">
            <div class="message-stack">
              <p v-if="passwordErrorMessage" class="error-message">
                {{ passwordErrorMessage }}
              </p>
            </div>
            <button type="submit" :disabled="isChangingPassword">
              {{ isChangingPassword ? '변경 중...' : '비밀번호 변경' }}
            </button>
          </div>
        </form>

        <section class="danger-section">
          <div>
            <h2>회원 탈퇴</h2>
            <p>계정과 연결된 개인 정보를 삭제합니다.</p>
          </div>
          <button
            class="danger-button"
            type="button"
            :disabled="isDeletingAccount"
            @click="handleDeleteAccount"
          >
            {{ isDeletingAccount ? '탈퇴 처리 중...' : '회원 탈퇴' }}
          </button>
        </section>
      </div>
    </div>

    <NotificationModal
      :open="notification.open"
      :title="notification.title"
      :message="notification.message"
      @close="closeNotification"
    />
    <ConfirmModal
      :open="confirmation.open"
      :title="confirmation.title"
      :message="confirmation.message"
      :confirm-text="confirmation.confirmText"
      :cancel-text="confirmation.cancelText"
      :danger="confirmation.danger"
      @confirm="confirmAction"
      @cancel="cancelConfirm"
    />
  </section>
</template>

<style scoped>
.mypage {
  color: #1f2937;
}

.page-header {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 28px;
}

.eyebrow {
  margin: 0 0 6px;
  color: #2563eb;
  font-size: 13px;
  font-weight: 700;
  letter-spacing: 0;
}

h1,
h2,
p {
  margin-top: 0;
}

h1 {
  margin-bottom: 0;
  font-size: 32px;
}

.header-description {
  max-width: 420px;
  margin-bottom: 4px;
  color: #6b7280;
  line-height: 1.5;
}

.mypage-grid {
  display: grid;
  grid-template-columns: 280px minmax(0, 1fr);
  gap: 24px;
}

.summary-panel,
.form-section,
.danger-section {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
}

.summary-panel {
  align-self: start;
  padding: 24px;
}

.avatar {
  display: grid;
  width: 72px;
  height: 72px;
  margin-bottom: 18px;
  place-items: center;
  border-radius: 50%;
  background: #dbeafe;
  color: #1d4ed8;
  font-size: 28px;
  font-weight: 800;
}

.summary-panel h2 {
  margin-bottom: 6px;
  font-size: 22px;
}

.summary-panel p {
  margin-bottom: 22px;
  color: #6b7280;
  word-break: break-all;
}

.summary-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
  margin: 0;
}

.summary-list div {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.summary-list dt {
  color: #6b7280;
  font-size: 13px;
}

.summary-list dd {
  margin: 0;
  font-weight: 700;
}

.content-panel {
  display: flex;
  min-width: 0;
  flex-direction: column;
  gap: 18px;
}

.form-section {
  padding: 24px;
}

.section-title {
  margin-bottom: 20px;
}

.section-title h2,
.danger-section h2 {
  margin-bottom: 6px;
  font-size: 20px;
}

.section-title p,
.danger-section p {
  margin-bottom: 0;
  color: #6b7280;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.email-field {
  grid-column: 1 / -1;
}

label {
  display: flex;
  min-width: 0;
  flex-direction: column;
  gap: 8px;
  font-weight: 700;
}

.input-with-button {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  gap: 8px;
}

input {
  width: 100%;
  box-sizing: border-box;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  padding: 11px 12px;
  color: #111827;
  font: inherit;
}

input:focus {
  outline: 2px solid #bfdbfe;
  border-color: #2563eb;
}

.actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 16px;
  margin-top: 20px;
}

button {
  border: 0;
  border-radius: 6px;
  background: #2563eb;
  color: #fff;
  padding: 11px 16px;
  font-weight: 700;
  cursor: pointer;
}

.secondary-button {
  background: #1f2937;
  white-space: nowrap;
}

button:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.danger-section {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  padding: 22px 24px;
  border-color: #fecaca;
  background: #fffafa;
}

.danger-button {
  flex: 0 0 auto;
  background: #dc2626;
}

.status-message,
.error-message,
.success-message,
.helper-message {
  margin-bottom: 0;
}

.status-message,
.helper-message {
  color: #6b7280;
}

.field-message {
  font-size: 13px;
}

.message-stack {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.error-message {
  color: #dc2626;
  font-weight: 700;
}

.success-message {
  color: #047857;
  font-weight: 700;
}

@media (max-width: 820px) {
  .page-header {
    align-items: flex-start;
    flex-direction: column;
  }

  .mypage-grid,
  .form-grid,
  .input-with-button {
    grid-template-columns: 1fr;
  }

  .danger-section,
  .actions {
    align-items: stretch;
    flex-direction: column;
  }
}
</style>
