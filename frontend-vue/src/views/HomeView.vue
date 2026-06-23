<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { RouterLink } from 'vue-router'
import ConfirmModal from '@/components/common/ConfirmModal.vue'
import { fetchApplications } from '@/api/application'
import {
  createSchedule,
  deleteSchedule,
  fetchScheduleDetail,
  fetchSchedules,
  updateSchedule,
} from '@/api/schedule'
import { useAuthStore } from '@/stores/auth'
import {
  formatDate,
  formatDateTime,
  formatTime,
  getScheduleTypeLabel,
  getScheduleTypeVariant,
  scheduleTypeOptions,
} from '@/constants/schedule'
import { useConfirm } from '@/composables/useConfirm'

const authStore = useAuthStore()
const today = new Date()

const schedules = ref([])
const applications = ref([])
const selectedSchedule = ref(null)
const selectedScheduleId = ref(null)
const calendarMonth = ref(new Date(today.getFullYear(), today.getMonth(), 1))
const selectedDateKey = ref('')
const isLoading = ref(false)
const isDetailLoading = ref(false)
const isSaving = ref(false)
const isDeleting = ref(false)
const isModalOpen = ref(false)
const editingScheduleId = ref(null)
const errorMessage = ref('')
const formErrorMessage = ref('')
const notification = reactive({
  open: false,
  title: '',
  message: '',
})
const { confirmation, confirm, confirmAction, cancelConfirm } = useConfirm()

const scheduleForm = reactive({
  applicationId: '',
  scheduleTypeCode: 'DEADLINE',
  title: '',
  startAt: '',
  endAt: '',
  location: '',
  memo: '',
  reminderAt: '',
})

const weekDays = ['일', '월', '화', '수', '목', '금', '토']

const pad = (value) => String(value).padStart(2, '0')

const getDateKey = (dateLike) => {
  if (!dateLike) return ''

  const date = dateLike instanceof Date ? dateLike : new Date(dateLike)

  if (Number.isNaN(date.getTime())) {
    return String(dateLike).slice(0, 10)
  }

  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
}

const monthTitle = computed(() =>
  new Intl.DateTimeFormat('ko-KR', {
    year: 'numeric',
    month: 'long',
  }).format(calendarMonth.value),
)

const sortedSchedules = computed(() =>
  [...schedules.value].sort((a, b) => {
    const aTime = a.startAt || ''
    const bTime = b.startAt || ''

    if (!aTime && !bTime) return 0
    if (!aTime) return 1
    if (!bTime) return -1

    return aTime.localeCompare(bTime)
  }),
)

const schedulesByDate = computed(() => {
  const grouped = new Map()

  sortedSchedules.value.forEach((schedule) => {
    const key = getDateKey(schedule.startAt)
    if (!key) return

    grouped.set(key, [...(grouped.get(key) || []), schedule])
  })

  return grouped
})

const calendarDays = computed(() => {
  const start = new Date(
    calendarMonth.value.getFullYear(),
    calendarMonth.value.getMonth(),
    1,
  )
  const firstDayOffset = start.getDay()
  const gridStart = new Date(start)
  gridStart.setDate(start.getDate() - firstDayOffset)

  return Array.from({ length: 42 }, (_, index) => {
    const date = new Date(gridStart)
    date.setDate(gridStart.getDate() + index)

    const key = getDateKey(date)
    const daySchedules = schedulesByDate.value.get(key) || []

    return {
      date,
      key,
      day: date.getDate(),
      isCurrentMonth: date.getMonth() === calendarMonth.value.getMonth(),
      isToday: key === getDateKey(today),
      isSelected: key === selectedDateKey.value,
      schedules: daySchedules,
      previewSchedules: daySchedules.slice(0, 2),
      hiddenCount: Math.max(daySchedules.length - 2, 0),
    }
  })
})

const upcomingSchedules = computed(() => {
  const now = new Date()

  return sortedSchedules.value.filter((schedule) => {
    if (!schedule.startAt) return true

    const startAt = new Date(schedule.startAt)
    if (Number.isNaN(startAt.getTime())) return true

    return startAt >= now
  })
})

const selectedDateSchedules = computed(() =>
  selectedDateKey.value
    ? schedulesByDate.value.get(selectedDateKey.value) || []
    : [],
)

const visibleSchedules = computed(() => {
  if (selectedDateKey.value) return selectedDateSchedules.value

  return upcomingSchedules.value.length ? upcomingSchedules.value : sortedSchedules.value
})

const timelineSchedules = computed(() => visibleSchedules.value.slice(0, 8))

const timelineTitle = computed(() =>
  selectedDateKey.value ? `${selectedDateKey.value} 타임라인` : '다가오는 타임라인',
)

const selectedApplication = computed(() =>
  applications.value.find(
    (application) =>
      Number(application.applicationId) ===
      Number(selectedSchedule.value?.applicationId),
  ),
)

const isEditing = computed(() => Boolean(editingScheduleId.value))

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

const openNotification = (message, title = '알림') => {
  notification.title = title
  notification.message = message
  notification.open = true
}

const closeNotification = () => {
  notification.open = false
  notification.title = ''
  notification.message = ''
}

const toDateTimeLocalValue = (dateTime) => {
  if (!dateTime) return ''
  return dateTime.slice(0, 16)
}

const toApiDateTime = (dateTime) => (dateTime ? `${dateTime}:00` : null)

const getApplicationLabel = (application) =>
  `${application.companyName || '회사명 없음'} / ${
    application.position || '직무 미입력'
  }`

const resetForm = () => {
  scheduleForm.applicationId = ''
  scheduleForm.scheduleTypeCode = 'DEADLINE'
  scheduleForm.title = ''
  scheduleForm.startAt = selectedDateKey.value ? `${selectedDateKey.value}T09:00` : ''
  scheduleForm.endAt = ''
  scheduleForm.location = ''
  scheduleForm.memo = ''
  scheduleForm.reminderAt = ''
}

const fillForm = (schedule) => {
  scheduleForm.applicationId =
    schedule.applicationId == null ? '' : String(schedule.applicationId)
  scheduleForm.scheduleTypeCode = schedule.scheduleTypeCode || 'DEADLINE'
  scheduleForm.title = schedule.title || ''
  scheduleForm.startAt = toDateTimeLocalValue(schedule.startAt)
  scheduleForm.endAt = toDateTimeLocalValue(schedule.endAt)
  scheduleForm.location = schedule.location || ''
  scheduleForm.memo = schedule.memo || ''
  scheduleForm.reminderAt = toDateTimeLocalValue(schedule.reminderAt)
}

const buildPayload = () => ({
  applicationId:
    scheduleForm.applicationId === ''
      ? null
      : Number(scheduleForm.applicationId),
  scheduleTypeCode: scheduleForm.scheduleTypeCode,
  title: scheduleForm.title,
  startAt: toApiDateTime(scheduleForm.startAt),
  endAt: toApiDateTime(scheduleForm.endAt),
  location: scheduleForm.location || null,
  memo: scheduleForm.memo || null,
  reminderAt: toApiDateTime(scheduleForm.reminderAt),
})

const loadApplications = async () => {
  try {
    applications.value = await fetchApplications()
  } catch {
    applications.value = []
  }
}

const selectSchedule = async (scheduleId) => {
  selectedScheduleId.value = scheduleId
  selectedSchedule.value = null
  isDetailLoading.value = true

  try {
    selectedSchedule.value = await fetchScheduleDetail(scheduleId)
  } catch (error) {
    errorMessage.value = getErrorMessage(
      error,
      '일정 상세 정보를 불러오지 못했습니다.',
    )
  } finally {
    isDetailLoading.value = false
  }
}

const selectCalendarDate = async (day) => {
  selectedDateKey.value = day.key

  if (day.schedules.length) {
    await selectSchedule(day.schedules[0].scheduleId)
  } else {
    selectedScheduleId.value = null
    selectedSchedule.value = null
  }
}

const clearSelectedDate = () => {
  selectedDateKey.value = ''
}

const moveMonth = (offset) => {
  calendarMonth.value = new Date(
    calendarMonth.value.getFullYear(),
    calendarMonth.value.getMonth() + offset,
    1,
  )
}

const goToday = () => {
  calendarMonth.value = new Date(today.getFullYear(), today.getMonth(), 1)
  selectedDateKey.value = getDateKey(today)
}

const loadSchedules = async ({ keepSelection = true } = {}) => {
  if (!authStore.isLoggedIn) return

  errorMessage.value = ''
  isLoading.value = true

  try {
    schedules.value = await fetchSchedules()

    if (!keepSelection || !selectedScheduleId.value) {
      selectedScheduleId.value = visibleSchedules.value[0]?.scheduleId || null
    }

    if (selectedScheduleId.value) {
      await selectSchedule(selectedScheduleId.value)
    } else {
      selectedSchedule.value = null
    }
  } catch (error) {
    errorMessage.value = getErrorMessage(error, '일정 목록을 불러오지 못했습니다.')
  } finally {
    isLoading.value = false
  }
}

const openCreateModal = () => {
  editingScheduleId.value = null
  resetForm()
  formErrorMessage.value = ''
  isModalOpen.value = true
}

const openEditModal = () => {
  if (!selectedSchedule.value) return

  editingScheduleId.value = selectedSchedule.value.scheduleId
  fillForm(selectedSchedule.value)
  formErrorMessage.value = ''
  isModalOpen.value = true
}

const closeModal = () => {
  isModalOpen.value = false
  editingScheduleId.value = null
  formErrorMessage.value = ''
  resetForm()
}

const saveSchedule = async () => {
  formErrorMessage.value = ''
  errorMessage.value = ''
  isSaving.value = true

  try {
    const payload = buildPayload()

    if (isEditing.value) {
      await updateSchedule(editingScheduleId.value, payload)
      selectedScheduleId.value = editingScheduleId.value
      selectedDateKey.value = getDateKey(payload.startAt)
      openNotification('일정이 수정되었습니다.')
    } else {
      const createdId = await createSchedule(payload)
      selectedScheduleId.value = createdId
      selectedDateKey.value = getDateKey(payload.startAt)
      openNotification('일정이 등록되었습니다.')
    }

    closeModal()
    await loadSchedules()
  } catch (error) {
    formErrorMessage.value = getErrorMessage(error, '일정 저장에 실패했습니다.')
  } finally {
    isSaving.value = false
  }
}

const removeSchedule = async () => {
  if (!selectedSchedule.value) return

  const confirmed = await confirm({
    title: '일정 삭제',
    message: '선택한 일정을 삭제하시겠습니까?',
    confirmText: '삭제',
    danger: true,
  })
  if (!confirmed) return

  errorMessage.value = ''
  isDeleting.value = true

  try {
    await deleteSchedule(selectedSchedule.value.scheduleId)
    selectedScheduleId.value = null
    selectedSchedule.value = null
    openNotification('일정이 삭제되었습니다.')
    await loadSchedules({ keepSelection: false })
  } catch (error) {
    errorMessage.value = getErrorMessage(error, '일정 삭제에 실패했습니다.')
  } finally {
    isDeleting.value = false
  }
}

onMounted(async () => {
  if (!authStore.isLoggedIn) return

  await Promise.all([loadApplications(), loadSchedules({ keepSelection: false })])
})

</script>

<template>
  <section class="home-page">
    <section class="intro-panel">
      <div>
        <p class="eyebrow">ApplyMate</p>
        <h1>취업 준비 데이터를 한곳에서 관리하세요</h1>
        <p>
          채용공고, 경험, 자기소개서, 지원내역과 일정을 이어서 관리할 수 있습니다.
        </p>
      </div>

      <div class="actions">
        <RouterLink to="/jobs">채용공고 보기</RouterLink>
        <RouterLink to="/applications">지원내역 관리</RouterLink>
      </div>
    </section>

    <section v-if="!authStore.isLoggedIn" class="signin-panel">
      <div>
        <h2>로그인하면 일정 대시보드를 사용할 수 있습니다.</h2>
        <p>마감일, 면접, 코딩테스트 같은 주요 일정을 홈에서 바로 확인하세요.</p>
      </div>
      <RouterLink to="/login">로그인</RouterLink>
    </section>

    <section v-else class="schedule-dashboard">
      <div class="dashboard-header">
        <div>
          <p class="eyebrow">Schedule</p>
          <h2>일정 캘린더</h2>
        </div>
        <button type="button" @click="openCreateModal">일정 등록</button>
      </div>

      <p v-if="errorMessage" class="error-message">{{ errorMessage }}</p>
      <p v-if="isLoading" class="status-message">일정을 불러오는 중...</p>

      <div v-else class="schedule-layout">
        <section class="calendar-panel">
          <div class="calendar-header">
            <button type="button" class="icon-button" @click="moveMonth(-1)">
              ‹
            </button>
            <strong>{{ monthTitle }}</strong>
            <button type="button" class="icon-button" @click="moveMonth(1)">
              ›
            </button>
          </div>

          <div class="calendar-tools">
            <button type="button" class="secondary-button" @click="goToday">
              오늘
            </button>
            <button
              type="button"
              class="secondary-button"
              :disabled="!selectedDateKey"
              @click="clearSelectedDate"
            >
              전체 보기
            </button>
          </div>

          <div class="weekday-grid">
            <span v-for="day in weekDays" :key="day">{{ day }}</span>
          </div>

          <div class="calendar-grid">
            <button
              v-for="day in calendarDays"
              :key="day.key"
              type="button"
              class="calendar-day"
              :class="{
                muted: !day.isCurrentMonth,
                today: day.isToday,
                selected: day.isSelected,
              }"
              @click="selectCalendarDate(day)"
            >
              <span class="day-number">{{ day.day }}</span>
              <span v-if="day.schedules.length" class="calendar-events">
                <span
                  v-for="schedule in day.previewSchedules"
                  :key="schedule.scheduleId"
                  class="event-chip"
                  :class="getScheduleTypeVariant(schedule.scheduleTypeCode)"
                >
                  {{
                    getScheduleTypeLabel(
                      schedule.scheduleTypeCode,
                      schedule.scheduleTypeName,
                    )
                  }}
                </span>
                <span v-if="day.hiddenCount" class="event-more">
                  +{{ day.hiddenCount }}
                </span>
              </span>
            </button>
          </div>
        </section>

        <section class="timeline-panel">
          <div class="panel-header">
            <h3>{{ timelineTitle }}</h3>
            <span>{{ visibleSchedules.length }}개</span>
          </div>

          <p v-if="!timelineSchedules.length" class="empty-message">
            표시할 일정이 없습니다.
          </p>

          <ol v-else class="timeline-list">
            <li
              v-for="schedule in timelineSchedules"
              :key="schedule.scheduleId"
              class="timeline-item"
              :class="{ active: schedule.scheduleId === selectedScheduleId }"
            >
              <button type="button" @click="selectSchedule(schedule.scheduleId)">
                <time>{{ formatTime(schedule.startAt) }}</time>
                <span
                  class="timeline-type"
                  :class="getScheduleTypeVariant(schedule.scheduleTypeCode)"
                >
                  {{
                    getScheduleTypeLabel(
                      schedule.scheduleTypeCode,
                      schedule.scheduleTypeName,
                    )
                  }}
                </span>
                <strong>{{ schedule.title }}</strong>
                <small>{{ formatDate(schedule.startAt) }}</small>
              </button>
            </li>
          </ol>
        </section>

        <section class="schedule-detail-panel">
          <p v-if="isDetailLoading" class="status-message">
            상세 정보를 불러오는 중...
          </p>

          <div v-else-if="!selectedSchedule" class="empty-detail">
            <h3>일정을 선택해주세요.</h3>
            <p>캘린더에서 날짜를 고르거나 타임라인에서 일정을 선택할 수 있습니다.</p>
          </div>

          <template v-else>
            <div class="detail-header">
              <div>
                <span
                  class="type-badge"
                  :class="getScheduleTypeVariant(selectedSchedule.scheduleTypeCode)"
                >
                  {{
                    getScheduleTypeLabel(
                      selectedSchedule.scheduleTypeCode,
                      selectedSchedule.scheduleTypeName,
                    )
                  }}
                </span>
                <h3>{{ selectedSchedule.title }}</h3>
                <p>{{ formatDateTime(selectedSchedule.startAt) }}</p>
              </div>

              <div class="detail-actions">
                <button type="button" @click="openEditModal">수정</button>
                <button
                  type="button"
                  class="danger-button"
                  :disabled="isDeleting"
                  @click="removeSchedule"
                >
                  삭제
                </button>
              </div>
            </div>

            <dl class="detail-grid">
              <div>
                <dt>시작</dt>
                <dd>{{ formatDateTime(selectedSchedule.startAt) }}</dd>
              </div>
              <div>
                <dt>종료</dt>
                <dd>{{ formatDateTime(selectedSchedule.endAt) }}</dd>
              </div>
              <div>
                <dt>알림</dt>
                <dd>{{ formatDateTime(selectedSchedule.reminderAt) }}</dd>
              </div>
              <div>
                <dt>장소</dt>
                <dd>{{ selectedSchedule.location || '-' }}</dd>
              </div>
              <div class="wide-detail">
                <dt>연결 지원내역</dt>
                <dd>
                  {{
                    selectedApplication
                      ? getApplicationLabel(selectedApplication)
                      : selectedSchedule.applicationId
                        ? `지원내역 #${selectedSchedule.applicationId}`
                        : '연결 없음'
                  }}
                </dd>
              </div>
              <div class="wide-detail">
                <dt>메모</dt>
                <dd>{{ selectedSchedule.memo || '등록된 메모가 없습니다.' }}</dd>
              </div>
            </dl>
          </template>
        </section>
      </div>
    </section>

    <div
      v-if="isModalOpen"
      class="modal-backdrop"
      role="presentation"
      @click.self="closeModal"
    >
      <form class="modal-panel" @submit.prevent="saveSchedule">
        <div class="modal-header">
          <div>
            <p class="eyebrow">Schedule Form</p>
            <h2>{{ isEditing ? '일정 수정' : '일정 등록' }}</h2>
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
            연결 지원내역
            <select v-model="scheduleForm.applicationId">
              <option value="">연결 없음</option>
              <option
                v-for="application in applications"
                :key="application.applicationId"
                :value="String(application.applicationId)"
              >
                {{ getApplicationLabel(application) }}
              </option>
            </select>
          </label>

          <label>
            일정 유형
            <select v-model="scheduleForm.scheduleTypeCode" required>
              <option
                v-for="option in scheduleTypeOptions"
                :key="option.value"
                :value="option.value"
              >
                {{ option.label }}
              </option>
            </select>
          </label>

          <label>
            제목
            <input v-model.trim="scheduleForm.title" required />
          </label>

          <label>
            시작
            <input v-model="scheduleForm.startAt" type="datetime-local" required />
          </label>

          <label>
            종료
            <input v-model="scheduleForm.endAt" type="datetime-local" />
          </label>

          <label>
            알림
            <input v-model="scheduleForm.reminderAt" type="datetime-local" />
          </label>

          <label>
            장소
            <input v-model.trim="scheduleForm.location" />
          </label>

          <label class="full-field">
            메모
            <textarea v-model.trim="scheduleForm.memo" rows="4" />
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

    <div
      v-if="notification.open"
      class="notification-backdrop"
      role="presentation"
      @click.self="closeNotification"
    >
      <section class="notification-panel" role="dialog" aria-modal="true">
        <div class="notification-icon" aria-hidden="true">✓</div>
        <div>
          <p class="eyebrow">{{ notification.title }}</p>
          <h2>{{ notification.message }}</h2>
        </div>
        <button type="button" @click="closeNotification">확인</button>
      </section>
    </div>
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
.home-page {
  color: #1f2937;
}

.intro-panel,
.signin-panel,
.schedule-dashboard,
.calendar-panel,
.timeline-panel,
.schedule-detail-panel,
.modal-panel {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
}

.intro-panel {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 24px;
  padding: 28px;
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
  margin-bottom: 12px;
  font-size: 34px;
  line-height: 1.3;
}

.intro-panel p,
.signin-panel p,
.status-message,
.empty-message,
.empty-detail p,
.detail-header p,
dt {
  color: #6b7280;
}

.intro-panel p {
  max-width: 620px;
  margin-bottom: 0;
  line-height: 1.6;
}

.actions,
.dashboard-header,
.panel-header,
.detail-header,
.detail-actions,
.modal-header,
.calendar-header,
.calendar-tools {
  display: flex;
  align-items: center;
}

.actions {
  flex: 0 0 auto;
  gap: 10px;
}

.actions a,
.signin-panel a {
  border-radius: 6px;
  background: #2563eb;
  color: #fff;
  padding: 11px 14px;
  font-weight: 800;
  text-decoration: none;
}

.actions a + a {
  background: #1f2937;
}

.signin-panel {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  padding: 24px;
}

.signin-panel h2 {
  margin-bottom: 6px;
  font-size: 22px;
}

.signin-panel p {
  margin-bottom: 0;
}

.schedule-dashboard {
  padding: 24px;
}

.dashboard-header,
.panel-header,
.detail-header,
.modal-header,
.calendar-header {
  justify-content: space-between;
  gap: 16px;
}

.dashboard-header {
  margin-bottom: 18px;
}

.dashboard-header h2,
.panel-header h3,
.modal-header h2 {
  margin-bottom: 0;
}

.schedule-layout {
  display: grid;
  grid-template-columns: minmax(0, 0.95fr) minmax(0, 1.05fr);
  gap: 20px;
  align-items: start;
}

.calendar-panel {
  grid-column: 1 / -1;
  order: 3;
}

.timeline-panel {
  order: 1;
}

.schedule-detail-panel {
  order: 2;
}

.calendar-panel,
.timeline-panel,
.schedule-detail-panel {
  padding: 18px;
}

.calendar-header {
  margin-bottom: 12px;
}

.calendar-header strong {
  font-size: 20px;
}

.calendar-tools {
  justify-content: flex-end;
  gap: 8px;
  margin-bottom: 14px;
}

.weekday-grid,
.calendar-grid {
  display: grid;
  grid-template-columns: repeat(7, minmax(0, 1fr));
}

.weekday-grid {
  margin-bottom: 8px;
  color: #6b7280;
  font-size: 13px;
  font-weight: 800;
  text-align: center;
}

.calendar-grid {
  gap: 6px;
}

.calendar-day {
  display: flex;
  min-height: 126px;
  flex-direction: column;
  align-items: stretch;
  border: 1px solid #e5e7eb;
  background: #fff;
  color: #1f2937;
  padding: 8px;
  text-align: left;
}

.calendar-day:hover {
  border-color: #2563eb;
  background: #f8fbff;
}

.calendar-day.muted {
  color: #9ca3af;
  background: #f9fafb;
}

.calendar-day.today {
  border-color: #16a34a;
}

.calendar-day.selected {
  border-color: #2563eb;
  background: #eff6ff;
}

.day-number {
  margin-bottom: 6px;
  font-weight: 800;
}

.calendar-events {
  display: flex;
  min-width: 0;
  flex-direction: column;
  gap: 4px;
}

.event-chip,
.event-more,
.timeline-type,
.type-badge {
  display: inline-flex;
  width: fit-content;
  max-width: 100%;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 800;
  line-height: 1;
  padding: 4px 6px;
}

.event-chip {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.event-more {
  background: #e5e7eb;
  color: #374151;
}

.interview {
  background: #dbeafe;
  color: #1d4ed8;
}

.coding {
  background: #fee2e2;
  color: #b91c1c;
}

.deadline {
  background: #fef3c7;
  color: #92400e;
}

.result {
  background: #dcfce7;
  color: #166534;
}

.personal {
  background: #f3e8ff;
  color: #7e22ce;
}

.default {
  background: #e0f2fe;
  color: #0369a1;
}

.panel-header {
  margin-bottom: 14px;
}

.timeline-list {
  position: relative;
  display: grid;
  gap: 12px;
  margin: 0;
  padding: 0 0 0 18px;
  list-style: none;
}

.timeline-list::before {
  content: '';
  position: absolute;
  top: 8px;
  bottom: 8px;
  left: 4px;
  width: 2px;
  border-radius: 999px;
  background: #e5e7eb;
}

.timeline-item {
  position: relative;
}

.timeline-item::before {
  content: '';
  position: absolute;
  top: 18px;
  left: -18px;
  width: 10px;
  height: 10px;
  border: 2px solid #2563eb;
  border-radius: 50%;
  background: #fff;
}

.timeline-item button {
  display: grid;
  width: 100%;
  grid-template-columns: auto 1fr;
  gap: 7px 10px;
  border: 1px solid #e5e7eb;
  background: #fff;
  color: #1f2937;
  padding: 12px;
  text-align: left;
}

.timeline-item.active button,
.timeline-item button:hover {
  border-color: #2563eb;
  background: #f8fbff;
}

.timeline-item time {
  color: #2563eb;
  font-weight: 800;
}

.timeline-type {
  align-self: center;
}

.timeline-item strong,
.timeline-item small {
  grid-column: 1 / -1;
}

.timeline-item small {
  color: #6b7280;
}

.detail-header {
  align-items: flex-start;
  margin-bottom: 18px;
}

.detail-header h3 {
  margin: 10px 0 6px;
  font-size: 24px;
}

.detail-actions {
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 8px;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  margin: 0;
}

.detail-grid div {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 12px;
}

.wide-detail {
  grid-column: 1 / -1;
}

dt {
  margin-bottom: 5px;
  font-size: 13px;
}

dd {
  margin: 0;
  overflow-wrap: anywhere;
  font-weight: 700;
  white-space: pre-line;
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

.icon-button {
  width: 36px;
  height: 36px;
  padding: 0;
}

.error-message {
  margin-bottom: 12px;
  font-weight: 700;
  white-space: pre-line;
}

.error-message {
  color: #dc2626;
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

.notification-backdrop {
  position: fixed;
  z-index: 30;
  inset: 0;
  display: grid;
  place-items: center;
  background: rgb(17 24 39 / 35%);
  padding: 24px;
}

.notification-panel {
  display: grid;
  width: min(420px, 100%);
  grid-template-columns: auto minmax(0, 1fr);
  gap: 16px;
  border: 1px solid #dbeafe;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 24px 70px rgb(15 23 42 / 24%);
  padding: 22px;
}

.notification-icon {
  display: grid;
  width: 44px;
  height: 44px;
  place-items: center;
  border-radius: 50%;
  background: #dcfce7;
  color: #166534;
  font-size: 22px;
  font-weight: 900;
}

.notification-panel h2 {
  margin-bottom: 0;
  font-size: 20px;
  line-height: 1.45;
}

.notification-panel button {
  grid-column: 1 / -1;
  justify-self: end;
}

.modal-panel {
  width: min(820px, 100%);
  max-height: min(92vh, 900px);
  overflow: auto;
  padding: 24px;
}

.modal-header {
  margin-bottom: 20px;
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

.modal-panel .actions {
  justify-content: flex-end;
  margin-top: 20px;
}

@media (max-width: 1180px) {
  .schedule-layout {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 920px) {
  .intro-panel,
  .signin-panel,
  .dashboard-header,
  .detail-header,
  .modal-panel .actions {
    align-items: stretch;
    flex-direction: column;
  }

  .detail-grid,
  .form-grid {
    grid-template-columns: 1fr;
  }

  .full-field,
  .wide-detail {
    grid-column: auto;
  }
}

@media (max-width: 620px) {
  .calendar-day {
    min-height: 68px;
    padding: 6px;
  }

  .event-chip {
    display: none;
  }

  .calendar-tools {
    align-items: stretch;
    flex-direction: column;
  }
}
</style>
