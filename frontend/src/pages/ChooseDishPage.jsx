import { useEffect, useState } from 'react'
import { Link, useLocation, useNavigate, useParams, useSearchParams } from 'react-router'
import { changeItem } from '../api/plans'
import DishFilter from '../components/DishFilter'
import DishRow from '../components/DishRow'
import { useFetch } from '../hooks/useFetch'

/** 献立の1品を、一覧から選んで変える。種類は、変える欄に合わせて決まっている */
export default function ChooseDishPage() {
  const { itemId } = useParams()
  const { state } = useLocation()
  const navigate = useNavigate()
  const [params, setParams] = useSearchParams()
  const { data: dishes, error, loading } = useFetch(`/api/dishes?${params}`)
  const [sending, setSending] = useState(false)
  const [changeError, setChangeError] = useState('')
  const back = state?.back ?? { path: '/', label: '献立にもどる' }
  const backState = { date: state?.date }
  const category = params.get('category') ?? ''

  // 献立の下の方から来ても、一覧の先頭から見せる
  useEffect(() => {
    window.scrollTo(0, 0)
  }, [])

  function changeFilter(name, value) {
    const next = new URLSearchParams(params)
    if (value) next.set(name, value)
    else next.delete(name)
    setParams(next, { replace: true, state })
  }

  async function choose(dish) {
    setSending(true)
    setChangeError('')
    try {
      await changeItem(itemId, dish.id)
      navigate(back.path, { replace: true, state: backState })
    } catch (e) {
      setChangeError(e.message)
      window.scrollTo(0, 0) // お知らせは上に出る
      setSending(false)
    }
  }

  return (
    <>
      <p className="back"><Link to={back.path} state={backState}>{back.label}</Link></p>
      <h1>{state?.title ?? '料理'}を選ぶ</h1>
      {state?.current && <p>今は「{state.current}」です。料理を押すと、入れ替わります。</p>}
      <DishFilter params={params} onChange={changeFilter} fixedCategory />

      {changeError && <p className="error choose-error" role="alert">{changeError}</p>}
      {error && <p className="error" role="alert">{error.message}</p>}
      {!dishes && loading && <p>読み込み中…</p>}
      {dishes && (
        <>
          <div className="result-row">
            <p role="status">{dishes.length}品</p>
            {params.size > 1 && (
              <button type="button" className="button-text"
                onClick={() => setParams({ category }, { replace: true, state })}>条件を消す</button>
            )}
          </div>
          {dishes.length === 0 && <p>条件に合う料理がありません。条件を減らしてください。</p>}
          <ul className="dish-list">
            {dishes.map((dish) => (
              <li key={dish.id}>
                <button type="button" onClick={() => choose(dish)} disabled={sending}><DishRow dish={dish} /></button>
              </li>
            ))}
          </ul>
        </>
      )}
    </>
  )
}
