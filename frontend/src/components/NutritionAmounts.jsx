/** カロリーや、たんぱく質などの量（1人分） */
export default function NutritionAmounts({ nutrition }) {
  const amounts = [
    ['エネルギー', `${Math.round(nutrition.kcal)} kcal`],
    ['たんぱく質（P）', `${nutrition.protein.toFixed(1)} g`],
    ['脂質（F）', `${nutrition.fat.toFixed(1)} g`],
    ['炭水化物（C）', `${nutrition.carbohydrate.toFixed(1)} g`],
    ['塩分', `${nutrition.salt.toFixed(1)} g`],
    ['野菜', `${Math.round(nutrition.vegetable)} g`],
  ]
  return (
    <dl className="amounts">
      {amounts.map(([label, value]) => (
        <div key={label}>
          <dt>{label}</dt>
          <dd>{value}</dd>
        </div>
      ))}
    </dl>
  )
}
