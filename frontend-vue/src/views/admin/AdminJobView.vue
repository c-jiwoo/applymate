<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  archiveAdminJob,
  approveAdminJobsBatch,
  createAdminJob,
  fetchAdminJob,
  fetchAdminJobs,
  fetchAdminJobSyncChanges,
  restoreAdminJob,
  runAdminJobAiBatch,
  runAdminJobAiResult,
  updateAdminJob,
  updateAdminJobAiResult,
  updateAdminJobApproval,
} from '@/api/adminJob'
import NotificationModal from '@/components/common/NotificationModal.vue'
import { useNotification } from '@/composables/useNotification'
import { formatDateTime, getRecruitmentStatusLabel } from '@/constants/job'

const route = useRoute()
const router = useRouter()

const jobs = ref([])
const selectedJob = ref(null)
const syncChanges = ref([])
const isLoading = ref(true)
const isDetailLoading = ref(false)
const isSaving = ref(false)
const isApproving = ref(false)
const isAiRunning = ref(false)
const isAiSaving = ref(false)
const isArchiving = ref(false)
const isRestoring = ref(false)
const isBatchRunning = ref(false)
const isBatchApproving = ref(false)
const errorMessage = ref('')
const successMessage = ref('')
const formErrorMessage = ref('')
const aiErrorMessage = ref('')
const isFormOpen = ref(false)
const isAiOpen = ref(false)
const editingJobId = ref(null)
const { notification, notify, closeNotification } = useNotification()
const confirmDialog = reactive({
  open: false,
  title: '',
  message: '',
  confirmText: '',
  variant: 'primary',
  action: null,
})

const filters = reactive({
  approvalStatus: '',
  recruitmentStatus: '',
  sourceSite: '',
  keyword: '',
  archived: 'false',
  page: 0,
  size: 20,
})

const pageInfo = reactive({
  page: 0,
  size: 20,
  totalElements: 0,
  totalPages: 0,
})

const jobStats = reactive({
  pending: 0,
  approved: 0,
  aiRequired: 0,
})

const jobForm = reactive({
  companyName: '',
  title: '',
  position: '',
  employmentType: '',
  careerLevel: '',
  location: '',
  startDate: '',
  endDate: '',
  originalUrl: '',
  sourceSite: 'ADMIN',
  rawContent: '',
  qualificationText: '',
  preferenceText: '',
  processText: '',
})

const aiForm = reactive({
  qualificationSummary: '',
  qualificationKeywordsText: '',
  preferenceSummary: '',
  preferenceKeywordsText: '',
  processSummary: '',
})

const approvalOptions = [
  { value: '', label: '전체' },
  { value: 'PENDING', label: '대기' },
  { value: 'APPROVED', label: '승인' },
  { value: 'REJECTED', label: '반려' },
]

const recruitmentOptions = [
  { value: '', label: '전체' },
  { value: 'OPEN', label: '모집 중' },
  { value: 'CLOSED', label: '마감' },
  { value: 'UNKNOWN', label: '미정' },
]

const archivedOptions = [
  { value: 'false', label: '운영 공고' },
  { value: 'true', label: '보관 공고' },
]

const sourceSiteOptions = [
  { value: '', label: '전체' },
  { value: 'ADMIN', label: '관리자 등록' },
  { value: 'PUBLIC_DATA_RECRUITMENT', label: '공공데이터' },
]

const sourceSiteFormOptions = sourceSiteOptions.filter((option) => option.value)

const selectedJobId = computed(() => selectedJob.value?.jobId)
const selectedAiResult = computed(() => selectedJob.value?.aiResult || {})
const hasPreviousPage = computed(() => pageInfo.page > 0)
const hasNextPage = computed(() => pageInfo.page + 1 < pageInfo.totalPages)

const getErrorMessage = (error, fallbackMessage) => {
  const data = error.response?.data

  if (typeof data === 'string') return data
  if (data?.message) return data.message
  if (data?.error) return data.error
  if (error.message) return error.message
  return fallbackMessage
}

const toInputDateTime = (value) => {
  if (!value) return ''
  return value.slice(0, 16)
}

const toApiDateTime = (value) => {
  if (!value) return null
  return value.length === 16 ? `${value}:00` : value
}

const splitKeywords = (value) =>
  value
    .split(',')
    .map((keyword) => keyword.trim())
    .filter(Boolean)

const stringifyKeywords = (value) => {
  if (Array.isArray(value)) return value.join(', ')
  return value || ''
}

const getApprovalLabel = (status) =>
  approvalOptions.find((option) => option.value === status)?.label ||
  status ||
  '-'

const getAiStatusLabel = (status) => {
  if (status === 'NOT_STARTED') return '미시작'
  if (status === 'PROCESSING') return '처리 중'
  if (status === 'COMPLETED') return '완료'
  if (status === 'FAILED') return '실패'
  return status || '-'
}

const getSourceSiteLabel = (sourceSite) =>
  sourceSiteOptions.find((option) => option.value === sourceSite)?.label ||
  sourceSite ||
  '-'

const buildFilters = (overrides = {}) => ({
  approvalStatus: filters.approvalStatus,
  recruitmentStatus: filters.recruitmentStatus,
  sourceSite: filters.sourceSite,
  keyword: filters.keyword.trim(),
  archived: filters.archived,
  page: filters.page,
  size: filters.size,
  ...overrides,
})

const applyPage = (pageData) => {
  jobs.value = pageData.content || []
  pageInfo.page = pageData.page ?? filters.page
  pageInfo.size = pageData.size ?? filters.size
  pageInfo.totalElements = pageData.totalElements ?? jobs.value.length
  pageInfo.totalPages = pageData.totalPages ?? (jobs.value.length ? 1 : 0)
}

const loadJobStats = async () => {
  const baseParams = {
    recruitmentStatus: filters.recruitmentStatus,
    sourceSite: filters.sourceSite,
    keyword: filters.keyword.trim(),
    archived: filters.archived,
    page: 0,
    size: 100,
  }

  const [pending, approved] = await Promise.all([
    fetchAdminJobs({ ...baseParams, approvalStatus: 'PENDING' }),
    fetchAdminJobs({ ...baseParams, approvalStatus: 'APPROVED', size: 1 }),
  ])

  jobStats.pending = pending.totalElements ?? 0
  jobStats.approved = approved.totalElements ?? 0
  jobStats.aiRequired = (pending.content || []).filter((job) =>
    ['NOT_STARTED', 'FAILED'].includes(job.aiStatus),
  ).length

  const totalPages = pending.totalPages ?? 0

  if (totalPages > 1) {
    const remainingPages = Array.from({ length: totalPages - 1 }, (_, index) =>
      index + 1,
    )
    const pageResults = await Promise.all(
      remainingPages.map((page) =>
        fetchAdminJobs({ ...baseParams, approvalStatus: 'PENDING', page }),
      ),
    )

    jobStats.aiRequired += pageResults.reduce(
      (count, pageData) =>
        count +
        (pageData.content || []).filter((job) =>
          ['NOT_STARTED', 'FAILED'].includes(job.aiStatus),
        ).length,
      0,
    )
  }
}

const loadJobs = async () => {
  errorMessage.value = ''
  isLoading.value = true

  try {
    const data = await fetchAdminJobs(buildFilters())
    applyPage(data)
    await loadJobStats()
  } catch (error) {
    errorMessage.value = getErrorMessage(
      error,
      '관리자 채용공고 목록을 불러오지 못했습니다.',
    )
  } finally {
    isLoading.value = false
  }
}

const loadSyncChanges = async (jobId) => {
  try {
    syncChanges.value = await fetchAdminJobSyncChanges(jobId)
  } catch {
    syncChanges.value = []
  }
}

const selectJob = async (job) => {
  const jobId = job?.jobId || job
  if (!jobId) return

  errorMessage.value = ''
  successMessage.value = ''
  aiErrorMessage.value = ''
  isDetailLoading.value = true

  try {
    selectedJob.value = await fetchAdminJob(jobId)
    await loadSyncChanges(jobId)

    if (String(route.params.jobId || '') !== String(jobId)) {
      await router.replace({ name: 'admin-job-detail', params: { jobId } })
    }
  } catch (error) {
    errorMessage.value = getErrorMessage(
      error,
      '채용공고 상세 정보를 불러오지 못했습니다.',
    )
  } finally {
    isDetailLoading.value = false
  }
}

const resetForm = () => {
  Object.assign(jobForm, {
    companyName: '',
    title: '',
    position: '',
    employmentType: '',
    careerLevel: '',
    location: '',
    startDate: '',
    endDate: '',
    originalUrl: '',
    sourceSite: 'ADMIN',
    rawContent: '',
    qualificationText: '',
    preferenceText: '',
    processText: '',
  })
}

const fillForm = (job) => {
  Object.assign(jobForm, {
    companyName: job.companyName || '',
    title: job.title || '',
    position: job.position || '',
    employmentType: job.employmentType || '',
    careerLevel: job.careerLevel || '',
    location: job.location || '',
    startDate: toInputDateTime(job.startDate),
    endDate: toInputDateTime(job.endDate),
    originalUrl: job.originalUrl || '',
    sourceSite: job.sourceSite || 'ADMIN',
    rawContent: job.rawContent || '',
    qualificationText: job.qualificationText || '',
    preferenceText: job.preferenceText || '',
    processText: job.processText || '',
  })
}

const buildJobPayload = () => ({
  companyName: jobForm.companyName.trim(),
  title: jobForm.title.trim(),
  position: jobForm.position.trim() || null,
  employmentType: jobForm.employmentType.trim() || null,
  careerLevel: jobForm.careerLevel.trim() || null,
  location: jobForm.location.trim() || null,
  startDate: toApiDateTime(jobForm.startDate),
  endDate: toApiDateTime(jobForm.endDate),
  originalUrl: jobForm.originalUrl.trim() || null,
  sourceSite: jobForm.sourceSite || 'ADMIN',
  rawContent: jobForm.rawContent.trim() || null,
  qualificationText: jobForm.qualificationText.trim() || null,
  preferenceText: jobForm.preferenceText.trim() || null,
  processText: jobForm.processText.trim() || null,
})

const openCreateForm = () => {
  editingJobId.value = null
  resetForm()
  formErrorMessage.value = ''
  isFormOpen.value = true
}

const openEditForm = () => {
  if (!selectedJob.value) return

  editingJobId.value = selectedJobId.value
  fillForm(selectedJob.value)
  formErrorMessage.value = ''
  isFormOpen.value = true
}

const closeForm = () => {
  isFormOpen.value = false
  formErrorMessage.value = ''
}

const saveJob = async () => {
  formErrorMessage.value = ''
  successMessage.value = ''
  isSaving.value = true

  try {
    const payload = buildJobPayload()

    if (editingJobId.value) {
      await updateAdminJob(editingJobId.value, payload)
      successMessage.value = '채용공고를 수정했습니다.'
      await selectJob(editingJobId.value)
    } else {
      const createdJobId = await createAdminJob(payload)
      successMessage.value = '채용공고를 등록했습니다.'
      await loadJobs()
      await selectJob(createdJobId)
    }

    closeForm()
    await loadJobs()
  } catch (error) {
    formErrorMessage.value = getErrorMessage(
      error,
      '채용공고 저장에 실패했습니다.',
    )
  } finally {
    isSaving.value = false
  }
}

const approveJob = async (approvalStatus) => {
  if (!selectedJob.value) return

  const rejectionReason =
    approvalStatus === 'REJECTED'
      ? window.prompt('반려 사유를 입력하세요.')
      : null

  if (approvalStatus === 'REJECTED' && rejectionReason === null) return

  isApproving.value = true
  errorMessage.value = ''
  successMessage.value = ''

  try {
    await updateAdminJobApproval(selectedJobId.value, {
      approvalStatus,
      rejectionReason: rejectionReason || null,
    })

    successMessage.value =
      approvalStatus === 'APPROVED'
        ? '채용공고를 승인했습니다.'
        : '채용공고를 반려했습니다.'
    await selectJob(selectedJobId.value)
    await loadJobs()
  } catch (error) {
    errorMessage.value = getErrorMessage(error, '승인 상태 변경에 실패했습니다.')
  } finally {
    isApproving.value = false
  }
}

const runAi = async () => {
  if (!selectedJob.value) return

  isAiRunning.value = true
  errorMessage.value = ''
  successMessage.value = ''

  try {
    await runAdminJobAiResult(selectedJobId.value)
    successMessage.value = 'AI 분석을 실행했습니다.'
    await selectJob(selectedJobId.value)
    await loadJobs()
  } catch (error) {
    errorMessage.value = getErrorMessage(error, 'AI 분석 실행에 실패했습니다.')
  } finally {
    isAiRunning.value = false
  }
}

const executeBatchAi = async () => {
  isBatchRunning.value = true
  errorMessage.value = ''
  successMessage.value = ''

  try {
    const result = await runAdminJobAiBatch(20)
    const count = result?.successCount ?? result?.processedCount ?? ''
    successMessage.value =
      count === ''
        ? '대기 공고 AI 일괄 분석을 실행했습니다.'
        : `${count}건의 AI 분석을 처리했습니다. 분석된 공고는 승인 대기 상태로 유지됩니다.`
    await loadJobs()
    if (selectedJobId.value) await selectJob(selectedJobId.value)
  } catch (error) {
    errorMessage.value = getErrorMessage(error, 'AI 일괄 분석에 실패했습니다.')
  } finally {
    isBatchRunning.value = false
  }
}

const runBatchAi = () => {
  openConfirmDialog({
    title: 'AI 일괄 분석',
    message:
      'AI 분석이 필요한 승인 대기 공고를 최대 20건까지 분석합니다. 진행할까요?',
    confirmText: '분석 시작',
    variant: 'primary',
    action: executeBatchAi,
  })
}

const executeApproveBatch = async () => {
  isBatchApproving.value = true
  errorMessage.value = ''
  successMessage.value = ''

  try {
    const result = await approveAdminJobsBatch(100)
    const approvedCount = result?.approvedCount ?? 0
    const targetCount = result?.targetCount ?? approvedCount

    successMessage.value =
      targetCount === 0
        ? '일괄 승인할 대기 공고가 없습니다.'
        : `${approvedCount}건의 대기 공고를 승인했습니다.`
    await loadJobs()
    if (selectedJobId.value) await selectJob(selectedJobId.value)
  } catch (error) {
    errorMessage.value = getErrorMessage(error, '대기 공고 일괄 승인에 실패했습니다.')
  } finally {
    isBatchApproving.value = false
  }
}

const approveBatch = () => {
  openConfirmDialog({
    title: '대기 공고 일괄 승인',
    message:
      'AI 분석 결과가 있는 승인 대기 공고를 최대 100건까지 승인합니다. 진행할까요?',
    confirmText: '일괄 승인',
    variant: 'success',
    action: executeApproveBatch,
  })
}

const openAiForm = () => {
  if (!selectedJob.value) return

  const aiResult = selectedAiResult.value

  Object.assign(aiForm, {
    qualificationSummary: aiResult.qualificationSummary || '',
    qualificationKeywordsText: stringifyKeywords(
      aiResult.qualificationKeywords,
    ),
    preferenceSummary: aiResult.preferenceSummary || '',
    preferenceKeywordsText: stringifyKeywords(
      aiResult.preferenceKeywords,
    ),
    processSummary: aiResult.processSummary || '',
  })
  aiErrorMessage.value = ''
  isAiOpen.value = true
}

const closeAiForm = () => {
  isAiOpen.value = false
  aiErrorMessage.value = ''
}

const saveAiResult = async () => {
  if (!selectedJob.value) return

  isAiSaving.value = true
  aiErrorMessage.value = ''
  successMessage.value = ''

  try {
    await updateAdminJobAiResult(selectedJobId.value, {
      qualificationSummary: aiForm.qualificationSummary.trim() || null,
      qualificationKeywords: splitKeywords(aiForm.qualificationKeywordsText),
      preferenceSummary: aiForm.preferenceSummary.trim() || null,
      preferenceKeywords: splitKeywords(aiForm.preferenceKeywordsText),
      processSummary: aiForm.processSummary.trim() || null,
    })

    successMessage.value = 'AI 분석 결과를 수정했습니다.'
    closeAiForm()
    await selectJob(selectedJobId.value)
    await loadJobs()
  } catch (error) {
    aiErrorMessage.value = getErrorMessage(
      error,
      'AI 분석 결과 수정에 실패했습니다.',
    )
  } finally {
    isAiSaving.value = false
  }
}

const archiveJob = async () => {
  if (!selectedJob.value) return

  const deletionReason = window.prompt(
    '보관 사유를 입력하세요. 빈 값으로도 처리할 수 있습니다.',
  )
  if (deletionReason === null) return

  isArchiving.value = true
  errorMessage.value = ''
  successMessage.value = ''

  try {
    await archiveAdminJob(selectedJobId.value, deletionReason.trim())
    successMessage.value = '채용공고를 보관 처리했습니다.'
    selectedJob.value = null
    syncChanges.value = []
    await router.replace({ name: 'admin-jobs' })
    await loadJobs()
  } catch (error) {
    errorMessage.value = getErrorMessage(
      error,
      '채용공고 보관 처리에 실패했습니다.',
    )
  } finally {
    isArchiving.value = false
  }
}

const restoreJob = async () => {
  if (!selectedJob.value) return

  isRestoring.value = true
  errorMessage.value = ''
  successMessage.value = ''

  try {
    await restoreAdminJob(selectedJobId.value, {})
    successMessage.value = '채용공고를 복구했습니다.'
    await selectJob(selectedJobId.value)
    await loadJobs()
  } catch (error) {
    errorMessage.value = getErrorMessage(error, '채용공고 복구에 실패했습니다.')
  } finally {
    isRestoring.value = false
  }
}

const searchJobs = () => {
  filters.page = 0
  loadJobs()
}

const resetFilters = () => {
  Object.assign(filters, {
    approvalStatus: '',
    recruitmentStatus: '',
    sourceSite: '',
    keyword: '',
    archived: 'false',
    page: 0,
    size: 20,
  })
  loadJobs()
}

const openConfirmDialog = ({
  title,
  message,
  confirmText,
  variant = 'primary',
  action,
}) => {
  confirmDialog.title = title
  confirmDialog.message = message
  confirmDialog.confirmText = confirmText
  confirmDialog.variant = variant
  confirmDialog.action = action
  confirmDialog.open = true
}

const closeConfirmDialog = () => {
  confirmDialog.open = false
  confirmDialog.title = ''
  confirmDialog.message = ''
  confirmDialog.confirmText = ''
  confirmDialog.variant = 'primary'
  confirmDialog.action = null
}

const confirmDialogAction = async () => {
  const action = confirmDialog.action
  closeConfirmDialog()

  if (action) {
    await action()
  }
}

const movePage = (page) => {
  filters.page = page
  loadJobs()
}

onMounted(async () => {
  await loadJobs()

  if (route.params.jobId) {
    await selectJob(route.params.jobId)
  }
})

watch(
  () => route.params.jobId,
  (jobId) => {
    if (jobId && String(jobId) !== String(selectedJobId.value || '')) {
      selectJob(jobId)
    }
  },
)

watch(successMessage, (message) => {
  if (message) notify(message, '처리 완료')
})

watch(errorMessage, (message) => {
  if (message) notify(message, '처리 실패')
})
</script>

<template>
  <section class="admin-job-page">
    <div class="page-header">
      <div>
        <p class="eyebrow">Admin Jobs</p>
        <h1>관리자 채용공고</h1>
      </div>

      <div class="header-actions">
        <div class="batch-action">
          <button
            type="button"
            class="secondary-button"
            :disabled="isBatchRunning"
            aria-describedby="ai-batch-help"
            @click="runBatchAi"
          >
            {{ isBatchRunning ? '일괄 분석 중...' : 'AI 일괄 분석' }}
          </button>
          <small id="ai-batch-help" role="tooltip">대기 공고 최대 20건</small>
        </div>
        <div class="batch-action">
          <button
            type="button"
            class="success-button"
            :disabled="isBatchApproving"
            aria-describedby="approval-batch-help"
            @click="approveBatch"
          >
            {{ isBatchApproving ? '승인 중...' : '대기 일괄 승인' }}
          </button>
          <small id="approval-batch-help" role="tooltip">
            AI 완료 공고 최대 100건
          </small>
        </div>
        <button type="button" @click="openCreateForm">공고 등록</button>
      </div>
    </div>

    <div class="summary-grid">
      <div class="summary-item">
        <span>조회 공고</span>
        <strong>{{ pageInfo.totalElements }}</strong>
      </div>
      <div class="summary-item">
        <span>승인 대기</span>
        <strong>{{ jobStats.pending }}</strong>
      </div>
      <div class="summary-item">
        <span>승인 완료</span>
        <strong>{{ jobStats.approved }}</strong>
      </div>
      <div class="summary-item">
        <span>AI 분석 필요</span>
        <strong>{{ jobStats.aiRequired }}</strong>
      </div>
    </div>

    <form class="filter-panel" @submit.prevent="searchJobs">
      <label class="wide-field">
        통합 검색
        <input
          v-model.trim="filters.keyword"
          type="search"
          placeholder="회사명 또는 공고명"
        />
      </label>

      <label>
        승인 상태
        <select v-model="filters.approvalStatus">
          <option
            v-for="option in approvalOptions"
            :key="option.value"
            :value="option.value"
          >
            {{ option.label }}
          </option>
        </select>
      </label>

      <label>
        모집 상태
        <select v-model="filters.recruitmentStatus">
          <option
            v-for="option in recruitmentOptions"
            :key="option.value"
            :value="option.value"
          >
            {{ option.label }}
          </option>
        </select>
      </label>

      <label>
        출처
        <select v-model="filters.sourceSite">
          <option
            v-for="option in sourceSiteOptions"
            :key="option.value"
            :value="option.value"
          >
            {{ option.label }}
          </option>
        </select>
      </label>

      <label>
        보관 여부
        <select v-model="filters.archived">
          <option
            v-for="option in archivedOptions"
            :key="option.value"
            :value="option.value"
          >
            {{ option.label }}
          </option>
        </select>
      </label>

      <div class="filter-actions">
        <button type="button" class="secondary-button" @click="resetFilters">
          초기화
        </button>
        <button type="submit">검색</button>
      </div>
    </form>

    <div class="admin-layout">
      <section class="list-panel">
        <div class="panel-header">
          <h2>공고 목록</h2>
          <button type="button" class="text-button" @click="loadJobs">
            새로고침
          </button>
        </div>

        <p v-if="isLoading" class="status-message">
          채용공고 목록을 불러오는 중...
        </p>
        <p v-else-if="!jobs.length" class="empty-message">
          조회된 채용공고가 없습니다.
        </p>

        <div v-else class="job-list">
          <button
            v-for="job in jobs"
            :key="job.jobId"
            type="button"
            class="job-row"
            :class="{ active: Number(job.jobId) === Number(selectedJobId) }"
            @click="selectJob(job)"
          >
            <span class="job-row-main">
              <strong>{{ job.companyName || '-' }}</strong>
              <small>{{ job.title || '-' }}</small>
              <small>{{ job.position || '-' }} · {{ formatDateTime(job.endDate) }}</small>
            </span>
            <span class="row-badges">
              <em :class="['badge', `approval-${job.approvalStatus || 'none'}`]">
                {{ getApprovalLabel(job.approvalStatus) }}
              </em>
              <em class="badge ai-badge">{{ getAiStatusLabel(job.aiStatus) }}</em>
            </span>
          </button>
        </div>

        <div class="pagination">
          <button
            type="button"
            :disabled="!hasPreviousPage"
            @click="movePage(pageInfo.page - 1)"
          >
            이전
          </button>
          <span>{{ pageInfo.page + 1 }} / {{ pageInfo.totalPages || 1 }}</span>
          <button
            type="button"
            :disabled="!hasNextPage"
            @click="movePage(pageInfo.page + 1)"
          >
            다음
          </button>
        </div>
      </section>

      <section class="detail-panel">
        <p v-if="isDetailLoading" class="status-message">
          채용공고 상세 정보를 불러오는 중...
        </p>

        <div v-else-if="selectedJob" class="detail-content">
          <div class="detail-header">
            <div>
              <p class="eyebrow">Job Detail</p>
              <h2>{{ selectedJob.title }}</h2>
              <p>{{ selectedJob.companyName }} · {{ selectedJob.position || '-' }}</p>
            </div>
            <span
              :class="[
                'status-badge',
                `approval-${selectedJob.approvalStatus || 'none'}`,
              ]"
            >
              {{ getApprovalLabel(selectedJob.approvalStatus) }}
            </span>
          </div>

          <div class="action-bar">
            <button type="button" @click="openEditForm">수정</button>
            <button
              type="button"
              class="success-button"
              :disabled="isApproving"
              @click="approveJob('APPROVED')"
            >
              승인
            </button>
            <button
              type="button"
              class="warning-button"
              :disabled="isApproving"
              @click="approveJob('REJECTED')"
            >
              반려
            </button>
            <button
              type="button"
              class="secondary-button"
              :disabled="isAiRunning"
              @click="runAi"
            >
              {{ isAiRunning ? '분석 중...' : 'AI 분석' }}
            </button>
            <button type="button" class="secondary-button" @click="openAiForm">
              AI 결과 수정
            </button>
            <button
              v-if="selectedJob.deletedAt"
              type="button"
              class="success-button"
              :disabled="isRestoring"
              @click="restoreJob"
            >
              {{ isRestoring ? '복구 중...' : '복구' }}
            </button>
            <button
              v-else
              type="button"
              class="danger-button"
              :disabled="isArchiving"
              @click="archiveJob"
            >
              {{ isArchiving ? '보관 중...' : '보관' }}
            </button>
          </div>

          <dl class="detail-list">
            <div>
              <dt>공고 ID</dt>
              <dd>{{ selectedJob.jobId }}</dd>
            </div>
            <div>
              <dt>모집 상태</dt>
              <dd>{{ getRecruitmentStatusLabel(selectedJob.recruitmentStatus) }}</dd>
            </div>
            <div>
              <dt>AI 상태</dt>
              <dd>{{ getAiStatusLabel(selectedJob.aiStatus) }}</dd>
            </div>
            <div>
              <dt>출처</dt>
              <dd>{{ getSourceSiteLabel(selectedJob.sourceSite) }}</dd>
            </div>
            <div>
              <dt>고용 형태</dt>
              <dd>{{ selectedJob.employmentType || '-' }}</dd>
            </div>
            <div>
              <dt>경력</dt>
              <dd>{{ selectedJob.careerLevel || '-' }}</dd>
            </div>
            <div>
              <dt>근무지</dt>
              <dd>{{ selectedJob.location || '-' }}</dd>
            </div>
            <div>
              <dt>접수 기간</dt>
              <dd>
                {{ formatDateTime(selectedJob.startDate) }} ~
                {{ formatDateTime(selectedJob.endDate) }}
              </dd>
            </div>
            <div class="full-row">
              <dt>원문 URL</dt>
              <dd>
                <a
                  v-if="selectedJob.originalUrl"
                  :href="selectedJob.originalUrl"
                  target="_blank"
                  rel="noreferrer"
                >
                  {{ selectedJob.originalUrl }}
                </a>
                <span v-else>-</span>
              </dd>
            </div>
            <div v-if="selectedJob.rejectionReason" class="full-row">
              <dt>반려 사유</dt>
              <dd>{{ selectedJob.rejectionReason }}</dd>
            </div>
          </dl>

          <div class="content-sections">
            <section>
              <h3>자격 요건</h3>
              <p>
                {{
                  selectedJob.qualificationText ||
                  selectedAiResult.qualificationSummary ||
                  '-'
                }}
              </p>
            </section>
            <section>
              <h3>우대 사항</h3>
              <p>
                {{
                  selectedJob.preferenceText ||
                  selectedAiResult.preferenceSummary ||
                  '-'
                }}
              </p>
            </section>
            <section>
              <h3>전형 절차</h3>
              <p>{{ selectedJob.processText || selectedAiResult.processSummary || '-' }}</p>
            </section>
            <section>
              <h3>원문 내용</h3>
              <p>{{ selectedJob.rawContent || '-' }}</p>
            </section>
          </div>

          <div class="ai-panel">
            <div class="panel-header compact">
              <h3>AI 분석 결과</h3>
              <span>{{ getAiStatusLabel(selectedJob.aiStatus) }}</span>
            </div>
            <dl>
              <div>
                <dt>자격 요약</dt>
                <dd>{{ selectedAiResult.qualificationSummary || '-' }}</dd>
              </div>
              <div>
                <dt>자격 키워드</dt>
                <dd>{{ stringifyKeywords(selectedAiResult.qualificationKeywords) || '-' }}</dd>
              </div>
              <div>
                <dt>우대 요약</dt>
                <dd>{{ selectedAiResult.preferenceSummary || '-' }}</dd>
              </div>
              <div>
                <dt>우대 키워드</dt>
                <dd>{{ stringifyKeywords(selectedAiResult.preferenceKeywords) || '-' }}</dd>
              </div>
              <div>
                <dt>절차 요약</dt>
                <dd>{{ selectedAiResult.processSummary || '-' }}</dd>
              </div>
            </dl>
          </div>

          <div class="sync-panel">
            <div class="panel-header compact">
              <h3>동기화 변경 이력</h3>
              <span>{{ syncChanges.length }}건</span>
            </div>
            <p v-if="!syncChanges.length" class="empty-message">
              변경 이력이 없습니다.
            </p>
            <ul v-else>
              <li
                v-for="(change, index) in syncChanges"
                :key="change.changeId || index"
              >
                <strong>{{ change.fieldName || change.field || '필드' }}</strong>
                <span>{{ change.oldValue || '-' }} → {{ change.newValue || '-' }}</span>
              </li>
            </ul>
          </div>
        </div>

        <p v-else class="empty-message">
          왼쪽 목록에서 채용공고를 선택하세요.
        </p>
      </section>
    </div>

    <div
      v-if="isFormOpen"
      class="modal-backdrop"
      role="presentation"
      @click.self="closeForm"
    >
      <form class="modal-panel" @submit.prevent="saveJob">
        <div class="modal-header">
          <div>
            <p class="eyebrow">{{ editingJobId ? 'Edit Job' : 'New Job' }}</p>
            <h2>{{ editingJobId ? '채용공고 수정' : '채용공고 등록' }}</h2>
          </div>
          <button type="button" class="icon-button" aria-label="닫기" @click="closeForm">
            x
          </button>
        </div>

        <p v-if="formErrorMessage" class="error-message form-error">
          {{ formErrorMessage }}
        </p>

        <div class="form-grid">
          <label>
            회사명
            <input v-model.trim="jobForm.companyName" required />
          </label>
          <label>
            공고명
            <input v-model.trim="jobForm.title" required />
          </label>
          <label>
            직무
            <input v-model.trim="jobForm.position" />
          </label>
          <label>
            고용 형태
            <input v-model.trim="jobForm.employmentType" />
          </label>
          <label>
            경력
            <input v-model.trim="jobForm.careerLevel" />
          </label>
          <label>
            근무지
            <input v-model.trim="jobForm.location" />
          </label>
          <label>
            시작일
            <input v-model="jobForm.startDate" type="datetime-local" />
          </label>
          <label>
            마감일
            <input v-model="jobForm.endDate" type="datetime-local" />
          </label>
          <label>
            출처
            <select v-model="jobForm.sourceSite">
              <option
                v-for="option in sourceSiteFormOptions"
                :key="option.value"
                :value="option.value"
              >
                {{ option.label }}
              </option>
            </select>
          </label>
          <label>
            원문 URL
            <input v-model.trim="jobForm.originalUrl" type="url" />
          </label>
          <label class="full-field">
            자격 요건 원문
            <textarea v-model.trim="jobForm.qualificationText" rows="4" />
          </label>
          <label class="full-field">
            우대 사항 원문
            <textarea v-model.trim="jobForm.preferenceText" rows="4" />
          </label>
          <label class="full-field">
            전형 절차 원문
            <textarea v-model.trim="jobForm.processText" rows="4" />
          </label>
          <label class="full-field">
            전체 원문
            <textarea v-model.trim="jobForm.rawContent" rows="6" />
          </label>
        </div>

        <div class="modal-actions">
          <button type="button" class="secondary-button" @click="closeForm">
            취소
          </button>
          <button type="submit" :disabled="isSaving">
            {{ isSaving ? '저장 중...' : '저장' }}
          </button>
        </div>
      </form>
    </div>

    <div
      v-if="isAiOpen"
      class="modal-backdrop"
      role="presentation"
      @click.self="closeAiForm"
    >
      <form class="modal-panel small-panel" @submit.prevent="saveAiResult">
        <div class="modal-header">
          <div>
            <p class="eyebrow">AI Result</p>
            <h2>AI 분석 결과 수정</h2>
          </div>
          <button type="button" class="icon-button" aria-label="닫기" @click="closeAiForm">
            x
          </button>
        </div>

        <p v-if="aiErrorMessage" class="error-message form-error">
          {{ aiErrorMessage }}
        </p>

        <div class="form-grid one-column">
          <label>
            자격 요약
            <textarea v-model.trim="aiForm.qualificationSummary" rows="3" />
          </label>
          <label>
            자격 키워드
            <input
              v-model.trim="aiForm.qualificationKeywordsText"
              placeholder="Java, Spring Boot"
            />
          </label>
          <label>
            우대 요약
            <textarea v-model.trim="aiForm.preferenceSummary" rows="3" />
          </label>
          <label>
            우대 키워드
            <input
              v-model.trim="aiForm.preferenceKeywordsText"
              placeholder="AWS, MySQL"
            />
          </label>
          <label>
            절차 요약
            <textarea v-model.trim="aiForm.processSummary" rows="3" />
          </label>
        </div>

        <div class="modal-actions">
          <button type="button" class="secondary-button" @click="closeAiForm">
            취소
          </button>
          <button type="submit" :disabled="isAiSaving">
            {{ isAiSaving ? '저장 중...' : '저장' }}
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

    <div
      v-if="confirmDialog.open"
      class="confirm-backdrop"
      role="presentation"
      @click.self="closeConfirmDialog"
    >
      <section
        class="confirm-panel"
        role="dialog"
        aria-modal="true"
        aria-labelledby="admin-job-confirm-title"
      >
        <div :class="['confirm-icon', confirmDialog.variant]" aria-hidden="true">
          !
        </div>
        <div class="confirm-copy">
          <p class="eyebrow">{{ confirmDialog.title }}</p>
          <h2 id="admin-job-confirm-title">{{ confirmDialog.message }}</h2>
        </div>
        <div class="confirm-actions">
          <button
            type="button"
            class="secondary-button"
            @click="closeConfirmDialog"
          >
            취소
          </button>
          <button
            type="button"
            :class="[
              confirmDialog.variant === 'success'
                ? 'success-button'
                : 'primary-button',
            ]"
            @click="confirmDialogAction"
          >
            {{ confirmDialog.confirmText }}
          </button>
        </div>
      </section>
    </div>
  </section>
</template>

<style scoped>
.admin-job-page {
  color: #1f2937;
}

.page-header,
.header-actions,
.panel-header,
.detail-header,
.action-bar,
.modal-header,
.modal-actions,
.pagination {
  display: flex;
  align-items: center;
}

.page-header {
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 24px;
}

.header-actions {
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 8px;
}

.batch-action {
  position: relative;
  display: inline-flex;
  justify-content: flex-end;
}

.batch-action small {
  position: absolute;
  z-index: 5;
  right: 0;
  top: calc(100% + 8px);
  width: max-content;
  max-width: 220px;
  border-radius: 6px;
  background: #111827;
  color: #fff;
  opacity: 0;
  padding: 7px 9px;
  pointer-events: none;
  font-size: 12px;
  font-weight: 700;
  line-height: 1.4;
  transform: translateY(-4px);
  transition:
    opacity 0.16s ease,
    transform 0.16s ease;
  white-space: nowrap;
}

.batch-action:hover small,
.batch-action:focus-within small {
  opacity: 1;
  transform: translateY(0);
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

h3 {
  margin-bottom: 10px;
  font-size: 16px;
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
  margin-bottom: 18px;
}

.summary-item,
.filter-panel,
.list-panel,
.detail-panel,
.content-sections section,
.ai-panel,
.sync-panel,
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
.job-row small,
.detail-header p,
.detail-list dt,
.ai-panel dt,
.sync-panel span {
  color: #6b7280;
}

.summary-item strong {
  display: block;
  margin-top: 8px;
  font-size: 24px;
}

.filter-panel {
  display: grid;
  grid-template-columns: repeat(6, minmax(0, 1fr));
  gap: 14px;
  margin-bottom: 24px;
  padding: 18px;
}

label {
  display: flex;
  min-width: 0;
  flex-direction: column;
  gap: 8px;
  font-weight: 700;
}

.wide-field {
  grid-column: span 2;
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
  padding: 10px 12px;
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

.filter-actions {
  display: flex;
  align-items: flex-end;
  justify-content: flex-end;
  gap: 8px;
}

.admin-layout {
  display: grid;
  grid-template-columns: minmax(360px, 0.85fr) minmax(0, 1.15fr);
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

.panel-header h2,
.panel-header h3,
.modal-header h2 {
  margin-bottom: 0;
}

.compact {
  margin-bottom: 12px;
}

.job-list {
  display: grid;
  gap: 10px;
}

.job-row {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  width: 100%;
  min-width: 0;
  box-sizing: border-box;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
  color: #1f2937;
  padding: 14px;
  text-align: left;
}

.job-row.active {
  border-color: #2563eb;
  background: #eff6ff;
}

.job-row-main {
  flex: 1 1 auto;
  min-width: 0;
  max-width: 100%;
}

.job-row strong,
.job-row small {
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.job-row small {
  margin-top: 5px;
}

.row-badges {
  display: flex;
  flex: 0 1 auto;
  flex-direction: column;
  align-items: flex-end;
  gap: 6px;
  min-width: 0;
  max-width: 42%;
}

.badge,
.status-badge {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  background: #e5e7eb;
  color: #374151;
  padding: 5px 9px;
  font-size: 12px;
  font-style: normal;
  font-weight: 800;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.approval-APPROVED {
  background: #dcfce7;
  color: #166534;
}

.approval-PENDING {
  background: #fef3c7;
  color: #92400e;
}

.approval-REJECTED {
  background: #fee2e2;
  color: #991b1b;
}

.ai-badge {
  background: #e0f2fe;
  color: #0369a1;
}

.pagination {
  justify-content: center;
  gap: 10px;
  margin-top: 16px;
}

.detail-panel {
  min-height: 560px;
}

.detail-header {
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.detail-header h2 {
  margin-bottom: 6px;
  font-size: 24px;
}

.action-bar {
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 8px;
  margin-bottom: 18px;
}

.detail-list,
.ai-panel dl {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
  margin: 0;
}

.detail-list div,
.ai-panel div {
  border-bottom: 1px solid #f3f4f6;
  padding-bottom: 12px;
}

.detail-list .full-row,
.full-field {
  grid-column: 1 / -1;
}

.detail-list dt,
.ai-panel dt {
  margin-bottom: 5px;
  font-size: 13px;
}

.detail-list dd,
.ai-panel dd {
  margin: 0;
  overflow-wrap: anywhere;
  font-weight: 700;
}

.content-sections {
  display: grid;
  gap: 12px;
  margin-top: 20px;
}

.content-sections section,
.ai-panel,
.sync-panel {
  padding: 16px;
}

.content-sections p {
  margin-bottom: 0;
  color: #4b5563;
  line-height: 1.6;
  white-space: pre-wrap;
}

.ai-panel,
.sync-panel {
  margin-top: 16px;
}

.sync-panel ul {
  display: grid;
  gap: 10px;
  margin: 0;
  padding: 0;
  list-style: none;
}

.sync-panel li {
  display: grid;
  gap: 4px;
  border-bottom: 1px solid #f3f4f6;
  padding-bottom: 10px;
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

.primary-button {
  background: #2563eb;
}

.success-button {
  background: #047857;
}

.warning-button {
  background: #d97706;
}

.danger-button {
  background: #dc2626;
}

.text-button {
  background: transparent;
  color: #2563eb;
  padding: 0;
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

.confirm-backdrop {
  position: fixed;
  z-index: 35;
  inset: 0;
  display: grid;
  place-items: center;
  background: rgb(17 24 39 / 45%);
  padding: 24px;
}

.confirm-panel {
  display: grid;
  width: min(480px, 100%);
  grid-template-columns: auto minmax(0, 1fr);
  gap: 16px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 24px 70px rgb(15 23 42 / 24%);
  padding: 24px;
}

.confirm-icon {
  display: grid;
  width: 44px;
  height: 44px;
  place-items: center;
  border-radius: 50%;
  background: #dbeafe;
  color: #1d4ed8;
  font-size: 22px;
  font-weight: 900;
}

.confirm-icon.success {
  background: #dcfce7;
  color: #166534;
}

.confirm-copy h2 {
  margin: 0;
  color: #111827;
  font-size: 20px;
  line-height: 1.45;
}

.confirm-actions {
  display: flex;
  grid-column: 1 / -1;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 4px;
}

.modal-panel {
  width: min(860px, 100%);
  max-height: min(92vh, 860px);
  overflow: auto;
  padding: 24px;
}

.small-panel {
  width: min(640px, 100%);
}

.modal-header {
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 20px;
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

@media (max-width: 1120px) {
  .filter-panel {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

@media (max-width: 920px) {
  .admin-layout,
  .summary-grid,
  .detail-list,
  .ai-panel dl,
  .form-grid {
    grid-template-columns: 1fr;
  }

  .page-header,
  .detail-header,
  .modal-actions {
    align-items: stretch;
    flex-direction: column;
  }

  .header-actions,
  .action-bar {
    justify-content: flex-start;
  }
}

@media (max-width: 720px) {
  .filter-panel {
    grid-template-columns: 1fr;
  }

  .wide-field {
    grid-column: auto;
  }

  .filter-actions,
  .job-row {
    align-items: stretch;
    flex-direction: column;
  }

  .row-badges {
    align-items: flex-start;
    flex-direction: row;
    max-width: 100%;
    flex-wrap: wrap;
  }
}
</style>
