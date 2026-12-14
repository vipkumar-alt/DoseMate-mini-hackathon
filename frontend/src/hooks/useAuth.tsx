import React, { createContext, useContext, useState, useEffect, useCallback } from 'react'
import { authApi, type AuthUserResponse } from '@/api/auth'
import { profileApi } from '@/api/profile'
import { tokenStorage } from '@/api/client'
import type { LoginRequest, RegisterRequest, UserProfile } from '@/types'

interface AuthContextType {
  user: UserProfile | null
  isAuthenticated: boolean
  isLoading: boolean
  login: (req: LoginRequest) => Promise<AuthUserResponse>
  register: (req: RegisterRequest) => Promise<AuthUserResponse>
  logout: () => Promise<void>
  refreshProfile: () => Promise<void>
}

const AuthContext = createContext<AuthContextType | undefined>(undefined)

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [user, setUser] = useState<UserProfile | null>(null)
  const [isLoading, setIsLoading] = useState<boolean>(true)

  const refreshProfile = useCallback(async () => {
    const token = tokenStorage.getAccessToken()
    if (!token) {
      setUser(null)
      setIsLoading(false)
      return
    }

    try {
      const profile = await profileApi.get()
      setUser(profile)
    } catch {
      tokenStorage.clear()
      setUser(null)
    } finally {
      setIsLoading(false)
    }
  }, [])

  useEffect(() => {
    refreshProfile()
  }, [refreshProfile])

  const login = async (req: LoginRequest) => {
    const res = await authApi.login(req)
    await refreshProfile()
    return res
  }

  const register = async (req: RegisterRequest) => {
    const res = await authApi.register(req)
    await refreshProfile()
    return res
  }

  const logout = async () => {
    try {
      await authApi.logout()
    } finally {
      tokenStorage.clear()
      setUser(null)
    }
  }

  return (
    <AuthContext.Provider
      value={{
        user,
        isAuthenticated: !!user,
        isLoading,
        login,
        register,
        logout,
        refreshProfile,
      }}
    >
      {children}
    </AuthContext.Provider>
  )
}

export const useAuth = (): AuthContextType => {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider')
  }
  return context
}
