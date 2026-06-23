<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import ConfirmModal from '@/components/common/ConfirmModal.vue'
import EvidenceManager from '@/components/common/EvidenceManager.vue'
import NotificationModal from '@/components/common/NotificationModal.vue'
import {
  connectCoverLetterFile,
  createCoverLetter,
  createCoverLetterQuestion,
  deleteCoverLetterFile,
  deleteCoverLetter,
  deleteCoverLetterQuestion,
  fetchCoverLetterDetail,
  fetchCoverLetters,
  fetchCoverLetterQuestions,
  updateCoverLetter,
  updateCoverLetterQuestion,
  uploadCoverLetterFile,
} from '@/api/coverLetter'
import { createApplication } from '@/api/application'
import { downloadFileBlob, fetchFiles } from '@/api/file'
import { fetchJobs } from '@/api/job'
import { useConfirm } from '@/composables/useConfirm'
import { useNotification } from '@/composables/useNotification'
import {
  coverLetterStatusOptions,
  formatDateTime,
  getCoverLetterStatusLabel,
  getQuestionTypeLabel,
  lengthUnitOptions,
  questionTypeOptions,
} from '@/constants/coverLetter'

const coverLetters = ref([])
const jobOptions = ref([])
const selectedCoverLetterId = ref(null)
const selectedCoverLetter = ref(null)
const selectedQuestionId = ref(null)

const isLoading = ref(true)
const isDetailLoading = ref(false)
const isSavingCoverLetter = ref(false)
const isDeletingCoverLetter = ref(false)
const isSubmittingApplication = ref(false)
const isSavingQuestion = ref(false)
const isDeletingQuestion = ref(false)
const isCoverLetterModalOpen = ref(false)
const isQuestionModalOpen = ref(false)

const editingCoverLetterId = ref(null)
const editingQuestion = ref(null)
const errorMessage = ref('')
const formErrorMessage = ref('')
const successMessage = ref('')
const availableFiles = ref([])
const isInsightPopupDismissed = ref(false)
const expandedSimilarAnswers = ref(new Set())
const coverLetterSearchKeyword = ref('')
const coverLetterStatusFilter = ref('')
const { notification, notify, closeNotification } = useNotification()
const { confirmation, confirm, confirmAction, cancelConfirm } = useConfirm()
const route = useRoute()

const coverLetterForm = reactive({
  jobId: '',
  companyName: '',
  position: '',
  deadline: '',
  status: 'DRAFT',
})

const questionForm = reactive({
  questionOrder: 1,
  questionText: '',
  answerText: '',
  maxLength: '',
  lengthUnit: 'CHAR',
  isSpaceIncluded: true,
  questionType: 'OTHER',
})

const sortedCoverLetters = computed(() =>
  [...coverLetters.value].sort((a, b) => {
    const aUpdatedAt = a.updatedAt || a.createdAt || ''
    const bUpdatedAt = b.updatedAt || b.createdAt || ''
    return bUpdatedAt.localeCompare(aUpdatedAt)
  }),
)

const filteredCoverLetters = computed(() => {
  const keyword = coverLetterSearchKeyword.value.trim().toLowerCase()

  return sortedCoverLetters.value.filter((coverLetter) => {
    const matchesStatus =
      !coverLetterStatusFilter.value ||
      coverLetter.status === coverLetterStatusFilter.value
    const searchableText = [
      coverLetter.companyName,
      coverLetter.position,
      getCoverLetterStatusLabel(coverLetter.status),
    ]
      .filter(Boolean)
      .join(' ')
      .toLowerCase()
    const matchesKeyword = !keyword || searchableText.includes(keyword)

    return matchesStatus && matchesKeyword
  })
})

const sortedQuestions = computed(() =>
  [...(selectedCoverLetter.value?.questions || [])].sort(
    (a, b) => Number(a.questionOrder || 0) - Number(b.questionOrder || 0),
  ),
)

const selectedQuestion = computed(() =>
  sortedQuestions.value.find(
    (question) => question.questionId === selectedQuestionId.value,
  ),
)

const isEditingCoverLetter = computed(() => Boolean(editingCoverLetterId.value))
const isEditingQuestion = computed(() => Boolean(editingQuestion.value))

const parseAiResult = (result) => {
  if (!result) return null
  if (typeof result === 'object') return result

  try {
    return JSON.parse(result)
  } catch {
    return result
  }
}

const getAiResult = (question, resultType) =>
  question.aiResults?.find(
    (result) =>
      result.resultType === resultType && result.resultStatus === 'SUCCESS',
  )

const getQuestionAnalysis = (question) =>
  parseAiResult(getAiResult(question, 'QUESTION_ANALYSIS')?.result)

const getSimilarQuestions = (question) => {
  const result = parseAiResult(getAiResult(question, 'SIMILAR_QUESTIONS')?.result)

  if (Array.isArray(result)) return result
  if (Array.isArray(result?.items)) return result.items
  if (Array.isArray(result?.similarQuestions)) return result.similarQuestions
  if (Array.isArray(result?.questions)) return result.questions

  return []
}

const hasSimilarQuestions = (question) => getSimilarQuestions(question).length > 0

const getRecommendedExperiences = (question) => {
  const result =
    parseAiResult(
      getAiResult(question, 'EXPERIENCE_RECOMMENDATIONS')?.result,
    ) ||
    parseAiResult(
      getAiResult(question, 'EXPERIENCE_RECOMMENDATION')?.result,
    )

  if (Array.isArray(result)) return result
  if (Array.isArray(result?.items)) return result.items
  if (Array.isArray(result?.experiences)) return result.experiences
  if (Array.isArray(result?.recommendations)) return result.recommendations

  return []
}

const hasRecommendedExperiences = (question) =>
  getRecommendedExperiences(question).length > 0

const hasQuestionInsights = (question) =>
  Boolean(question) &&
  (hasSimilarQuestions(question) || hasRecommendedExperiences(question))

const firstInsightQuestion = computed(() =>
  sortedQuestions.value.find((question) => hasQuestionInsights(question)),
)

const insightQuestion = computed(() =>
  selectedQuestionId.value
    ? hasQuestionInsights(selectedQuestion.value)
      ? selectedQuestion.value
      : null
    : firstInsightQuestion.value,
)

const selectedSimilarQuestions = computed(() =>
  insightQuestion.value ? getSimilarQuestions(insightQuestion.value) : [],
)

const selectedRecommendedExperiences = computed(() =>
  insightQuestion.value ? getRecommendedExperiences(insightQuestion.value) : [],
)

const hasSelectedInsights = computed(
  () =>
    selectedSimilarQuestions.value.length > 0 ||
    selectedRecommendedExperiences.value.length > 0,
)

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

  if (data && typeof data === 'object') {
    const fieldMessages = Object.values(data)
      .flat()
      .filter((value) => typeof value === 'string')

    if (fieldMessages.length) return fieldMessages.join('\n')
  }

  return error.message || fallbackMessage
}

const resetCoverLetterForm = () => {
  coverLetterForm.jobId = ''
  coverLetterForm.companyName = ''
  coverLetterForm.position = ''
  coverLetterForm.deadline = ''
  coverLetterForm.status = 'DRAFT'
}

const resetQuestionForm = () => {
  questionForm.questionOrder = sortedQuestions.value.length + 1
  questionForm.questionText = ''
  questionForm.answerText = ''
  questionForm.maxLength = ''
  questionForm.lengthUnit = 'CHAR'
  questionForm.isSpaceIncluded = true
  questionForm.questionType = 'OTHER'
}

const toDateTimeLocalValue = (dateTime) => {
  if (!dateTime) return ''
  return dateTime.slice(0, 16)
}

const getJobById = (jobId) =>
  jobOptions.value.find((job) => Number(job.jobId) === Number(jobId))

const getJobLabel = (job) =>
  `${job.companyName} - ${job.title} / ${job.position || '직무 미입력'}`

const getCoverLetterById = (coverLetterId) =>
  coverLetters.value.find(
    (coverLetter) =>
      Number(coverLetter.coverLetterId) === Number(coverLetterId),
  )

const getSimilarCoverLetterLabel = (similar) => {
  const coverLetter = getCoverLetterById(similar.coverLetterId)

  if (!coverLetter) return '자기소개서 정보 없음'

  return coverLetter.companyName || '회사명 없음'
}

const getLinkedJobLabel = (jobId) => {
  if (!jobId) return '연동 공고 없음'

  const job = getJobById(jobId)
  return job ? getJobLabel(job) : '연동된 공고 정보를 불러오지 못했습니다.'
}

const applySelectedJob = () => {
  const job = getJobById(coverLetterForm.jobId)

  if (!job) return

  coverLetterForm.companyName = job.companyName || ''
  coverLetterForm.position = job.position || ''
  coverLetterForm.deadline = toDateTimeLocalValue(job.endDate)
}

const buildCoverLetterPayload = () => ({
  jobId: coverLetterForm.jobId === '' ? null : Number(coverLetterForm.jobId),
  companyName: coverLetterForm.companyName,
  position: coverLetterForm.position,
  deadline: coverLetterForm.deadline
    ? `${coverLetterForm.deadline}:00`
    : null,
  status: coverLetterForm.status,
})

const toApiDateTime = (dateTime) => {
  if (!dateTime) return null
  return dateTime.includes('T') ? dateTime : `${dateTime}T00:00:00`
}

const buildSubmittedApplicationPayload = (coverLetter) => ({
  jobId: coverLetter.jobId ?? null,
  companyName: coverLetter.companyName,
  position: coverLetter.position,
  applicationStatus: 'SUBMITTED',
  appliedAt: new Date().toISOString().slice(0, 19),
  deadline: toApiDateTime(coverLetter.deadline),
  memo: coverLetter.companyName
    ? `${coverLetter.companyName} 자기소개서 제출`
    : '자기소개서 제출',
})

const buildQuestionBasePayload = () => ({
  questionOrder: Number(questionForm.questionOrder),
  questionText: questionForm.questionText,
  answerText: questionForm.answerText,
  maxLength:
    questionForm.maxLength === '' ? null : Number(questionForm.maxLength),
  lengthUnit: questionForm.lengthUnit,
  isSpaceIncluded: Boolean(questionForm.isSpaceIncluded),
})

const buildQuestionCreatePayload = () => buildQuestionBasePayload()

const buildQuestionUpdatePayload = () => ({
  ...buildQuestionBasePayload(),
  questionType: questionForm.questionType,
})

const loadJobOptions = async () => {
  try {
    jobOptions.value = await fetchJobs({})
  } catch (error) {
    errorMessage.value = getErrorMessage(
      error,
      '채용공고 목록을 불러오지 못했습니다.',
    )
  }
}

const loadFiles = async () => {
  try {
    availableFiles.value = await fetchFiles()
  } catch {
    availableFiles.value = []
  }
}

const loadCoverLetters = async ({ keepSelection = true } = {}) => {
  errorMessage.value = ''

  try {
    coverLetters.value = await fetchCoverLetters()

    if (!keepSelection) {
      selectedCoverLetterId.value = null
      selectedCoverLetter.value = null
      return
    }

    if (selectedCoverLetterId.value) {
      await selectCoverLetter(selectedCoverLetterId.value)
    } else {
      selectedCoverLetter.value = null
    }
  } catch (error) {
    errorMessage.value = getErrorMessage(
      error,
      '자기소개서 목록을 불러오지 못했습니다.',
    )
  }
}

const selectCoverLetter = async (coverLetterId) => {
  selectedCoverLetterId.value = coverLetterId
  selectedQuestionId.value = null
  isInsightPopupDismissed.value = false
  errorMessage.value = ''
  isDetailLoading.value = true

  try {
    selectedCoverLetter.value = await fetchCoverLetterDetail(coverLetterId)
    if (!selectedCoverLetter.value.questions) {
      selectedCoverLetter.value.questions =
        await fetchCoverLetterQuestions(coverLetterId)
    }
  } catch (error) {
    selectedCoverLetter.value = null
    errorMessage.value = getErrorMessage(
      error,
      '자기소개서 상세 정보를 불러오지 못했습니다.',
    )
  } finally {
    isDetailLoading.value = false
  }
}

const closeCoverLetterDetail = () => {
  selectedCoverLetterId.value = null
  selectedCoverLetter.value = null
  selectedQuestionId.value = null
  isInsightPopupDismissed.value = false
}

const openCreateCoverLetterModal = (jobId = '') => {
  editingCoverLetterId.value = null
  resetCoverLetterForm()
  coverLetterForm.jobId = jobId ? String(jobId) : ''
  applySelectedJob()
  formErrorMessage.value = ''
  successMessage.value = ''
  isCoverLetterModalOpen.value = true
}

const openEditCoverLetterModal = () => {
  if (!selectedCoverLetter.value) return

  editingCoverLetterId.value = selectedCoverLetter.value.coverLetterId
  coverLetterForm.jobId =
    selectedCoverLetter.value.jobId == null
      ? ''
      : String(selectedCoverLetter.value.jobId)
  coverLetterForm.companyName = selectedCoverLetter.value.companyName ?? ''
  coverLetterForm.position = selectedCoverLetter.value.position ?? ''
  coverLetterForm.deadline = toDateTimeLocalValue(
    selectedCoverLetter.value.deadline,
  )
  coverLetterForm.status = selectedCoverLetter.value.status || 'DRAFT'
  formErrorMessage.value = ''
  successMessage.value = ''
  isCoverLetterModalOpen.value = true
}

const closeCoverLetterModal = () => {
  isCoverLetterModalOpen.value = false
  editingCoverLetterId.value = null
  formErrorMessage.value = ''
  resetCoverLetterForm()
}

const saveCoverLetter = async () => {
  formErrorMessage.value = ''
  errorMessage.value = ''
  successMessage.value = ''
  isSavingCoverLetter.value = true

  try {
    const payload = buildCoverLetterPayload()

    if (isEditingCoverLetter.value) {
      await updateCoverLetter(editingCoverLetterId.value, payload)
      successMessage.value = '자기소개서 정보가 수정되었습니다.'
    } else {
      const createdId = await createCoverLetter(payload)
      selectedCoverLetterId.value = createdId
      successMessage.value = '자기소개서가 등록되었습니다.'
    }

    closeCoverLetterModal()
    await loadCoverLetters()
  } catch (error) {
    formErrorMessage.value = getErrorMessage(
      error,
      '자기소개서 저장에 실패했습니다.',
    )
  } finally {
    isSavingCoverLetter.value = false
  }
}

const removeCoverLetter = async () => {
  if (!selectedCoverLetter.value) return

  const confirmed = await confirm({
    title: '자기소개서 삭제',
    message: '선택한 자기소개서를 삭제하시겠습니까?',
    confirmText: '삭제',
    danger: true,
  })
  if (!confirmed) return

  errorMessage.value = ''
  successMessage.value = ''
  isDeletingCoverLetter.value = true

  try {
    await deleteCoverLetter(selectedCoverLetter.value.coverLetterId)
    selectedCoverLetterId.value = null
    selectedCoverLetter.value = null
    successMessage.value = '자기소개서가 삭제되었습니다.'
    await loadCoverLetters({ keepSelection: false })
  } catch (error) {
    errorMessage.value = getErrorMessage(
      error,
      '자기소개서 삭제에 실패했습니다.',
    )
  } finally {
    isDeletingCoverLetter.value = false
  }
}

const submitCoverLetterApplication = async () => {
  if (!selectedCoverLetter.value) return

  const confirmed = await confirm({
    title: '지원완료 처리',
    message: '자기소개서를 제출완료 처리하고 지원내역에 추가할까요?',
    confirmText: '지원완료',
  })
  if (!confirmed) return

  errorMessage.value = ''
  successMessage.value = ''
  isSubmittingApplication.value = true

  try {
    await createApplication(
      buildSubmittedApplicationPayload(selectedCoverLetter.value),
    )
    await updateCoverLetter(selectedCoverLetter.value.coverLetterId, {
      jobId: selectedCoverLetter.value.jobId ?? null,
      companyName: selectedCoverLetter.value.companyName,
      position: selectedCoverLetter.value.position,
      deadline: selectedCoverLetter.value.deadline,
      status: 'SUBMITTED',
    })

    successMessage.value = '지원내역에 제출완료 상태로 추가되었습니다.'
    await loadCoverLetters()
  } catch (error) {
    errorMessage.value = getErrorMessage(
      error,
      '지원완료 처리에 실패했습니다.',
    )
  } finally {
    isSubmittingApplication.value = false
  }
}

const openCreateQuestionModal = () => {
  if (!selectedCoverLetter.value) return

  editingQuestion.value = null
  resetQuestionForm()
  formErrorMessage.value = ''
  successMessage.value = ''
  isQuestionModalOpen.value = true
}

const openEditQuestionModal = (question) => {
  editingQuestion.value = question
  questionForm.questionOrder = question.questionOrder ?? 1
  questionForm.questionText = question.questionText ?? ''
  questionForm.answerText = question.answerText ?? ''
  questionForm.maxLength = question.maxLength ?? ''
  questionForm.lengthUnit = question.lengthUnit || 'CHAR'
  questionForm.isSpaceIncluded = Boolean(question.isSpaceIncluded)
  questionForm.questionType = question.questionType || 'OTHER'
  formErrorMessage.value = ''
  successMessage.value = ''
  isQuestionModalOpen.value = true
}

const closeQuestionModal = () => {
  isQuestionModalOpen.value = false
  editingQuestion.value = null
  formErrorMessage.value = ''
  resetQuestionForm()
}

const saveQuestion = async () => {
  if (!selectedCoverLetter.value) return

  formErrorMessage.value = ''
  errorMessage.value = ''
  successMessage.value = ''
  isSavingQuestion.value = true

  try {
    if (isEditingQuestion.value) {
      await updateCoverLetterQuestion(
        selectedCoverLetter.value.coverLetterId,
        editingQuestion.value.questionId,
        buildQuestionUpdatePayload(),
      )
        successMessage.value = '문항이 수정되었습니다.'
    } else {
      const createdQuestionId = await createCoverLetterQuestion(
        selectedCoverLetter.value.coverLetterId,
        buildQuestionCreatePayload(),
      )
      selectedQuestionId.value = createdQuestionId
      successMessage.value = '문항이 추가되었습니다.'
    }

    closeQuestionModal()
    await selectCoverLetter(selectedCoverLetter.value.coverLetterId)
  } catch (error) {
    formErrorMessage.value = getErrorMessage(error, '문항 저장에 실패했습니다.')
  } finally {
    isSavingQuestion.value = false
  }
}

const removeQuestion = async (question) => {
  if (!selectedCoverLetter.value) return

  const confirmed = await confirm({
    title: '문항 삭제',
    message: '선택한 문항을 삭제하시겠습니까?',
    confirmText: '삭제',
    danger: true,
  })
  if (!confirmed) return

  errorMessage.value = ''
  successMessage.value = ''
  isDeletingQuestion.value = true

  try {
    await deleteCoverLetterQuestion(
      selectedCoverLetter.value.coverLetterId,
      question.questionId,
    )
    if (selectedQuestionId.value === question.questionId) {
      selectedQuestionId.value = null
    }
    successMessage.value = '문항이 삭제되었습니다.'
    await selectCoverLetter(selectedCoverLetter.value.coverLetterId)
  } catch (error) {
    errorMessage.value = getErrorMessage(error, '문항 삭제에 실패했습니다.')
  } finally {
    isDeletingQuestion.value = false
  }
}

const selectQuestion = (questionId) => {
  selectedQuestionId.value = questionId
  isInsightPopupDismissed.value = false
}

const closeInsightPopup = () => {
  isInsightPopupDismissed.value = true
}

const getSimilarQuestionKey = (similar) =>
  similar.questionId || `${similar.coverLetterId}-${similar.questionText}`

const isSimilarAnswerExpanded = (similar) =>
  expandedSimilarAnswers.value.has(getSimilarQuestionKey(similar))

const toggleSimilarAnswer = (similar) => {
  const key = getSimilarQuestionKey(similar)
  const nextExpandedAnswers = new Set(expandedSimilarAnswers.value)

  if (nextExpandedAnswers.has(key)) {
    nextExpandedAnswers.delete(key)
  } else {
    nextExpandedAnswers.add(key)
  }

  expandedSimilarAnswers.value = nextExpandedAnswers
}

const refreshCoverLetterFiles = async () => {
  if (!selectedCoverLetter.value) return

  await Promise.all([
    selectCoverLetter(selectedCoverLetter.value.coverLetterId),
    loadFiles(),
  ])
}

const handleEvidenceUpload = async ({ file, fileType }) => {
  if (!selectedCoverLetter.value) return

  await uploadCoverLetterFile(selectedCoverLetter.value.coverLetterId, file, fileType)
  notify('증빙자료가 업로드되었습니다.')
  await refreshCoverLetterFiles()
}

const handleEvidenceConnect = async (fileId) => {
  if (!selectedCoverLetter.value) return

  await connectCoverLetterFile(selectedCoverLetter.value.coverLetterId, fileId)
  notify('증빙자료가 연결되었습니다.')
  await refreshCoverLetterFiles()
}

const handleEvidenceRemove = async (fileId) => {
  if (!selectedCoverLetter.value) return

  await deleteCoverLetterFile(selectedCoverLetter.value.coverLetterId, fileId)
  notify('증빙자료 연결이 해제되었습니다.')
  await refreshCoverLetterFiles()
}

const handleEvidenceDownload = async (file) => {
  const { blob } = await downloadFileBlob(file.fileId)
  const url = URL.createObjectURL(blob)
  const anchor = document.createElement('a')
  anchor.href = url
  anchor.download = file.originalName || `file-${file.fileId}`
  anchor.click()
  URL.revokeObjectURL(url)
}

watch(successMessage, (message) => {
  if (message) notify(message)
})

onMounted(async () => {
  isLoading.value = true
  await Promise.all([loadJobOptions(), loadFiles()])
  await loadCoverLetters({ keepSelection: false })
  if (route.query.jobId) {
    openCreateCoverLetterModal(route.query.jobId)
  }
  isLoading.value = false
})
</script>

<template>
  <section class="cover-letter-page">
    <div class="page-header">
      <div>
        <p class="eyebrow">Cover Letter</p>
        <h1>자기소개서 관리</h1>
      </div>
      <button type="button" @click="openCreateCoverLetterModal">
        자기소개서 등록
      </button>
    </div>

    <p v-if="isLoading" class="status-message">
      자기소개서 목록을 불러오는 중...
    </p>

    <div v-else class="page-stack">
      <p v-if="errorMessage" class="error-message">{{ errorMessage }}</p>

      <section v-if="!selectedCoverLetterId && !isDetailLoading" class="list-panel">
          <div class="panel-header">
            <h2>목록</h2>
            <span>{{ filteredCoverLetters.length }} / {{ coverLetters.length }}개</span>
          </div>

          <p v-if="!coverLetters.length" class="empty-message">
            등록된 자기소개서가 없습니다.
          </p>

          <div v-else class="list-controls">
            <label>
              검색
              <input
                v-model.trim="coverLetterSearchKeyword"
                type="search"
                placeholder="회사명 또는 직무 검색"
              />
            </label>
            <label>
              상태
              <select v-model="coverLetterStatusFilter">
                <option value="">전체 상태</option>
                <option
                  v-for="option in coverLetterStatusOptions"
                  :key="option.value"
                  :value="option.value"
                >
                  {{ option.label }}
                </option>
              </select>
            </label>
          </div>

          <p
            v-if="coverLetters.length && !filteredCoverLetters.length"
            class="empty-message"
          >
            조건에 맞는 자기소개서가 없습니다.
          </p>

          <div v-else-if="coverLetters.length" class="cover-letter-list">
            <button
              v-for="coverLetter in filteredCoverLetters"
              :key="coverLetter.coverLetterId"
              type="button"
              class="cover-letter-card"
              @click="selectCoverLetter(coverLetter.coverLetterId)"
            >
              <span class="status-badge">
                {{ getCoverLetterStatusLabel(coverLetter.status) }}
              </span>
              <strong>{{ coverLetter.companyName || '회사명 없음' }}</strong>
              <span>{{ coverLetter.position || '직무 미입력' }}</span>
              <small>마감 {{ formatDateTime(coverLetter.deadline) }}</small>
            </button>
          </div>
        </section>

        <section v-else class="detail-panel">
          <p v-if="isDetailLoading" class="status-message">
            상세 정보를 불러오는 중...
          </p>

          <div v-else-if="!selectedCoverLetter" class="empty-detail">
            <h2>자기소개서를 선택해주세요.</h2>
            <p>목록에서 항목을 선택하거나 새 자기소개서를 등록할 수 있습니다.</p>
          </div>

          <template v-else>
            <button
              type="button"
              class="back-button"
              @click="closeCoverLetterDetail"
            >
              목록으로
            </button>

            <div class="detail-header">
              <div>
                <span class="status-badge">
                  {{ getCoverLetterStatusLabel(selectedCoverLetter.status) }}
                </span>
                <h2>{{ selectedCoverLetter.companyName || '회사명 없음' }}</h2>
                <p>{{ selectedCoverLetter.position || '직무 미입력' }}</p>
              </div>

              <div class="header-actions">
                <button
                  type="button"
                  class="primary-button"
                  :disabled="
                    isSubmittingApplication ||
                    selectedCoverLetter.status === 'SUBMITTED'
                  "
                  @click="submitCoverLetterApplication"
                >
                  {{
                    isSubmittingApplication
                      ? '처리 중...'
                      : selectedCoverLetter.status === 'SUBMITTED'
                        ? '제출완료'
                        : '지원완료'
                  }}
                </button>
                <button type="button" @click="openEditCoverLetterModal">
                  수정
                </button>
                <button
                  type="button"
                  class="danger-button"
                  :disabled="isDeletingCoverLetter"
                  @click="removeCoverLetter"
                >
                  삭제
                </button>
              </div>
            </div>

            <dl class="summary-grid">
              <div class="linked-job-summary">
                <dt>연동 채용공고</dt>
                <dd>{{ getLinkedJobLabel(selectedCoverLetter.jobId) }}</dd>
              </div>
              <div>
                <dt>마감일</dt>
                <dd>{{ formatDateTime(selectedCoverLetter.deadline) }}</dd>
              </div>
              <div>
                <dt>생성일</dt>
                <dd>{{ formatDateTime(selectedCoverLetter.createdAt) }}</dd>
              </div>
              <div>
                <dt>수정일</dt>
                <dd>{{ formatDateTime(selectedCoverLetter.updatedAt) }}</dd>
              </div>
            </dl>

            <section class="question-section">
              <div class="section-header">
                <div>
                  <h3>문항</h3>
                  <p>{{ sortedQuestions.length }}개의 문항이 있습니다.</p>
                </div>
                <button type="button" @click="openCreateQuestionModal">
                  문항 추가
                </button>
              </div>

              <p v-if="!sortedQuestions.length" class="empty-message">
                등록된 문항이 없습니다.
              </p>

              <div v-else class="question-insight-layout">
                <div class="question-list">
                  <article
                    v-for="question in sortedQuestions"
                    :key="question.questionId"
                    class="question-card"
                    :class="{ active: question.questionId === selectedQuestionId }"
                    @click="selectQuestion(question.questionId)"
                  >
                    <div class="question-body">
                      <div class="question-meta">
                        <span>{{ question.questionOrder }}번</span>
                        <span>#{{ getQuestionTypeLabel(question.questionType) }}</span>
                        <span v-if="question.maxLength">
                          {{ question.maxLength }}{{ question.lengthUnit }}
                        </span>
                      </div>
                      <h4>{{ question.questionText }}</h4>
                      <p>{{ question.answerText || '아직 작성한 답변이 없습니다.' }}</p>
                    </div>

                    <aside
                      v-if="
                        getQuestionAnalysis(question) ||
                        hasSimilarQuestions(question) ||
                        hasRecommendedExperiences(question)
                      "
                      class="ai-float-card"
                      aria-label="클릭하면 AI 판단 결과를 볼 수 있습니다."
                    >
                      <span class="ai-chip">AI 분석 완료</span>
                      <span
                        v-if="getQuestionAnalysis(question)"
                        class="ai-chip secondary"
                      >
                        {{ getQuestionTypeLabel(getQuestionAnalysis(question).questionType) }}
                      </span>
                    </aside>

                    <div class="question-actions">
                      <button type="button" @click.stop="openEditQuestionModal(question)">
                        수정
                      </button>
                      <button
                        type="button"
                        class="danger-button"
                        :disabled="isDeletingQuestion"
                        @click.stop="removeQuestion(question)"
                      >
                        삭제
                      </button>
                    </div>
                  </article>
                </div>

                <aside
                  v-if="!isInsightPopupDismissed && insightQuestion && hasSelectedInsights"
                  class="insight-dock active"
                >
                  <template v-if="insightQuestion">
                    <div class="insight-dock-header">
                      <div class="insight-dock-title">
                        <span>AI 판단 완료</span>
                        <button
                          type="button"
                          class="insight-close-button"
                          aria-label="AI 인사이트 닫기"
                          @click="closeInsightPopup"
                        >
                          x
                        </button>
                      </div>
                      <strong>{{ insightQuestion.questionOrder }}번 문항 기준</strong>
                      <p>
                        AI가 이 문항과 연결해 볼 만한 유사 문항을 판단했습니다.
                      </p>
                      <blockquote>{{ insightQuestion.questionText }}</blockquote>
                    </div>

                    <section v-if="selectedSimilarQuestions.length">
                      <h4>유사 문항</h4>
                      <article
                        v-for="similar in selectedSimilarQuestions"
                        :key="similar.questionId || similar.questionText"
                        class="similar-float-item"
                      >
                        <span class="similar-source">
                          {{ getSimilarCoverLetterLabel(similar) }}
                        </span>
                        <span class="similar-type-tag">
                          #{{ getQuestionTypeLabel(similar.questionType) }}
                        </span>
                        <strong>{{ similar.questionText }}</strong>
                        <button
                          type="button"
                          class="answer-toggle-button"
                          @click="toggleSimilarAnswer(similar)"
                        >
                          {{
                            isSimilarAnswerExpanded(similar)
                              ? '답변 닫기'
                              : '답변 보기'
                          }}
                        </button>
                        <p v-if="isSimilarAnswerExpanded(similar)">
                          {{ similar.answerText || '작성된 답변이 없습니다.' }}
                        </p>
                      </article>
                    </section>

                    <section v-if="selectedRecommendedExperiences.length">
                      <h4>추천 경험</h4>
                      <article
                        v-for="experience in selectedRecommendedExperiences"
                        :key="experience.experienceId || experience.title"
                        class="similar-float-item"
                      >
                        <strong>{{ experience.title }}</strong>
                        <p v-if="experience.reason">{{ experience.reason }}</p>
                        <small>
                          관련도 {{ experience.relevanceScore ?? experience.score ?? '-' }}
                        </small>
                      </article>
                    </section>
                  </template>
                </aside>
              </div>
            </section>

            <EvidenceManager
              :files="selectedCoverLetter.files || []"
              :available-files="availableFiles"
              default-file-type="COVER_LETTER"
              @upload="handleEvidenceUpload"
              @connect="handleEvidenceConnect"
              @remove="handleEvidenceRemove"
              @download="handleEvidenceDownload"
            />
          </template>
        </section>
    </div>

    <div
      v-if="isCoverLetterModalOpen"
      class="modal-backdrop"
      role="presentation"
      @click.self="closeCoverLetterModal"
    >
      <form class="modal-panel" @submit.prevent="saveCoverLetter">
        <div class="modal-header">
          <div>
            <p class="eyebrow">Cover Letter Form</p>
            <h2>{{ isEditingCoverLetter ? '자기소개서 수정' : '자기소개서 등록' }}</h2>
          </div>
          <button
            type="button"
            class="icon-button"
            aria-label="닫기"
            @click="closeCoverLetterModal"
          >
            x
          </button>
        </div>

        <p v-if="formErrorMessage" class="error-message form-error">
          {{ formErrorMessage }}
        </p>

        <div class="form-grid">
          <label>
            상태
            <select v-model="coverLetterForm.status">
              <option
                v-for="option in coverLetterStatusOptions"
                :key="option.value"
                :value="option.value"
              >
                {{ option.label }}
              </option>
            </select>
          </label>
          <label>
            회사명
            <input v-model.trim="coverLetterForm.companyName" required />
          </label>
          <label>
            지원 직무
            <input v-model.trim="coverLetterForm.position" required />
          </label>
          <label class="full-field">
            마감일
            <input v-model="coverLetterForm.deadline" type="datetime-local" />
          </label>
        </div>

        <div class="actions">
          <button type="button" class="secondary-button" @click="closeCoverLetterModal">
            취소
          </button>
          <button type="submit" :disabled="isSavingCoverLetter">
            {{ isSavingCoverLetter ? '저장 중...' : '저장' }}
          </button>
        </div>
      </form>
    </div>

    <div
      v-if="isQuestionModalOpen"
      class="modal-backdrop"
      role="presentation"
      @click.self="closeQuestionModal"
    >
      <form class="modal-panel wide-modal" @submit.prevent="saveQuestion">
        <div class="modal-header">
          <div>
            <p class="eyebrow">Question Form</p>
            <h2>{{ isEditingQuestion ? '문항 수정' : '문항 추가' }}</h2>
          </div>
          <button
            type="button"
            class="icon-button"
            aria-label="닫기"
            @click="closeQuestionModal"
          >
            x
          </button>
        </div>

        <p v-if="formErrorMessage" class="error-message form-error">
          {{ formErrorMessage }}
        </p>

        <div class="form-grid">
          <label>
            문항 순서
            <input v-model="questionForm.questionOrder" type="number" min="1" required />
          </label>
          <label>
            문항 유형
            <select v-model="questionForm.questionType" required>
              <option
                v-for="option in questionTypeOptions"
                :key="option.value"
                :value="option.value"
              >
                {{ option.label }}
              </option>
            </select>
          </label>
          <label>
            최대 길이
            <input v-model="questionForm.maxLength" type="number" min="0" />
          </label>
          <label>
            길이 단위
            <select v-model="questionForm.lengthUnit">
              <option
                v-for="option in lengthUnitOptions"
                :key="option.value"
                :value="option.value"
              >
                {{ option.label }}
              </option>
            </select>
          </label>
          <label class="full-field checkbox-field">
            <input v-model="questionForm.isSpaceIncluded" type="checkbox" />
            공백 포함
          </label>
          <label class="full-field">
            문항
            <textarea
              v-model.trim="questionForm.questionText"
              rows="4"
              required
            />
          </label>
          <label class="full-field">
            답변
            <textarea v-model.trim="questionForm.answerText" rows="8" />
          </label>
        </div>

        <div class="actions">
          <button type="button" class="secondary-button" @click="closeQuestionModal">
            취소
          </button>
          <button type="submit" :disabled="isSavingQuestion">
            {{ isSavingQuestion ? '저장 중...' : '저장' }}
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
.cover-letter-page {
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
.question-actions,
.question-meta {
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
h4,
p {
  margin-top: 0;
}

h1 {
  margin-bottom: 0;
  font-size: 32px;
}

.cover-letter-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 12px;
}

.list-panel,
.detail-panel,
.modal-panel,
.question-card,
.similar-card,
.insight-panel {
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

.panel-header h2,
.section-header h3 {
  margin-bottom: 0;
}

.list-controls {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(180px, 240px);
  gap: 12px;
  margin-bottom: 16px;
}

.list-controls label {
  display: flex;
  min-width: 0;
  flex-direction: column;
  gap: 6px;
  color: #374151;
  font-size: 13px;
  font-weight: 800;
}

.list-controls input,
.list-controls select {
  width: 100%;
  box-sizing: border-box;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  color: #111827;
  font: inherit;
  padding: 10px 11px;
}

.cover-letter-card {
  display: flex;
  width: 100%;
  flex-direction: column;
  align-items: flex-start;
  gap: 8px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
  color: inherit;
  padding: 14px;
  text-align: left;
}

.back-button {
  margin-bottom: 18px;
  background: #1f2937;
}

.cover-letter-card.active,
.cover-letter-card:hover,
.question-card.active {
  border-color: #2563eb;
  background: #f8fbff;
}

.cover-letter-card strong {
  font-size: 17px;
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
.question-actions {
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 8px;
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
  margin: 0 0 24px;
}

.summary-grid div {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 12px;
}

.linked-job-summary {
  grid-column: span 2;
}

dt {
  margin-bottom: 5px;
  color: #6b7280;
  font-size: 13px;
}

dd {
  margin: 0;
  font-weight: 700;
}

.question-section {
  position: relative;
  border-top: 1px solid #e5e7eb;
  padding-top: 22px;
}

.question-insight-layout {
  display: block;
}

.question-list {
  min-width: 0;
}

.section-header {
  margin-bottom: 16px;
}

.section-header p,
.status-message,
.empty-message,
.empty-detail p,
.cover-letter-card small,
.question-card p,
.similar-card p,
.similar-card small {
  color: #6b7280;
}

.question-card {
  position: relative;
  display: grid;
  grid-template-columns: minmax(0, 1fr);
  gap: 16px;
  margin-bottom: 12px;
  padding: 54px 18px 18px;
  cursor: pointer;
}

.question-card.active {
  border-color: #2563eb;
  background: #eff6ff;
}

.ai-float-card {
  position: absolute;
  top: 14px;
  right: 14px;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  max-width: calc(100% - 28px);
  border: 1px solid #bfdbfe;
  border-radius: 999px;
  background: #eff6ff;
  box-shadow: 0 10px 24px rgb(37 99 235 / 12%);
  padding: 8px 10px;
}

.ai-float-card::after {
  position: absolute;
  right: 0;
  bottom: calc(100% + 8px);
  width: max-content;
  max-width: 220px;
  border-radius: 6px;
  background: #111827;
  color: #fff;
  content: '클릭하면 AI 판단 결과를 볼 수 있습니다.';
  font-size: 12px;
  font-weight: 700;
  line-height: 1.45;
  opacity: 0;
  padding: 7px 9px;
  pointer-events: none;
  transform: translateY(4px);
  transition:
    opacity 160ms ease,
    transform 160ms ease;
  white-space: normal;
}

.ai-float-card:hover::after {
  opacity: 1;
  transform: translateY(0);
}

.ai-chip {
  color: #1d4ed8;
  font-size: 13px;
  font-weight: 800;
}

.ai-chip.secondary {
  color: #4b5563;
  font-weight: 700;
}

.ai-link-button {
  border-radius: 999px;
  padding: 7px 10px;
  font-size: 12px;
}

.insight-dock {
  position: absolute;
  top: 94px;
  left: calc(100% + 18px);
  display: grid;
  gap: 16px;
  width: 300px;
  min-height: 220px;
  border: 1px solid #dbeafe;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 18px 45px rgb(37 99 235 / 13%);
  padding: 18px;
  transform: translateY(0);
  transition:
    box-shadow 180ms ease,
    transform 180ms ease;
}

.insight-dock.active {
  animation: float-in 260ms ease-out;
  box-shadow: 0 24px 55px rgb(37 99 235 / 18%);
  transform: translateY(-4px);
}

.insight-dock section {
  display: grid;
  gap: 8px;
}

.insight-dock h4 {
  margin-bottom: 0;
  font-size: 15px;
}

.insight-dock-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 8px;
}

.insight-dock-header span {
  display: inline-block;
  border-radius: 999px;
  background: #dbeafe;
  color: #1d4ed8;
  font-size: 12px;
  font-weight: 800;
  padding: 4px 8px;
}

.insight-close-button {
  display: grid;
  place-items: center;
  width: 28px;
  height: 28px;
  border: 1px solid #bfdbfe;
  border-radius: 999px;
  background: #fff;
  color: #2563eb;
  font-size: 14px;
  line-height: 1;
  padding: 0;
}

.insight-dock-header strong,
.insight-dock-empty strong {
  display: block;
  margin-bottom: 8px;
  color: #111827;
}

.insight-dock-header p,
.insight-dock-empty p {
  margin-bottom: 0;
  color: #6b7280;
  line-height: 1.6;
}

.insight-dock-header blockquote {
  margin: 12px 0 0;
  border-left: 3px solid #93c5fd;
  color: #374151;
  font-weight: 700;
  line-height: 1.5;
  padding-left: 10px;
}

.similar-float-item {
  position: relative;
  border: 1px solid #dbeafe;
  border-radius: 8px;
  background: #f8fbff;
  padding: 12px 12px 14px;
}

.similar-float-item strong {
  display: block;
  margin-bottom: 6px;
}

.similar-source {
  display: block;
  max-width: calc(100% - 76px);
  margin-bottom: 6px;
  color: #2563eb;
  font-size: 12px;
  font-weight: 800;
}

.similar-type-tag {
  position: absolute;
  top: 10px;
  right: 10px;
  border-radius: 999px;
  background: #eef2ff;
  color: #3730a3;
  font-size: 12px;
  font-weight: 800;
  padding: 4px 8px;
}

.answer-toggle-button {
  margin-bottom: 8px;
  border: 1px solid #bfdbfe;
  background: #eff6ff;
  color: #1d4ed8;
  font-size: 12px;
  padding: 6px 9px;
}

.similar-float-item p {
  margin-bottom: 6px;
}

.similar-float-item small {
  color: #2563eb;
  font-weight: 800;
}

@keyframes float-in {
  from {
    opacity: 0;
    transform: translateY(8px);
  }

  to {
    opacity: 1;
    transform: translateY(-4px);
  }
}

.question-meta {
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 10px;
}

.question-meta span {
  border-radius: 999px;
  background: #eef2ff;
  color: #3730a3;
  font-size: 12px;
  font-weight: 800;
  padding: 3px 8px;
}

.question-card h4 {
  margin-bottom: 8px;
  font-size: 18px;
  line-height: 1.45;
}

.question-card p,
.similar-card p {
  margin-bottom: 0;
  line-height: 1.6;
  white-space: pre-line;
}

.insight-panel {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 22px;
  margin-top: 18px;
  padding: 20px;
}

.insight-panel h3 {
  margin-bottom: 12px;
}

.insight-panel strong {
  display: inline-block;
  margin-right: 8px;
  color: #111827;
}

.similar-card {
  padding: 14px;
}

.similar-card + .similar-card {
  margin-top: 10px;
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
  width: min(720px, 100%);
  max-height: min(92vh, 900px);
  overflow: auto;
  padding: 24px;
}

.wide-modal {
  width: min(920px, 100%);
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
  border-radius: 50%;
  padding: 0;
  font-size: 24px;
  line-height: 1;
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

.checkbox-field {
  flex-direction: row;
  align-items: center;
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

input[type='checkbox'] {
  width: auto;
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
  .insight-panel,
  .question-insight-layout {
    grid-template-columns: 1fr;
  }

  .insight-dock {
    position: static;
    width: auto;
    margin-top: 16px;
  }
}

@media (max-width: 760px) {
  .page-header,
  .detail-header,
  .section-header,
  .actions {
    align-items: stretch;
    flex-direction: column;
  }

  .summary-grid,
  .list-controls,
  .question-card,
  .form-grid {
    grid-template-columns: 1fr;
  }

  .linked-job-summary {
    grid-column: auto;
  }

  .question-actions {
    justify-content: flex-start;
  }

  .full-field {
    grid-column: auto;
  }
}
</style>
