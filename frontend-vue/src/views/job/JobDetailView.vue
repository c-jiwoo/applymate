<script setup>
import { computed, onMounted, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { fetchCoverLetters } from '@/api/coverLetter'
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
const isCheckingCoverLetter = ref(false)
const errorMessage = ref('')
const router = useRouter()

const normalizeKeywords = (keywords) => {
  if (Array.isArray(keywords)) {
    return keywords.filter(Boolean)
  }

  if (typeof keywords !== 'string' || keywords.trim() === '') {
    return []
  }

  try {
    const parsed = JSON.parse(keywords)
    return Array.isArray(parsed) ? parsed.filter(Boolean) : [keywords]
  } catch {
    return keywords
      .split(',')
      .map((keyword) => keyword.trim())
      .filter(Boolean)
  }
}

const summaries = computed(() => [
  {
    title: '자격 요건 요약',
    content: job.value?.qualificationSummary,
    keywords: normalizeKeywords(job.value?.qualificationKeywords),
  },
  {
    title: '우대 사항 요약',
    content: job.value?.preferenceSummary,
    keywords: normalizeKeywords(job.value?.preferenceKeywords),
  },
  {
    title: '전형 절차 요약',
    content: job.value?.processSummary,
    keywords: [],
  },
])

const originalContent = computed(() => {
  if (job.value?.rawContent) {
    return job.value.rawContent
  }

  const sections = [
    ['지원 자격', job.value?.qualificationText],
    ['우대 사항', job.value?.preferenceText],
    ['전형 절차', job.value?.processText],
  ]

  return sections
    .filter(([, content]) => typeof content === 'string' && content.trim())
    .map(([title, content]) => `[${title}]\n${content}`)
    .join('\n\n')
})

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

const goToCoverLetter = async () => {
  if (!job.value || isCheckingCoverLetter.value) return

  errorMessage.value = ''
  isCheckingCoverLetter.value = true

  try {
    const coverLetters = await fetchCoverLetters()
    const existingCoverLetter = coverLetters.find(
      (coverLetter) => Number(coverLetter.jobId) === Number(job.value.jobId),
    )

    if (existingCoverLetter) {
      await router.push({
        name: 'cover-letter',
        query: {
          coverLetterId: existingCoverLetter.coverLetterId,
          message: '이미 작성된 자기소개서가 존재합니다.',
        },
      })
      return
    }

    await router.push({
      name: 'cover-letter',
      query: { jobId: job.value.jobId },
    })
  } catch (error) {
    errorMessage.value = getErrorMessage(
      error,
      '자기소개서 목록을 확인하지 못했습니다.',
    )
  } finally {
    isCheckingCoverLetter.value = false
  }
}

onMounted(loadJobDetail)
</script>

<template>
  <section class="job-detail-page">
    <p v-if="isLoading" class="status-message">채용공고를 불러오는 중...</p>
    <p v-else-if="errorMessage" class="error-message">{{ errorMessage }}</p>

    <article v-else-if="job" class="job-detail">
      <RouterLink to="/jobs" class="back-button">목록으로</RouterLink>

      <div class="detail-header">
        <div>
          <span class="status-badge">
            {{ getRecruitmentStatusLabel(job.recruitmentStatus) }}
          </span>
          <h2>{{ job.title }}</h2>
          <p class="sub-info">
            {{ job.companyName || '-' }} · {{ job.position || '직무 미입력' }} ·
            {{ job.location || '지역 미입력' }}
          </p>
        </div>

        <div class="header-actions">
          <button
            type="button"
            class="primary-link"
            :disabled="isCheckingCoverLetter"
            @click="goToCoverLetter"
          >
            {{ isCheckingCoverLetter ? '확인 중...' : '자기소개서 작성' }}
          </button>

          <a
            v-if="job.originalUrl"
            class="primary-link"
            :href="job.originalUrl"
            target="_blank"
            rel="noreferrer"
          >
            채용공고 보기
          </a>
        </div>
      </div>

      <dl class="summary-grid">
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

      <section class="content-section ai-result-section">
        <div class="section-header">
          <div>
            <span class="ai-label">AI 분석 결과</span>
            <h3>AI 분석 요약</h3>
          </div>
        </div>
        <div class="analysis-grid">
          <article
            v-for="summary in summaries"
            :key="summary.title"
            class="summary-card ai-result-card"
          >
            <h4>{{ summary.title }}</h4>
            <div v-if="summary.keywords.length" class="keyword-chips">
              <span v-for="keyword in summary.keywords" :key="keyword">
                {{ keyword }}
              </span>
            </div>
            <p>{{ summary.content || '분석 결과가 없습니다.' }}</p>
          </article>
        </div>
      </section>

      <section class="content-section">
        <div class="section-header">
          <div>
            <h3>채용공고 원문</h3>
          </div>
        </div>
        <div v-if="originalContent" class="original-block">
          <p>{{ originalContent }}</p>
        </div>
        <p v-else class="empty-message">등록된 원문이 없습니다.</p>
      </section>
    </article>
  </section>
</template>

<style scoped>
.job-detail-page {
  color: var(--color-text);
}

.back-button {
  display: inline-flex;
  width: fit-content;
  border-radius: 6px;
  background: var(--color-text);
  color: #fff;
  padding: 10px 14px;
  font-weight: 700;
  text-decoration: none;
}

.job-detail {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.detail-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 0;
}

h2,
h3,
h4,
p {
  margin-top: 0;
}

.status-badge {
  display: inline-flex;
  width: fit-content;
  border-radius: 999px;
  background: var(--color-success-soft);
  color: var(--color-success);
  font-size: 12px;
  font-weight: 800;
  padding: 4px 8px;
}

.detail-header h2 {
  margin: 10px 0 6px;
  font-size: 26px;
  line-height: 1.35;
}

.sub-info,
.status-message {
  margin-bottom: 0;
  color: var(--color-muted);
}

.header-actions,
.section-header {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
}

.header-actions {
  flex: 0 0 auto;
  justify-content: flex-end;
  gap: 8px;
}

.section-header {
  justify-content: space-between;
  margin-bottom: 14px;
}

.section-header h3 {
  margin-bottom: 0;
  font-size: 20px;
}

.ai-result-section {
  border: 1px solid var(--color-ai-border);
  border-radius: 8px;
  background: var(--color-ai-soft);
  box-shadow: 0 12px 30px rgb(79 70 229 / 8%);
  padding: 16px;
}

.ai-label {
  display: inline-flex;
  width: fit-content;
  border-radius: 999px;
  background: var(--color-ai-border);
  color: var(--color-ai);
  font-size: 12px;
  font-weight: 800;
  margin-bottom: 8px;
  padding: 4px 8px;
}

.primary-link {
  border: 0;
  border-radius: 6px;
  background: var(--color-primary);
  color: #fff;
  padding: 11px 16px;
  font: inherit;
  font-weight: 800;
  cursor: pointer;
  text-decoration: none;
}

.primary-link:disabled {
  cursor: not-allowed;
  opacity: 0.65;
}

.summary-grid,
.analysis-grid {
  display: grid;
  gap: 12px;
}

.summary-grid {
  grid-template-columns: repeat(4, minmax(0, 1fr));
  margin: 0 0 6px;
}

.summary-grid div,
.summary-card {
  border: 1px solid var(--color-border);
  border-radius: 8px;
  background: var(--color-surface);
  padding: 12px;
}

.ai-result-card {
  border-color: var(--color-ai-border);
  background: var(--color-surface);
}

.ai-result-card h4 {
  color: var(--color-ai);
}

.summary-grid dt {
  margin-bottom: 5px;
  color: var(--color-muted);
  font-size: 13px;
}

.summary-grid dd {
  margin: 0;
  font-weight: 700;
}

.analysis-grid {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.summary-card h4 {
  margin-bottom: 8px;
  font-size: 17px;
}

.summary-card p {
  margin-bottom: 0;
  color: var(--color-text-soft);
  line-height: 1.6;
  white-space: pre-wrap;
}

.keyword-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 10px;
}

.keyword-chips span {
  border-radius: 999px;
  background: var(--color-ai-border);
  color: var(--color-ai);
  font-size: 12px;
  font-weight: 800;
  line-height: 1.4;
  padding: 4px 8px;
}

.original-block {
  border: 1px solid var(--color-border);
  border-radius: 8px;
  background: var(--color-surface);
  padding: 14px;
}

.original-block p,
.empty-message {
  margin-bottom: 0;
  color: var(--color-text-soft);
  line-height: 1.7;
  white-space: pre-wrap;
}

.error-message {
  color: var(--color-danger);
  font-weight: 700;
}

@media (max-width: 860px) {
  .detail-header {
    align-items: stretch;
    flex-direction: column;
  }

  .header-actions {
    justify-content: flex-start;
  }

  .summary-grid,
  .analysis-grid {
    grid-template-columns: 1fr;
  }
}
</style>
