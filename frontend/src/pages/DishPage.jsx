import { useState } from 'react'
import { Link, useLocation, useNavigate, useParams } from 'react-router'
import { deleteDish } from '../api/dishes'
import { useAuth } from '../components/AuthContext'
import CookTime from '../components/CookTime'
import IngredientList from '../components/IngredientList'
import NutritionAmounts from '../components/NutritionAmounts'
import NutritionNote from '../components/NutritionNote'
import StepText from '../components/StepText'
import { useFetch } from '../hooks/useFetch'

/** レシピは4人分で書く決まり */
const RECIPE_SERVINGS = 4

/** 料理の詳細。材料と作り方を見る */
export default function DishPage() {
  const { id } = useParams()
  const { familySize } = useAuth().user
  const { state } = useLocation()
  const navigate = useNavigate()
  const { data: dish, error, loading } = useFetch(`/api/dishes/${id}?forFamily=true`)
  const [confirming, setConfirming] = useState(false)
  const [deleting, setDeleting] = useState(false)
  const [deleteError, setDeleteError] = useState('')
  const back = state?.back ?? { path: '/dishes', label: '料理の一覧にもどる' }

  async function handleDelete() {
    setDeleting(true)
    setDeleteError('')
    try {
      await deleteDish(id)
      navigate(back.path, { replace: true })
    } catch (e) {
      setDeleteError(e.message)
      setDeleting(false)
    }
  }

  if (loading) return <p>読み込み中…</p>
  return (
    <>
      <p className="back"><Link to={back.path}>{back.label}</Link></p>
      {error && <p className="error" role="alert">{error.message}</p>}
      {dish && (
        <article>
          <div className="title-row">
            <h1>{dish.name}</h1>
            <CookTime dish={dish} />
          </div>
          <p className="dish-tags">
            <span>{dish.categoryName}</span>
            {dish.genres.map((genre) => <span key={genre.id}>{genre.name}</span>)}
            {dish.spicy && <span className="tag-spicy">辛い</span>}
            {dish.taste && <span className="tag-mine">変わり種</span>}
            {dish.mine && <span className="tag-mine">うちの料理</span>}
          </p>

          {dish.taste && <p className="taste"><b>どんな味？</b>{dish.taste}</p>}

          <h2>材料（{familySize}人分）</h2>
          {familySize !== RECIPE_SERVINGS && (
            <p className="hint">
              {RECIPE_SERVINGS}人分のレシピから計算した目安です。火の通る時間は、量に合わせて様子を見てください。
              {dish.mine && dish.steps && `作り方の文は、書いた時のまま（${RECIPE_SERVINGS}人分）です。`}
            </p>
          )}
          {dish.ingredients.length === 0 ? <p>まだ書かれていません。</p> : (
            <IngredientList ingredients={dish.ingredients} />
          )}

          <h2>作り方</h2>
          {dish.steps ? (
            <ol className="steps">
              {dish.steps.split('\n').filter((s) => s.trim()).map((step, i) => <li key={i}><StepText text={step} /></li>)}
            </ol>
          ) : <p>まだ書かれていません。</p>}

          {dish.tip && <p className="tip"><b>コツ</b>{dish.tip}</p>}

          {dish.ingredients.length > 0 && (
            <>
              <h2>栄養（1人分）</h2>
              {dish.nutrition.nutrition ? <NutritionAmounts nutrition={dish.nutrition.nutrition} /> : (
                <p>「{dish.nutrition.unknownIngredients.join('」「')}」の量か栄養が分からないため、計算できません。</p>
              )}
              <NutritionNote />
            </>
          )}

          {dish.memo && (
            <>
              <h2>メモ</h2>
              <p className="memo">{dish.memo}</p>
            </>
          )}
          {dish.recipeUrl && (
            <p><a href={dish.recipeUrl} target="_blank" rel="noreferrer">参考レシピを開く</a></p>
          )}

          {dish.mine && (
            <div className="actions">
              {confirming ? (
                <>
                  <p>「{dish.name}」を削除しますか？ 元には戻せません。</p>
                  <button type="button" className="button-danger" onClick={handleDelete} disabled={deleting}>削除する</button>
                  <button type="button" className="button-quiet" onClick={() => setConfirming(false)} disabled={deleting}>やめる</button>
                </>
              ) : (
                <>
                  <Link className="button" to={`/dishes/${id}/edit`} state={state}>編集する</Link>
                  <button type="button" className="button-quiet" onClick={() => setConfirming(true)}>削除</button>
                </>
              )}
              {deleteError && <p className="error" role="alert">{deleteError}</p>}
            </div>
          )}
        </article>
      )}
    </>
  )
}
