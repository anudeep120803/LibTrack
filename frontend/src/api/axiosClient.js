import axios from 'axios'

import {
  getToken,
  removeToken,
} from '../utils/tokenStorage'

const axiosClient = axios.create({
  baseURL:
    import.meta.env.VITE_API_BASE_URL ||
    'http://localhost:8080/api/v1',

  timeout: 120000,

  headers: {
    Accept: 'application/json',
    'Content-Type': 'application/json',
  },
})

// Automatically attach JWT to protected requests
axiosClient.interceptors.request.use(
  (config) => {
    const token = getToken()

    const isAuthRequest = [
      '/auth/login',
      '/auth/register',
    ].includes(config.url)

    if (token && !isAuthRequest) {
      config.headers.Authorization = `Bearer ${token}`
    }

    return config
  },

  (error) => Promise.reject(error)
)

// Handle expired or invalid authentication
axiosClient.interceptors.response.use(
  (response) => response,

  (error) => {
    const isLoginRequest =
      error.config?.url === '/auth/login'

    if (
      error.response?.status === 401 &&
      !isLoginRequest &&
      getToken()
    ) {
      removeToken()

      window.dispatchEvent(
        new Event('libtrack:unauthorized')
      )
    }

    return Promise.reject(error)
  }
)

export default axiosClient