export const fileTypes = [
  { value: 'RESUME', label: '이력서' },
  { value: 'PORTFOLIO', label: '포트폴리오' },
  { value: 'EDUCATION_PROOF', label: '학력 증빙자료' },
  { value: 'TRAINING_PROOF', label: '교육 이수 증빙자료' },
  { value: 'CERTIFICATION_PROOF', label: '자격증 증빙자료' },
  { value: 'LANGUAGE_SCORE_PROOF', label: '어학 성적 증빙자료' },
  { value: 'AWARD_PROOF', label: '수상 증빙자료' },
  { value: 'CAREER_PROOF', label: '경력 증빙자료' },
  { value: 'ACTIVITY_PROOF', label: '활동 증빙자료' },
  { value: 'EXPERIENCE_PROOF', label: '경험 증빙자료' },
  { value: 'COVER_LETTER', label: '자기소개서' },
  { value: 'APPLICATION', label: '지원서' },
  { value: 'ETC', label: '기타' },
]

export const fileTypeLabelMap = fileTypes.reduce((labels, fileType) => {
  labels[fileType.value] = fileType.label
  return labels
}, {})
