import api from '@/api/axios'

export const createApplication = async (applicationData) => {
  const response = await api.post('/applications', applicationData)
  return response.data
}

export const fetchApplications = async () => {
  const response = await api.get('/applications')
  return response.data
}

export const updateApplicationStatus = async (
  applicationId,
  applicationStatus,
) => {
  await api.patch(`/applications/${applicationId}/status`, {
    applicationStatus,
  })
}

export const deleteApplication = async (applicationId) => {
  await api.delete(`/applications/${applicationId}`)
}

export const fetchApplicationCoverLetter = async (applicationId) => {
  const response = await api.get(`/applications/${applicationId}/cover-letter`)
  return response.data
}

export const connectApplicationFile = async (applicationId, fileId) => {
  await api.post(`/applications/${applicationId}/files`, { fileId })
}

export const uploadApplicationFile = async (
  applicationId,
  file,
  fileType = 'APPLICATION',
) => {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('fileType', fileType)

  const response = await api.post(
    `/applications/${applicationId}/files/upload`,
    formData,
    {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    },
  )

  return response.data
}

export const fetchApplicationFiles = async (applicationId) => {
  const response = await api.get(`/applications/${applicationId}/files`)
  return response.data
}

export const deleteApplicationFile = async (applicationId, fileId) => {
  await api.delete(`/applications/${applicationId}/files/${fileId}`)
}
