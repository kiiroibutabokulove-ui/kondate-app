import { Link, useLocation, useNavigate, useParams } from 'react-router'
import { createDish, updateDish } from '../api/dishes'
import DishForm from '../components/DishForm'
import { useFetch } from '../hooks/useFetch'

/** 料理の登録と編集。URLに id があれば編集 */
export default function DishEditPage() {
  const { id } = useParams()
  return id ? <EditDish id={id} /> : <NewDish />
}

function NewDish() {
  const navigate = useNavigate()

  async function handleSubmit(values) {
    const saved = await createDish(values)
    navigate(`/dishes/${saved.id}`, { replace: true })
  }

  return (
    <>
      <h1>料理を登録</h1>
      <DishFormWithChoices submitLabel="登録する" onSubmit={handleSubmit} />
    </>
  )
}

function EditDish({ id }) {
  const navigate = useNavigate()
  const { state } = useLocation()
  const { data: dish, error, loading } = useFetch(`/api/dishes/${id}`)

  async function handleSubmit(values) {
    await updateDish(id, values)
    navigate(`/dishes/${id}`, { replace: true, state })
  }

  if (loading) return <p>読み込み中…</p>
  if (error) return <p className="error" role="alert">{error.message}</p>
  if (!dish.mine) return <p>最初から入っている料理は編集できません。<Link to={`/dishes/${id}`}>料理にもどる</Link></p>
  return (
    <>
      <h1>料理を編集</h1>
      <DishFormWithChoices dish={dish} submitLabel="保存する" onSubmit={handleSubmit} />
    </>
  )
}

/** 種類とジャンルの選択肢を取ってから、入力欄を出す */
function DishFormWithChoices(props) {
  const categories = useFetch('/api/categories')
  const genres = useFetch('/api/genres')
  const error = categories.error ?? genres.error

  if (error) return <p className="error" role="alert">{error.message}</p>
  if (!categories.data || !genres.data) return <p>読み込み中…</p>
  return <DishForm {...props} categories={categories.data} genres={genres.data} />
}
