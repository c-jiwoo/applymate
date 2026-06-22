import api from '@/api/axios'

export const fetchJobs = async (filters = {}) => {
  const params = Object.fromEntries(
    Object.entries(filters).filter(([, value]) => value !== ''),
  )

  const response = await api.get('/jobs', {
    params,
  })

  return response.data
}

export const fetchJobDetail = async (jobId) => {
  const response = await api.get(`/jobs/${jobId}`)
  return response.data
}
