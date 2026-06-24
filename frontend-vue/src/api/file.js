import api from '@/api/axios'

export const fetchFiles = async () => {
  const response = await api.get('/files')
  return response.data
}

export const uploadFile = async ({ file, fileType }) => {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('fileType', fileType)

  const response = await api.post('/files', formData, {
    headers: {
      'Content-Type': 'multipart/form-data',
    },
  })

  return response.data
}

export const fetchFileBlob = async (fileId) => {
  const response = await api.get(`/files/${fileId}`, {
    responseType: 'blob',
  })

  return response.data
}

export const downloadFileBlob = async (fileId) => {
  const response = await api.get(`/files/${fileId}/download`, {
    responseType: 'blob',
  })

  return {
    blob: response.data,
    contentDisposition: response.headers['content-disposition'],
  }
}

export const deleteFile = async (fileId) => {
  await api.delete(`/files/${fileId}`)
}

export const updateFileType = async (fileId, fileType) => {
  await api.patch(`/files/${fileId}/type`, { fileType })
}