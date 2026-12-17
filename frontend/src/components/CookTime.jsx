/** 調理時間。時短の料理は色を付ける */
export default function CookTime({ dish }) {
  return (
    <span className={dish.quick ? 'cook-time quick' : 'cook-time'}>
      <b>{dish.cookMinutes}</b>分{dish.quick && <span className="visually-hidden">（時短）</span>}
    </span>
  )
}
