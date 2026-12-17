import { useState } from 'react'
import { request } from '../api/client'
import { addMemos, checkMemo, removeBoughtMemos } from '../api/memos'
import { useFetch } from '../hooks/useFetch'

const PATH = '/api/shopping-memos'

/** 献立のほかに買う物のメモ。今週・来週には分けない */
export default function ShoppingMemo() {
  const { data: memos, error: loadError, setData } = useFetch(PATH)
  const [names, setNames] = useState('')
  const [sending, setSending] = useState(false)
  const [error, setError] = useState('')

  async function update(action) {
    setError('')
    setSending(true)
    try {
      setData(await action())
      return true
    } catch (e) {
      setError(e.message)
      return false
    } finally {
      setSending(false)
    }
  }

  async function handleAdd(event) {
    event.preventDefault()
    if (await update(() => addMemos(names))) setNames('')
  }

  async function handleCheck(target, bought) {
    setError('')
    // 売り場で待たせないよう、先に画面を変えてから保存する
    setData(memos.map((memo) => (memo.id === target.id ? { ...memo, bought } : memo)))
    try {
      await checkMemo(target.id, bought)
    } catch (e) {
      setError(`「${target.name}」の印を保存できませんでした。${e.message}`)
      request('GET', PATH).then(setData).catch(() => {}) // 保存されている状態に戻す
    }
  }

  return (
    <section className="shop shop-memo">
      <h2><label htmlFor="memo">買い物メモ</label></h2>
      <form className="shop-memo-form" onSubmit={handleAdd}>
        <input id="memo" value={names} onChange={(e) => setNames(e.target.value)}
          placeholder="例：洗剤、牛乳" maxLength={200} required aria-describedby="memo-hint" />
        <button type="submit" disabled={sending}>足す</button>
      </form>
      <p id="memo-hint" className="hint">「、」で区切ると、まとめて足せます</p>
      {(error || loadError) && <p className="error" role="alert">{error || loadError.message}</p>}
      {memos?.length > 0 && (
        <ul>
          {memos.map((memo) => (
            <li key={memo.id} className={memo.bought ? 'bought' : undefined}>
              <label>
                <input type="checkbox" checked={memo.bought} onChange={(e) => handleCheck(memo, e.target.checked)} />
                <b className="shop-name">{memo.name}</b>
              </label>
            </li>
          ))}
        </ul>
      )}
      {memos?.some((memo) => memo.bought) && (
        <button type="button" className="button-quiet" disabled={sending} onClick={() => update(removeBoughtMemos)}>
          印を付けたメモを消す
        </button>
      )}
    </section>
  )
}
