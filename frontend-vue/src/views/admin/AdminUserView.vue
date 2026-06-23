<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import {
  deleteAdminUser,
  fetchAdminUser,
  fetchAdminUsers,
  updateAdminUser,
  updateAdminUserPassword,
} from '@/api/adminUser'
import NotificationModal from '@/components/common/NotificationModal.vue'
import { useNotification } from '@/composables/useNotification'

const users = ref([])
const selectedUser = ref(null)
const selectedStatus = ref('')
const isLoading = ref(true)
const isDetailLoading = ref(false)
const isSaving = ref(false)
const isChangingPassword = ref(false)
const isDeleting = ref(false)
const errorMessage = ref('')
const successMessage = ref('')
const formErrorMessage = ref('')
const passwordErrorMessage = ref('')
const isEditOpen = ref(false)
const isPasswordOpen = ref(false)
const { notification, notify, closeNotification } = useNotification()

const editForm = reactive({
  email: '',
  name: '',
  phone: '',
  preferredJob: '',
})

const passwordForm = reactive({
  password: '',
  passwordConfirm: '',
})

const statusOptions = [
  { value: '', label: '전체' },
  { value: 'ACTIVE', label: '활성' },
  { value: 'DELETED', label: '탈퇴' },
]

const selectedUserId = computed(() => selectedUser.value?.userId ?? selectedUser.value?.id)
const activeCount = computed(
  () => users.value.filter((user) => user.status !== 'DELETED').length,
)
const deletedCount = computed(
  () => users.value.filter((user) => user.status === 'DELETED').length,
)

const getErrorMessage = (error, fallbackMessage) => {
  const data = error.response?.data

  if (typeof data === 'string') return data
  if (data?.message) return data.message
  if (data?.error) return data.error
  if (error.message) return error.message
  return fallbackMessage
}

const getUserId = (user) => user.userId ?? user.id

const getStatusLabel = (status) => {
  if (status === 'ACTIVE') return '활성'
  if (status === 'DELETED') return '탈퇴'
  return status || '-'
}

const fillEditForm = (user) => {
  editForm.email = user.email || ''
  editForm.name = user.name || ''
  editForm.phone = user.phone || ''
  editForm.preferredJob = user.preferredJob || ''
}

const resetPasswordForm = () => {
  passwordForm.password = ''
  passwordForm.passwordConfirm = ''
}

const loadUsers = async () => {
  errorMessage.value = ''
  isLoading.value = true

  try {
    users.value = await fetchAdminUsers(selectedStatus.value)
  } catch (error) {
    errorMessage.value = getErrorMessage(
      error,
      '사용자 목록을 불러오지 못했습니다.',
    )
  } finally {
    isLoading.value = false
  }
}

const selectUser = async (user) => {
  const userId = getUserId(user)

  errorMessage.value = ''
  successMessage.value = ''
  formErrorMessage.value = ''
  passwordErrorMessage.value = ''

  if (!userId) {
    errorMessage.value = '사용자 ID가 없어 상세 정보를 조회할 수 없습니다.'
    return
  }

  isDetailLoading.value = true

  try {
    selectedUser.value = await fetchAdminUser(userId)
  } catch (error) {
    errorMessage.value = getErrorMessage(
      error,
      '사용자 상세 정보를 불러오지 못했습니다.',
    )
  } finally {
    isDetailLoading.value = false
  }
}

const openEdit = () => {
  if (!selectedUser.value) return

  fillEditForm(selectedUser.value)
  formErrorMessage.value = ''
  isEditOpen.value = true
}

const closeEdit = () => {
  isEditOpen.value = false
  formErrorMessage.value = ''
}

const saveUser = async () => {
  if (!selectedUser.value) return

  formErrorMessage.value = ''
  successMessage.value = ''
  isSaving.value = true

  try {
    await updateAdminUser(selectedUserId.value, {
      email: editForm.email,
      name: editForm.name,
      phone: editForm.phone || null,
      preferredJob: editForm.preferredJob || null,
    })

    successMessage.value = '사용자 정보를 수정했습니다.'
    closeEdit()
    await selectUser({ userId: selectedUserId.value })
    await loadUsers()
  } catch (error) {
    formErrorMessage.value = getErrorMessage(
      error,
      '사용자 정보 수정에 실패했습니다.',
    )
  } finally {
    isSaving.value = false
  }
}

const openPassword = () => {
  resetPasswordForm()
  passwordErrorMessage.value = ''
  isPasswordOpen.value = true
}

const closePassword = () => {
  isPasswordOpen.value = false
  passwordErrorMessage.value = ''
  resetPasswordForm()
}

const savePassword = async () => {
  if (!selectedUser.value) return

  if (passwordForm.password !== passwordForm.passwordConfirm) {
    passwordErrorMessage.value = '비밀번호와 확인 값이 일치하지 않습니다.'
    return
  }

  passwordErrorMessage.value = ''
  successMessage.value = ''
  isChangingPassword.value = true

  try {
    await updateAdminUserPassword(selectedUserId.value, passwordForm.password)
    successMessage.value = '사용자 비밀번호를 변경했습니다.'
    closePassword()
  } catch (error) {
    passwordErrorMessage.value = getErrorMessage(
      error,
      '비밀번호 변경에 실패했습니다.',
    )
  } finally {
    isChangingPassword.value = false
  }
}

const removeUser = async () => {
  if (!selectedUser.value) return

  const confirmed = window.confirm(
    `${selectedUser.value.name || selectedUser.value.loginId} 사용자를 탈퇴 처리할까요?`,
  )

  if (!confirmed) return

  errorMessage.value = ''
  successMessage.value = ''
  isDeleting.value = true

  try {
    await deleteAdminUser(selectedUserId.value)
    successMessage.value = '사용자를 탈퇴 처리했습니다.'
    await loadUsers()
  } catch (error) {
    errorMessage.value = getErrorMessage(
      error,
      '사용자 탈퇴 처리에 실패했습니다.',
    )
  } finally {
    isDeleting.value = false
  }
}

onMounted(loadUsers)

watch(successMessage, (message) => {
  if (message) notify(message)
})
</script>

<template>
  <section class="admin-page">
    <div class="page-header">
      <div>
        <p class="eyebrow">Admin</p>
        <h1>사용자 관리</h1>
      </div>
      <button type="button" class="secondary-button" @click="loadUsers">
        새로고침
      </button>
    </div>

    <div class="summary-grid">
      <div class="summary-item">
        <span>조회 사용자</span>
        <strong>{{ users.length }}</strong>
      </div>
      <div class="summary-item">
        <span>활성 사용자</span>
        <strong>{{ activeCount }}</strong>
      </div>
      <div class="summary-item">
        <span>탈퇴 사용자</span>
        <strong>{{ deletedCount }}</strong>
      </div>
    </div>

    <p v-if="errorMessage" class="error-message">{{ errorMessage }}</p>

    <div class="admin-layout">
      <section class="list-panel">
        <div class="panel-header">
          <h2>사용자 목록</h2>
          <label>
            상태
            <select v-model="selectedStatus" @change="loadUsers">
              <option
                v-for="option in statusOptions"
                :key="option.value"
                :value="option.value"
              >
                {{ option.label }}
              </option>
            </select>
          </label>
        </div>

        <p v-if="isLoading" class="status-message">사용자 목록을 불러오는 중...</p>
        <p v-else-if="!users.length" class="empty-message">
          조회된 사용자가 없습니다.
        </p>

        <div v-else class="user-list">
          <button
            v-for="user in users"
            :key="getUserId(user)"
            type="button"
            class="user-row"
            :class="{ active: Number(getUserId(user)) === Number(selectedUserId) }"
            @click="selectUser(user)"
          >
            <span>
              <strong>{{ user.name || '-' }}</strong>
              <small>{{ user.loginId }} · {{ user.email }}</small>
            </span>
            <em>{{ getStatusLabel(user.status) }}</em>
          </button>
        </div>
      </section>

      <section class="detail-panel">
        <p v-if="isDetailLoading" class="status-message">
          사용자 상세 정보를 불러오는 중...
        </p>

        <div v-else-if="selectedUser" class="detail-content">
          <div class="detail-header">
            <div>
              <p class="eyebrow">User Detail</p>
              <h2>{{ selectedUser.name }}</h2>
              <p>{{ selectedUser.email }}</p>
            </div>
            <span class="role-badge">{{ selectedUser.role }}</span>
          </div>

          <dl class="detail-list">
            <div>
              <dt>사용자 ID</dt>
              <dd>{{ selectedUserId }}</dd>
            </div>
            <div>
              <dt>로그인 ID</dt>
              <dd>{{ selectedUser.loginId }}</dd>
            </div>
            <div>
              <dt>이메일</dt>
              <dd>{{ selectedUser.email }}</dd>
            </div>
            <div>
              <dt>이름</dt>
              <dd>{{ selectedUser.name }}</dd>
            </div>
            <div>
              <dt>전화번호</dt>
              <dd>{{ selectedUser.phone || '-' }}</dd>
            </div>
            <div>
              <dt>선호 직무</dt>
              <dd>{{ selectedUser.preferredJob || '-' }}</dd>
            </div>
            <div>
              <dt>상태</dt>
              <dd>{{ getStatusLabel(selectedUser.status) }}</dd>
            </div>
          </dl>

          <div class="detail-actions">
            <button type="button" @click="openEdit">정보 수정</button>
            <button type="button" class="secondary-button" @click="openPassword">
              비밀번호 변경
            </button>
            <button
              type="button"
              class="danger-button"
              :disabled="isDeleting"
              @click="removeUser"
            >
              {{ isDeleting ? '처리 중...' : '탈퇴 처리' }}
            </button>
          </div>
        </div>

        <p v-else class="empty-message">
          왼쪽 목록에서 사용자를 선택해 주세요.
        </p>
      </section>
    </div>

    <div
      v-if="isEditOpen"
      class="modal-backdrop"
      role="presentation"
      @click.self="closeEdit"
    >
      <form class="modal-panel" @submit.prevent="saveUser">
        <div class="modal-header">
          <div>
            <p class="eyebrow">Edit User</p>
            <h2>사용자 정보 수정</h2>
          </div>
          <button
            type="button"
            class="icon-button"
            aria-label="닫기"
            @click="closeEdit"
          >
            x
          </button>
        </div>

        <p v-if="formErrorMessage" class="error-message form-error">
          {{ formErrorMessage }}
        </p>

        <div class="form-grid">
          <label>
            이메일
            <input v-model.trim="editForm.email" type="email" required />
          </label>
          <label>
            이름
            <input v-model.trim="editForm.name" required />
          </label>
          <label>
            전화번호
            <input
              v-model.trim="editForm.phone"
              type="tel"
              placeholder="010-1234-5678"
            />
          </label>
          <label>
            선호 직무
            <input v-model.trim="editForm.preferredJob" />
          </label>
        </div>

        <div class="modal-actions">
          <button type="button" class="secondary-button" @click="closeEdit">
            취소
          </button>
          <button type="submit" :disabled="isSaving">
            {{ isSaving ? '저장 중...' : '저장' }}
          </button>
        </div>
      </form>
    </div>

    <div
      v-if="isPasswordOpen"
      class="modal-backdrop"
      role="presentation"
      @click.self="closePassword"
    >
      <form class="modal-panel password-panel" @submit.prevent="savePassword">
        <div class="modal-header">
          <div>
            <p class="eyebrow">Password</p>
            <h2>비밀번호 변경</h2>
          </div>
          <button
            type="button"
            class="icon-button"
            aria-label="닫기"
            @click="closePassword"
          >
            x
          </button>
        </div>

        <p v-if="passwordErrorMessage" class="error-message form-error">
          {{ passwordErrorMessage }}
        </p>

        <div class="form-grid one-column">
          <label>
            새 비밀번호
            <input v-model="passwordForm.password" type="password" required />
          </label>
          <label>
            새 비밀번호 확인
            <input
              v-model="passwordForm.passwordConfirm"
              type="password"
              required
            />
          </label>
        </div>

        <div class="modal-actions">
          <button type="button" class="secondary-button" @click="closePassword">
            취소
          </button>
          <button type="submit" :disabled="isChangingPassword">
            {{ isChangingPassword ? '변경 중...' : '변경' }}
          </button>
        </div>
      </form>
    </div>

    <NotificationModal
      :open="notification.open"
      :title="notification.title"
      :message="notification.message"
      @close="closeNotification"
    />
  </section>
</template>

<style scoped>
.admin-page {
  color: #1f2937;
}

.page-header,
.panel-header,
.detail-header,
.detail-actions,
.modal-header,
.modal-actions {
  display: flex;
  align-items: center;
}

.page-header {
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 24px;
}

.eyebrow {
  margin: 0 0 6px;
  color: #2563eb;
  font-size: 13px;
  font-weight: 700;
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

.summary-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
  margin-bottom: 18px;
}

.summary-item,
.list-panel,
.detail-panel,
.modal-panel {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
}

.summary-item {
  padding: 18px;
}

.summary-item span,
.status-message,
.empty-message,
.user-row small,
.detail-header p,
.detail-list dt {
  color: #6b7280;
}

.summary-item strong {
  display: block;
  margin-top: 8px;
  font-size: 24px;
}

.admin-layout {
  display: grid;
  grid-template-columns: minmax(320px, 0.9fr) minmax(0, 1.1fr);
  gap: 24px;
  align-items: start;
}

.list-panel,
.detail-panel {
  padding: 22px;
}

.panel-header {
  justify-content: space-between;
  gap: 14px;
  margin-bottom: 16px;
}

.panel-header h2 {
  margin-bottom: 0;
  font-size: 20px;
}

.panel-header label {
  min-width: 140px;
}

label {
  display: flex;
  min-width: 0;
  flex-direction: column;
  gap: 8px;
  font-weight: 700;
}

input,
select {
  width: 100%;
  box-sizing: border-box;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  padding: 10px 12px;
  color: #111827;
  font: inherit;
}

input:focus,
select:focus {
  outline: 2px solid #bfdbfe;
  border-color: #2563eb;
}

.user-list {
  display: grid;
  gap: 10px;
}

.user-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
  color: #1f2937;
  padding: 14px;
  text-align: left;
}

.user-row.active {
  border-color: #2563eb;
  background: #eff6ff;
}

.user-row span {
  min-width: 0;
}

.user-row strong,
.user-row small {
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.user-row small {
  margin-top: 5px;
}

.user-row em,
.role-badge {
  flex: 0 0 auto;
  border-radius: 999px;
  background: #dbeafe;
  color: #1d4ed8;
  padding: 5px 9px;
  font-size: 12px;
  font-style: normal;
  font-weight: 800;
}

.detail-panel {
  min-height: 420px;
}

.detail-header {
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 22px;
}

.detail-header h2 {
  margin-bottom: 6px;
  font-size: 24px;
}

.detail-list {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
  margin: 0;
}

.detail-list div {
  border-bottom: 1px solid #f3f4f6;
  padding-bottom: 12px;
}

.detail-list dt {
  margin-bottom: 5px;
  font-size: 13px;
}

.detail-list dd {
  margin: 0;
  overflow-wrap: anywhere;
  font-weight: 700;
}

.detail-actions {
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 22px;
}

button {
  border: 0;
  border-radius: 6px;
  background: #2563eb;
  color: #fff;
  padding: 10px 14px;
  font-weight: 700;
  cursor: pointer;
}

button:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.secondary-button {
  background: #1f2937;
}

.danger-button {
  background: #dc2626;
}

.error-message,
.success-message {
  margin-bottom: 12px;
  font-weight: 700;
}

.error-message {
  color: #dc2626;
  white-space: pre-line;
}

.success-message {
  color: #047857;
}

.modal-backdrop {
  position: fixed;
  z-index: 20;
  inset: 0;
  display: grid;
  place-items: center;
  background: rgb(17 24 39 / 55%);
  padding: 24px;
}

.modal-panel {
  width: min(720px, 100%);
  max-height: min(92vh, 840px);
  overflow: auto;
  padding: 24px;
}

.password-panel {
  width: min(520px, 100%);
}

.modal-header {
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 20px;
}

.modal-header h2 {
  margin-bottom: 0;
}

.icon-button {
  width: 36px;
  height: 36px;
  flex: 0 0 auto;
  padding: 0;
}

.form-error {
  border-radius: 6px;
  background: #fef2f2;
  padding: 12px;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.one-column {
  grid-template-columns: 1fr;
}

.modal-actions {
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
}

@media (max-width: 920px) {
  .admin-layout,
  .summary-grid,
  .detail-list,
  .form-grid {
    grid-template-columns: 1fr;
  }

  .page-header,
  .panel-header,
  .detail-header,
  .detail-actions,
  .modal-actions {
    align-items: stretch;
    flex-direction: column;
  }
}
</style>
