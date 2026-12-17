import { Link } from 'react-router'
import CookTime from './CookTime'
import MealBalance from './MealBalance'

const WEEKDAYS = ['日', '月', '火', '水', '木', '金', '土']

/** 1日分の献立。主菜を大きく、その下に副菜と汁物を並べる */
export default function PlanDay({ day, isToday, back }) {
  const [year, month, date] = day.date.split('-').map(Number)
  const weekday = WEEKDAYS[new Date(year, month - 1, date).getDay()]

  return (
    <section className={isToday ? 'plan-day today' : 'plan-day'}>
      <h2>
        {month}/{date}（{weekday}）{isToday && <span className="today-mark">今日</span>}
      </h2>
      <ul className="plan-dishes">
        {day.items.map((item) => (
          <li key={item.id}>
            {item.dish ? (
              <Link to={`/dishes/${item.dish.id}`} state={{ back }}>
                <span className="plan-category">{item.categoryName}</span>
                <span className="dish-name">{item.dish.name}</span>
                {item.dish.taste && <span className="dish-taste">変わり種：{item.dish.taste}</span>}
                <CookTime dish={item.dish} />
              </Link>
            ) : (
              <div className="plan-empty">
                <span className="plan-category">{item.categoryName}</span>
                <span>まだ決まっていません</span>
              </div>
            )}
          </li>
        ))}
      </ul>
      {day.meal && <MealBalance meal={day.meal} />}
    </section>
  )
}
