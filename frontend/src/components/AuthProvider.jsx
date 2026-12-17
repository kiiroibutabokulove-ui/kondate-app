import { useEffect, useState } from 'react'
import { fetchMe } from '../api/auth'
import { setSessionExpiredHandler } from '../api/client'
import { AuthContext } from './AuthContext'

/** ログイン状態を、すべての画面で使えるようにする */
export default function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [checking, setChecking] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    setSessionExpiredHandler(() => setUser(null))
    // 画面を読み込み直しても、ログインしたままか確かめる
    fetchMe()
      .then(setUser)
      .catch((e) => {
        if (e.status !== 401) setError(e.message)
      })
      .finally(() => setChecking(false))
  }, [])

  if (checking) return <p className="notice">読み込み中…</p>
  if (error) return <p className="notice error" role="alert">{error}</p>
  return <AuthContext value={{ user, setUser }}>{children}</AuthContext>
}
