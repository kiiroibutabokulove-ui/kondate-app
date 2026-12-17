import { Link } from 'react-router'
import { login } from '../api/auth'
import AccountForm from '../components/AccountForm'

export default function LoginPage() {
  return (
    <AccountForm title="ログイン" buttonLabel="ログインする" passwordAutoComplete="current-password" onSubmit={login}>
      はじめての方は <Link to="/signup">新規登録</Link>
    </AccountForm>
  )
}
