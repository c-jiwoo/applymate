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
