import api from '@/api/axios'

export const fetchAdminUsers = async (status, role) => {
  const response = await api.get('/admin/users', {
    params: {
      ...(status ? { status } : {}),
      ...(role ? { role } : {}),
    },
  })

  return response.data
}

export const fetchAdminUser = async (userId) => {
  const response = await api.get(`/admin/users/${userId}`)
  return response.data
}

export const updateAdminUser = async (userId, userData) => {
  await api.patch(`/admin/users/${userId}`, userData)
}

export const updateAdminUserPassword = async (userId, password) => {
  await api.patch(`/admin/users/${userId}/password`, {
    newPassword: password,
  })
}

export const deleteAdminUser = async (userId) => {
  await api.delete(`/admin/users/${userId}`)
}

export const restoreAdminUser = async (userId) => {
  await api.patch(`/admin/users/${userId}/restore`)
}
