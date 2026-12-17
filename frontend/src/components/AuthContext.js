import { createContext, useContext } from 'react'

export const AuthContext = createContext(null)

/** ログイン中の利用者（user）と、それを変える setUser を取り出す */
export const useAuth = () => useContext(AuthContext)
