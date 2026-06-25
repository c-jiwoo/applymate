<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import ConfirmModal from '@/components/common/ConfirmModal.vue'
import NotificationModal from '@/components/common/NotificationModal.vue'
import EvidenceManager from '@/components/common/EvidenceManager.vue'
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
import { createSchedule, fetchSchedules } from '@/api/schedule'
import {
  applicationFileTypeOptions,
  applicationStatusOptions,
  formatDateTime,
  getApplicationFileTypeLabel,
  getApplicationStatusLabel,
} from '@/constants/application'
import { useConfirm } from '@/composables/useConfirm'
import { useNotification } from '@/composables/useNotification'

const applications = ref([])
const jobs = ref([])
const files = ref([])
const applicationFileMap = ref({})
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
const applicationSearchKeyword = ref('')
const applicationStatusFilter = ref('')
const openStatusMenuApplicationId = ref(null)
const { confirmation, confirm, confirmAction, cancelConfirm } = useConfirm()
const { notification, notify, closeNotification } = useNotification()

const applicationForm = reactive({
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

const getDeadlineTime = (deadline) => {
  if (!deadline) return null

  const time = new Date(deadline).getTime()

  return Number.isNaN(time) ? null : time
}

const compareByDeadlineUrgency = (a, b) => {
  const nowMs = Date.now()
  const aDeadlineTime = getDeadlineTime(a.deadline)
  const bDeadlineTime = getDeadlineTime(b.deadline)
  const aRank =
    aDeadlineTime == null ? 2 : aDeadlineTime >= nowMs ? 0 : 1
  const bRank =
    bDeadlineTime == null ? 2 : bDeadlineTime >= nowMs ? 0 : 1

  if (aRank !== bRank) return aRank - bRank
  if (aRank === 0) return aDeadlineTime - bDeadlineTime
  if (aRank === 1) return bDeadlineTime - aDeadlineTime

  const aFallback = a.appliedAt || a.createdAt || ''
  const bFallback = b.appliedAt || b.createdAt || ''

  return bFallback.localeCompare(aFallback)
}

const sortedApplications = computed(() =>
  [...applications.value].sort(compareByDeadlineUrgency),
)

const filteredApplications = computed(() => {
  const keyword = applicationSearchKeyword.value.trim().toLowerCase()

  return sortedApplications.value.filter((application) => {
    const matchesStatus =
      !applicationStatusFilter.value ||
      application.applicationStatus === applicationStatusFilter.value
    const searchableText = [
      application.companyName,
      application.position,
      application.memo,
      getApplicationStatusLabel(application.applicationStatus),
    ]
      .filter(Boolean)
      .join(' ')
      .toLowerCase()
    const matchesKeyword = !keyword || searchableText.includes(keyword)

    return matchesStatus && matchesKeyword
  })
})

const groupedApplications = computed(() =>
  applicationStatusOptions
    .map((statusOption) => ({
      ...statusOption,
      applications: filteredApplications.value.filter(
        (application) =>
          application.applicationStatus === statusOption.value,
      ),
    }))
    .filter((group) => group.applications.length),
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

const normalizeDateTime = (dateTime) =>
  dateTime ? String(dateTime).replace(' ', 'T').slice(0, 19) : ''

const getJobById = (jobId) =>
  jobs.value.find((job) => Number(job.jobId) === Number(jobId))

const getJobLabel = (job) =>
  `${job.companyName} - ${job.title} / ${job.position || '직무 미입력'}`

const resetApplicationForm = () => {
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
  jobId: null,
  companyName: applicationForm.companyName,
  position: applicationForm.position,
  applicationStatus: applicationForm.applicationStatus,
  appliedAt: toApiDateTime(applicationForm.appliedAt),
  deadline: toApiDateTime(applicationForm.deadline),
  memo: applicationForm.memo || null,
})

const buildDeadlineScheduleTitle = (application) =>
  [application.companyName, application.position, '서류 마감']
    .filter(Boolean)
    .join(' ')

const createDeadlineScheduleIfNeeded = async (application) => {
  if (!application?.deadline) return false

  try {
    const title = buildDeadlineScheduleTitle(application)
    const startAt = normalizeDateTime(application.deadline)
    const schedules = await fetchSchedules()
    const exists = schedules.some(
      (schedule) =>
        schedule.scheduleTypeCode === 'DEADLINE' &&
        normalizeDateTime(schedule.startAt) === startAt &&
        schedule.title === title,
    )

    if (exists) return false

    await createSchedule({
      applicationId: application.applicationId ?? null,
      scheduleTypeCode: 'DEADLINE',
      title,
      startAt,
      endAt: null,
      location: null,
      memo: '지원내역 마감일에서 자동 등록',
      reminderAt: null,
    })

    return true
  } catch {
    return false
  }
}

const syncApplicationDeadlineSchedules = async () => {
  await Promise.all(
    applications.value.map((application) =>
      createDeadlineScheduleIfNeeded(application),
    ),
  )
}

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

void loadJobs

const loadFiles = async () => {
  try {
    files.value = await fetchFiles()
  } catch {
    files.value = []
  }
}

const loadApplications = async ({ keepSelection = true } = {}) => {
  errorMessage.value = ''
  void keepSelection

  try {
    applications.value = await fetchApplications()
    await syncApplicationDeadlineSchedules()

    const fileEntries = await Promise.all(
      applications.value.map(async (application) => {
        try {
          const applicationFiles = await fetchApplicationFiles(application.applicationId)
          return [application.applicationId, applicationFiles]
        } catch {
          return [application.applicationId, []]
        }
      }),
    )

    applicationFileMap.value = Object.fromEntries(fileEntries)

    selectedApplicationId.value = null
    selectedFiles.value = []
    linkedCoverLetter.value = null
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
    const payload = buildApplicationPayload()
    const createdId = await createApplication(payload)
    const isScheduleCreated = await createDeadlineScheduleIfNeeded({
      ...payload,
      applicationId: createdId,
    })

    selectedApplicationId.value = createdId
    successMessage.value = isScheduleCreated
      ? '지원내역과 서류 마감 일정이 등록되었습니다.'
      : '지원내역이 등록되었습니다.'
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
  openStatusMenuApplicationId.value = null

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

const toggleStatusMenu = (applicationId) => {
  openStatusMenuApplicationId.value =
    Number(openStatusMenuApplicationId.value) === Number(applicationId)
      ? null
      : applicationId
}

const handleDocumentClick = (event) => {
  if (!openStatusMenuApplicationId.value) return
  if (event.target.closest('.status-menu-wrap')) return

  openStatusMenuApplicationId.value = null
}

const removeApplication = async (application = selectedApplication.value) => {
  if (!application) return

  const confirmed = await confirm({
    title: '지원내역 삭제',
    message: '선택한 지원내역을 삭제하시겠습니까?',
    confirmText: '삭제',
    danger: true,
  })
  if (!confirmed) return

  errorMessage.value = ''
  successMessage.value = ''
  isDeleting.value = true

  try {
    await deleteApplication(application.applicationId)
    if (Number(selectedApplicationId.value) === Number(application.applicationId)) {
      selectedApplicationId.value = null
      selectedFiles.value = []
      linkedCoverLetter.value = null
    }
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

  const confirmed = await confirm({
    title: '파일 연결 해제',
    message: '선택한 제출 파일 연결을 해제하시겠습니까?',
    confirmText: '해제',
    danger: true,
  })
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

const refreshApplicationFiles = async (applicationId) => {
  const applicationFiles = await fetchApplicationFiles(applicationId)

  applicationFileMap.value = {
    ...applicationFileMap.value,
    [applicationId]: applicationFiles,
  }

  await loadFiles()
}

const handleApplicationFileUpload = async (applicationId, { file, fileType }) => {
  await uploadApplicationFile(applicationId, file, fileType)
  notify('제출 파일이 업로드되었습니다.')
  await refreshApplicationFiles(applicationId)
}

const handleApplicationFileConnect = async (applicationId, fileId) => {
  await connectApplicationFile(applicationId, fileId)
  notify('기존 파일이 연결되었습니다.')
  await refreshApplicationFiles(applicationId)
}

const handleApplicationFileRemove = async (applicationId, fileId) => {
  await deleteApplicationFile(applicationId, fileId)
  notify('파일 연결이 해제되었습니다.')
  await refreshApplicationFiles(applicationId)
}

const handleApplicationFileDownload = async (file) => {
  const { blob } = await downloadFileBlob(file.fileId)
  const url = URL.createObjectURL(blob)
  const anchor = document.createElement('a')

  anchor.href = url
  anchor.download = file.originalName || `file-${file.fileId}`
  anchor.click()
  URL.revokeObjectURL(url)
}

onMounted(async () => {
  document.addEventListener('click', handleDocumentClick)
  isLoading.value = true
  await loadFiles()
  await loadApplications({ keepSelection: false })
  isLoading.value = false
})

onBeforeUnmount(() => {
  document.removeEventListener('click', handleDocumentClick)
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

      <section class="list-panel">
        <div class="panel-header">
          <h2>목록</h2>
          <span>{{ filteredApplications.length }} / {{ applications.length }}개</span>
        </div>

        <p v-if="!applications.length" class="empty-message">
          등록된 지원내역이 없습니다.
        </p>

        <div v-else class="list-controls">
          <label>
            검색
            <input
              v-model.trim="applicationSearchKeyword"
              type="search"
              placeholder="회사명 또는 직무 검색"
            />
          </label>
          <div class="status-filter-field">
            <span>상태</span>
            <div class="status-segmented" aria-label="지원 상태 필터">
              <button
                type="button"
                :class="{ active: applicationStatusFilter === '' }"
                @click="applicationStatusFilter = ''"
              >
                전체
              </button>
              <button
                v-for="option in applicationStatusOptions"
                :key="option.value"
                type="button"
                :class="{ active: applicationStatusFilter === option.value }"
                @click="applicationStatusFilter = option.value"
              >
                {{ option.label }}
              </button>
            </div>
          </div>
        </div>

        <p
          v-if="applications.length && !filteredApplications.length"
          class="empty-message"
        >
          조건에 맞는 지원내역이 없습니다.
        </p>

        <div v-else-if="applications.length" class="application-groups">
          <section
            v-for="group in groupedApplications"
            :key="group.value"
            class="application-group"
          >
            <div class="application-group-header">
              <h3>{{ group.label }}</h3>
              <span>{{ group.applications.length }}개</span>
            </div>

            <div class="application-list">
              <article
                v-for="application in group.applications"
                :key="application.applicationId"
                class="application-card"
              >
                <div class="application-card-header">
                  <div>
                    <h2>{{ application.companyName || '회사명 없음' }}</h2>
                    <p>{{ application.position || '직무 미입력' }}</p>
                  </div>

                  <div class="header-actions">
                    <div class="status-menu-wrap">
                      <button
                        type="button"
                        class="status-menu-trigger"
                        @click="toggleStatusMenu(application.applicationId)"
                      >
                        {{ getApplicationStatusLabel(application.applicationStatus) }}
                      </button>
                      <div
                        v-if="
                          Number(openStatusMenuApplicationId) ===
                          Number(application.applicationId)
                        "
                        class="status-menu"
                      >
                        <button
                          v-for="option in applicationStatusOptions"
                          :key="option.value"
                          type="button"
                          :class="{
                            active: application.applicationStatus === option.value,
                          }"
                          @click="changeStatus(application, option.value)"
                        >
                          {{ option.label }}
                        </button>
                      </div>
                    </div>
                    <button
                      type="button"
                      class="card-delete-button"
                      :disabled="isDeleting"
                      aria-label="지원내역 삭제"
                      title="지원내역 삭제"
                      @click="removeApplication(application)"
                    >
                      ×
                    </button>
                  </div>
                </div>

                <dl class="summary-grid">
                  <div>
                    <dt>지원 공고</dt>
                    <dd>
                      <RouterLink
                        v-if="application.jobId"
                        class="inline-link"
                        :to="{
                          name: 'job-detail',
                          params: { jobId: application.jobId },
                        }"
                      >
                        공고 보기
                      </RouterLink>
                      <span v-else>직접 등록</span>
                    </dd>
                  </div>
                  <div>
                    <dt>지원일</dt>
                    <dd>{{ formatDateTime(application.appliedAt) }}</dd>
                  </div>
                  <div>
                    <dt>마감일</dt>
                    <dd>{{ formatDateTime(application.deadline) }}</dd>
                  </div>
                  <div>
                    <dt>자기소개서</dt>
                    <dd>
                      <RouterLink
                        v-if="application.coverLetterId"
                        class="inline-link"
                        :to="{
                          name: 'cover-letter',
                          query: { coverLetterId: application.coverLetterId },
                        }"
                      >
                        자기소개서 보기
                      </RouterLink>
                      <span v-else>연결 없음</span>
                    </dd>
                  </div>
                </dl>

                <section class="memo-section">
                  <h3>메모</h3>
                  <p>{{ application.memo || '등록된 메모가 없습니다.' }}</p>
                </section>
                <div class="application-evidence-section">
                  <EvidenceManager
                    :files="applicationFileMap[application.applicationId] || []"
                    :available-files="files"
                    default-file-type="APPLICATION"
                    @upload="(payload) => handleApplicationFileUpload(application.applicationId, payload)"
                    @connect="(fileId) => handleApplicationFileConnect(application.applicationId, fileId)"
                    @remove="(fileId) => handleApplicationFileRemove(application.applicationId, fileId)"
                    @download="handleApplicationFileDownload"
                  />
                </div>
              </article>
            </div>
          </section>
        </div>
      </section>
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
          <label v-if="false" class="full-field">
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

.list-controls {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(360px, 520px);
  gap: 12px;
  margin-bottom: 16px;
}

.list-controls label,
.status-filter-field {
  display: flex;
  min-width: 0;
  flex-direction: column;
  gap: 6px;
  color: #374151;
  font-size: 13px;
  font-weight: 800;
}

.list-controls input {
  width: 100%;
  box-sizing: border-box;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  color: #111827;
  font: inherit;
  padding: 10px 11px;
}

.status-segmented {
  display: flex;
  min-width: 0;
  flex-wrap: wrap;
  gap: 4px;
  border: 1px solid #bfdbfe;
  border-radius: 8px;
  background: #eff6ff;
  padding: 4px;
}

.status-segmented button {
  min-height: 34px;
  border: 0;
  border-radius: 6px;
  background: transparent;
  color: #1d4ed8;
  font-size: 13px;
  font-weight: 800;
  padding: 7px 10px;
  white-space: nowrap;
}

.status-segmented button.active {
  background: #2563eb;
  color: #fff;
  box-shadow: 0 6px 14px rgb(37 99 235 / 18%);
}

.application-groups,
.application-list {
  display: grid;
}

.application-groups {
  gap: 22px;
}

.application-group {
  display: grid;
  gap: 10px;
}

.application-group-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  border-bottom: 1px solid #e5e7eb;
  padding-bottom: 8px;
}

.application-group-header h3 {
  margin: 0;
  color: #111827;
  font-size: 18px;
}

.application-group-header span {
  color: #6b7280;
  font-size: 13px;
  font-weight: 800;
}

.application-list {
  gap: 14px;
}

.application-card {
  display: flex;
  width: 100%;
  min-width: 0;
  box-sizing: border-box;
  flex-direction: column;
  align-items: flex-start;
  gap: 14px;
  color: inherit;
  padding: 16px;
  text-align: left;
}

.application-card-header {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  width: 100%;
  align-items: flex-start;
  gap: 16px;
}

.application-card-header > div:first-child {
  min-width: 0;
}

.application-card-header h2 {
  margin: 10px 0 6px;
  overflow-wrap: anywhere;
  font-size: 22px;
  line-height: 1.3;
}

.application-card-header p {
  margin-bottom: 0;
  color: #4b5563;
  overflow-wrap: anywhere;
}

.application-card.active,
.application-card:hover {
  border-color: #2563eb;
  background: #f8fbff;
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

.header-actions {
  min-width: 0;
}

.status-menu-wrap {
  position: relative;
  z-index: 2;
}

.status-menu-trigger {
  position: relative;
  display: inline-flex;
  min-height: 36px;
  align-items: center;
  border: 1px solid #bfdbfe;
  border-radius: 999px;
  background: #eff6ff;
  color: #1d4ed8;
  font-size: 13px;
  font-weight: 800;
  padding: 6px 28px 6px 11px;
  box-shadow: inset 0 0 0 1px rgb(255 255 255 / 55%);
}

.status-menu-trigger::after {
  position: absolute;
  right: 12px;
  width: 6px;
  height: 6px;
  border-right: 2px solid currentColor;
  border-bottom: 2px solid currentColor;
  content: '';
  transform: rotate(45deg) translateY(-2px);
}

.status-menu {
  position: absolute;
  z-index: 5;
  top: calc(100% + 6px);
  right: 0;
  display: grid;
  min-width: 150px;
  overflow: hidden;
  border: 1px solid #dbeafe;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 14px 28px rgb(15 23 42 / 14%);
  padding: 4px;
}

.status-menu button {
  border-radius: 6px;
  background: transparent;
  color: #374151;
  padding: 9px 10px;
  text-align: left;
}

.status-menu button:hover,
.status-menu button.active {
  background: #eff6ff;
  color: #1d4ed8;
}

.summary-grid {
  display: grid;
  width: 100%;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 12px;
  margin: 0 0 18px;
}

.summary-grid div {
  min-width: 0;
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

.inline-link {
  color: #2563eb;
  font-weight: 800;
  text-decoration: none;
}

.inline-link:hover {
  text-decoration: underline;
}

.memo-section,
.file-section {
  width: 100%;
  box-sizing: border-box;
  margin-top: 18px;
  padding: 18px;
}

.memo-section p {
  margin-bottom: 0;
  color: #4b5563;
  line-height: 1.6;
  white-space: pre-line;
}

.application-evidence-section {
  width: 100%;
  box-sizing: border-box;
  margin-top: 18px;
}

.application-evidence-section :deep(.evidence-manager),
.application-evidence-section :deep(.file-section) {
  width: 100%;
  box-sizing: border-box;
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

.card-delete-button {
  display: grid;
  width: 34px;
  height: 34px;
  place-items: center;
  border: 1px solid #fecaca;
  border-radius: 50%;
  background: #fef2f2;
  color: #dc2626;
  padding: 0;
  font-size: 24px;
  line-height: 1;
}

.card-delete-button:hover {
  background: #fee2e2;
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
  .summary-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 760px) {
  .page-header,
  .application-card-header,
  .detail-header,
  .actions,
  .file-card {
    align-items: stretch;
  }

  .page-header,
  .detail-header,
  .actions,
  .file-card {
    flex-direction: column;
  }

  .application-card-header {
    grid-template-columns: 1fr;
  }

  .header-actions {
    justify-content: flex-start;
  }

  .form-grid,
  .list-controls,
  .file-form {
    grid-template-columns: 1fr;
  }

  .status-segmented {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .file-form .wide-field,
  .full-field {
    grid-column: auto;
  }
}
</style>
