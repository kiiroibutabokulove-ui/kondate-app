import { useState } from 'react'
import { Link } from 'react-router'
import { logout } from '../api/auth'
import { useAuth } from './AuthContext'

export default function Header() {
  const { user, setUser } = useAuth()
  const [error, setError] = useState('')

  async function handleLogout() {
    try {
      await logout()
      setUser(null)
    } catch (e) {
      setError(e.message)
    }
  }

  return (
    <header className="header">
      <Link to="/" className="logo">献立メーカー</Link>
      <div className="header-user">
        {error && <span className="error" role="alert">{error}</span>}
        <span>{user.username} さん</span>
        <button type="button" className="button-quiet" onClick={handleLogout}>ログアウト</button>
      </div>
    </header>
  )
}
