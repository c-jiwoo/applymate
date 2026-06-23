<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import NotificationModal from '@/components/common/NotificationModal.vue'
import {
  connectApplicationFile,
  createApplication,
  deleteApplication,
  deleteApplicationFile,
  fetchApplicationCoverLetter,
  fetchApplicationFiles,
  fetchApplications,
  updateApplicationStatus,
  uploadApplicationFile,
} from '@/api/application'
import { downloadFileBlob, fetchFiles } from '@/api/file'
import { fetchJobs } from '@/api/job'
import {
  applicationFileTypeOptions,
  applicationStatusOptions,
  formatDateTime,
  getApplicationFileTypeLabel,
  getApplicationStatusLabel,
} from '@/constants/application'
import { useNotification } from '@/composables/useNotification'

const applications = ref([])
const jobs = ref([])
const files = ref([])
const selectedApplicationId = ref(null)
const selectedFiles = ref([])
const linkedCoverLetter = ref(null)
const isLoading = ref(true)
const isDetailLoading = ref(false)
const isSaving = ref(false)
const isDeleting = ref(false)
const isUploading = ref(false)
const isConnectingFile = ref(false)
const isModalOpen = ref(false)
const errorMessage = ref('')
const successMessage = ref('')
const formErrorMessage = ref('')
const fileErrorMessage = ref('')
const { notification, notify, closeNotification } = useNotification()

const applicationForm = reactive({
  jobId: '',
  companyName: '',
  position: '',
  applicationStatus: 'PREPARING',
  appliedAt: '',
  deadline: '',
  memo: '',
})

const fileForm = reactive({
  fileId: '',
  fileType: 'APPLICATION',
  uploadFile: null,
})

const selectedApplication = computed(() =>
  applications.value.find(
    (application) =>
      Number(application.applicationId) === Number(selectedApplicationId.value),
  ),
)

const sortedApplications = computed(() =>
  [...applications.value].sort((a, b) => {
    const aDate = a.deadline || a.appliedAt || a.createdAt || ''
    const bDate = b.deadline || b.appliedAt || b.createdAt || ''

    if (!aDate && !bDate) return 0
    if (!aDate) return 1
    if (!bDate) return -1

    return aDate.localeCompare(bDate)
  }),
)

const sortedJobs = computed(() =>
  [...jobs.value].sort((a, b) => {
    const aEndDate = a.endDate || ''
    const bEndDate = b.endDate || ''

    if (!aEndDate && !bEndDate) return 0
    if (!aEndDate) return 1
    if (!bEndDate) return -1

    return aEndDate.localeCompare(bEndDate)
  }),
)

const availableFiles = computed(() => {
  const linkedFileIds = new Set(
    selectedFiles.value.map((file) => Number(file.fileId)),
  )

  return files.value.filter((file) => !linkedFileIds.has(Number(file.fileId)))
})

const getErrorMessage = (error, fallbackMessage) => {
  const data = error.response?.data

  if (typeof data === 'string') return data
  if (data?.message) return data.message
  if (data?.error) return data.error
  if (Array.isArray(data?.errors)) {
    return data.errors
      .map((item) => item.defaultMessage || item.message || item)
      .filter(Boolean)
      .join('\n')
  }

  return error.message || fallbackMessage
}

const toDateTimeLocalValue = (dateTime) => {
  if (!dateTime) return ''
  return dateTime.slice(0, 16)
}

const toApiDateTime = (dateTime) => (dateTime ? `${dateTime}:00` : null)

const getJobById = (jobId) =>
  jobs.value.find((job) => Number(job.jobId) === Number(jobId))

const getJobLabel = (job) =>
  `${job.companyName} - ${job.title} / ${job.position || '직무 미입력'}`

const resetApplicationForm = () => {
  applicationForm.jobId = ''
  applicationForm.companyName = ''
  applicationForm.position = ''
  applicationForm.applicationStatus = 'PREPARING'
  applicationForm.appliedAt = ''
  applicationForm.deadline = ''
  applicationForm.memo = ''
}

const resetFileForm = () => {
  fileForm.fileId = ''
  fileForm.fileType = 'APPLICATION'
  fileForm.uploadFile = null
}

const applySelectedJob = () => {
  const job = getJobById(applicationForm.jobId)

  if (!job) return

  applicationForm.companyName = job.companyName || ''
  applicationForm.position = job.position || ''
  applicationForm.deadline = toDateTimeLocalValue(job.endDate)
}

const buildApplicationPayload = () => ({
  jobId:
    applicationForm.jobId === '' ? null : Number(applicationForm.jobId),
  companyName: applicationForm.companyName,
  position: applicationForm.position,
  applicationStatus: applicationForm.applicationStatus,
  appliedAt: toApiDateTime(applicationForm.appliedAt),
  deadline: toApiDateTime(applicationForm.deadline),
  memo: applicationForm.memo || null,
})

const loadJobs = async () => {
  try {
    jobs.value = await fetchJobs({})
  } catch (error) {
    errorMessage.value = getErrorMessage(
      error,
      '채용공고 목록을 불러오지 못했습니다.',
    )
  }
}

const loadFiles = async () => {
  try {
    files.value = await fetchFiles()
  } catch {
    files.value = []
  }
}

const loadApplications = async ({ keepSelection = true } = {}) => {
  errorMessage.value = ''

  try {
    applications.value = await fetchApplications()

    if (!keepSelection || !selectedApplicationId.value) {
      selectedApplicationId.value =
        sortedApplications.value[0]?.applicationId || null
    }

    if (selectedApplicationId.value) {
      await selectApplication(selectedApplicationId.value)
    } else {
      selectedFiles.value = []
      linkedCoverLetter.value = null
    }
  } catch (error) {
    errorMessage.value = getErrorMessage(
      error,
      '지원내역을 불러오지 못했습니다.',
    )
  }
}

const selectApplication = async (applicationId) => {
  selectedApplicationId.value = applicationId
  selectedFiles.value = []
  linkedCoverLetter.value = null
  fileErrorMessage.value = ''
  isDetailLoading.value = true

  try {
    const [applicationFiles, coverLetter] = await Promise.allSettled([
      fetchApplicationFiles(applicationId),
      fetchApplicationCoverLetter(applicationId),
    ])

    selectedFiles.value =
      applicationFiles.status === 'fulfilled' ? applicationFiles.value : []
    linkedCoverLetter.value =
      coverLetter.status === 'fulfilled' ? coverLetter.value : null
  } finally {
    isDetailLoading.value = false
  }
}

const openCreateModal = () => {
  resetApplicationForm()
  formErrorMessage.value = ''
  successMessage.value = ''
  isModalOpen.value = true
}

const closeModal = () => {
  isModalOpen.value = false
  formErrorMessage.value = ''
  resetApplicationForm()
}

const saveApplication = async () => {
  formErrorMessage.value = ''
  errorMessage.value = ''
  successMessage.value = ''
  isSaving.value = true

  try {
    const createdId = await createApplication(buildApplicationPayload())
    selectedApplicationId.value = createdId
    successMessage.value = '지원내역이 등록되었습니다.'
    closeModal()
    await loadApplications()
  } catch (error) {
    formErrorMessage.value = getErrorMessage(
      error,
      '지원내역 저장에 실패했습니다.',
    )
  } finally {
    isSaving.value = false
  }
}

const changeStatus = async (application, status) => {
  errorMessage.value = ''
  successMessage.value = ''

  try {
    await updateApplicationStatus(application.applicationId, status)
    application.applicationStatus = status
    successMessage.value = '지원 상태가 변경되었습니다.'
  } catch (error) {
    errorMessage.value = getErrorMessage(
      error,
      '지원 상태 변경에 실패했습니다.',
    )
  }
}

const removeApplication = async () => {
  if (!selectedApplication.value) return

  const confirmed = window.confirm('선택한 지원내역을 삭제하시겠습니까?')
  if (!confirmed) return

  errorMessage.value = ''
  successMessage.value = ''
  isDeleting.value = true

  try {
    await deleteApplication(selectedApplication.value.applicationId)
    selectedApplicationId.value = null
    selectedFiles.value = []
    linkedCoverLetter.value = null
    successMessage.value = '지원내역이 삭제되었습니다.'
    await loadApplications({ keepSelection: false })
  } catch (error) {
    errorMessage.value = getErrorMessage(
      error,
      '지원내역 삭제에 실패했습니다.',
    )
  } finally {
    isDeleting.value = false
  }
}

const handleFileChange = (event) => {
  fileForm.uploadFile = event.target.files?.[0] || null
}

const uploadFile = async () => {
  if (!selectedApplication.value || !fileForm.uploadFile) return

  fileErrorMessage.value = ''
  successMessage.value = ''
  isUploading.value = true

  try {
    await uploadApplicationFile(
      selectedApplication.value.applicationId,
      fileForm.uploadFile,
      fileForm.fileType,
    )
    successMessage.value = '제출 파일이 업로드되었습니다.'
    resetFileForm()
    await Promise.all([
      selectApplication(selectedApplication.value.applicationId),
      loadFiles(),
    ])
  } catch (error) {
    fileErrorMessage.value = getErrorMessage(
      error,
      '파일 업로드에 실패했습니다.',
    )
  } finally {
    isUploading.value = false
  }
}

const connectFile = async () => {
  if (!selectedApplication.value || !fileForm.fileId) return

  fileErrorMessage.value = ''
  successMessage.value = ''
  isConnectingFile.value = true

  try {
    await connectApplicationFile(
      selectedApplication.value.applicationId,
      Number(fileForm.fileId),
    )
    successMessage.value = '기존 파일이 연결되었습니다.'
    fileForm.fileId = ''
    await selectApplication(selectedApplication.value.applicationId)
  } catch (error) {
    fileErrorMessage.value = getErrorMessage(
      error,
      '파일 연결에 실패했습니다.',
    )
  } finally {
    isConnectingFile.value = false
  }
}

const removeFile = async (fileId) => {
  if (!selectedApplication.value) return

  const confirmed = window.confirm('선택한 제출 파일 연결을 해제하시겠습니까?')
  if (!confirmed) return

  fileErrorMessage.value = ''
  successMessage.value = ''

  try {
    await deleteApplicationFile(selectedApplication.value.applicationId, fileId)
    successMessage.value = '파일 연결이 해제되었습니다.'
    await selectApplication(selectedApplication.value.applicationId)
  } catch (error) {
    fileErrorMessage.value = getErrorMessage(
      error,
      '파일 연결 해제에 실패했습니다.',
    )
  }
}

const downloadLinkedFile = async (file) => {
  fileErrorMessage.value = ''

  try {
    const { blob } = await downloadFileBlob(file.fileId)
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')

    link.href = url
    link.download = file.originalName || `file-${file.fileId}`
    link.click()
    URL.revokeObjectURL(url)
  } catch (error) {
    fileErrorMessage.value = getErrorMessage(
      error,
      '파일 다운로드에 실패했습니다.',
    )
  }
}

onMounted(async () => {
  isLoading.value = true
  await Promise.all([loadJobs(), loadFiles()])
  await loadApplications({ keepSelection: false })
  isLoading.value = false
})

watch(successMessage, (message) => {
  if (message) notify(message)
})
</script>

<template>
  <section class="application-page">
    <div class="page-header">
      <div>
        <p class="eyebrow">Applications</p>
        <h1>지원내역 관리</h1>
      </div>
      <button type="button" @click="openCreateModal">지원내역 등록</button>
    </div>

    <p v-if="isLoading" class="status-message">지원내역을 불러오는 중...</p>

    <div v-else class="page-stack">
      <p v-if="errorMessage" class="error-message">{{ errorMessage }}</p>

      <div class="application-layout">
        <aside class="list-panel">
          <div class="panel-header">
            <h2>목록</h2>
            <span>{{ applications.length }}개</span>
          </div>

          <p v-if="!applications.length" class="empty-message">
            등록된 지원내역이 없습니다.
          </p>

          <button
            v-for="application in sortedApplications"
            v-else
            :key="application.applicationId"
            type="button"
            class="application-card"
            :class="{
              active:
                Number(application.applicationId) ===
                Number(selectedApplicationId),
            }"
            @click="selectApplication(application.applicationId)"
          >
            <span class="status-badge">
              {{ getApplicationStatusLabel(application.applicationStatus) }}
            </span>
            <strong>{{ application.companyName || '회사명 없음' }}</strong>
            <span>{{ application.position || '직무 미입력' }}</span>
            <small>마감 {{ formatDateTime(application.deadline) }}</small>
          </button>
        </aside>

        <section class="detail-panel">
          <p v-if="isDetailLoading" class="status-message">
            상세 정보를 불러오는 중...
          </p>

          <div v-else-if="!selectedApplication" class="empty-detail">
            <h2>지원내역을 선택해주세요.</h2>
            <p>목록에서 항목을 선택하거나 새 지원내역을 등록할 수 있습니다.</p>
          </div>

          <template v-else>
            <div class="detail-header">
              <div>
                <span class="status-badge">
                  {{
                    getApplicationStatusLabel(
                      selectedApplication.applicationStatus,
                    )
                  }}
                </span>
                <h2>{{ selectedApplication.companyName || '회사명 없음' }}</h2>
                <p>{{ selectedApplication.position || '직무 미입력' }}</p>
              </div>

              <div class="header-actions">
                <select
                  :value="selectedApplication.applicationStatus"
                  @change="changeStatus(selectedApplication, $event.target.value)"
                >
                  <option
                    v-for="option in applicationStatusOptions"
                    :key="option.value"
                    :value="option.value"
                  >
                    {{ option.label }}
                  </option>
                </select>
                <button
                  type="button"
                  class="danger-button"
                  :disabled="isDeleting"
                  @click="removeApplication"
                >
                  삭제
                </button>
              </div>
            </div>

            <dl class="summary-grid">
              <div>
                <dt>지원 공고</dt>
                <dd>
                  {{
                    selectedApplication.jobId
                      ? `#${selectedApplication.jobId}`
                      : '직접 등록'
                  }}
                </dd>
              </div>
              <div>
                <dt>지원일</dt>
                <dd>{{ formatDateTime(selectedApplication.appliedAt) }}</dd>
              </div>
              <div>
                <dt>마감일</dt>
                <dd>{{ formatDateTime(selectedApplication.deadline) }}</dd>
              </div>
              <div>
                <dt>자기소개서</dt>
                <dd>
                  {{
                    linkedCoverLetter
                      ? `${linkedCoverLetter.companyName} / ${linkedCoverLetter.position}`
                      : '연결 없음'
                  }}
                </dd>
              </div>
            </dl>

            <section class="memo-section">
              <h3>메모</h3>
              <p>{{ selectedApplication.memo || '등록된 메모가 없습니다.' }}</p>
            </section>

            <section class="file-section">
              <div class="section-header">
                <div>
                  <h3>제출 파일</h3>
                  <p>{{ selectedFiles.length }}개의 파일이 연결되어 있습니다.</p>
                </div>
              </div>

              <p v-if="fileErrorMessage" class="error-message">
                {{ fileErrorMessage }}
              </p>

              <div class="file-actions">
                <form class="file-form" @submit.prevent="uploadFile">
                  <label>
                    파일 유형
                    <select v-model="fileForm.fileType">
                      <option
                        v-for="option in applicationFileTypeOptions"
                        :key="option.value"
                        :value="option.value"
                      >
                        {{ option.label }}
                      </option>
                    </select>
                  </label>
                  <label>
                    새 파일 업로드
                    <input type="file" @change="handleFileChange" />
                  </label>
                  <button type="submit" :disabled="isUploading || !fileForm.uploadFile">
                    {{ isUploading ? '업로드 중...' : '업로드' }}
                  </button>
                </form>

                <form class="file-form" @submit.prevent="connectFile">
                  <label class="wide-field">
                    기존 파일 연결
                    <select v-model="fileForm.fileId">
                      <option value="">파일 선택</option>
                      <option
                        v-for="file in availableFiles"
                        :key="file.fileId"
                        :value="file.fileId"
                      >
                        {{ file.originalName }} /
                        {{ getApplicationFileTypeLabel(file.fileType) }}
                      </option>
                    </select>
                  </label>
                  <button
                    type="submit"
                    :disabled="isConnectingFile || !fileForm.fileId"
                  >
                    {{ isConnectingFile ? '연결 중...' : '연결' }}
                  </button>
                </form>
              </div>

              <p v-if="!selectedFiles.length" class="empty-message">
                연결된 제출 파일이 없습니다.
              </p>

              <div v-else class="file-list">
                <article
                  v-for="file in selectedFiles"
                  :key="file.fileId"
                  class="file-card"
                >
                  <div>
                    <strong>{{ file.originalName }}</strong>
                    <p>
                      {{ getApplicationFileTypeLabel(file.fileType) }} /
                      {{ Math.ceil((file.size || 0) / 1024) }}KB
                    </p>
                  </div>
                  <div class="file-card-actions">
                    <button type="button" @click="downloadLinkedFile(file)">
                      다운로드
                    </button>
                    <button type="button" @click="removeFile(file.fileId)">
                      해제
                    </button>
                  </div>
                </article>
              </div>
            </section>
          </template>
        </section>
      </div>
    </div>

    <div
      v-if="isModalOpen"
      class="modal-backdrop"
      role="presentation"
      @click.self="closeModal"
    >
      <form class="modal-panel" @submit.prevent="saveApplication">
        <div class="modal-header">
          <div>
            <p class="eyebrow">Application Form</p>
            <h2>지원내역 등록</h2>
          </div>
          <button
            type="button"
            class="icon-button"
            aria-label="닫기"
            @click="closeModal"
          >
            x
          </button>
        </div>

        <p v-if="formErrorMessage" class="error-message form-error">
          {{ formErrorMessage }}
        </p>

        <div class="form-grid">
          <label class="full-field">
            채용공고
            <select v-model="applicationForm.jobId" @change="applySelectedJob">
              <option value="">직접 입력</option>
              <option
                v-for="job in sortedJobs"
                :key="job.jobId"
                :value="String(job.jobId)"
              >
                {{ getJobLabel(job) }} / 마감 {{ formatDateTime(job.endDate) }}
              </option>
            </select>
          </label>

          <label>
            회사명
            <input v-model.trim="applicationForm.companyName" required />
          </label>

          <label>
            직무
            <input v-model.trim="applicationForm.position" required />
          </label>

          <label>
            상태
            <select v-model="applicationForm.applicationStatus" required>
              <option
                v-for="option in applicationStatusOptions"
                :key="option.value"
                :value="option.value"
              >
                {{ option.label }}
              </option>
            </select>
          </label>

          <label>
            지원일
            <input v-model="applicationForm.appliedAt" type="datetime-local" />
          </label>

          <label class="full-field">
            마감일
            <input v-model="applicationForm.deadline" type="datetime-local" />
          </label>

          <label class="full-field">
            메모
            <textarea v-model.trim="applicationForm.memo" rows="5" />
          </label>
        </div>

        <div class="actions">
          <button type="button" class="secondary-button" @click="closeModal">
            취소
          </button>
          <button type="submit" :disabled="isSaving">
            {{ isSaving ? '저장 중...' : '저장' }}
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
.application-page {
  color: #1f2937;
}

.page-stack {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.page-header,
.panel-header,
.detail-header,
.section-header,
.modal-header,
.actions,
.header-actions,
.file-card-actions {
  display: flex;
  align-items: center;
}

.page-header {
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 28px;
}

.eyebrow {
  margin: 0 0 6px;
  color: #2563eb;
  font-size: 13px;
  font-weight: 700;
}

h1,
h2,
h3,
p {
  margin-top: 0;
}

h1 {
  margin-bottom: 0;
  font-size: 32px;
}

.application-layout {
  display: grid;
  grid-template-columns: 320px minmax(0, 1fr);
  gap: 24px;
  align-items: start;
}

.list-panel,
.detail-panel,
.modal-panel,
.memo-section,
.file-section,
.application-card,
.file-card {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
}

.list-panel,
.detail-panel {
  padding: 22px;
}

.panel-header,
.detail-header,
.section-header,
.actions {
  justify-content: space-between;
  gap: 14px;
}

.panel-header {
  margin-bottom: 14px;
}

.application-card {
  display: flex;
  width: 100%;
  flex-direction: column;
  align-items: flex-start;
  gap: 8px;
  margin-bottom: 10px;
  color: inherit;
  padding: 14px;
  text-align: left;
}

.application-card.active,
.application-card:hover {
  border-color: #2563eb;
  background: #f8fbff;
}

.status-badge {
  display: inline-flex;
  width: fit-content;
  border-radius: 999px;
  background: #dcfce7;
  color: #166534;
  font-size: 12px;
  font-weight: 800;
  padding: 4px 8px;
}

.detail-header {
  align-items: flex-start;
  margin-bottom: 18px;
}

.detail-header h2 {
  margin: 10px 0 6px;
  font-size: 26px;
}

.header-actions,
.file-card-actions {
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 8px;
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
  margin: 0 0 18px;
}

.summary-grid div {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 12px;
}

dt {
  margin-bottom: 5px;
  color: #6b7280;
  font-size: 13px;
}

dd {
  margin: 0;
  overflow-wrap: anywhere;
  font-weight: 700;
}

.memo-section,
.file-section {
  margin-top: 18px;
  padding: 18px;
}

.memo-section p {
  margin-bottom: 0;
  color: #4b5563;
  line-height: 1.6;
  white-space: pre-line;
}

.file-actions {
  display: grid;
  grid-template-columns: 1fr;
  gap: 12px;
  margin: 16px 0;
}

.file-form {
  display: grid;
  grid-template-columns: minmax(0, 160px) minmax(0, 1fr) auto;
  gap: 10px;
  align-items: end;
}

.file-form .wide-field {
  grid-column: span 2;
}

.file-list {
  display: grid;
  gap: 10px;
}

.file-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  padding: 14px;
}

.file-card p {
  margin-bottom: 0;
  color: #6b7280;
}

.file-card a {
  color: #2563eb;
  font-weight: 700;
  text-decoration: none;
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

.status-message,
.empty-message,
.empty-detail p,
.application-card small {
  color: #6b7280;
}

.error-message,
.success-message {
  margin-bottom: 0;
  font-weight: 700;
  white-space: pre-line;
}

.error-message {
  color: #dc2626;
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
  width: min(760px, 100%);
  max-height: min(92vh, 900px);
  overflow: auto;
  padding: 24px;
}

.modal-header {
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 20px;
}

.icon-button {
  width: 36px;
  height: 36px;
  padding: 0;
}

.form-error {
  margin-bottom: 16px;
  border-radius: 6px;
  background: #fef2f2;
  padding: 12px;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

label {
  display: flex;
  min-width: 0;
  flex-direction: column;
  gap: 8px;
  font-weight: 700;
}

.full-field {
  grid-column: 1 / -1;
}

input,
select,
textarea {
  width: 100%;
  box-sizing: border-box;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  color: #111827;
  font: inherit;
  padding: 11px 12px;
}

textarea {
  resize: vertical;
}

input:focus,
select:focus,
textarea:focus {
  outline: 2px solid #bfdbfe;
  border-color: #2563eb;
}

.actions {
  justify-content: flex-end;
  margin-top: 20px;
}

@media (max-width: 1100px) {
  .application-layout,
  .summary-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 760px) {
  .page-header,
  .detail-header,
  .actions,
  .file-card {
    align-items: stretch;
    flex-direction: column;
  }

  .form-grid,
  .file-form {
    grid-template-columns: 1fr;
  }

  .file-form .wide-field,
  .full-field {
    grid-column: auto;
  }
}
</style>
