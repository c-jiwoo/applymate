import api from '@/api/axios'

export const fetchExperiences = async () => {
  const response = await api.get('/experiences')
  return response.data
}

export const createExperience = async (experienceData) => {
  const response = await api.post('/experiences', experienceData)
  return response.data
}

export const updateExperience = async (experienceId, experienceData) => {
  await api.patch(`/experiences/${experienceId}`, experienceData)
}

export const deleteExperience = async (experienceId) => {
  await api.delete(`/experiences/${experienceId}`)
}

export const fetchExperienceTags = async () => {
  const response = await api.get('/experiences/tags')
  return response.data
}

export const createExperienceTag = async (tagData) => {
  const response = await api.post('/experiences/tags', tagData)
  return response.data
}

export const updateExperienceTag = async (tagId, tagData) => {
  await api.patch(`/experiences/tags/${tagId}`, tagData)
}

export const deleteExperienceTag = async (tagId) => {
  await api.delete(`/experiences/tags/${tagId}`)
}

export const addExperienceTag = async (experienceId, tagId) => {
  await api.post(`/experiences/${experienceId}/tags/${tagId}`)
}

export const removeExperienceTag = async (experienceId, tagId) => {
  await api.delete(`/experiences/${experienceId}/tags/${tagId}`)
}

export const uploadExperienceFile = async (
  experienceId,
  file,
  fileType = 'EXPERIENCE_PROOF',
) => {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('fileType', fileType)

  const response = await api.post(`/experiences/${experienceId}/files`, formData, {
    headers: {
      'Content-Type': 'multipart/form-data',
    },
  })

  return response.data
}

export const connectExperienceFile = async (experienceId, fileId) => {
  await api.post(`/experiences/${experienceId}/files/${fileId}`)
}

export const deleteExperienceFile = async (experienceId, fileId) => {
  await api.delete(`/experiences/${experienceId}/files/${fileId}`)
}
