export const coverLetterStatusOptions = [
  { value: 'DRAFT', label: '작성 중' },
  { value: 'COMPLETED', label: '작성 완료' },
  { value: 'SUBMITTED', label: '제출 완료' },
]

export const questionTypeOptions = [
  { value: 'MOTIVATION', label: '지원동기' },
  { value: 'CAREER_PLAN', label: '입사 후 포부' },
  { value: 'EXPERIENCE', label: '경험' },
  { value: 'STRENGTH', label: '강점' },
  { value: 'WEAKNESS', label: '약점' },
  { value: 'COLLABORATION', label: '협업' },
  { value: 'PROBLEM_SOLVING', label: '문제 해결' },
  { value: 'CHALLENGE', label: '도전' },
  { value: 'GROWTH', label: '성장' },
  { value: 'PERSONALITY', label: '성격' },
  { value: 'JOB_FIT', label: '직무 적합성' },
  { value: 'COMPANY_FIT', label: '회사 적합성' },
  { value: 'OTHER', label: '기타' },
]

export const lengthUnitOptions = [
  { value: 'CHAR', label: '글자' },
  { value: 'BYTE', label: '바이트' },
  { value: 'WORD', label: '단어' },
]

export const getCoverLetterStatusLabel = (status) =>
  coverLetterStatusOptions.find((option) => option.value === status)?.label ||
  status ||
  '-'

export const getQuestionTypeLabel = (questionType) =>
  questionTypeOptions.find((option) => option.value === questionType)?.label ||
  questionType ||
  '미분류'

export const formatDateTime = (dateTime) => {
  if (!dateTime) return '미정'

  return new Intl.DateTimeFormat('ko-KR', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  }).format(new Date(dateTime))
}
