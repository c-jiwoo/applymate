import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import api from '@/api/axios'

export const useAuthStore = defineStore('auth', () => {
  const accessToken = ref(null)
  const role = ref(null)

  const isLoggedIn = computed(() => Boolean(accessToken.value))

  const signup = async (signupData) => {
    await api.post('/auth/signup', signupData)
  }

  const login = async ({ loginId, password }) => {
    const response = await api.post('/auth/login', {
      loginId,
      password,
    })

    accessToken.value = response.data.accessToken
    role.value = response.data.role
  }

  const reissue = async () => {
    try {
      const response = await api.post('/auth/reissue')

      accessToken.value = response.data.accessToken
      return true
    } catch (error) {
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

  const clearAuth = () => {
    accessToken.value = null
    role.value = null
  }

  const setAccessToken = (token) => {
    accessToken.value = token
  }

  return {
    accessToken,
    role,
    isLoggedIn,
    signup,
    login,
    reissue,
    logout,
    clearAuth,
    setAccessToken,
  }
})