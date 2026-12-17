import { BALANCE_ITEMS, LEVEL_WORDS, balanceWords } from '../data/nutrition'
import NutritionAmounts from './NutritionAmounts'

/** 1日分の献立の栄養。ふだんは1行だけ見せて、押すとくわしく開く */
export default function MealBalance({ meal }) {
  if (!meal.nutrition) {
    return <p className="meal-unknown">「{meal.unknownDishes.join('」「')}」の栄養が分からないため、計算できません</p>
  }
  return (
    <details className="meal">
      <summary>
        1人分 <b>{Math.round(meal.nutrition.kcal)}</b> kcal<span className="meal-words">{balanceWords(meal.balance)}</span>
      </summary>
      <ul className="balance">
        {BALANCE_ITEMS.map(({ key, label, min, max }) => {
          const { percent, level } = meal.balance[key]
          return (
            <li key={key}>
              <span className="balance-label">{label}</span>
              <span><b>{percent}%</b> {LEVEL_WORDS[level]}</span>
              <span className="balance-bar" aria-hidden="true">
                <span className="balance-goal" style={{ left: `${min}%`, width: `${max - min}%` }} />
                <span className="balance-now" style={{ left: `${percent}%` }} />
              </span>
              <span className="hint">目標 {min}〜{max}%</span>
            </li>
          )
        })}
      </ul>
      <NutritionAmounts nutrition={meal.nutrition} />
      {meal.riceAdded && <p className="hint">ごはん1杯（150g）を足して計算しています</p>}
    </details>
  )
}
