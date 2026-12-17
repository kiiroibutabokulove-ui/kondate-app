import { useState } from 'react'
import { Link } from 'react-router'
import { splitWords } from '../data/splitWords'
import { useAuth } from './AuthContext'

/** おまかせで献立を作るボタンと、使いたい食材の入力 */
export default function GenerateForm({ hasPlan, isThisWeek, onGenerate }) {
  const { user } = useAuth()
  const [text, setText] = useState('')
  const [confirming, setConfirming] = useState(false)
  const [sending, setSending] = useState(false)
  const [error, setError] = useState('')

  async function generate() {
    setError('')
    setSending(true)
    try {
      await onGenerate(splitWords(text))
      setConfirming(false)
    } catch (e) {
      setError(e.message)
    } finally {
      setSending(false)
    }
  }

  function handleSubmit(event) {
    event.preventDefault()
    if (hasPlan) setConfirming(true)
    else generate()
  }

  return (
    <form className="generate" onSubmit={handleSubmit}>
      <label htmlFor="wanted">使いたい食材（5つまで・なくてもOK）</label>
      <input id="wanted" value={text} maxLength={200} placeholder="キャベツ、豚、もやし" onChange={(e) => setText(e.target.value)} />
      <p className="conditions">
        {[
          `${user.familySize}人分`,
          ...(user.dislikedIngredients.length > 0 ? [`${user.dislikedIngredients.join('・')}なし`] : []),
          user.noSpicy ? '辛いものなし' : '辛いものあり',
          user.weekdayMaxMinutes ? `平日は1品${user.weekdayMaxMinutes}分まで` : '時間の上限なし',
          user.adventurousPerWeek ? `変わり種は週${user.adventurousPerWeek}品まで` : '変わり種なし',
        ].map((condition) => <span key={condition}>{condition}</span>)}
        <Link to="/settings">条件を変える</Link>
      </p>
      {confirming ? (
        <div className="confirm" role="alert">
          <p>{isThisWeek ? '今日から日曜まで' : '来週'}の献立を、全部作り直しますか？</p>
          <button type="button" onClick={generate} disabled={sending}>{sending ? '作っています…' : '作り直す'}</button>
          <button type="button" className="button-quiet" onClick={() => setConfirming(false)} disabled={sending}>やめる</button>
        </div>
      ) : (
        <button type="submit" className="button-wide" disabled={sending}>
          {sending ? '作っています…' : hasPlan ? 'おまかせで作り直す' : 'おまかせで献立を作る'}
        </button>
      )}
      {error && <p className="error" role="alert">{error}</p>}
    </form>
  )
}
