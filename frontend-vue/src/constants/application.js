export const applicationStatusOptions = [
  { value: 'INTERESTED', label: '관심' },
  { value: 'PREPARING', label: '준비 중' },
  { value: 'SUBMITTED', label: '제출 완료' },
  { value: 'DOCUMENT_PASSED', label: '서류 합격' },
  { value: 'INTERVIEW', label: '면접' },
  { value: 'FINAL_PASSED', label: '최종 합격' },
  { value: 'REJECTED', label: '불합격' },
]

export const applicationFileTypeOptions = [
  { value: 'APPLICATION', label: '지원서' },
  { value: 'RESUME', label: '이력서' },
  { value: 'COVER_LETTER', label: '자기소개서' },
  { value: 'PORTFOLIO', label: '포트폴리오' },
  { value: 'CERTIFICATION_PROOF', label: '자격 증빙' },
  { value: 'ETC', label: '기타' },
]

export const getApplicationStatusLabel = (status) =>
  applicationStatusOptions.find((option) => option.value === status)?.label ||
  status ||
  '-'

export const getApplicationFileTypeLabel = (fileType) =>
  applicationFileTypeOptions.find((option) => option.value === fileType)
    ?.label ||
  fileType ||
  '-'

export const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'

  const date = new Date(dateTime)

  if (Number.isNaN(date.getTime())) {
    return dateTime.replace('T', ' ')
  }

  return new Intl.DateTimeFormat('ko-KR', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  }).format(date)
}
