<script setup>
import { computed, onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { fetchJobDetail } from '@/api/job'
import { formatDateTime, getRecruitmentStatusLabel } from '@/constants/job'

const props = defineProps({
  jobId: {
    type: String,
    required: true,
  },
})

const job = ref(null)
const isLoading = ref(true)
const errorMessage = ref('')

const summaries = computed(() => [
  {
    title: '자격 요건 요약',
    content: job.value?.qualificationSummary,
  },
  {
    title: '우대 사항 요약',
    content: job.value?.preferenceSummary,
  },
  {
    title: '전형 절차 요약',
    content: job.value?.processSummary,
  },
])

const getErrorMessage = (error, fallbackMessage) =>
  error.response?.data?.message || fallbackMessage

const loadJobDetail = async () => {
  errorMessage.value = ''
  isLoading.value = true

  try {
    job.value = await fetchJobDetail(props.jobId)
  } catch (error) {
    errorMessage.value = getErrorMessage(
      error,
      '채용공고 상세 정보를 불러오지 못했습니다.',
    )
  } finally {
    isLoading.value = false
  }
}

onMounted(loadJobDetail)
</script>

<template>
  <section class="job-detail-page">
    <RouterLink to="/jobs" class="back-link">목록으로</RouterLink>

    <p v-if="isLoading" class="status-message">채용공고를 불러오는 중...</p>
    <p v-else-if="errorMessage" class="error-message">{{ errorMessage }}</p>

    <article v-else-if="job" class="job-detail">
      <header class="detail-header">
        <div>
          <p class="company-name">{{ job.companyName }}</p>
          <h1>{{ job.title }}</h1>
          <p class="sub-info">
            {{ job.position || '-' }} ·
            {{ job.location || '-' }} ·
            {{ getRecruitmentStatusLabel(job.recruitmentStatus) }}
          </p>
        </div>

        <RouterLink
          class="primary-link"
          :to="{ name: 'cover-letter', query: { jobId: job.jobId } }"
        >
          자기소개서 작성
        </RouterLink>

        <a
          v-if="job.originalUrl"
          class="primary-link"
          :href="job.originalUrl"
          target="_blank"
          rel="noreferrer"
        >
          원문 보기
        </a>
      </header>

      <dl class="info-grid">
        <div>
          <dt>고용형태</dt>
          <dd>{{ job.employmentType || '-' }}</dd>
        </div>
        <div>
          <dt>경력</dt>
          <dd>{{ job.careerLevel || '-' }}</dd>
        </div>
        <div>
          <dt>시작일</dt>
          <dd>{{ formatDateTime(job.startDate) }}</dd>
        </div>
        <div>
          <dt>마감일</dt>
          <dd>{{ formatDateTime(job.endDate) }}</dd>
        </div>
      </dl>

      <section class="keyword-section">
        <h2>키워드</h2>
        <div class="keyword-grid">
          <div>
            <h3>자격 요건</h3>
            <p>{{ job.qualificationKeywords || '분석된 키워드가 없습니다.' }}</p>
          </div>
          <div>
            <h3>우대 사항</h3>
            <p>{{ job.preferenceKeywords || '분석된 키워드가 없습니다.' }}</p>
          </div>
        </div>
      </section>

      <section class="summary-section">
        <h2>AI 분석 요약</h2>
        <div class="summary-grid">
          <article
            v-for="summary in summaries"
            :key="summary.title"
            class="summary-card"
          >
            <h3>{{ summary.title }}</h3>
            <p>{{ summary.content || '분석 결과가 없습니다.' }}</p>
          </article>
        </div>
      </section>
    </article>
  </section>
</template>

<style scoped>
.job-detail-page {
  color: #1f2937;
}

.back-link {
  display: inline-flex;
  margin-bottom: 24px;
  color: #2563eb;
  font-weight: 800;
  text-decoration: none;
}

.job-detail {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.detail-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 24px;
  border-bottom: 1px solid #e5e7eb;
  padding-bottom: 24px;
}

.company-name {
  margin: 0 0 8px;
  color: #2563eb;
  font-weight: 800;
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

.sub-info,
.status-message {
  color: #6b7280;
}

.primary-link {
  flex: 0 0 auto;
  border-radius: 6px;
  background: #2563eb;
  color: #fff;
  padding: 11px 16px;
  font-weight: 800;
  text-decoration: none;
}

.info-grid,
.keyword-grid,
.summary-grid {
  display: grid;
  gap: 14px;
}

.info-grid {
  grid-template-columns: repeat(4, minmax(0, 1fr));
  margin: 0;
}

.info-grid div,
.keyword-grid div,
.summary-card {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
  padding: 18px;
}

.info-grid dt {
  margin-bottom: 6px;
  color: #6b7280;
  font-size: 13px;
}

.info-grid dd {
  margin: 0;
  font-weight: 800;
}

.keyword-section h2,
.summary-section h2 {
  margin-bottom: 14px;
  font-size: 22px;
}

.keyword-grid {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.keyword-grid h3,
.summary-card h3 {
  margin-bottom: 8px;
  font-size: 17px;
}

.keyword-grid p,
.summary-card p {
  margin-bottom: 0;
  color: #4b5563;
  line-height: 1.6;
  white-space: pre-wrap;
}

.summary-grid {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.error-message {
  color: #dc2626;
  font-weight: 700;
}

@media (max-width: 860px) {
  .detail-header {
    flex-direction: column;
  }

  .info-grid,
  .keyword-grid,
  .summary-grid {
    grid-template-columns: 1fr;
  }
}
</style>
