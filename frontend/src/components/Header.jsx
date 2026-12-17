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
      {/* スマホでは2段目に置き、画面を送っても上に残す */}
      <nav className="main-nav" aria-label="メニュー">
        <NavLink to="/" end>献立</NavLink>
        <NavLink to="/shopping">買い物リスト</NavLink>
        <NavLink to="/dishes">料理を探す</NavLink>
      </nav>
      <div className="header-user">
        {error && <span className="error" role="alert">{error}</span>}
        <span>{user.username} さん</span>
        <button type="button" className="button-quiet" onClick={handleLogout}>ログアウト</button>
      </div>
    </header>
  )
}
