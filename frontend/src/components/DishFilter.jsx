import { useFetch } from '../hooks/useFetch'

/** 料理の絞り込み。選んだ条件は params（URL）から読み、onChange(名前, 値) で変える。種類が決まっている時は fixedCategory を付ける */
export default function DishFilter({ params, onChange, fixedCategory = false }) {
  const categories = useFetch('/api/categories')
  const genres = useFetch('/api/genres')
  const category = params.get('category') ?? ''
  const ingredient = params.get('ingredient') ?? ''

  function handleSearch(event) {
    event.preventDefault()
    onChange('ingredient', new FormData(event.currentTarget).get('ingredient').trim())
  }

  return (
    <section className="filter" aria-label="絞り込み">
      <form className="filter-search" role="search" onSubmit={handleSearch}>
        {/* key を付けて、条件を消した時に入力欄も空に戻す */}
        <input key={ingredient} type="search" name="ingredient" defaultValue={ingredient}
          aria-label="材料で探す" placeholder="材料で探す（例：豚、キャベツ）" maxLength={50} />
        <button type="submit">探す</button>
      </form>

      {!fixedCategory && <fieldset className="segments">
        <legend className="visually-hidden">種類</legend>
        {[{ id: '', name: 'すべて' }, ...(categories.data ?? [])].map((c) => (
          <label key={c.id}>
            <input type="radio" name="category" checked={category === String(c.id)}
              onChange={() => onChange('category', String(c.id))} />
            <span>{c.name}</span>
          </label>
        ))}
      </fieldset>}

      <div className="filter-row">
        <select aria-label="ジャンル" value={params.get('genre') ?? ''} onChange={(e) => onChange('genre', e.target.value)}>
          <option value="">全ジャンル</option>
          {genres.data?.map((g) => <option key={g.id} value={g.id}>{g.name}</option>)}
        </select>
        <select aria-label="調理時間" value={params.get('maxMinutes') ?? ''} onChange={(e) => onChange('maxMinutes', e.target.value)}>
          <option value="">時間の指定なし</option>
          <option value="15">時短（15分以内）</option>
          <option value="30">30分以内</option>
        </select>
        <label className="check">
          <input type="checkbox" checked={params.get('spicy') === 'false'}
            onChange={(e) => onChange('spicy', e.target.checked ? 'false' : '')} />
          辛くないもの
        </label>
        <label className="check">
          <input type="checkbox" checked={params.get('adventurous') === 'true'}
            onChange={(e) => onChange('adventurous', e.target.checked ? 'true' : '')} />
          変わり種
        </label>
      </div>
      {(categories.error || genres.error) && (
        <p className="error" role="alert">{(categories.error ?? genres.error).message}</p>
      )}
    </section>
  )
}
