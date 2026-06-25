import api from '@/api/axios'

export const fetchSchedules = async () => {
  const response = await api.get('/schedules')
  return response.data
}

export const fetchScheduleDetail = async (scheduleId) => {
  const response = await api.get(`/schedules/${scheduleId}`)
  return response.data
}

export const createSchedule = async (scheduleData) => {
  const response = await api.post('/schedules', scheduleData)
  return response.data
}

export const updateSchedule = async (scheduleId, scheduleData) => {
  await api.patch(`/schedules/${scheduleId}`, scheduleData)
}

export const deleteSchedule = async (scheduleId) => {
  await api.delete(`/schedules/${scheduleId}`)
}

export default {
  fetchSchedules,
  fetchScheduleDetail,
  createSchedule,
  updateSchedule,
  deleteSchedule,
}
