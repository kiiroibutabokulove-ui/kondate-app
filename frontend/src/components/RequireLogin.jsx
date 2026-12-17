import { Navigate, Outlet } from 'react-router'
import { useAuth } from './AuthContext'
import Header from './Header'

/** ログインしていない人を、ログイン画面へ送る */
export default function RequireLogin() {
  const { user } = useAuth()
  if (!user) return <Navigate to="/login" replace />
  return (
    <>
      <Header />
      <main className="page">
        <Outlet />
      </main>
    </>
  )
}
