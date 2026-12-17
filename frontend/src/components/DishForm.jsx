import { useState } from 'react'
import IngredientRows from './IngredientRows'
import { newRow } from './ingredientRow'

const MAIN_TYPES = [
  { value: 'MEAT', label: '肉' },
  { value: 'FISH', label: '魚' },
  { value: 'OTHER', label: 'その他（卵・豆腐など）' },
]

/** 料理の登録と編集で共通の入力欄。dish が無ければ新しい料理 */
export default function DishForm({ dish, categories, genres, submitLabel, onSubmit }) {
  const [values, setValues] = useState({
    name: dish?.name ?? '',
    categoryId: dish?.categoryId ?? categories[0].id,
    genreIds: dish?.genres.map((g) => g.id) ?? [],
    cookMinutes: dish?.cookMinutes ?? '',
    spicy: dish?.spicy ?? false,
    mainType: dish?.mainType ?? 'MEAT',
    steps: dish?.steps ?? '',
    memo: dish?.memo ?? '',
    recipeUrl: dish?.recipeUrl ?? '',
  })
  const [rows, setRows] = useState(() =>
    dish?.ingredients.length ? dish.ingredients.map((line) => newRow(line.name, line.amount)) : [newRow(), newRow(), newRow()])
  const [error, setError] = useState('')
  const [sending, setSending] = useState(false)

  const change = (name, value) => setValues((current) => ({ ...current, [name]: value }))
  const isMainDish = categories.find((c) => c.id === values.categoryId)?.name === '主菜'

  function toggleGenre(id) {
    change('genreIds', values.genreIds.includes(id) ? values.genreIds.filter((g) => g !== id) : [...values.genreIds, id])
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    setSending(true)
    try {
      await onSubmit({
        ...values,
        cookMinutes: Number(values.cookMinutes),
        mainType: isMainDish ? values.mainType : null,
        ingredients: rows.map(({ name, amount }) => ({ name, amount })),
      })
    } catch (e) {
      setError(e.message)
      setSending(false)
    }
  }

  return (
    <form className="dish-form" onSubmit={handleSubmit}>
      <label htmlFor="name">料理名</label>
      <input id="name" value={values.name} maxLength={50} required onChange={(e) => change('name', e.target.value)} />

      <fieldset className="segments">
        <legend>種類</legend>
        {categories.map((c) => (
          <label key={c.id}>
            <input type="radio" name="category" checked={values.categoryId === c.id} onChange={() => change('categoryId', c.id)} />
            <span>{c.name}</span>
          </label>
        ))}
      </fieldset>

      {isMainDish && (
        <>
          <label htmlFor="mainType">メインの材料</label>
          <select id="mainType" value={values.mainType} onChange={(e) => change('mainType', e.target.value)}>
            {MAIN_TYPES.map((t) => <option key={t.value} value={t.value}>{t.label}</option>)}
          </select>
          <p className="hint">おまかせ献立で、肉や魚が続かないようにするために使います</p>
        </>
      )}

      <label htmlFor="cookMinutes">調理時間（分）</label>
      <input id="cookMinutes" className="input-short" type="number" inputMode="numeric" min={1} max={600} required
        value={values.cookMinutes} onChange={(e) => change('cookMinutes', e.target.value)} />

      <label className="check">
        <input type="checkbox" checked={values.spicy} onChange={(e) => change('spicy', e.target.checked)} />
        辛い料理
      </label>

      <fieldset className="chips">
        <legend>ジャンル（いくつでも）</legend>
        {genres.map((g) => (
          <label key={g.id}>
            <input type="checkbox" checked={values.genreIds.includes(g.id)} onChange={() => toggleGenre(g.id)} />
            <span>{g.name}</span>
          </label>
        ))}
      </fieldset>

      <IngredientRows rows={rows} onChange={setRows} />
      <p className="hint">4人分の量を「200g」「1/2個」「大さじ2」のように書くと、栄養も計算します</p>

      <label htmlFor="steps">作り方</label>
      <textarea id="steps" rows={6} maxLength={2000} value={values.steps} onChange={(e) => change('steps', e.target.value)} />
      <p className="hint">1行に1つずつ書くと、番号が付きます</p>

      <label htmlFor="memo">メモ</label>
      <textarea id="memo" rows={3} maxLength={500} value={values.memo} onChange={(e) => change('memo', e.target.value)} />

      <label htmlFor="recipeUrl">参考レシピのURL</label>
      <input id="recipeUrl" type="url" maxLength={500} placeholder="https://" value={values.recipeUrl}
        onChange={(e) => change('recipeUrl', e.target.value)} />

      {error && <p className="error" role="alert">{error}</p>}
      <button type="submit" className="button-wide" disabled={sending}>{sending ? '送信中…' : submitLabel}</button>
    </form>
  )
}
