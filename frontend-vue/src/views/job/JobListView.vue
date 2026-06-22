<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { fetchJobs } from '@/api/job'
import {
  formatDateTime,
  getRecruitmentStatusLabel,
  recruitmentStatusOptions,
} from '@/constants/job'

const jobs = ref([])
const isLoading = ref(true)
const errorMessage = ref('')

const filters = reactive({
  recruitmentStatus: 'OPEN',
  keyword: '',
  position: '',
  location: '',
  careerLevel: '',
  employmentType: '',
  qualification: '',
  preference: '',
})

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

const getErrorMessage = (error, fallbackMessage) =>
  error.response?.data?.message || fallbackMessage

const buildFilters = () => ({
  recruitmentStatus: filters.recruitmentStatus,
  keyword: filters.keyword.trim(),
  position: filters.position.trim(),
  location: filters.location.trim(),
  careerLevel: filters.careerLevel.trim(),
  employmentType: filters.employmentType.trim(),
  qualification: filters.qualification.trim(),
  preference: filters.preference.trim(),
})

const loadJobs = async () => {
  errorMessage.value = ''
  isLoading.value = true

  try {
    jobs.value = await fetchJobs(buildFilters())
  } catch (error) {
    errorMessage.value = getErrorMessage(
      error,
      '채용공고 목록을 불러오지 못했습니다.',
    )
  } finally {
    isLoading.value = false
  }
}

const setStatus = (status) => {
  filters.recruitmentStatus = status
  loadJobs()
}

const resetFilters = () => {
  filters.recruitmentStatus = 'OPEN'
  filters.keyword = ''
  filters.position = ''
  filters.location = ''
  filters.careerLevel = ''
  filters.employmentType = ''
  filters.qualification = ''
  filters.preference = ''
  loadJobs()
}

onMounted(loadJobs)
</script>

<template>
  <section class="job-page">
    <div class="page-header">
      <div>
        <p class="eyebrow">Jobs</p>
        <h1>채용공고</h1>
      </div>

      <div class="status-filter" aria-label="채용 상태 필터">
        <button
          v-for="option in recruitmentStatusOptions"
          :key="option.value"
          type="button"
          :class="{ active: filters.recruitmentStatus === option.value }"
          @click="setStatus(option.value)"
        >
          {{ option.label }}
        </button>
      </div>
    </div>

    <form class="filter-panel" @submit.prevent="loadJobs">
      <label class="wide-field">
        통합 검색
        <input
          v-model.trim="filters.keyword"
          type="search"
          placeholder="회사명, 공고명, 키워드 검색"
        />
      </label>

      <label>
        직무
        <input
          v-model.trim="filters.position"
          type="text"
          placeholder="백엔드, 프론트엔드"
        />
      </label>

      <label>
        근무지
        <input
          v-model.trim="filters.location"
          type="text"
          placeholder="서울, 판교"
        />
      </label>

      <label>
        경력
        <input
          v-model.trim="filters.careerLevel"
          type="text"
          placeholder="신입, 경력"
        />
      </label>

      <label>
        고용형태
        <input
          v-model.trim="filters.employmentType"
          type="text"
          placeholder="정규직, 인턴"
        />
      </label>

      <label>
        자격 요건
        <input
          v-model.trim="filters.qualification"
          type="text"
          placeholder="Java, Spring"
        />
      </label>

      <label>
        우대 사항
        <input
          v-model.trim="filters.preference"
          type="text"
          placeholder="AWS, 협업 경험"
        />
      </label>

      <div class="filter-actions">
        <button type="button" class="secondary-button" @click="resetFilters">
          초기화
        </button>
        <button type="submit">검색</button>
      </div>
    </form>

    <p v-if="isLoading" class="status-message">채용공고를 불러오는 중...</p>
    <p v-else-if="errorMessage" class="error-message">{{ errorMessage }}</p>

    <div v-else>
      <p class="result-count">총 {{ jobs.length }}개의 공고</p>

      <p v-if="!jobs.length" class="empty-message">
        조건에 맞는 채용공고가 없습니다.
      </p>

      <div v-else class="job-grid">
        <RouterLink
          v-for="job in sortedJobs"
          :key="job.jobId"
          :to="`/jobs/${job.jobId}`"
          class="job-card"
        >
          <div class="card-header">
            <strong>{{ job.companyName }}</strong>
            <span class="status-badge">
              {{ getRecruitmentStatusLabel(job.recruitmentStatus) }}
            </span>
          </div>

          <h2>{{ job.title }}</h2>

          <dl class="job-meta">
            <div>
              <dt>직무</dt>
              <dd>{{ job.position || '-' }}</dd>
            </div>
            <div>
              <dt>근무지</dt>
              <dd>{{ job.location || '-' }}</dd>
            </div>
            <div>
              <dt>경력</dt>
              <dd>{{ job.careerLevel || '-' }}</dd>
            </div>
            <div>
              <dt>고용형태</dt>
              <dd>{{ job.employmentType || '-' }}</dd>
            </div>
          </dl>

          <div class="deadline">
            <span>마감</span>
            <strong>{{ formatDateTime(job.endDate) }}</strong>
          </div>

          <div class="keyword-area">
            <p v-if="job.qualificationKeywords">
              <span>자격</span>
              {{ job.qualificationKeywords }}
            </p>
            <p v-if="job.preferenceKeywords">
              <span>우대</span>
              {{ job.preferenceKeywords }}
            </p>
          </div>
        </RouterLink>
      </div>
    </div>
  </section>
</template>

<style scoped>
.job-page {
  color: #1f2937;
}

.page-header {
  display: flex;
  align-items: flex-end;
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

.status-filter {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.filter-panel {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
  margin-bottom: 24px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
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

input {
  width: 100%;
  box-sizing: border-box;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  color: #111827;
  font: inherit;
  padding: 10px 12px;
}

input:focus {
  outline: 2px solid #bfdbfe;
  border-color: #2563eb;
}

button {
  border: 1px solid #d1d5db;
  border-radius: 999px;
  background: #fff;
  color: #374151;
  padding: 9px 13px;
  font-weight: 700;
  cursor: pointer;
}

button.active,
.filter-actions button[type='submit'] {
  border-color: #2563eb;
  background: #2563eb;
  color: #fff;
}

.secondary-button {
  border-color: #1f2937;
  background: #1f2937;
  color: #fff;
}

.filter-actions {
  display: flex;
  align-items: flex-end;
  justify-content: flex-end;
  gap: 8px;
}

.result-count,
.status-message,
.empty-message {
  color: #6b7280;
}

.job-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 16px;
}

.job-card {
  display: flex;
  min-height: 320px;
  flex-direction: column;
  gap: 16px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
  color: inherit;
  padding: 20px;
  text-decoration: none;
}

.job-card:hover {
  border-color: #2563eb;
  background: #f8fbff;
}

.card-header,
.deadline {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.card-header strong {
  color: #2563eb;
}

.status-badge {
  flex: 0 0 auto;
  border-radius: 999px;
  background: #dcfce7;
  color: #166534;
  font-size: 13px;
  font-weight: 800;
  padding: 4px 8px;
}

.job-card h2 {
  margin-bottom: 0;
  font-size: 19px;
  line-height: 1.4;
}

.job-meta {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
  margin: 0;
}

.job-meta div {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 10px;
}

.job-meta dt {
  margin-bottom: 4px;
  color: #6b7280;
  font-size: 13px;
}

.job-meta dd {
  margin: 0;
  font-weight: 700;
}

.deadline {
  margin-top: auto;
  border-radius: 8px;
  background: #f3f4f6;
  padding: 12px;
}

.deadline span {
  color: #6b7280;
}

.keyword-area {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.keyword-area p {
  margin-bottom: 0;
  color: #4b5563;
  line-height: 1.5;
}

.keyword-area span {
  display: inline-block;
  margin-right: 6px;
  border-radius: 999px;
  background: #e0f2fe;
  color: #0369a1;
  font-size: 12px;
  font-weight: 800;
  padding: 2px 6px;
}

.error-message {
  color: #dc2626;
  font-weight: 700;
}

@media (max-width: 960px) {
  .filter-panel {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 760px) {
  .page-header {
    align-items: stretch;
    flex-direction: column;
  }

  .filter-panel,
  .job-grid,
  .job-meta {
    grid-template-columns: 1fr;
  }

  .wide-field {
    grid-column: auto;
  }

  .filter-actions {
    align-items: stretch;
    flex-direction: column;
  }
}
</style>
