import { Link } from 'react-router'
import { signup } from '../api/auth'
import AccountForm from '../components/AccountForm'

const hints = {
  username: '半角英数字と _ で3〜20文字',
  password: '半角の英数字と記号で8〜64文字',
}

export default function SignupPage() {
  return (
    <AccountForm title="新規登録" buttonLabel="登録する" passwordAutoComplete="new-password" hints={hints} onSubmit={signup}>
      登録済みの方は <Link to="/login">ログイン</Link>
    </AccountForm>
  )
}
