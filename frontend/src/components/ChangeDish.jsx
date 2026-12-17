import { useState } from 'react'
import { Link } from 'react-router'
import { changeItem, changeItemAtRandom } from '../api/plans'

/** 献立の1品を変えるためのボタン。dayLabel は「12/21（月）」のような日付 */
export default function ChangeDish({ item, date, dayLabel, back, onChanged, onClose }) {
  const [sending, setSending] = useState(false)
  const [error, setError] = useState('')

  async function send(change) {
    setSending(true)
    setError('')
    try {
      onChanged(await change())
    } catch (e) {
      setError(e.message)
    } finally {
      setSending(false)
    }
  }

  return (
    <div className="change" role="group" aria-label={`${dayLabel}の${item.categoryName}を変える`}>
      <p role="status">{item.categoryName}：<b>{item.dish?.name ?? 'なし'}</b></p>
      <div className="change-buttons">
        <button type="button" disabled={sending} onClick={() => send(() => changeItemAtRandom(item.id))}>
          {item.dish ? '別のにする' : 'おまかせで決める'}
        </button>
        <Link className="button button-quiet" to={`/plan-items/${item.id}?category=${item.categoryId}`}
          state={{ back, date, title: `${dayLabel}の${item.categoryName}`, current: item.dish?.name }}>
          一覧から選ぶ
        </Link>
        {item.dish && (
          <button type="button" className="button-quiet" disabled={sending}
            onClick={() => send(() => changeItem(item.id, null))}>なしにする</button>
        )}
        <button type="button" className="button-quiet" onClick={onClose}>とじる</button>
      </div>
      {error && <p className="error" role="alert">{error}</p>}
    </div>
  )
}
