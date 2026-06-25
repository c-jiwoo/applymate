export const scheduleTypeOptions = [
  { value: 'DEADLINE', label: '마감' },
  { value: 'INTERVIEW', label: '면접' },
  { value: 'TEST', label: '시험' },
  { value: 'APTITUDE_TEST', label: '인적성' },
  { value: 'WRITTEN_TEST', label: '필기' },
  { value: 'CODING_TEST', label: '코딩테스트' },
  { value: 'RESULT', label: '결과 발표' },
  { value: 'PERSONAL', label: '개인 일정' },
  { value: 'ETC', label: '기타' },
]

export const getScheduleTypeLabel = (typeCode, typeName) =>
  typeName ||
  scheduleTypeOptions.find((option) => option.value === typeCode)?.label ||
  typeCode ||
  '-'

export const getScheduleTypeVariant = (typeCode) => {
  if (typeCode === 'INTERVIEW') return 'interview'
  if (typeCode === 'CODING_TEST') return 'coding'
  if (typeCode === 'DEADLINE') return 'deadline'
  if (typeCode === 'RESULT') return 'result'
  if (typeCode === 'PERSONAL') return 'personal'
  return 'default'
}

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

export const formatDate = (dateTime) => {
  if (!dateTime) return '-'

  const date = new Date(dateTime)

  if (Number.isNaN(date.getTime())) {
    return dateTime.slice(0, 10)
  }

  return new Intl.DateTimeFormat('ko-KR', {
    month: '2-digit',
    day: '2-digit',
    weekday: 'short',
  }).format(date)
}

export const formatTime = (dateTime) => {
  if (!dateTime) return '-'

  const date = new Date(dateTime)

  if (Number.isNaN(date.getTime())) {
    return dateTime.slice(11, 16) || '-'
  }

  return new Intl.DateTimeFormat('ko-KR', {
    hour: '2-digit',
    minute: '2-digit',
  }).format(date)
}

export default {
  scheduleTypeOptions,
  getScheduleTypeLabel,
  getScheduleTypeVariant,
  formatDateTime,
  formatDate,
  formatTime,
}
