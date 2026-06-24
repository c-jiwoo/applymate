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

const qualificationMatch = computed(() => job.value?.qualificationMatch)

const matchTitle = computed(() => {
  const match = qualificationMatch.value
  if (!match?.available) return '지원 자격 매칭'
  if (match.recommended) return '지원해볼 만한 공고예요'
  if (match.recommendationLevel === 'MODERATE') return '일부 조건이 맞아요'
  return '자격 요건을 더 확인해보세요'
})

const matchMessage = computed(() => {
  const match = qualificationMatch.value
  if (!match) return ''
  if (!match.available) {
    if (match.recommendationLevel === 'LOGIN_REQUIRED') {
      return '로그인하면 내 이력과 공고 자격 요건을 비교할 수 있어요.'
    }
    if (match.recommendationLevel === 'NO_RESUME') {
      return '이력서에 학력, 자격증, 어학, 경력, 기술을 등록하면 추천 정확도가 올라가요.'
    }
    return '아직 비교할 수 있는 자격 요건 분석 정보가 부족해요.'
  }
  if (match.recommended) {
    return '내 이력과 맞는 신호가 많아서 지원을 추천해요.'
  }
  if (match.recommendationLevel === 'MODERATE') {
    return '맞는 항목이 있지만 부족한 키워드도 있어요. 상세 요건을 확인해보세요.'
  }
  return '현재 이력 기준으로는 맞는 항목이 적어요. 부족한 항목을 보완해보세요.'
})

const limitedMatchedItems = computed(() =>
  qualificationMatch.value?.matchedItems?.slice(0, 6) ?? [],
)

const limitedMissingItems = computed(() =>
  qualificationMatch.value?.missingItems?.slice(0, 6) ?? [],
)

const limitedPreferenceMatchedItems = computed(() =>
  qualificationMatch.value?.preferenceMatchedItems?.slice(0, 6) ?? [],
)

const limitedPreferenceUnverifiedItems = computed(() =>
  qualificationMatch.value?.preferenceUnverifiedItems?.slice(0, 6) ?? [],
)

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
            원문 보기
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

      <section v-if="qualificationMatch" class="match-section">
        <div class="match-main">
          <div>
            <span
              class="match-badge"
              :class="{ recommended: qualificationMatch.recommended }"
            >
              {{ qualificationMatch.available ? `${qualificationMatch.matchRate}%` : '확인 필요' }}
            </span>
            <h3>{{ matchTitle }}</h3>
            <p>{{ matchMessage }}</p>
          </div>
          <div v-if="qualificationMatch.available" class="match-count">
            {{ qualificationMatch.matchedCount }} / {{ qualificationMatch.totalCount }}
          </div>
        </div>

        <div v-if="qualificationMatch.available" class="match-columns">
          <div>
            <h4>충족한 항목</h4>
            <ul v-if="limitedMatchedItems.length" class="match-list">
              <li v-for="item in limitedMatchedItems" :key="`matched-${item.keyword}`">
                <strong>{{ item.keyword }}</strong>
                <span>{{ item.evidence }}</span>
              </li>
            </ul>
            <p v-else class="empty-match">아직 맞는 항목을 찾지 못했어요.</p>
          </div>

          <div>
            <h4>보완하면 좋은 정량 스펙</h4>
            <ul v-if="limitedMissingItems.length" class="match-list missing">
              <li v-for="item in limitedMissingItems" :key="`missing-${item.keyword}`">
                <strong>{{ item.keyword }}</strong>
              </li>
            </ul>
            <p v-else class="empty-match">큰 보완 항목이 보이지 않아요.</p>
          </div>

          <div>
            <h4>충족한 우대사항</h4>
            <ul v-if="limitedPreferenceMatchedItems.length" class="match-list">
              <li
                v-for="item in limitedPreferenceMatchedItems"
                :key="`preference-matched-${item.keyword}`"
              >
                <strong>{{ item.keyword }}</strong>
                <span>{{ item.evidence }}</span>
              </li>
            </ul>
            <p v-else class="empty-match">이력에서 확인된 우대사항은 아직 없어요.</p>
          </div>

          <div>
            <h4>해당 여부 확인 필요</h4>
            <ul v-if="limitedPreferenceUnverifiedItems.length" class="match-list missing">
              <li
                v-for="item in limitedPreferenceUnverifiedItems"
                :key="`preference-unverified-${item.keyword}`"
              >
                <strong>{{ item.keyword }}</strong>
              </li>
            </ul>
            <p v-else class="empty-match">추가 확인이 필요한 우대사항이 없어요.</p>
          </div>
        </div>
      </section>

      <section class="content-section">
        <div class="section-header">
          <div>
            <h3>키워드</h3>
          </div>
        </div>
        <div class="keyword-grid">
          <div>
            <h4>자격 요건</h4>
            <p>{{ job.qualificationKeywords || '분석된 키워드가 없습니다.' }}</p>
          </div>
          <div>
            <h4>우대 사항</h4>
            <p>{{ job.preferenceKeywords || '분석된 키워드가 없습니다.' }}</p>
          </div>
        </div>
      </section>

      <section class="content-section">
        <div class="section-header">
          <div>
            <h3>AI 분석 요약</h3>
          </div>
        </div>
        <div class="analysis-grid">
          <article
            v-for="summary in summaries"
            :key="summary.title"
            class="summary-card"
          >
            <h4>{{ summary.title }}</h4>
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

.back-button {
  display: inline-flex;
  width: fit-content;
  border-radius: 6px;
  background: #1f2937;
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
  background: #dcfce7;
  color: #166534;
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
  color: #6b7280;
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

.primary-link {
  border: 0;
  border-radius: 6px;
  background: #2563eb;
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
.keyword-grid,
.analysis-grid {
  display: grid;
  gap: 12px;
}

.summary-grid {
  grid-template-columns: repeat(4, minmax(0, 1fr));
  margin: 0 0 6px;
}

.summary-grid div,
.keyword-grid div,
.summary-card {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
  padding: 12px;
}

.summary-grid dt {
  margin-bottom: 5px;
  color: #6b7280;
  font-size: 13px;
}

.summary-grid dd {
  margin: 0;
  font-weight: 700;
}

.match-section {
  border: 1px solid #dbeafe;
  border-radius: 8px;
  background: #f8fbff;
  padding: 16px;
}

.match-main {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 18px;
}

.match-main h3 {
  margin: 8px 0 6px;
  font-size: 20px;
}

.match-main p {
  margin-bottom: 0;
  color: #4b5563;
  line-height: 1.6;
}

.match-badge {
  display: inline-flex;
  width: fit-content;
  border-radius: 999px;
  background: #fee2e2;
  color: #991b1b;
  font-size: 12px;
  font-weight: 800;
  padding: 4px 9px;
}

.match-badge.recommended {
  background: #dcfce7;
  color: #166534;
}

.match-count {
  flex: 0 0 auto;
  color: #1d4ed8;
  font-size: 26px;
  font-weight: 900;
}

.match-columns {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  margin-top: 14px;
}

.match-columns > div {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
  padding: 12px;
}

.match-columns h4 {
  margin-bottom: 10px;
  font-size: 16px;
}

.match-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin: 0;
  padding: 0;
  list-style: none;
}

.match-list li {
  display: flex;
  flex-direction: column;
  gap: 3px;
  color: #1f2937;
  line-height: 1.45;
}

.match-list strong {
  font-size: 14px;
}

.match-list span,
.empty-match {
  color: #6b7280;
  font-size: 13px;
}

.match-list.missing li {
  border-radius: 6px;
  background: #fff7ed;
  padding: 7px 8px;
}

.empty-match {
  margin-bottom: 0;
}

.keyword-grid {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.analysis-grid {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.keyword-grid h4,
.summary-card h4 {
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

.error-message {
  color: #dc2626;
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
  .match-columns,
  .keyword-grid,
  .analysis-grid {
    grid-template-columns: 1fr;
  }

  .match-main {
    flex-direction: column;
  }
}
</style>
