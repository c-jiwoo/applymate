import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import api from '@/api/axios'

export const useAuthStore = defineStore('auth', () => {
  const accessToken = ref(null)
  const role = ref(null)
  const user = ref(null)

  const isLoggedIn = computed(() => Boolean(accessToken.value))

  const signup = async (signupData) => {
    await api.post('/auth/signup', signupData)
  }

  const checkEmailDuplicate = async (email) => {
    const response = await api.get('/users/check-email', {
      params: { email },
    })

    return response.data
  }

  const checkLoginIdDuplicate = async (loginId) => {
    const response = await api.get('/users/check-login-id', {
      params: { loginId },
    })

    return response.data
  }

  const login = async ({ loginId, password }) => {
    const response = await api.post('/auth/login', {
      loginId,
      password,
    })

    accessToken.value = response.data.accessToken
    role.value = response.data.role

    await fetchMyInfo()
  }

  const reissue = async () => {
    try {
      const response = await api.post('/auth/reissue')

      accessToken.value = response.data.accessToken
      await fetchMyInfo()
      return true
    } catch {
      clearAuth()
      return false
    }
  }

  const logout = async () => {
    try {
      await api.post('/auth/logout')
    } finally {
      clearAuth()
    }
  }

  const fetchMyInfo = async () => {
    const response = await api.get('/users/me')
    user.value = response.data
    role.value = response.data.role || role.value
  }

  const updateMyInfo = async (userData) => {
    await api.patch('/users/me', userData)
    await fetchMyInfo()
  }

  const updateMyPassword = async ({ currentPassword, newPassword }) => {
    await api.patch('/users/me/password', {
      currentPassword,
      newPassword,
    })
  }

  const deleteMyAccount = async () => {
    try {
      await api.delete('/users/me')
    } finally {
      clearAuth()
    }
  }

  const clearAuth = () => {
    accessToken.value = null
    role.value = null
    user.value = null
  }

  const setAccessToken = (token) => {
    accessToken.value = token
  }

  return {
    accessToken,
    role,
    user,
    isLoggedIn,
    signup,
    checkEmailDuplicate,
    checkLoginIdDuplicate,
    login,
    reissue,
    logout,
    fetchMyInfo,
    updateMyInfo,
    updateMyPassword,
    deleteMyAccount,
    clearAuth,
    setAccessToken,
  }
})

export default useAuthStore
