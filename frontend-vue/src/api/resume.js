import api from '@/api/axios'

export const fetchResume = async () => {
  const response = await api.get('/resumes')
  return response.data
}

export const fetchResumeSkillOptions = async () => {
  const response = await api.get('/resumes/skills/options')
  return response.data
}

export const createResumeItem = async (endpoint, data) => {
  await api.post(`/resumes/${endpoint}`, data)
}

export const updateResumeItem = async (endpoint, itemId, data) => {
  await api.patch(`/resumes/${endpoint}/${itemId}`, data)
}

export const deleteResumeItem = async (endpoint, itemId) => {
  await api.delete(`/resumes/${endpoint}/${itemId}`)
}

export const uploadResumeItemFile = async (endpoint, itemId, file) => {
  const formData = new FormData()
  formData.append('file', file)

  const response = await api.post(`/resumes/${endpoint}/${itemId}/files`, formData, {
    headers: {
      'Content-Type': 'multipart/form-data',
    },
  })

  return response.data
}

export const connectResumeItemFile = async (endpoint, itemId, fileId) => {
  await api.post(`/resumes/${endpoint}/${itemId}/files/${fileId}`)
}

export const deleteResumeItemFile = async (endpoint, itemId, fileId) => {
  await api.delete(`/resumes/${endpoint}/${itemId}/files/${fileId}`)
}

export default {
  fetchResume,
  fetchResumeSkillOptions,
  createResumeItem,
  updateResumeItem,
  deleteResumeItem,
  uploadResumeItemFile,
  connectResumeItemFile,
  deleteResumeItemFile,
}
