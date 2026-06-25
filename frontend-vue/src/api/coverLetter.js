import api from '@/api/axios'

export const fetchCoverLetters = async () => {
  const response = await api.get('/cover-letters')
  return response.data
}

export const fetchCoverLetterDetail = async (coverLetterId) => {
  const response = await api.get(`/cover-letters/${coverLetterId}`)
  return response.data
}

export const createCoverLetter = async (coverLetterData) => {
  const response = await api.post('/cover-letters', coverLetterData)
  return response.data
}

export const updateCoverLetter = async (coverLetterId, coverLetterData) => {
  await api.patch(`/cover-letters/${coverLetterId}`, coverLetterData)
}

export const deleteCoverLetter = async (coverLetterId) => {
  await api.delete(`/cover-letters/${coverLetterId}`)
}

export const createCoverLetterQuestion = async (coverLetterId, questionData) => {
  const response = await api.post(
    `/cover-letters/${coverLetterId}/questions`,
    questionData,
  )
  return response.data
}

export const fetchCoverLetterQuestions = async (coverLetterId) => {
  const response = await api.get(`/cover-letters/${coverLetterId}/questions`)
  return response.data
}

export const updateCoverLetterQuestion = async (
  coverLetterId,
  questionId,
  questionData,
) => {
  await api.patch(
    `/cover-letters/${coverLetterId}/questions/${questionId}`,
    questionData,
  )
}

export const deleteCoverLetterQuestion = async (coverLetterId, questionId) => {
  await api.delete(`/cover-letters/${coverLetterId}/questions/${questionId}`)
}

export const analyzeCoverLetterQuestion = async (coverLetterId, questionId) => {
  const response = await api.post(
    `/cover-letters/${coverLetterId}/questions/${questionId}/analyze`,
  )
  return response.data
}

export const fetchSimilarCoverLetterQuestions = async (
  coverLetterId,
  questionId,
) => {
  const response = await api.get(
    `/cover-letters/${coverLetterId}/questions/${questionId}/similar`,
  )
  return response.data
}

export const recommendCoverLetterExperiences = async (
  coverLetterId,
  questionId,
) => {
  const response = await api.post(
    `/cover-letters/${coverLetterId}/questions/${questionId}/recommendations`,
  )
  return response.data
}

export const createCoverLetterDraft = async (coverLetterId, questionId) => {
  const response = await api.post(
    `/cover-letters/${coverLetterId}/questions/${questionId}/drafts`,
  )
  return response.data
}

export const fetchCoverLetterDrafts = async (coverLetterId, questionId) => {
  const response = await api.get(
    `/cover-letters/${coverLetterId}/questions/${questionId}/drafts`,
  )
  return response.data
}

export const updateCoverLetterDraft = async (
  coverLetterId,
  questionId,
  draftId,
  draftData,
) => {
  const response = await api.patch(
    `/cover-letters/${coverLetterId}/questions/${questionId}/drafts/${draftId}`,
    draftData,
  )
  return response.data
}

export const applyCoverLetterDraft = async (coverLetterId, questionId, draftId) => {
  await api.patch(
    `/cover-letters/${coverLetterId}/questions/${questionId}/drafts/${draftId}/apply`,
  )
}

export const deleteCoverLetterDraft = async (coverLetterId, questionId, draftId) => {
  await api.delete(
    `/cover-letters/${coverLetterId}/questions/${questionId}/drafts/${draftId}`,
  )
}

export const uploadCoverLetterFile = async (
  coverLetterId,
  file,
  fileType = 'COVER_LETTER',
) => {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('fileType', fileType)

  const response = await api.post(`/cover-letters/${coverLetterId}/files`, formData, {
    headers: {
      'Content-Type': 'multipart/form-data',
    },
  })

  return response.data
}

export const connectCoverLetterFile = async (coverLetterId, fileId) => {
  await api.post(`/cover-letters/${coverLetterId}/files/${fileId}`)
}

export const deleteCoverLetterFile = async (coverLetterId, fileId) => {
  await api.delete(`/cover-letters/${coverLetterId}/files/${fileId}`)
}
