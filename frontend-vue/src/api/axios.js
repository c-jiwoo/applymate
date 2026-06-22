import axios from 'axios'
import { useAuthStore } from '@/stores/auth'

const api = axios.create({
  baseURL: 'http://localhost:8080',
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json',
  },
})

// Access Token 자동 첨부
api.interceptors.request.use((config) => {
  const authStore = useAuthStore()

  if (authStore.accessToken) {
    config.headers.Authorization = `Bearer ${authStore.accessToken}`
  }

  return config
})

// 401 발생 시 Access Token 재발급
api.interceptors.response.use(
  (response) => response,

  async (error) => {
    const originalRequest = error.config

    const excludedUrls = [
      '/auth/login',
      '/auth/reissue',
      '/auth/logout',
    ]

    const isExcluded = excludedUrls.some((url) =>
      originalRequest?.url?.includes(url),
    )

    if (
      error.response?.status === 401 &&
      !originalRequest?._retry &&
      !isExcluded
    ) {
      originalRequest._retry = true

      const authStore = useAuthStore()

      try {
        const response = await api.post('/auth/reissue')
        const newAccessToken = response.data.accessToken

        authStore.setAccessToken(newAccessToken)

        originalRequest.headers.Authorization =
          `Bearer ${newAccessToken}`

        return api(originalRequest)
      } catch (reissueError) {
        authStore.clearAuth()

        const { default: router } = await import('@/router')
        await router.replace({
          name: 'login',
          query: {
            redirect: router.currentRoute.value.fullPath,
          },
        })

        return Promise.reject(reissueError)
      }
    }

    return Promise.reject(error)
  },
)

export default api