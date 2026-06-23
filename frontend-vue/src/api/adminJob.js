import api from '@/api/axios'

const cleanParams = (params = {}) =>
  Object.fromEntries(
    Object.entries(params).filter(
      ([, value]) => value !== '' && value !== null && value !== undefined,
    ),
  )

export const fetchAdminJobs = async (params = {}) => {
  const response = await api.get('/admin/jobs', {
    params: cleanParams(params),
  })

  return response.data
}

export const fetchAdminJob = async (jobId) => {
  const response = await api.get(`/admin/jobs/${jobId}`)
  return response.data
}

export const createAdminJob = async (jobData) => {
  const response = await api.post('/admin/jobs', jobData)
  return response.data
}

export const updateAdminJob = async (jobId, jobData) => {
  await api.patch(`/admin/jobs/${jobId}`, jobData)
}

export const updateAdminJobApproval = async (jobId, approvalData) => {
  await api.patch(`/admin/jobs/${jobId}/approval`, approvalData)
}

export const runAdminJobAiResult = async (jobId) => {
  const response = await api.post(`/admin/jobs/${jobId}/ai-result`)
  return response.data
}

export const runAdminJobAiBatch = async (limit = 20) => {
  const response = await api.post('/admin/jobs/ai-results/batch', null, {
    params: { limit },
  })

  return response.data
}

export const approveAdminJobsBatch = async (limit = 100) => {
  const response = await api.patch('/admin/jobs/approvals/batch', null, {
    params: { limit },
  })

  return response.data
}

export const updateAdminJobAiResult = async (jobId, aiResultData) => {
  const response = await api.patch(
    `/admin/jobs/${jobId}/ai-result`,
    aiResultData,
  )
  return response.data
}

export const archiveAdminJob = async (jobId, deletionReason) => {
  await api.delete(`/admin/jobs/${jobId}`, {
    params: cleanParams({ deletionReason }),
  })
}

export const restoreAdminJob = async (jobId, restoreData = {}) => {
  await api.patch(`/admin/jobs/${jobId}/restore`, restoreData)
}

export const fetchAdminJobSyncChanges = async (jobId) => {
  const response = await api.get(`/admin/jobs/${jobId}/sync-changes`)
  return response.data
}
