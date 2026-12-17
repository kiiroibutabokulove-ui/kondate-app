import { useSearchParams } from 'react-router'
import { generatePlan } from '../api/plans'
import GenerateForm from '../components/GenerateForm'
import NutritionNote from '../components/NutritionNote'
import PlanDay from '../components/PlanDay'
import { useFetch } from '../hooks/useFetch'

const WEEKS = [
  { value: 'this', label: '今週' },
  { value: 'next', label: '来週' },
]

/** 1週間の献立（トップの画面） */
export default function HomePage() {
  const [params, setParams] = useSearchParams()
  const week = params.get('week') === 'next' ? 'next' : 'this'
  const { data: plan, error, loading, setData } = useFetch(`/api/plans?week=${week}`)

  const days = plan?.days ?? []
  const comingDays = days.filter((day) => !day.past)
  const pastDays = days.filter((day) => day.past && day.items.some((item) => item.dish))
  const back = { path: week === 'next' ? '/?week=next' : '/', label: '献立にもどる' }

  async function handleGenerate(ingredients) {
    setData(await generatePlan(week, ingredients))
  }

  return (
    <>
      <h1>1週間の献立</h1>
      <fieldset className="segments">
        <legend className="visually-hidden">週</legend>
        {WEEKS.map((w) => (
          <label key={w.value}>
            <input type="radio" name="week" checked={week === w.value}
              onChange={() => setParams(w.value === 'next' ? { week: 'next' } : {}, { replace: true })} />
            <span>{w.label}</span>
          </label>
        ))}
      </fieldset>

      {error && <p className="error" role="alert">{error.message}</p>}
      {loading && <p>読み込み中…</p>}
      {!loading && plan && (
        <>
          <GenerateForm key={week} hasPlan={days.length > 0} isThisWeek={week === 'this'} onGenerate={handleGenerate} />
          <div role="status">
            {plan.unusedIngredients.length > 0 && (
              <p className="tip">「{plan.unusedIngredients.join('」「')}」は、条件に合う料理が見つからず入れられませんでした。</p>
            )}
            {plan.hasRepeat && <p className="tip">同じ料理が2回以上入っています。気になる時は、料理の「変える」で変えられます。</p>}
          </div>
          {comingDays.map((day, i) => (
            <PlanDay key={day.date} day={day} isToday={week === 'this' && i === 0} back={back} onChanged={setData} />
          ))}
          {days.length > 0 && (
            <>
              <p className="hint">バランスの目標は、1日の食事全体のものです。夕食だけで毎日ぴったりにしなくても大丈夫です。</p>
              <NutritionNote />
            </>
          )}
          {pastDays.length > 0 && (
            <details className="past-days">
              <summary>過ぎた日の献立</summary>
              {pastDays.map((day) => <PlanDay key={day.date} day={day} back={back} />)}
            </details>
          )}
        </>
      )}
    </>
  )
}
