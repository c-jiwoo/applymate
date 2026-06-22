export const recruitmentStatusOptions = [
  { value: '', label: '전체' },
  { value: 'OPEN', label: '모집 중' },
  { value: 'CLOSED', label: '마감' },
  { value: 'UNKNOWN', label: '마감일 미정' },
]

export const getRecruitmentStatusLabel = (status) =>
  recruitmentStatusOptions.find((option) => option.value === status)?.label ||
  status ||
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
