import { useEffect, useRef, useState } from 'react'
import { Link, useLocation } from 'react-router'
import ChangeDish from './ChangeDish'
import CookTime from './CookTime'
import MealBalance from './MealBalance'

const WEEKDAYS = ['日', '月', '火', '水', '木', '金', '土']

/** 1日分の献立。主菜を大きく、その下に副菜と汁物を並べる。過ぎた日は変えられない */
export default function PlanDay({ day, isToday, back, onChanged }) {
  const { state } = useLocation()
  const section = useRef(null)
  const [changingId, setChangingId] = useState(null)
  const changing = day.items.find((item) => item.id === changingId)
  const [year, month, date] = day.date.split('-').map(Number)
  const weekday = WEEKDAYS[new Date(year, month - 1, date).getDay()]
  const dayLabel = `${month}/${date}（${weekday}）`
  const isReturned = state?.date === day.date

  // 料理を選んで戻ってきた時は、その日の所を見せる
  useEffect(() => {
    if (isReturned) section.current.scrollIntoView()
  }, [isReturned])

  return (
    <section ref={section} className={isToday ? 'plan-day today' : 'plan-day'}>
      <h2>
        {dayLabel}{isToday && <span className="today-mark">今日</span>}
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
                <span>なし</span>
              </div>
            )}
            {!day.past && (
              <button type="button" className="button-text" aria-expanded={item.id === changingId}
                aria-label={`${item.categoryName}を${item.dish ? '変える' : '決める'}`}
                onClick={() => setChangingId(item.id === changingId ? null : item.id)}>
                {item.dish ? '変える' : '決める'}
              </button>
            )}
          </li>
        ))}
      </ul>
      {changing && (
        <ChangeDish key={changing.id} item={changing} date={day.date} dayLabel={dayLabel} back={back}
          onChanged={onChanged} onClose={() => setChangingId(null)} />
      )}
      {day.meal && <MealBalance meal={day.meal} />}
    </section>
  )
}
