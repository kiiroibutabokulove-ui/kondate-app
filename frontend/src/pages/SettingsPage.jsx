import { useState } from 'react'
import { useNavigate } from 'react-router'
import { saveSettings } from '../api/plans'
import { useAuth } from '../components/AuthContext'

/** 家族の条件。おまかせで献立を作る時に使う */
export default function SettingsPage() {
  const { user, setUser } = useAuth()
  const navigate = useNavigate()
  const [noSpicy, setNoSpicy] = useState(user.noSpicy)
  const [minutes, setMinutes] = useState(user.weekdayMaxMinutes ?? '')
  const [adventurous, setAdventurous] = useState(user.adventurousPerWeek)
  const [error, setError] = useState('')
  const [sending, setSending] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    setSending(true)
    try {
      setUser(await saveSettings({
        noSpicy,
        weekdayMaxMinutes: minutes === '' ? null : Number(minutes),
        adventurousPerWeek: adventurous,
      }))
      navigate(-1)
    } catch (e) {
      setError(e.message)
      setSending(false)
    }
  }

  return (
    <>
      <h1>家族の条件</h1>
      <p>おまかせで献立を作る時に使います。今ある献立は変わりません。</p>
      <form className="dish-form" onSubmit={handleSubmit}>
        <label className="check">
          <input type="checkbox" checked={noSpicy} onChange={(e) => setNoSpicy(e.target.checked)} />
          辛い料理を入れない
        </label>

        <label htmlFor="minutes">平日の調理時間（1品あたり）</label>
        <select id="minutes" value={minutes} onChange={(e) => setMinutes(e.target.value)}>
          <option value="">上限なし</option>
          {[15, 20, 30, 45, 60].map((m) => <option key={m} value={m}>{m}分まで</option>)}
        </select>
        <p className="hint">土日は、時間のかかる料理も入ります</p>

        <fieldset className="segments">
          <legend>変わり種の料理</legend>
          {[0, 1, 2].map((n) => (
            <label key={n}>
              <input type="radio" name="adventurous" checked={adventurous === n} onChange={() => setAdventurous(n)} />
              <span>{n === 0 ? '入れない' : `週${n}品まで`}</span>
            </label>
          ))}
        </fieldset>
        <p className="hint">ビビンバやパエリアなど、いつもとちがう有名な料理です</p>

        {error && <p className="error" role="alert">{error}</p>}
        <button type="submit" className="button-wide" disabled={sending}>{sending ? '送信中…' : '保存する'}</button>
      </form>
    </>
  )
}
