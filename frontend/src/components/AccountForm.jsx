import { useState } from 'react'
import { Navigate } from 'react-router'
import { useAuth } from './AuthContext'

/** ログインと新規登録で共通の入力欄。onSubmit には呼び出すAPIを渡す */
export default function AccountForm({ title, buttonLabel, passwordAutoComplete, hints = {}, onSubmit, children }) {
  const { user, setUser } = useAuth()
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [sending, setSending] = useState(false)

  if (user) return <Navigate to="/" replace />

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    setSending(true)
    try {
      setUser(await onSubmit(username, password))
    } catch (e) {
      setError(e.message)
      setSending(false)
    }
  }

  return (
    <main className="account">
      <p className="logo">献立メーカー</p>
      <h1>{title}</h1>
      <form onSubmit={handleSubmit}>
        <label htmlFor="username">ユーザー名</label>
        <input id="username" value={username} onChange={(e) => setUsername(e.target.value)}
          autoComplete="username" autoCapitalize="none" required />
        {hints.username && <p className="hint">{hints.username}</p>}

        <label htmlFor="password">パスワード</label>
        <input id="password" type="password" value={password} onChange={(e) => setPassword(e.target.value)}
          autoComplete={passwordAutoComplete} required />
        {hints.password && <p className="hint">{hints.password}</p>}

        {error && <p className="error" role="alert">{error}</p>}
        <button type="submit" disabled={sending}>{sending ? '送信中…' : buttonLabel}</button>
      </form>
      <p className="account-link">{children}</p>
    </main>
  )
}
