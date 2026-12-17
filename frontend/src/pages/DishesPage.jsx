import { Link, useSearchParams } from 'react-router'
import DishFilter from '../components/DishFilter'
import DishRow from '../components/DishRow'
import { useFetch } from '../hooks/useFetch'

/** 料理の一覧。絞り込みの条件はURLに持たせ、詳細から戻っても残るようにする */
export default function DishesPage() {
  const [params, setParams] = useSearchParams()
  const query = params.size > 0 ? `?${params}` : ''
  const { data: dishes, error, loading } = useFetch(`/api/dishes${query}`)

  function changeFilter(name, value) {
    const next = new URLSearchParams(params)
    if (value) next.set(name, value)
    else next.delete(name)
    setParams(next, { replace: true })
  }

  return (
    <>
      <div className="title-row">
        <h1>料理を探す</h1>
        <Link className="button" to="/dishes/new">料理を登録</Link>
      </div>
      <DishFilter params={params} onChange={changeFilter} />

      {error && <p className="error" role="alert">{error.message}</p>}
      {!dishes && loading && <p>読み込み中…</p>}
      {dishes && (
        <>
          <div className="result-row">
            <p role="status">{dishes.length}品</p>
            {query && <button type="button" className="button-text" onClick={() => setParams({}, { replace: true })}>条件を消す</button>}
          </div>
          {dishes.length === 0 && <p>条件に合う料理がありません。条件を減らすか、料理を登録してください。</p>}
          <ul className="dish-list">
            {dishes.map((dish) => (
              <li key={dish.id}>
                <Link to={`/dishes/${dish.id}`} state={{ back: { path: `/dishes${query}`, label: '料理の一覧にもどる' } }}>
                  <DishRow dish={dish} />
                </Link>
              </li>
            ))}
          </ul>
        </>
      )}
    </>
  )
}
