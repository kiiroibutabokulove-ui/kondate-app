import { useState } from 'react'
import { Link, NavLink } from 'react-router'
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
      {/* スマホでは画面の下に固定する */}
      <nav className="main-nav" aria-label="メニュー">
        <NavLink to="/" end>献立</NavLink>
        <NavLink to="/shopping">買い物</NavLink>
        <NavLink to="/dishes">料理</NavLink>
      </nav>
      <div className="header-user">
        {error && <span className="error" role="alert">{error}</span>}
        <span>{user.username} さん</span>
        <button type="button" className="button-quiet" onClick={handleLogout}>ログアウト</button>
      </div>
    </header>
  )
}
