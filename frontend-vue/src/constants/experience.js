export const experienceTypes = [
  { value: 'PROJECT', label: '프로젝트' },
  { value: 'INTERNSHIP', label: '인턴십' },
  { value: 'ACTIVITY', label: '대외활동' },
  { value: 'CLUB', label: '동아리' },
  { value: 'EDUCATION', label: '교육' },
  { value: 'COMPETITION', label: '공모전/수상' },
  { value: 'ETC', label: '기타' },
]

export const getTypeLabel = (type) =>
  experienceTypes.find((option) => option.value === type)?.label || type

export const formatDate = (date) => date || '-'

export const formatPeriod = (experience) => {
  const startDate = formatDate(experience.startDate)
  const endDate = experience.ongoing ? '진행 중' : formatDate(experience.endDate)

  return `${startDate} ~ ${endDate}`
}

export const getExperienceTagIds = (experience) =>
  (experience?.tags || []).map((tag) => tag.tagId)
