
import {
  useCallback,
  useEffect,
  useState,
} from 'react'

import AuthContext from './AuthContext'

import { loginUser } from '../services/authService'

import {
  getToken,
  saveToken,
  removeToken,
  getUserFromToken,
} from '../utils/tokenStorage'

function AuthProvider({ children }) {
  const [user, setUser] = useState(() =>
    getUserFromToken(getToken())
  )

  const logout = useCallback(() => {
    removeToken()
    setUser(null)
  }, [])

  async function login(credentials) {
    const data = await loginUser(credentials)

    const authenticatedUser =
      getUserFromToken(data.accessToken)

    if (!authenticatedUser) {
      throw new Error(
        'The server returned an invalid access token.'
      )
    }

    saveToken(data.accessToken)

    setUser(authenticatedUser)

    return authenticatedUser
  }

  // Handle unauthorized API responses
  useEffect(() => {
    window.addEventListener(
      'libtrack:unauthorized',
      logout
    )

    return () => {
      window.removeEventListener(
        'libtrack:unauthorized',
        logout
      )
    }
  }, [logout])

  // Automatically clear expired sessions
  useEffect(() => {
    if (!user) {
      removeToken()
      return
    }

    const remainingTime = Math.max(
      0,
      user.expiresAt - Date.now()
    )

    const timer = window.setTimeout(
      logout,
      remainingTime
    )

    return () => {
      window.clearTimeout(timer)
    }
  }, [user, logout])

  function hasRole(...roles) {
    return roles.some(
      (role) => user?.roles.includes(role)
    )
  }

  const value = {
    user,
    isAuthenticated: Boolean(user),
    login,
    logout,
    hasRole,
  }

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  )
}

export default AuthProvider
