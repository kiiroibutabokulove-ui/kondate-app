import { useState } from 'react'
import { Link, useSearchParams } from 'react-router'
import { request } from '../api/client'
import { checkBought } from '../api/plans'
import { useAuth } from '../components/AuthContext'
import ShoppingItem from '../components/ShoppingItem'
import ShoppingMemo from '../components/ShoppingMemo'
import WeekTabs from '../components/WeekTabs'
import { useFetch } from '../hooks/useFetch'

const SEASONINGS = '調味料・油・粉'

/** 1週間分の買い物リスト。売り場ごとに並べ、買った物に印を付ける */
export default function ShoppingPage() {
  const { familySize } = useAuth().user
  const [params, setParams] = useSearchParams()
  const week = params.get('week') === 'next' ? 'next' : 'this'
  const path = `/api/plans/shopping-list?week=${week}`
  const { data: list, error, loading, setData } = useFetch(path)
  const [hideBought, setHideBought] = useState(false)
  const [checkError, setCheckError] = useState('')

  const items = list?.sections.flatMap((section) => section.items) ?? []
  const left = items.filter((item) => !item.bought).length
  const sections = (list?.sections ?? [])
    .map((section) => ({ ...section, items: section.items.filter((item) => !hideBought || !item.bought) }))
    .filter((section) => section.items.length > 0)

  async function handleCheck(target, bought) {
    setCheckError('')
    // 売り場で待たせないよう、先に画面を変えてから保存する
    setData({
      ...list,
      sections: list.sections.map((section) => ({
        ...section,
        items: section.items.map((item) => (item.ingredientId === target.ingredientId ? { ...item, bought } : item)),
      })),
    })
    try {
      await checkBought(week, target.ingredientId, bought)
    } catch (e) {
      setCheckError(`「${target.name}」の印を保存できませんでした。${e.message}`)
      request('GET', path).then(setData).catch(() => {}) // 保存されている状態に戻す
    }
  }

  return (
    <>
      <h1>買い物リスト</h1>
      <ShoppingMemo />

      <h2>献立の材料</h2>
      <WeekTabs week={week} onChange={(w) => setParams(w === 'next' ? { week: 'next' } : {}, { replace: true })} />

      {error && <p className="error" role="alert">{error.message}</p>}
      {loading && <p>読み込み中…</p>}
      {!loading && list && items.length === 0 && (
        <p>
          {list.planned ? '買う物はありません。' : `${week === 'this' ? '今週' : '来週'}の献立がまだありません。`}
          <Link to={week === 'next' ? '/?week=next' : '/'}>献立を見る</Link>
        </p>
      )}
      {!loading && items.length > 0 && (
        <>
          <div className="result-row">
            <p role="status">{left === 0 ? '全部そろいました' : `あと${left}点（全部で${items.length}点）`}</p>
            <label className="check">
              <input type="checkbox" checked={hideBought} onChange={(e) => setHideBought(e.target.checked)} />
              買った物をかくす
            </label>
          </div>
          <p className="hint">
            {week === 'this' ? `今日から日曜までの、${familySize}人分の材料です。過ぎた日の分は入りません。` : `${familySize}人分の材料です。`}
          </p>
          {sections.map((section) => (
            <section key={section.shop} className="shop">
              <h2>{section.shop}</h2>
              {section.shop === SEASONINGS && <p className="hint">家にある物は、先に印を付けておくと買いすぎを防げます。</p>}
              <ul>
                {section.items.map((item) => (
                  <ShoppingItem key={item.ingredientId} item={item} onCheck={handleCheck}
                    showSingleUse={section.shop === SEASONINGS} />
                ))}
              </ul>
            </section>
          ))}
          <p className="hint">おかずと一緒に食べるごはんの米は、入っていません。</p>
        </>
      )}
      {checkError && <p className="error toast" role="alert">{checkError}</p>}
    </>
  )
}
