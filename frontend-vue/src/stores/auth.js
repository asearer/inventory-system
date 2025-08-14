import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import axios from 'axios'
import { useRouter } from 'vue-router'

export const useAuthStore = defineStore('auth', () => {
  // State
  const user = ref(null)
  const token = ref(null)
  const refreshToken = ref(null)
  const isLoading = ref(false)
  const isInitialized = ref(false)

  // Getters
  const isAuthenticated = computed(() => !!token.value && !!user.value)
  const userRole = computed(() => user.value?.role || null)
  const userName = computed(() => {
    if (!user.value) return null
    const { first_name, last_name, username } = user.value
    if (first_name && last_name) {
      return `${first_name} ${last_name}`
    }
    return username
  })

  const isAdmin = computed(() => userRole.value === 'admin')
  const isManager = computed(() => ['admin', 'manager'].includes(userRole.value))
  const canManageUsers = computed(() => isAdmin.value)
  const canManageProducts = computed(() => isManager.value)
  const canManageInventory = computed(() => isManager.value)
  const canViewReports = computed(() => isManager.value)

  // Actions
  const setAuthData = (authData) => {
    if (authData.user) {
      user.value = authData.user
    }
    if (authData.access_token) {
      token.value = authData.access_token
      localStorage.setItem('auth_token', authData.access_token)

      // Set default authorization header
      axios.defaults.headers.common['Authorization'] = `Bearer ${authData.access_token}`
    }
    if (authData.refresh_token) {
      refreshToken.value = authData.refresh_token
      localStorage.setItem('refresh_token', authData.refresh_token)
    }
  }

  const clearAuthData = () => {
    user.value = null
    token.value = null
    refreshToken.value = null

    // Clear from localStorage
    localStorage.removeItem('auth_token')
    localStorage.removeItem('refresh_token')
    localStorage.removeItem('user_data')

    // Remove authorization header
    delete axios.defaults.headers.common['Authorization']
  }

  const login = async (credentials) => {
    try {
      isLoading.value = true

      const response = await axios.post('/api/v1/auth/login', credentials)
      const authData = response.data

      setAuthData(authData)

      // Store user data
      localStorage.setItem('user_data', JSON.stringify(authData.user))

      return authData
    } catch (error) {
      clearAuthData()
      throw error
    } finally {
      isLoading.value = false
    }
  }

  const register = async (userData) => {
    try {
      isLoading.value = true

      const response = await axios.post('/api/v1/auth/register', userData)
      const authData = response.data

      setAuthData(authData)

      // Store user data
      localStorage.setItem('user_data', JSON.stringify(authData.user))

      return authData
    } catch (error) {
      clearAuthData()
      throw error
    } finally {
      isLoading.value = false
    }
  }

  const logout = async () => {
    try {
      isLoading.value = true

      // Optionally call logout endpoint
      if (token.value) {
        try {
          await axios.post('/api/v1/auth/logout')
        } catch (error) {
          console.warn('Logout API call failed:', error)
        }
      }
    } finally {
      clearAuthData()
      isLoading.value = false

      // Redirect to login page
      const router = useRouter()
      router.push('/login')
    }
  }

  const refreshAccessToken = async () => {
    try {
      if (!refreshToken.value) {
        throw new Error('No refresh token available')
      }

      const response = await axios.post('/api/v1/auth/refresh', {
        refresh_token: refreshToken.value
      })

      const authData = response.data
      setAuthData(authData)

      return authData
    } catch (error) {
      // If refresh fails, logout user
      await logout()
      throw error
    }
  }

  const verifyToken = async () => {
    try {
      isLoading.value = true

      const storedToken = localStorage.getItem('auth_token')
      const storedUser = localStorage.getItem('user_data')

      if (!storedToken || !storedUser) {
        throw new Error('No stored authentication data')
      }

      // Set token and user from storage
      token.value = storedToken
      user.value = JSON.parse(storedUser)

      // Set authorization header
      axios.defaults.headers.common['Authorization'] = `Bearer ${storedToken}`

      // Verify token is still valid by making a test request
      try {
        const response = await axios.get('/api/v1/users/profile')
        user.value = response.data
        localStorage.setItem('user_data', JSON.stringify(response.data))
      } catch (error) {
        if (error.response?.status === 401) {
          // Token is invalid, try to refresh
          const storedRefreshToken = localStorage.getItem('refresh_token')
          if (storedRefreshToken) {
            refreshToken.value = storedRefreshToken
            await refreshAccessToken()
          } else {
            throw new Error('Invalid token and no refresh token')
          }
        } else {
          throw error
        }
      }

      return { user: user.value, token: token.value }
    } catch (error) {
      clearAuthData()
      throw error
    } finally {
      isLoading.value = false
      isInitialized.value = true
    }
  }

  const updateProfile = async (profileData) => {
    try {
      isLoading.value = true

      const response = await axios.put('/api/v1/users/profile', profileData)
      user.value = response.data
      localStorage.setItem('user_data', JSON.stringify(response.data))

      return response.data
    } catch (error) {
      throw error
    } finally {
      isLoading.value = false
    }
  }

  const changePassword = async (passwordData) => {
    try {
      isLoading.value = true

      await axios.post('/api/v1/users/change-password', passwordData)
    } catch (error) {
      throw error
    } finally {
      isLoading.value = false
    }
  }

  // Helper method to check if user has specific permission
  const hasPermission = (permission) => {
    if (!user.value) return false

    const rolePermissions = {
      admin: ['all'],
      manager: [
        'products.create', 'products.read', 'products.update', 'products.delete',
        'inventory.create', 'inventory.read', 'inventory.update', 'inventory.delete',
        'suppliers.create', 'suppliers.read', 'suppliers.update', 'suppliers.delete',
        'categories.create', 'categories.read', 'categories.update', 'categories.delete',
        'locations.create', 'locations.read', 'locations.update', 'locations.delete',
        'purchase_orders.create', 'purchase_orders.read', 'purchase_orders.update',
        'reports.read'
      ],
      user: [
        'products.read', 'products.update',
        'inventory.read', 'inventory.update',
        'suppliers.read',
        'categories.read',
        'locations.read',
        'purchase_orders.read', 'purchase_orders.create'
      ],
      readonly: [
        'products.read',
        'inventory.read',
        'suppliers.read',
        'categories.read',
        'locations.read',
        'purchase_orders.read'
      ]
    }

    const userPermissions = rolePermissions[userRole.value] || []
    return userPermissions.includes('all') || userPermissions.includes(permission)
  }

  // Initialize auth store
  const initialize = async () => {
    if (isInitialized.value) return

    try {
      await verifyToken()
    } catch (error) {
      console.debug('No valid authentication found during initialization')
    } finally {
      isInitialized.value = true
    }
  }

  // Setup axios interceptors for automatic token refresh
  const setupInterceptors = () => {
    // Request interceptor to add token
    axios.interceptors.request.use(
      (config) => {
        if (token.value && !config.headers.Authorization) {
          config.headers.Authorization = `Bearer ${token.value}`
        }
        return config
      },
      (error) => {
        return Promise.reject(error)
      }
    )

    // Response interceptor to handle token refresh
    axios.interceptors.response.use(
      (response) => response,
      async (error) => {
        const originalRequest = error.config

        if (error.response?.status === 401 && !originalRequest._retry) {
          originalRequest._retry = true

          try {
            await refreshAccessToken()
            originalRequest.headers.Authorization = `Bearer ${token.value}`
            return axios(originalRequest)
          } catch (refreshError) {
            await logout()
            return Promise.reject(refreshError)
          }
        }

        return Promise.reject(error)
      }
    )
  }

  return {
    // State
    user,
    token,
    refreshToken,
    isLoading,
    isInitialized,

    // Getters
    isAuthenticated,
    userRole,
    userName,
    isAdmin,
    isManager,
    canManageUsers,
    canManageProducts,
    canManageInventory,
    canViewReports,

    // Actions
    login,
    register,
    logout,
    refreshAccessToken,
    verifyToken,
    updateProfile,
    changePassword,
    hasPermission,
    initialize,
    setupInterceptors,
    setAuthData,
    clearAuthData
  }
})
