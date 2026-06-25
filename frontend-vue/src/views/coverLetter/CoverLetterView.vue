<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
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
  recommendCoverLetterExperiences,
  applyCoverLetterDraft,
  createCoverLetterDraft,
  deleteCoverLetterDraft,
  fetchCoverLetterDrafts,
  updateCoverLetterDraft,
  updateCoverLetter,
  updateCoverLetterQuestion,
  uploadCoverLetterFile,
} from '@/api/coverLetter'
import {
  createApplication,
  deleteApplication,
  fetchApplications,
} from '@/api/application'
import { downloadFileBlob, fetchFiles } from '@/api/file'
import { fetchJobs } from '@/api/job'
import { createSchedule, fetchSchedules } from '@/api/schedule'
import { useConfirm } from '@/composables/useConfirm'
import { useNotification } from '@/composables/useNotification'
import {
  coverLetterStatusOptions,
  formatDateTime,
  getCoverLetterStatusLabel,
  getQuestionTypeLabel,
  lengthUnitOptions,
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
const isRecommendingExperiences = ref(false)
const isGeneratingDraft = ref(false)
const isLoadingDrafts = ref(false)
const isUpdatingDraft = ref(false)
const isDeletingDraft = ref(false)
const isDraftModalOpen = ref(false)
const draftQuestion = ref(null)
const draftsForModal = ref([])
const draftInstruction = ref('')
const selectedDraftForEdit = ref(null)
const isCoverLetterModalOpen = ref(false)
const isQuestionModalOpen = ref(false)
const isExperienceRecommendationModalOpen = ref(false)
const updatingCoverLetterStatusIds = ref(new Set())

const editingCoverLetterId = ref(null)
const editingQuestion = ref(null)
const errorMessage = ref('')
const formErrorMessage = ref('')
const successMessage = ref('')
const availableFiles = ref([])
const isInsightPopupDismissed = ref(false)
const expandedSimilarAnswers = ref(new Set())
const answerDrafts = ref({})
const savingAnswerIds = ref(new Set())
const autoSaveTimers = new Map()
const autoSavedAnswerIds = ref(new Set())
const completedQuestionIds = ref(new Set())
const savingCompletionIds = ref(new Set())
const recommendationQuestion = ref(null)
const recommendedExperiencesForModal = ref([])
const now = ref(new Date())
let countdownTimer = null
const coverLetterSearchKeyword = ref('')
const coverLetterStatusFilter = ref('')
const coverLetterQuestionCounts = ref({})
const openStatusMenuCoverLetterId = ref(null)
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

const getDeadlineTime = (deadline) => {
  if (!deadline) return null

  const time = new Date(deadline).getTime()

  return Number.isNaN(time) ? null : time
}

const compareByDeadlineUrgency = (a, b) => {
  const nowMs = now.value.getTime()
  const aDeadlineTime = getDeadlineTime(a.deadline)
  const bDeadlineTime = getDeadlineTime(b.deadline)
  const aRank =
    aDeadlineTime == null ? 2 : aDeadlineTime >= nowMs ? 0 : 1
  const bRank =
    bDeadlineTime == null ? 2 : bDeadlineTime >= nowMs ? 0 : 1

  if (aRank !== bRank) return aRank - bRank
  if (aRank === 0) return aDeadlineTime - bDeadlineTime
  if (aRank === 1) return bDeadlineTime - aDeadlineTime

  const aFallback = a.updatedAt || a.createdAt || ''
  const bFallback = b.updatedAt || b.createdAt || ''

  return bFallback.localeCompare(aFallback)
}

const sortedCoverLetters = computed(() =>
  [...coverLetters.value].sort(compareByDeadlineUrgency),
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

const groupedCoverLetters = computed(() =>
  coverLetterStatusOptions
    .map((statusOption) => ({
      ...statusOption,
      coverLetters: filteredCoverLetters.value.filter(
        (coverLetter) => coverLetter.status === statusOption.value,
      ),
    }))
    .filter((group) => group.coverLetters.length),
)

const getCoverLetterQuestionCount = (coverLetter) => {
  if (coverLetter.questionCount != null) return coverLetter.questionCount
  if (coverLetter.questions?.length != null) return coverLetter.questions.length
  return coverLetterQuestionCounts.value[coverLetter.coverLetterId]
}

const getCoverLetterCompletedQuestionCount = (coverLetter) => {
  if (coverLetter.completedQuestionCount != null) {
    return coverLetter.completedQuestionCount
  }
  if (coverLetter.questions?.length != null) {
    return coverLetter.questions.filter((question) =>
      getQuestionCompletedValue(question),
    ).length
  }
  return 0
}

const formatCoverLetterQuestionProgress = (coverLetter) => {
  const questionCount = getCoverLetterQuestionCount(coverLetter)
  if (questionCount == null) return ''
  if (questionCount === 0) return '문항 0개'

  const completedCount = getCoverLetterCompletedQuestionCount(coverLetter)
  return `문항 ${questionCount}개 · ${completedCount}/${questionCount} 작성 완료`
}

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

const getSimilarQuestions = (question) => {
  if (Array.isArray(question.similarQuestions)) return question.similarQuestions

  const result = parseAiResult(getAiResult(question, 'SIMILAR_QUESTIONS')?.result)

  if (Array.isArray(result)) return result
  if (Array.isArray(result?.items)) return result.items
  if (Array.isArray(result?.similarQuestions)) return result.similarQuestions
  if (Array.isArray(result?.questions)) return result.questions

  return []
}

const normalizeRecommendedExperiences = (result) => {
  const parsedResult = parseAiResult(result)

  if (Array.isArray(parsedResult)) return parsedResult
  if (Array.isArray(parsedResult?.items)) return parsedResult.items
  if (Array.isArray(parsedResult?.experiences)) return parsedResult.experiences
  if (Array.isArray(parsedResult?.recommendations)) {
    return parsedResult.recommendations
  }
  if (parsedResult?.result) {
    return normalizeRecommendedExperiences(parsedResult.result)
  }
  if (parsedResult?.data) {
    return normalizeRecommendedExperiences(parsedResult.data)
  }

  return []
}

const getRecommendedExperiences = (question) => {
  const result =
    parseAiResult(
      getAiResult(question, 'EXPERIENCE_RECOMMENDATIONS')?.result,
    ) ||
    parseAiResult(
      getAiResult(question, 'EXPERIENCE_RECOMMENDATION')?.result,
    )

  return normalizeRecommendedExperiences(result)
}

const completedQuestionCount = computed(
  () => sortedQuestions.value.filter((question) => isQuestionCompleted(question)).length,
)

const areAllQuestionsAnswered = computed(
  () =>
    sortedQuestions.value.length > 0 &&
    completedQuestionCount.value === sortedQuestions.value.length,
)

const getLengthUnitLabel = (lengthUnit) => {
  const unitLabels = {
    CHAR: '자',
    BYTE: '바이트',
    WORD: '단어',
  }

  return unitLabels[lengthUnit] || lengthUnit || ''
}

const formatQuestionLengthLimit = (question) => {
  if (!question.maxLength) return ''

  const spaceLabel = question.isSpaceIncluded ? '공백 포함' : '공백 제외'
  const length = Number(question.maxLength).toLocaleString('ko-KR')
  const unit = getLengthUnitLabel(question.lengthUnit)

  return `${spaceLabel} 최대 ${length}${unit}`
}

const getCountableAnswerText = (question) => {
  const answerText = getAnswerDraft(question)
  return question.isSpaceIncluded ? answerText : answerText.replace(/\s/g, '')
}

const getAnswerLengthCount = (question) => {
  const answerText = getCountableAnswerText(question)

  if (question.lengthUnit === 'BYTE') {
    return new TextEncoder().encode(answerText).length
  }

  if (question.lengthUnit === 'WORD') {
    return answerText.trim() ? answerText.trim().split(/\s+/).length : 0
  }

  return [...answerText].length
}

const isAnswerOverLimit = (question) =>
  Boolean(question.maxLength) &&
  getAnswerLengthCount(question) > Number(question.maxLength)

const formatAnswerProgress = (question) => {
  const count = getAnswerLengthCount(question).toLocaleString('ko-KR')
  const unit = getLengthUnitLabel(question.lengthUnit)
  const spaceLabel = question.isSpaceIncluded ? '공백 포함' : '공백 제외'

  if (!question.maxLength) {
    return `${spaceLabel} ${count}${unit} 작성`
  }

  const maxLength = Number(question.maxLength).toLocaleString('ko-KR')
  return `${spaceLabel} ${count} / ${maxLength}${unit}`
}

const formatDeadlineRemaining = (deadline) => {
  if (!deadline) return '마감일 미정'

  const deadlineDate = new Date(deadline)
  if (Number.isNaN(deadlineDate.getTime())) return '마감일 미정'

  const diffMs = deadlineDate.getTime() - now.value.getTime()
  if (diffMs <= 0) return '마감 지남'

  const totalSeconds = Math.floor(diffMs / 1000)
  const days = Math.floor(totalSeconds / 86400)
  const hours = Math.floor((totalSeconds % 86400) / 3600)
  const minutes = Math.floor((totalSeconds % 3600) / 60)
  const dayLabel = days > 0 ? `D-${days}` : 'D-Day'
  const remainingLabel =
    days > 0
      ? `${days}일 ${hours}시간 남음`
      : hours > 0
        ? `${hours}시간 ${minutes}분 남음`
        : `${minutes}분 남음`

  return `${dayLabel} · ${remainingLabel}`
}

const formatDetailDeadlineRemaining = (deadline) => {
  if (!deadline) return '마감일 미정'

  const deadlineDate = new Date(deadline)
  if (Number.isNaN(deadlineDate.getTime())) return '마감일 미정'

  const diffMs = deadlineDate.getTime() - now.value.getTime()
  if (diffMs <= 0) return '마감 지남'

  const totalSeconds = Math.floor(diffMs / 1000)
  const days = Math.floor(totalSeconds / 86400)
  const hours = Math.floor((totalSeconds % 86400) / 3600)
  const minutes = Math.floor((totalSeconds % 3600) / 60)
  const seconds = totalSeconds % 60
  const dayLabel = days > 0 ? `D-${days}` : 'D-Day'

  return `${dayLabel} · ${days}일 ${hours}시간 ${minutes}분 ${seconds}초 남음`
}

const isDeadlineOver = (deadline) => {
  if (!deadline) return false

  const deadlineDate = new Date(deadline)
  if (Number.isNaN(deadlineDate.getTime())) return false

  return deadlineDate.getTime() <= now.value.getTime()
}

const isDeadlineUrgent = (deadline) => {
  if (!deadline || isDeadlineOver(deadline)) return false

  const deadlineDate = new Date(deadline)
  if (Number.isNaN(deadlineDate.getTime())) return false

  const diffMs = deadlineDate.getTime() - now.value.getTime()

  return diffMs <= 3 * 24 * 60 * 60 * 1000
}

const isDeadlineCaution = (deadline) => {
  if (!deadline || isDeadlineOver(deadline) || isDeadlineUrgent(deadline)) {
    return false
  }

  const deadlineDate = new Date(deadline)
  if (Number.isNaN(deadlineDate.getTime())) return false

  const diffMs = deadlineDate.getTime() - now.value.getTime()

  return diffMs <= 7 * 24 * 60 * 60 * 1000
}

const getRecommendedExperienceTitle = (experience) =>
  experience.title || experience.experienceTitle || experience.name || '제목 없음'

const getRecommendedExperienceReason = (experience) =>
  experience.reason ||
  experience.recommendationReason ||
  experience.matchReason ||
  experience.description ||
  ''

const getRecommendedExperienceScore = (experience) =>
  experience.relevanceScore ?? experience.score ?? experience.matchScore ?? null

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

const buildCoverLetterStatusPayload = (coverLetter, status) => ({
  jobId: coverLetter.jobId ?? null,
  companyName: coverLetter.companyName,
  position: coverLetter.position,
  deadline: coverLetter.deadline,
  status,
})

const setCoverLetterStatusUpdating = (coverLetterId, isUpdating) => {
  const updatingIds = new Set(updatingCoverLetterStatusIds.value)

  if (isUpdating) {
    updatingIds.add(coverLetterId)
  } else {
    updatingIds.delete(coverLetterId)
  }

  updatingCoverLetterStatusIds.value = updatingIds
}

const isCoverLetterStatusUpdating = (coverLetterId) =>
  updatingCoverLetterStatusIds.value.has(coverLetterId)

const toApiDateTime = (dateTime) => {
  if (!dateTime) return null
  return dateTime.includes('T') ? dateTime : `${dateTime}T00:00:00`
}

const buildSubmittedApplicationPayload = (coverLetter) => ({
  jobId: coverLetter.jobId ?? null,
  coverLetterId: coverLetter.coverLetterId ?? null,
  companyName: coverLetter.companyName,
  position: coverLetter.position,
  applicationStatus: 'SUBMITTED',
  appliedAt: new Date().toISOString().slice(0, 19),
  deadline: toApiDateTime(coverLetter.deadline),
  memo: coverLetter.companyName
    ? `${coverLetter.companyName} 자기소개서 제출`
    : '자기소개서 제출',
})

const normalizeDateTime = (value) => {
  if (!value) return ''
  return String(value).replace('T', ' ').slice(0, 16)
}

const normalizeScheduleDateTime = (value) =>
  value ? String(value).replace(' ', 'T').slice(0, 19) : ''

const buildDeadlineScheduleTitle = (item) =>
  [item.companyName, item.position, '서류 마감'].filter(Boolean).join(' ')

const createDeadlineScheduleIfNeeded = async (item, applicationId = null) => {
  if (!item?.deadline) return false

  try {
    const title = buildDeadlineScheduleTitle(item)
    const startAt = normalizeScheduleDateTime(toApiDateTime(item.deadline))
    const schedules = await fetchSchedules()
    const exists = schedules.some(
      (schedule) =>
        schedule.scheduleTypeCode === 'DEADLINE' &&
        normalizeScheduleDateTime(schedule.startAt) === startAt &&
        schedule.title === title,
    )

    if (exists) return false

    await createSchedule({
      applicationId,
      scheduleTypeCode: 'DEADLINE',
      title,
      startAt,
      endAt: null,
      location: null,
      memo: applicationId
        ? '지원내역 마감일에서 자동 등록'
        : '자기소개서 마감일에서 자동 등록',
      reminderAt: null,
    })

    return true
  } catch {
    return false
  }
}

const isApplicationLinkedToCoverLetter = (application, coverLetter) => {
  if (
    application.coverLetterId &&
    Number(application.coverLetterId) === Number(coverLetter.coverLetterId)
  ) {
    return true
  }

  if (
    application.jobId &&
    coverLetter.jobId &&
    Number(application.jobId) === Number(coverLetter.jobId)
  ) {
    return true
  }

  return (
    !coverLetter.jobId &&
    application.companyName === coverLetter.companyName &&
    application.position === coverLetter.position &&
    normalizeDateTime(application.deadline) ===
      normalizeDateTime(toApiDateTime(coverLetter.deadline)) &&
    String(application.memo || '').includes('자기소개서 제출')
  )
}

const isAutoSubmittedApplication = (application, coverLetter) =>
  application.applicationStatus === 'SUBMITTED' &&
  isApplicationLinkedToCoverLetter(application, coverLetter) &&
  String(application.memo || '').includes('자기소개서 제출')

const findAutoSubmittedApplication = async (coverLetter) => {
  const applications = await fetchApplications()

  return applications.find((application) =>
    isAutoSubmittedApplication(application, coverLetter),
  )
}

const buildQuestionBasePayload = (answerText = '') => ({
  questionOrder: Number(questionForm.questionOrder),
  questionText: questionForm.questionText,
  answerText,
  maxLength:
    questionForm.maxLength === '' ? null : Number(questionForm.maxLength),
  lengthUnit: questionForm.lengthUnit,
  isSpaceIncluded: Boolean(questionForm.isSpaceIncluded),
})

const buildQuestionCreatePayload = () => buildQuestionBasePayload()

const buildQuestionUpdatePayload = () => ({
  ...buildQuestionBasePayload(editingQuestion.value?.answerText ?? ''),
  questionType: editingQuestion.value?.questionType || 'OTHER',
})

const buildQuestionPayloadFromQuestion = (question, answerText) => ({
  questionOrder: Number(question.questionOrder),
  questionText: question.questionText ?? '',
  answerText,
  maxLength: question.maxLength ?? null,
  lengthUnit: question.lengthUnit || 'CHAR',
  isSpaceIncluded: Boolean(question.isSpaceIncluded),
  questionType: question.questionType || 'OTHER',
  isCompleted: isQuestionCompleted(question),
})

const syncAnswerDrafts = (questions = []) => {
  answerDrafts.value = questions.reduce((drafts, question) => {
    drafts[question.questionId] = question.answerText ?? ''
    return drafts
  }, {})
}

const getQuestionCompletedValue = (question) =>
  Boolean(question.isCompleted ?? question.isComplete ?? question.completed)

const syncCompletedQuestions = (questions = []) => {
  completedQuestionIds.value = questions.reduce((completedIds, question) => {
    if (getQuestionCompletedValue(question)) {
      completedIds.add(question.questionId)
    }
    return completedIds
  }, new Set())
}

const syncCoverLetterQuestionSummary = (coverLetterId, questions = []) => {
  const questionCount = questions.length
  const completedQuestionCount = questions.filter((question) =>
    getQuestionCompletedValue(question),
  ).length

  coverLetters.value = coverLetters.value.map((coverLetter) =>
    Number(coverLetter.coverLetterId) === Number(coverLetterId)
      ? {
          ...coverLetter,
          questionCount,
          completedQuestionCount,
        }
      : coverLetter,
  )
  coverLetterQuestionCounts.value = {
    ...coverLetterQuestionCounts.value,
    [coverLetterId]: questionCount,
  }
}

const isQuestionCompleted = (question) =>
  completedQuestionIds.value.has(question.questionId)

const setQuestionCompletionSaving = (questionId, isSaving) => {
  const savingIds = new Set(savingCompletionIds.value)
  if (isSaving) {
    savingIds.add(questionId)
  } else {
    savingIds.delete(questionId)
  }
  savingCompletionIds.value = savingIds
}

const isQuestionCompletionSaving = (questionId) =>
  savingCompletionIds.value.has(questionId)

const getAnswerDraft = (question) =>
  Object.prototype.hasOwnProperty.call(answerDrafts.value, question.questionId)
    ? answerDrafts.value[question.questionId]
    : question.answerText ?? ''

const setAnswerDraft = (question, answerText) => {
  answerDrafts.value = {
    ...answerDrafts.value,
    [question.questionId]: answerText,
  }
}

const setAnswerAutoSaved = (questionId, isSaved) => {
  const savedIds = new Set(autoSavedAnswerIds.value)
  if (isSaved) {
    savedIds.add(questionId)
  } else {
    savedIds.delete(questionId)
  }
  autoSavedAnswerIds.value = savedIds
}

const isAnswerAutoSaved = (questionId) =>
  autoSavedAnswerIds.value.has(questionId)

const clearAnswerAutoSaveTimer = (questionId) => {
  const timerId = autoSaveTimers.get(questionId)
  if (timerId) {
    window.clearTimeout(timerId)
    autoSaveTimers.delete(questionId)
  }
}

const clearAllAnswerAutoSaveTimers = () => {
  autoSaveTimers.forEach((timerId) => window.clearTimeout(timerId))
  autoSaveTimers.clear()
}

const scheduleAnswerAutoSave = (question) => {
  setAnswerAutoSaved(question.questionId, false)
  clearAnswerAutoSaveTimer(question.questionId)

  const timerId = window.setTimeout(() => {
    autoSaveTimers.delete(question.questionId)
    saveQuestionAnswer(question, { silent: true })
  }, 1200)

  autoSaveTimers.set(question.questionId, timerId)
}

const updateAnswerDraft = (question, answerText) => {
  setAnswerDraft(question, answerText)
  scheduleAnswerAutoSave(question)
}

const resetAnswerDraft = (question) => {
  clearAnswerAutoSaveTimer(question.questionId)
  setAnswerAutoSaved(question.questionId, false)
  setAnswerDraft(question, question.answerText ?? '')
}

const isAnswerChanged = (question) =>
  getAnswerDraft(question) !== (question.answerText ?? '')

const setQuestionAnswerSaving = (questionId, isSaving) => {
  const savingIds = new Set(savingAnswerIds.value)
  if (isSaving) {
    savingIds.add(questionId)
  } else {
    savingIds.delete(questionId)
  }
  savingAnswerIds.value = savingIds
}

const isQuestionAnswerSaving = (questionId) =>
  savingAnswerIds.value.has(questionId)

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

const selectCoverLetter = async (coverLetterId, questionIdToSelect = null) => {
  selectedCoverLetterId.value = coverLetterId
  selectedQuestionId.value = questionIdToSelect
  isInsightPopupDismissed.value = false
  isExperienceRecommendationModalOpen.value = false
  recommendationQuestion.value = null
  recommendedExperiencesForModal.value = []
  errorMessage.value = ''
  isDetailLoading.value = true

  try {
    selectedCoverLetter.value = await fetchCoverLetterDetail(coverLetterId)
    if (!selectedCoverLetter.value.questions) {
      selectedCoverLetter.value.questions =
        await fetchCoverLetterQuestions(coverLetterId)
    }
    syncCoverLetterQuestionSummary(coverLetterId, selectedCoverLetter.value.questions)
    syncAnswerDrafts(selectedCoverLetter.value.questions)
    syncCompletedQuestions(selectedCoverLetter.value.questions)
  } catch (error) {
    selectedCoverLetter.value = null
    syncAnswerDrafts()
    syncCompletedQuestions()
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
  syncAnswerDrafts()
  syncCompletedQuestions()
  isInsightPopupDismissed.value = false
  isExperienceRecommendationModalOpen.value = false
  recommendationQuestion.value = null
  recommendedExperiencesForModal.value = []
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
      const currentCoverLetter = selectedCoverLetter.value
      const previousStatus = currentCoverLetter?.status || 'DRAFT'

      if (payload.status === 'SUBMITTED' && previousStatus !== 'SUBMITTED') {
        const changed = await submitCoverLetterApplication({
          ...currentCoverLetter,
          ...payload,
          coverLetterId: editingCoverLetterId.value,
        })

        if (changed) {
          closeCoverLetterModal()
        }
        return
      }

      const linkedApplication =
        previousStatus === 'SUBMITTED' && payload.status !== 'SUBMITTED'
          ? await findAutoSubmittedApplication(currentCoverLetter)
          : null

      await updateCoverLetter(editingCoverLetterId.value, payload)
      if (linkedApplication) {
        await deleteApplication(linkedApplication.applicationId)
      }
      successMessage.value =
        linkedApplication
          ? '자기소개서 정보가 수정되고 지원내역에서 삭제되었습니다.'
          : '자기소개서 정보가 수정되었습니다.'
    } else {
      const createdId = await createCoverLetter(payload)
      const isScheduleCreated = await createDeadlineScheduleIfNeeded(payload)
      selectedCoverLetterId.value = createdId
      successMessage.value = isScheduleCreated
        ? '자기소개서와 서류 마감 일정이 등록되었습니다.'
        : '자기소개서가 등록되었습니다.'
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

const submitCoverLetterApplication = async (
  coverLetter = selectedCoverLetter.value,
) => {
  if (!coverLetter) return false

  const confirmed = await confirm({
    title: '지원완료 처리',
    message: '자기소개서를 제출완료 처리하고 지원내역에 추가할까요?',
    confirmText: '지원완료',
  })
  if (!confirmed) return false

  errorMessage.value = ''
  successMessage.value = ''
  isSubmittingApplication.value = true
  setCoverLetterStatusUpdating(coverLetter.coverLetterId, true)

  try {
    const existingApplication = await findAutoSubmittedApplication(coverLetter)

    let createdApplicationId = null

    if (!existingApplication) {
      createdApplicationId = await createApplication(
        buildSubmittedApplicationPayload(coverLetter),
      )
    }

    const isScheduleCreated = await createDeadlineScheduleIfNeeded(
      coverLetter,
      existingApplication?.applicationId ?? createdApplicationId,
    )

    await updateCoverLetter(
      coverLetter.coverLetterId,
      buildCoverLetterStatusPayload(coverLetter, 'SUBMITTED'),
    )

    successMessage.value = existingApplication
      ? isScheduleCreated
        ? '이미 등록된 지원내역이 있어 상태만 변경하고 서류 마감 일정을 등록했습니다.'
        : '이미 등록된 지원내역이 있어 자기소개서 상태만 제출완료로 변경했습니다.'
      : isScheduleCreated
        ? '지원내역과 서류 마감 일정이 제출완료 상태로 추가되었습니다.'
        : '지원내역에 제출완료 상태로 추가되었습니다.'
    await loadCoverLetters()
    return true
  } catch (error) {
    errorMessage.value = getErrorMessage(
      error,
      '지원완료 처리에 실패했습니다.',
    )
    return false
  } finally {
    isSubmittingApplication.value = false
    setCoverLetterStatusUpdating(coverLetter.coverLetterId, false)
  }
}

const toggleCoverLetterStatusMenu = (coverLetterId) => {
  openStatusMenuCoverLetterId.value =
    Number(openStatusMenuCoverLetterId.value) === Number(coverLetterId)
      ? null
      : coverLetterId
}

const handleDocumentClick = (event) => {
  if (!openStatusMenuCoverLetterId.value) return
  if (event.target.closest('.status-menu-wrap')) return

  openStatusMenuCoverLetterId.value = null
}

const changeCoverLetterStatus = async (coverLetter, nextStatus) => {
  const previousStatus = coverLetter.status || 'DRAFT'
  openStatusMenuCoverLetterId.value = null

  if (nextStatus === previousStatus) return

  if (nextStatus === 'SUBMITTED') {
    await submitCoverLetterApplication(coverLetter)
    return
  }

  errorMessage.value = ''
  successMessage.value = ''
  setCoverLetterStatusUpdating(coverLetter.coverLetterId, true)

  try {
    const linkedApplication =
      previousStatus === 'SUBMITTED'
        ? await findAutoSubmittedApplication(coverLetter)
        : null

    await updateCoverLetter(
      coverLetter.coverLetterId,
      buildCoverLetterStatusPayload(coverLetter, nextStatus),
    )

    if (previousStatus === 'SUBMITTED') {
      if (linkedApplication) {
        await deleteApplication(linkedApplication.applicationId)
      }
    }

    successMessage.value =
      previousStatus === 'SUBMITTED'
        ? '자기소개서 상태를 변경하고 지원내역에서 삭제했습니다.'
        : '자기소개서 상태가 변경되었습니다.'
    await loadCoverLetters()
  } catch (error) {
    errorMessage.value = getErrorMessage(
      error,
      '자기소개서 상태 변경에 실패했습니다.',
    )
  } finally {
    setCoverLetterStatusUpdating(coverLetter.coverLetterId, false)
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
  let questionIdToSelect = editingQuestion.value?.questionId ?? null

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
      questionIdToSelect = createdQuestionId
      successMessage.value = '문항이 추가되었습니다.'
    }

    closeQuestionModal()
    await selectCoverLetter(selectedCoverLetter.value.coverLetterId, questionIdToSelect)
  } catch (error) {
    formErrorMessage.value = getErrorMessage(error, '문항 저장에 실패했습니다.')
  } finally {
    isSavingQuestion.value = false
  }
}

const saveQuestionAnswer = async (question, { silent = false } = {}) => {
  if (
    !selectedCoverLetter.value ||
    !isAnswerChanged(question) ||
    isQuestionAnswerSaving(question.questionId)
  ) {
    return
  }

  const answerText = getAnswerDraft(question)
  errorMessage.value = ''
  if (!silent) {
    successMessage.value = ''
  }
  clearAnswerAutoSaveTimer(question.questionId)
  setQuestionAnswerSaving(question.questionId, true)

  try {
    const coverLetterId = question.coverLetterId ?? selectedCoverLetter.value.coverLetterId
    await updateCoverLetterQuestion(
      coverLetterId,
      question.questionId,
      buildQuestionPayloadFromQuestion(question, answerText),
    )
    if (silent) {
      setAnswerAutoSaved(question.questionId, true)
    } else {
      successMessage.value = '답변이 저장되었습니다.'
    }
    if (Number(selectedCoverLetterId.value) === Number(coverLetterId)) {
      await selectCoverLetter(coverLetterId, question.questionId)
      const refreshedQuestion = selectedQuestion.value
      if (refreshedQuestion) {
        openExperienceRecommendationPanel(refreshedQuestion)
      }
    }
  } catch (error) {
    errorMessage.value = getErrorMessage(error, '답변 저장에 실패했습니다.')
  } finally {
    setQuestionAnswerSaving(question.questionId, false)
  }
}

const toggleQuestionCompleted = async (question) => {
  if (!selectedCoverLetter.value || isQuestionCompletionSaving(question.questionId)) {
    return
  }

  const wasCompleted = isQuestionCompleted(question)
  const nextCompletedIds = new Set(completedQuestionIds.value)

  if (wasCompleted) {
    nextCompletedIds.delete(question.questionId)
  } else {
    nextCompletedIds.add(question.questionId)
  }

  completedQuestionIds.value = nextCompletedIds
  errorMessage.value = ''
  successMessage.value = ''
  setQuestionCompletionSaving(question.questionId, true)

  try {
    await updateCoverLetterQuestion(
      selectedCoverLetter.value.coverLetterId,
      question.questionId,
      buildQuestionPayloadFromQuestion(question, getAnswerDraft(question)),
    )
    successMessage.value = wasCompleted
      ? '작성 완료 표시를 해제했습니다.'
      : '작성 완료로 표시했습니다.'
    await selectCoverLetter(
      selectedCoverLetter.value.coverLetterId,
      question.questionId,
    )
    const refreshedQuestion = selectedQuestion.value
    if (refreshedQuestion) {
      openExperienceRecommendationPanel(refreshedQuestion)
    }
  } catch (error) {
    const restoredIds = new Set(completedQuestionIds.value)
    if (wasCompleted) {
      restoredIds.add(question.questionId)
    } else {
      restoredIds.delete(question.questionId)
    }
    completedQuestionIds.value = restoredIds
    errorMessage.value = getErrorMessage(
      error,
      '작성 완료 상태 변경에 실패했습니다.',
    )
  } finally {
    setQuestionCompletionSaving(question.questionId, false)
  }
}

const openExperienceRecommendationPanel = (question) => {
  if (!selectedCoverLetter.value) return

  recommendationQuestion.value = question
  recommendedExperiencesForModal.value = getRecommendedExperiences(question)
  isExperienceRecommendationModalOpen.value = true
}

const refreshExperienceRecommendations = async () => {
  if (
    !selectedCoverLetter.value ||
    !recommendationQuestion.value ||
    isRecommendingExperiences.value
  ) {
    return
  }

  errorMessage.value = ''
  successMessage.value = ''
  isRecommendingExperiences.value = true

  try {
    const result = await recommendCoverLetterExperiences(
      selectedCoverLetter.value.coverLetterId,
      recommendationQuestion.value.questionId,
    )
    const recommendedExperiences = normalizeRecommendedExperiences(result)
    await selectCoverLetter(
      selectedCoverLetter.value.coverLetterId,
      recommendationQuestion.value.questionId,
    )

    const refreshedQuestion = selectedQuestion.value
    if (refreshedQuestion) {
      recommendationQuestion.value = refreshedQuestion
      isExperienceRecommendationModalOpen.value = true
    }

    recommendedExperiencesForModal.value = recommendedExperiences.length
      ? recommendedExperiences
      : recommendationQuestion.value
        ? getRecommendedExperiences(recommendationQuestion.value)
        : []
  } catch (error) {
    errorMessage.value = getErrorMessage(
      error,
      '추천 경험을 불러오지 못했습니다.',
    )
  } finally {
    isRecommendingExperiences.value = false
  }
}

const closeExperienceRecommendationModal = () => {
  isExperienceRecommendationModalOpen.value = false
}

const openDraftPanel = async (question) => {
  if (!selectedCoverLetter.value) return

  draftQuestion.value = question
  isDraftModalOpen.value = true
  draftInstruction.value = ''
  selectedDraftForEdit.value = null
  await loadDrafts(question)
}

const closeDraftPanel = () => {
  isDraftModalOpen.value = false
  draftQuestion.value = null
  draftsForModal.value = []
  draftInstruction.value = ''
  selectedDraftForEdit.value = null
}

const loadDrafts = async (question = draftQuestion.value) => {
  if (!selectedCoverLetter.value || !question) return

  isLoadingDrafts.value = true
  errorMessage.value = ''

  try {
    draftsForModal.value = await fetchCoverLetterDrafts(
      selectedCoverLetter.value.coverLetterId,
      question.questionId,
    )
  } catch (error) {
    errorMessage.value = getErrorMessage(error, '초안 목록을 불러오지 못했습니다.')
  } finally {
    isLoadingDrafts.value = false
  }
}

const generateDraft = async () => {
  if (!selectedCoverLetter.value || !draftQuestion.value || isGeneratingDraft.value) {
    return
  }

  isGeneratingDraft.value = true
  errorMessage.value = ''
  successMessage.value = ''

  try {
    const draft = await createCoverLetterDraft(
      selectedCoverLetter.value.coverLetterId,
      draftQuestion.value.questionId,
    )

    draftsForModal.value = [draft, ...draftsForModal.value]
    successMessage.value = '초안이 생성되었습니다.'
  } catch (error) {
    errorMessage.value = getErrorMessage(error, '초안 생성에 실패했습니다.')
  } finally {
    isGeneratingDraft.value = false
  }
}

const startEditDraft = (draft) => {
  selectedDraftForEdit.value = draft
  draftInstruction.value = ''
}

const regenerateDraft = async () => {
  if (
    !selectedCoverLetter.value ||
    !draftQuestion.value ||
    !selectedDraftForEdit.value ||
    isUpdatingDraft.value
  ) {
    return
  }

  isUpdatingDraft.value = true
  errorMessage.value = ''
  successMessage.value = ''

  try {
    const updatedDraft = await updateCoverLetterDraft(
      selectedCoverLetter.value.coverLetterId,
      draftQuestion.value.questionId,
      selectedDraftForEdit.value.draftId,
      {
        instruction: draftInstruction.value,
      },
    )

    draftsForModal.value = draftsForModal.value.map((draft) =>
      draft.draftId === updatedDraft.draftId ? updatedDraft : draft,
    )
    selectedDraftForEdit.value = updatedDraft
    draftInstruction.value = ''
    successMessage.value = '초안이 수정되었습니다.'
  } catch (error) {
    errorMessage.value = getErrorMessage(error, '초안 수정에 실패했습니다.')
  } finally {
    isUpdatingDraft.value = false
  }
}

const applyDraftToAnswer = async (draft) => {
  if (!selectedCoverLetter.value || !draftQuestion.value) return

  const confirmed = await confirm({
    title: '초안 적용',
    message: '선택한 초안을 현재 문항의 답변으로 적용할까요?',
    confirmText: '적용',
  })
  if (!confirmed) return

  errorMessage.value = ''
  successMessage.value = ''

  try {
    await applyCoverLetterDraft(
      selectedCoverLetter.value.coverLetterId,
      draftQuestion.value.questionId,
      draft.draftId,
    )

    setAnswerDraft(draftQuestion.value, draft.draftText)
    successMessage.value = '초안이 답변으로 적용되었습니다.'

    await selectCoverLetter(
      selectedCoverLetter.value.coverLetterId,
      draftQuestion.value.questionId,
    )
  } catch (error) {
    errorMessage.value = getErrorMessage(error, '초안 적용에 실패했습니다.')
  }
}

const removeDraft = async (draft) => {
  if (!selectedCoverLetter.value || !draftQuestion.value || isDeletingDraft.value) {
    return
  }

  const confirmed = await confirm({
    title: '초안 삭제',
    message: '선택한 초안을 삭제하시겠습니까?',
    confirmText: '삭제',
    danger: true,
  })
  if (!confirmed) return

  isDeletingDraft.value = true
  errorMessage.value = ''
  successMessage.value = ''

  try {
    await deleteCoverLetterDraft(
      selectedCoverLetter.value.coverLetterId,
      draftQuestion.value.questionId,
      draft.draftId,
    )

    draftsForModal.value = draftsForModal.value.filter(
      (item) => item.draftId !== draft.draftId,
    )
    successMessage.value = '초안이 삭제되었습니다.'
  } catch (error) {
    errorMessage.value = getErrorMessage(error, '초안 삭제에 실패했습니다.')
  } finally {
    isDeletingDraft.value = false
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
  const question = sortedQuestions.value.find(
    (item) => item.questionId === questionId,
  )
  if (question) {
    openExperienceRecommendationPanel(question)
  }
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
  document.addEventListener('click', handleDocumentClick)
  countdownTimer = window.setInterval(() => {
    now.value = new Date()
  }, 1000)

  isLoading.value = true
  await Promise.all([loadJobOptions(), loadFiles()])
  await loadCoverLetters({ keepSelection: false })
  const routeMessage = Array.isArray(route.query.message)
    ? route.query.message[0]
    : route.query.message

  if (routeMessage) {
    notify(routeMessage)
  }

  if (route.query.coverLetterId) {
    await selectCoverLetter(route.query.coverLetterId)
  } else if (route.query.jobId) {
    openCreateCoverLetterModal(route.query.jobId)
  }
  isLoading.value = false
})

onBeforeUnmount(() => {
  document.removeEventListener('click', handleDocumentClick)

  if (countdownTimer) {
    window.clearInterval(countdownTimer)
  }
  clearAllAnswerAutoSaveTimers()
})
</script>

<template>
  <section class="cover-letter-page">
    <div class="page-header">
      <div>
        <p class="eyebrow">Cover Letter</p>
        <h1>자기소개서 관리</h1>
      </div>
      <button
        v-if="!selectedCoverLetterId && !isDetailLoading"
        type="button"
        @click="openCreateCoverLetterModal"
      >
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
            <div class="status-filter-field">
              <span>상태</span>
              <div class="status-segmented" aria-label="자기소개서 상태 필터">
                <button
                  type="button"
                  :class="{ active: coverLetterStatusFilter === '' }"
                  @click="coverLetterStatusFilter = ''"
                >
                  전체
                </button>
                <button
                  v-for="option in coverLetterStatusOptions"
                  :key="option.value"
                  type="button"
                  :class="{ active: coverLetterStatusFilter === option.value }"
                  @click="coverLetterStatusFilter = option.value"
                >
                  {{ option.label }}
                </button>
              </div>
            </div>
          </div>

          <p
            v-if="coverLetters.length && !filteredCoverLetters.length"
            class="empty-message"
          >
            조건에 맞는 자기소개서가 없습니다.
          </p>

          <div v-else-if="coverLetters.length" class="cover-letter-groups">
            <section
              v-for="group in groupedCoverLetters"
              :key="group.value"
              class="cover-letter-group"
            >
              <div class="cover-letter-group-header">
                <h3>{{ group.label }}</h3>
                <span>{{ group.coverLetters.length }}개</span>
              </div>
              <div class="cover-letter-list">
                <button
                  v-for="coverLetter in group.coverLetters"
                  :key="coverLetter.coverLetterId"
                  type="button"
                  class="cover-letter-card"
                  @click="selectCoverLetter(coverLetter.coverLetterId)"
                >
                  <div class="cover-letter-card-header">
                    <div class="status-menu-wrap" @click.stop>
                      <button
                        type="button"
                        class="status-menu-trigger"
                        :disabled="
                          isCoverLetterStatusUpdating(coverLetter.coverLetterId)
                        "
                        @click="toggleCoverLetterStatusMenu(coverLetter.coverLetterId)"
                      >
                        {{ getCoverLetterStatusLabel(coverLetter.status) }}
                      </button>
                      <div
                        v-if="
                          Number(openStatusMenuCoverLetterId) ===
                          Number(coverLetter.coverLetterId)
                        "
                        class="status-menu"
                      >
                        <button
                          v-for="option in coverLetterStatusOptions"
                          :key="option.value"
                          type="button"
                          :class="{ active: coverLetter.status === option.value }"
                          @click="changeCoverLetterStatus(coverLetter, option.value)"
                        >
                          {{ option.label }}
                        </button>
                      </div>
                    </div>
                    <span
                      v-if="formatCoverLetterQuestionProgress(coverLetter)"
                      class="question-count-badge"
                    >
                      {{ formatCoverLetterQuestionProgress(coverLetter) }}
                    </span>
                  </div>
                  <strong>{{ coverLetter.companyName || '회사명 없음' }}</strong>
                  <span>{{ coverLetter.position || '직무 미입력' }}</span>
                  <dl
                    class="cover-letter-card-meta deadline-only"
                    :class="{
                      caution: isDeadlineCaution(coverLetter.deadline),
                      urgent: isDeadlineUrgent(coverLetter.deadline),
                      overdue: isDeadlineOver(coverLetter.deadline),
                    }"
                  >
                    <div>
                      <dt>마감</dt>
                      <dd>
                        <span>{{ formatDateTime(coverLetter.deadline) }}</span>
                        <small>{{ formatDeadlineRemaining(coverLetter.deadline) }}</small>
                      </dd>
                    </div>
                  </dl>
                </button>
              </div>
            </section>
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
                  class="detail-submit-button"
                  :disabled="
                    isSubmittingApplication ||
                    selectedCoverLetter.status === 'SUBMITTED'
                  "
                  :aria-label="
                    selectedCoverLetter.status === 'SUBMITTED'
                      ? '제출완료'
                      : '지원완료'
                  "
                  :title="
                    selectedCoverLetter.status === 'SUBMITTED'
                      ? '제출완료'
                      : '지원완료'
                  "
                  @click="submitCoverLetterApplication()"
                >
                  {{
                    isSubmittingApplication
                      ? '…'
                      : selectedCoverLetter.status === 'SUBMITTED'
                        ? '✓'
                        : '✓'
                  }}
                </button>
                <button
                  type="button"
                  class="detail-edit-button"
                  aria-label="자기소개서 수정"
                  title="자기소개서 수정"
                  @click="openEditCoverLetterModal"
                >
                  ✎
                </button>
                <button
                  type="button"
                  class="detail-delete-button"
                  :disabled="isDeletingCoverLetter"
                  aria-label="자기소개서 삭제"
                  title="자기소개서 삭제"
                  @click="removeCoverLetter"
                >
                  ×
                </button>
              </div>
            </div>

            <div class="detail-body-layout">
              <aside class="detail-side-panel">
                <dl class="summary-grid">
                  <div class="linked-job-summary">
                    <dt>연동 채용공고</dt>
                    <dd>
                      <span>{{ getLinkedJobLabel(selectedCoverLetter.jobId) }}</span>
                      <RouterLink
                        v-if="selectedCoverLetter.jobId"
                        class="job-detail-link"
                        :to="{
                          name: 'job-detail',
                          params: { jobId: selectedCoverLetter.jobId },
                        }"
                      >
                        공고 확인
                      </RouterLink>
                    </dd>
                  </div>
                  <div>
                    <dt>마감일</dt>
                    <dd>
                      <span>{{ formatDateTime(selectedCoverLetter.deadline) }}</span>
                      <small
                        class="deadline-remaining"
                        :class="{
                          caution: isDeadlineCaution(selectedCoverLetter.deadline),
                          urgent: isDeadlineUrgent(selectedCoverLetter.deadline),
                          overdue: isDeadlineOver(selectedCoverLetter.deadline),
                        }"
                      >
                        {{ formatDetailDeadlineRemaining(selectedCoverLetter.deadline) }}
                      </small>
                    </dd>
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
              </aside>

              <section class="question-section">
                <div class="section-header">
                  <div>
                    <h3>문항</h3>
                    <p>
                      {{ sortedQuestions.length }}개의 문항이 있습니다.
                      <span v-if="sortedQuestions.length" class="completion-summary">
                        {{ completedQuestionCount }} / {{ sortedQuestions.length }} 작성 완료
                      </span>
                      <span v-if="areAllQuestionsAnswered" class="completion-summary done">
                        ✓ 모두 작성 완료
                      </span>
                    </p>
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
                          <span v-if="formatQuestionLengthLimit(question)">
                            {{ formatQuestionLengthLimit(question) }}
                          </span>
                        </div>
                        <div class="question-title-row">
                          <h4>{{ question.questionText }}</h4>
                          <div class="question-title-actions">
                            <button
                              type="button"
                              class="question-complete-button"
                              :class="{ done: isQuestionCompleted(question) }"
                              :disabled="isQuestionCompletionSaving(question.questionId)"
                              :aria-label="
                                isQuestionCompleted(question)
                                  ? '작성 완료 해제'
                                  : '작성 완료 표시'
                              "
                              :title="
                                isQuestionCompleted(question)
                                  ? '작성 완료 해제'
                                  : '작성 완료 표시'
                              "
                              @click.stop="toggleQuestionCompleted(question)"
                            >
                              ✓
                            </button>
                            <button
                              type="button"
                              class="question-edit-button"
                              aria-label="문항 수정"
                              title="문항 수정"
                              @click.stop="openEditQuestionModal(question)"
                            >
                              ✎
                            </button>
                          </div>
                        </div>
                        <div class="answer-editor" @click.stop>
                          <textarea
                            :value="getAnswerDraft(question)"
                            rows="6"
                            placeholder="답변을 작성해 주세요."
                            :disabled="isQuestionAnswerSaving(question.questionId)"
                            @focus="selectQuestion(question.questionId)"
                            @input="updateAnswerDraft(question, $event.target.value)"
                          />
                          <div class="answer-editor-meta">
                            <span
                              class="answer-progress"
                              :class="{ over: isAnswerOverLimit(question) }"
                            >
                              {{ formatAnswerProgress(question) }}
                            </span>
                            <span
                              v-if="isQuestionAnswerSaving(question.questionId)"
                              class="answer-save-status"
                            >
                              저장 중...
                            </span>
                            <span
                              v-else-if="isAnswerAutoSaved(question.questionId)"
                              class="answer-save-status saved"
                            >
                              자동 저장됨
                            </span>
                          </div>
                          <div
                            v-if="
                              isAnswerChanged(question) ||
                              isQuestionAnswerSaving(question.questionId)
                            "
                            class="answer-editor-actions"
                          >
                            <button
                              type="button"
                              :disabled="isQuestionAnswerSaving(question.questionId)"
                              @click="saveQuestionAnswer(question)"
                            >
                              {{
                                isQuestionAnswerSaving(question.questionId)
                                  ? '저장 중...'
                                  : '답변 저장'
                              }}
                            </button>
                            <button
                              type="button"
                              class="secondary-button"
                              :disabled="isQuestionAnswerSaving(question.questionId)"
                              @click="resetAnswerDraft(question)"
                            >
                              취소
                            </button>
                          </div>
                        </div>
                      </div>

                      <div class="question-actions">
                        <button
                          type="button"
                          class="secondary-button"
                          @click.stop="openDraftPanel(question)"
                        >
                          초안 작성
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

                      <div
                        v-if="question.questionId === selectedQuestionId"
                        class="question-side-panels"
                        @click.stop
                      >
                        <aside
                          v-if="!isInsightPopupDismissed"
                          class="insight-dock active"
                        >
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
                            <strong>{{ question.questionOrder }}번 문항 기준</strong>
                            <p>
                              AI가 이 문항과 연결해 볼 만한 유사 문항을 판단했습니다.
                            </p>
                            <blockquote>{{ question.questionText }}</blockquote>
                          </div>

                          <section>
                            <h4>유사 문항</h4>
                            <template v-if="getSimilarQuestions(question).length">
                              <article
                                v-for="similar in getSimilarQuestions(question)"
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
                            </template>
                            <p v-else class="empty-message">
                              연결된 유사 문항이 없습니다.
                            </p>
                          </section>
                        </aside>

                        <aside
                          v-if="isExperienceRecommendationModalOpen"
                          class="recommendation-floating-panel active"
                          role="dialog"
                          aria-modal="false"
                          aria-labelledby="recommendation-panel-title"
                        >
                          <section class="recommendation-panel-content">
                            <div class="recommendation-panel-header">
                              <div>
                                <span>AI 추천</span>
                                <h2 id="recommendation-panel-title">추천 경험</h2>
                              </div>
                              <button
                                type="button"
                                class="recommendation-close-button"
                                aria-label="닫기"
                                @click="closeExperienceRecommendationModal"
                              >
                                x
                              </button>
                            </div>

                            <div class="recommendation-question">
                              <strong>{{ question.questionOrder }}번 문항</strong>
                              <p>{{ question.questionText }}</p>
                            </div>

                            <div class="recommendation-actions">
                              <button
                                type="button"
                                :disabled="isRecommendingExperiences"
                                @click="refreshExperienceRecommendations"
                              >
                                {{
                                  isRecommendingExperiences
                                    ? '추천 중...'
                                    : recommendedExperiencesForModal.length
                                      ? '다시 추천받기'
                                      : '추천받기'
                                }}
                              </button>
                            </div>

                            <p v-if="isRecommendingExperiences" class="status-message">
                              AI가 문항과 어울리는 경험을 찾는 중입니다...
                            </p>

                            <div
                              v-else-if="recommendedExperiencesForModal.length"
                              class="recommendation-list"
                            >
                              <article
                                v-for="(experience, index) in recommendedExperiencesForModal"
                                :key="
                                  experience.experienceId ||
                                  `${getRecommendedExperienceTitle(experience)}-${index}`
                                "
                                class="recommendation-item"
                              >
                                <div class="recommendation-item-header">
                                  <strong>{{ getRecommendedExperienceTitle(experience) }}</strong>
                                  <span v-if="getRecommendedExperienceScore(experience) != null">
                                    관련도 {{ getRecommendedExperienceScore(experience) }}
                                  </span>
                                </div>
                                <p v-if="getRecommendedExperienceReason(experience)">
                                  {{ getRecommendedExperienceReason(experience) }}
                                </p>
                                <dl
                                  v-if="
                                    experience.organization ||
                                    experience.role ||
                                    experience.techStack
                                  "
                                  class="recommendation-meta"
                                >
                                  <div v-if="experience.organization">
                                    <dt>기관</dt>
                                    <dd>{{ experience.organization }}</dd>
                                  </div>
                                  <div v-if="experience.role">
                                    <dt>역할</dt>
                                    <dd>{{ experience.role }}</dd>
                                  </div>
                                  <div v-if="experience.techStack">
                                    <dt>기술</dt>
                                    <dd>{{ experience.techStack }}</dd>
                                  </div>
                                </dl>
                              </article>
                            </div>

                            <p v-else class="empty-message">
                              저장된 추천 경험이 없습니다. 추천받기 버튼을 눌러 AI 추천을 실행해 주세요.
                            </p>
                          </section>
                        </aside>
                      </div>
                    </article>
                  </div>
                </div>
              </section>
            </div>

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
          <fieldset class="length-setting-field full-field">
            <legend>길이 제한</legend>
            <div class="length-setting-grid">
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
              <label class="checkbox-field">
                <input v-model="questionForm.isSpaceIncluded" type="checkbox" />
                공백 포함
              </label>
            </div>
          </fieldset>
          <label class="full-field">
            문항
            <textarea
              v-model.trim="questionForm.questionText"
              rows="4"
              required
            />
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

    <div
      v-if="isDraftModalOpen"
      class="modal-backdrop"
      role="presentation"
      @click.self="closeDraftPanel"
    >
      <section class="modal-panel wide-modal draft-modal">
        <div class="modal-header">
          <div>
            <p class="eyebrow">AI Draft</p>
            <h2>초안 작성</h2>
          </div>
          <button
            type="button"
            class="icon-button"
            aria-label="닫기"
            @click="closeDraftPanel"
          >
            x
          </button>
        </div>

        <div v-if="draftQuestion" class="recommendation-question">
          <strong>{{ draftQuestion.questionOrder }}번 문항</strong>
          <p>{{ draftQuestion.questionText }}</p>
        </div>

        <div class="actions draft-modal-actions">
          <button
            type="button"
            :disabled="isGeneratingDraft"
            @click="generateDraft"
          >
            {{ isGeneratingDraft ? '생성 중...' : '초안 생성' }}
          </button>
        </div>

        <p v-if="isLoadingDrafts" class="status-message">
          초안 목록을 불러오는 중...
        </p>

        <div v-else-if="draftsForModal.length" class="draft-list">
          <article
            v-for="draft in draftsForModal"
            :key="draft.draftId"
            class="draft-item"
          >
            <div class="draft-item-header">
              <strong>초안 {{ draft.draftOrder }}</strong>
              <div class="draft-item-actions">
                <button type="button" @click="applyDraftToAnswer(draft)">
                  답변에 적용
                </button>
                <button
                  type="button"
                  class="secondary-button"
                  @click="startEditDraft(draft)"
                >
                  수정 요청
                </button>
                <button
                  type="button"
                  class="danger-button"
                  :disabled="isDeletingDraft"
                  @click="removeDraft(draft)"
                >
                  삭제
                </button>
              </div>
            </div>

            <p class="draft-text">{{ draft.draftText }}</p>

            <div
              v-if="selectedDraftForEdit?.draftId === draft.draftId"
              class="answer-editor"
            >
              <textarea
                v-model="draftInstruction"
                rows="3"
                placeholder="예: 직무 역량 중심으로 더 구체화해줘."
              />
              <div class="answer-editor-actions">
                <button
                  type="button"
                  :disabled="isUpdatingDraft"
                  @click="regenerateDraft"
                >
                  {{ isUpdatingDraft ? '수정 중...' : '재생성' }}
                </button>
              </div>
            </div>
          </article>
        </div>

        <p v-else class="empty-message">
          생성된 초안이 없습니다. 초안 생성 버튼을 눌러 주세요.
        </p>
      </section>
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
  color: var(--color-primary);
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

.cover-letter-groups {
  display: grid;
  gap: 22px;
}

.cover-letter-group {
  display: grid;
  gap: 12px;
}

.cover-letter-group-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.cover-letter-group-header h3 {
  margin-bottom: 0;
  font-size: 18px;
}

.cover-letter-group-header span {
  color: #6b7280;
  font-size: 13px;
  font-weight: 800;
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
  grid-template-columns: minmax(0, 1fr) minmax(340px, 420px);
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
  display: inline-grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 4px;
  border: 1px solid var(--color-primary-border);
  border-radius: 8px;
  background: var(--color-primary-soft);
  padding: 4px;
}

.status-segmented button {
  min-height: 34px;
  border: 0;
  border-radius: 6px;
  background: transparent;
  color: var(--color-primary-hover);
  font-size: 13px;
  font-weight: 800;
  padding: 7px 9px;
  white-space: nowrap;
}

.status-segmented button.active {
  background: var(--color-primary);
  color: #fff;
  box-shadow: 0 6px 14px rgb(37 99 235 / 18%);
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

.cover-letter-card-header {
  display: flex;
  width: 100%;
  align-items: flex-start;
  justify-content: space-between;
  gap: 8px;
}

.status-menu-wrap {
  position: relative;
  z-index: 2;
}

.status-menu-trigger {
  position: relative;
  display: inline-flex;
  min-height: 34px;
  align-items: center;
  border: 1px solid #bfdbfe;
  border-radius: 999px;
  background: #eff6ff;
  color: #1d4ed8;
  font-size: 12px;
  font-weight: 800;
  padding: 5px 26px 5px 10px;
  box-shadow: inset 0 0 0 1px rgb(255 255 255 / 55%);
}

.status-menu-trigger::after {
  position: absolute;
  right: 11px;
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
  left: 0;
  display: grid;
  min-width: 130px;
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

.back-button {
  margin-bottom: 18px;
  background: #1f2937;
}

.cover-letter-card.active,
.cover-letter-card:hover,
.question-card.active {
  border-color: var(--color-primary);
  background: #f8fbff;
}

.cover-letter-card strong {
  font-size: 17px;
}

.question-count-badge {
  display: inline-flex;
  width: fit-content;
  max-width: 100%;
  align-items: center;
  border-radius: 999px;
  background: #eef2ff;
  color: #3730a3;
  font-size: 12px;
  font-weight: 800;
  padding: 4px 8px;
  white-space: normal;
}

.cover-letter-card-meta {
  display: grid;
  width: 100%;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 8px;
  margin: 4px 0 0;
}

.cover-letter-card-meta.deadline-only {
  grid-template-columns: 1fr;
}

.cover-letter-card-meta div {
  min-width: 0;
  border: 1px solid #dbeafe;
  border-radius: 6px;
  background: #f8fbff;
  padding: 10px;
}

.cover-letter-card-meta.deadline-only.caution div {
  border-color: #fde68a;
  background: #fffbeb;
}

.cover-letter-card-meta.deadline-only.urgent div {
  border-color: #fecaca;
  background: #fef2f2;
}

.cover-letter-card-meta.deadline-only.overdue div {
  border-color: #d1d5db;
  background: #f9fafb;
}

.cover-letter-card-meta dt {
  color: #1d4ed8;
  font-size: 12px;
  font-weight: 800;
}

.cover-letter-card-meta.deadline-only.caution dt {
  color: #92400e;
}

.cover-letter-card-meta.deadline-only.urgent dt {
  color: #b91c1c;
}

.cover-letter-card-meta.deadline-only.overdue dt {
  color: #374151;
}

.cover-letter-card-meta dd {
  display: grid;
  gap: 4px;
  overflow: hidden;
  margin: 3px 0 0;
  color: #111827;
  font-size: 14px;
  font-weight: 700;
  text-overflow: ellipsis;
  white-space: normal;
}

.cover-letter-card-meta dd small {
  color: #2563eb;
  font-size: 13px;
  font-weight: 900;
}

.cover-letter-card-meta.deadline-only.caution dd small {
  color: #92400e;
}

.cover-letter-card-meta.deadline-only.urgent dd small {
  color: #b91c1c;
}

.cover-letter-card-meta.deadline-only.overdue dd small {
  color: #374151;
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

.detail-body-layout {
  display: grid;
  grid-template-columns: minmax(220px, 300px) minmax(0, 1fr);
  align-items: start;
  gap: 24px;
}

.detail-side-panel {
  position: sticky;
  top: 18px;
  min-width: 0;
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
  margin: 0;
}

.detail-side-panel .summary-grid {
  grid-template-columns: 1fr;
}

.summary-grid div {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 12px;
}

.linked-job-summary {
  grid-column: span 2;
}

.detail-side-panel .linked-job-summary {
  grid-column: auto;
}

.linked-job-summary dd {
  display: grid;
  gap: 10px;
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

.deadline-remaining {
  display: block;
  margin-top: 4px;
  color: #2563eb;
  font-size: 12px;
  font-weight: 800;
}

.deadline-remaining.caution {
  color: #92400e;
}

.deadline-remaining.urgent {
  color: #b91c1c;
}

.deadline-remaining.overdue {
  color: #374151;
}

.question-section {
  position: relative;
  min-width: 0;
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
  padding: 18px;
  cursor: pointer;
}

.question-card.active {
  border-color: var(--color-primary);
  background: var(--color-primary-soft);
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

.question-side-panels {
  position: absolute;
  z-index: 4;
  top: 0;
  left: calc(100% + 18px);
  display: grid;
  gap: 14px;
  width: 320px;
}

.insight-dock {
  position: static;
  display: grid;
  gap: 16px;
  width: auto;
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
  border: 1px solid var(--color-primary-border);
  border-radius: 999px;
  background: #fff;
  color: var(--color-primary);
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
  color: var(--color-primary);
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
  border: 1px solid var(--color-primary-border);
  background: var(--color-primary-soft);
  color: #1d4ed8;
  font-size: 12px;
  padding: 6px 9px;
}

.similar-float-item p {
  margin-bottom: 6px;
}

.similar-float-item small {
  color: var(--color-primary);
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

@keyframes float-in-left {
  from {
    opacity: 0;
    transform: translateX(-14px);
  }

  to {
    opacity: 1;
    transform: translateX(0);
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

.completion-summary {
  display: inline-block;
  margin-left: 8px;
  color: #4b5563;
  font-weight: 700;
}

.completion-summary.done {
  color: #047857;
}

.question-title-row {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  align-items: start;
  gap: 10px;
  margin-bottom: 8px;
}

.question-card h4 {
  margin-bottom: 0;
  font-size: 18px;
  line-height: 1.45;
}

.question-title-actions {
  display: flex;
  gap: 8px;
}

.detail-submit-button,
.detail-delete-button,
.detail-edit-button,
.question-edit-button,
.question-complete-button {
  display: grid;
  place-items: center;
  width: 32px;
  height: 32px;
  border: 1px solid var(--color-primary-border);
  border-radius: 50%;
  background: var(--color-primary-soft);
  color: #1d4ed8;
  font-size: 18px;
  line-height: 1;
  padding: 0;
}

.detail-submit-button {
  border-color: #bbf7d0;
  background: #f0fdf4;
  color: #16a34a;
  font-size: 16px;
}

.detail-submit-button:disabled {
  background: #16a34a;
  color: #fff;
  opacity: 0.75;
}

.detail-delete-button {
  border-color: #fecaca;
  background: #fef2f2;
  color: #dc2626;
  font-size: 22px;
}

.question-complete-button {
  border-color: #bbf7d0;
  background: #f0fdf4;
  color: #16a34a;
  font-size: 16px;
}

.question-complete-button.done {
  background: #16a34a;
  color: #fff;
}

.detail-submit-button:hover {
  background: #dcfce7;
}

.detail-delete-button:hover {
  background: #fee2e2;
}

.detail-edit-button:hover,
.question-edit-button:hover {
  background: #dbeafe;
}

.question-complete-button:hover {
  background: #dcfce7;
}

.question-complete-button.done:hover {
  background: #15803d;
}

.answer-editor {
  display: grid;
  gap: 10px;
}

.answer-editor textarea {
  min-height: 140px;
  border-color: #dbeafe;
  background: #f8fbff;
  line-height: 1.6;
}

.answer-editor textarea::placeholder {
  color: #9ca3af;
}

.answer-editor-meta {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 10px;
}

.answer-progress,
.answer-save-status {
  color: #6b7280;
  font-size: 12px;
  font-weight: 800;
}

.answer-progress.over {
  color: #dc2626;
}

.answer-save-status.saved {
  color: #047857;
}

.answer-editor-actions {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 8px;
}

.answer-editor-actions button {
  padding: 8px 12px;
  font-size: 13px;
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
  background: var(--color-primary);
  color: #fff;
  padding: 10px 14px;
  font-weight: 700;
  cursor: pointer;
}

button:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.job-detail-link {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: fit-content;
  border-radius: 6px;
  background: #1f2937;
  color: #fff;
  font-weight: 700;
  padding: 10px 14px;
  text-decoration: none;
}

.job-detail-link:hover {
  background: #111827;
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

.recommendation-floating-panel {
  position: static;
  width: auto;
  max-height: 480px;
  overflow: auto;
  border: 1px solid #fbcfe8;
  border-radius: 10px;
  background: #fff7fb;
  box-shadow: 0 24px 55px rgb(190 24 93 / 18%);
  padding: 18px;
}

.recommendation-floating-panel.active {
  animation: float-in-left 260ms ease-out;
}

.recommendation-panel-content {
  display: grid;
  gap: 16px;
}

.recommendation-panel-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.recommendation-panel-header > div {
  display: grid;
  gap: 6px;
}

.recommendation-panel-header span {
  width: fit-content;
  border-radius: 999px;
  background: #fce7f3;
  color: #be185d;
  font-size: 12px;
  font-weight: 800;
  padding: 4px 8px;
}

.recommendation-panel-header h2 {
  margin-bottom: 0;
  font-size: 20px;
}

.recommendation-close-button {
  display: grid;
  flex: 0 0 auto;
  place-items: center;
  width: 30px;
  height: 30px;
  border: 1px solid #f9a8d4;
  border-radius: 50%;
  background: #fff;
  color: #be185d;
  font-size: 14px;
  line-height: 1;
  padding: 0;
}

.recommendation-question {
  border-left: 3px solid #f472b6;
  background: #fff;
  padding: 12px 14px;
}

.recommendation-question strong {
  display: block;
  margin-bottom: 6px;
  color: #be185d;
}

.recommendation-question p {
  margin-bottom: 0;
  color: #374151;
  line-height: 1.6;
}

.recommendation-actions {
  display: flex;
  justify-content: flex-end;
}

.recommendation-list {
  display: grid;
  gap: 12px;
}

.recommendation-item {
  display: grid;
  gap: 10px;
  border: 1px solid #fbcfe8;
  border-radius: 8px;
  background: #fff;
  padding: 14px;
}

.recommendation-item-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.recommendation-item-header strong {
  color: #111827;
  font-size: 17px;
}

.recommendation-item-header span {
  flex: 0 0 auto;
  border-radius: 999px;
  background: #fce7f3;
  color: #be185d;
  font-size: 12px;
  font-weight: 800;
  padding: 4px 8px;
}

.recommendation-item p {
  margin-bottom: 0;
  color: #4b5563;
  line-height: 1.6;
  white-space: pre-line;
}

.recommendation-meta {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 8px;
  margin: 0;
}

.recommendation-meta div {
  border-radius: 6px;
  background: #fdf2f8;
  padding: 10px;
}

.recommendation-meta dt {
  margin-bottom: 4px;
  color: #6b7280;
  font-size: 12px;
}

.recommendation-meta dd {
  margin: 0;
  color: #111827;
  font-weight: 700;
}

.icon-button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  padding: 0;
  font-size: 18px;
  font-weight: 800;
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

.length-setting-field {
  min-width: 0;
  margin: 0;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 14px;
}

.length-setting-field legend {
  color: #374151;
  font-weight: 800;
  padding: 0 6px;
}

.length-setting-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1fr) auto;
  align-items: end;
  gap: 14px;
}

.length-setting-grid .checkbox-field {
  min-height: 43px;
  padding-bottom: 1px;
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
  display: grid;
  width: 18px;
  height: 18px;
  place-content: center;
  flex: 0 0 auto;
  appearance: none;
  border-color: var(--color-primary-border);
  border-radius: 5px;
  background: #fff;
  padding: 0;
  cursor: pointer;
}

input[type='checkbox']::before {
  width: 10px;
  height: 10px;
  border-radius: 3px;
  background: var(--color-primary);
  content: '';
  transform: scale(0);
  transition: transform 120ms ease;
}

input[type='checkbox']:checked {
  border-color: var(--color-primary);
  background: var(--color-primary-soft);
}

input[type='checkbox']:checked::before {
  transform: scale(1);
}

textarea {
  resize: vertical;
}

input:focus,
select:focus,
textarea:focus {
  outline: 2px solid var(--color-primary-border);
  border-color: var(--color-primary);
}

.actions {
  justify-content: flex-end;
  margin-top: 20px;
}

@media (max-width: 1100px) {
  .detail-body-layout,
  .insight-panel,
  .question-insight-layout {
    grid-template-columns: 1fr;
  }

  .detail-side-panel {
    position: static;
  }

  .insight-dock {
    position: static;
    width: auto;
    margin-top: 16px;
  }

  .question-side-panels {
    position: static;
    width: auto;
  }

  .recommendation-floating-panel {
    width: auto;
    max-height: min(70vh, 620px);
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
  .cover-letter-card-meta,
  .question-card,
  .form-grid,
  .length-setting-grid,
  .recommendation-meta {
    grid-template-columns: 1fr;
  }

  .recommendation-item-header {
    flex-direction: column;
  }

  .recommendation-floating-panel {
    max-height: 72vh;
    padding: 14px;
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

.question-actions {
  justify-content: flex-end;
  gap: 8px;
}

.question-actions button {
  min-width: 86px;
  padding: 10px 14px;
}

.draft-modal {
  display: grid;
  gap: 16px;
}

.draft-modal-actions {
  margin-top: 0;
}

.draft-list {
  display: grid;
  gap: 14px;
}

.draft-item {
  display: grid;
  gap: 12px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
  padding: 16px;
}

.draft-item-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.draft-item-actions {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 8px;
}

.draft-item-actions button {
  padding: 8px 12px;
  font-size: 13px;
}

.draft-text {
  margin-bottom: 0;
  color: #374151;
  line-height: 1.7;
  white-space: pre-line;
}
</style>
