import { amountGuide } from '../data/cookingWords'

/** 材料の一覧。材料を押すと、無い時の代わりが出る */
export default function IngredientList({ ingredients }) {
  const hasSubstitutes = ingredients.some((line) => line.substitutes.length > 0)

  return (
    <>
      {hasSubstitutes && <p className="hint">材料を押すと、無い時の代わりが見られます</p>}
      <ul className="ingredients">
        {ingredients.map((line) => (
          <li key={line.name}>
            {line.substitutes.length === 0 ? (
              <div className="ingredient-line"><span>{line.name}</span><span>{line.amount}</span></div>
            ) : (
              <details>
                <summary className="ingredient-line"><span>{line.name}</span><span>{line.amount}</span></summary>
                <dl className="substitutes">
                  {line.substitutes.map((s) => (
                    <div key={s.name}>
                      <dt>{s.name}</dt>
                      <dd>{s.note}</dd>
                    </div>
                  ))}
                </dl>
              </details>
            )}
          </li>
        ))}
      </ul>
      {hasSubstitutes && (
        <p className="hint">代わりを使うと、味や火の通り方が変わります。アレルギーのある方は、必ず食品の表示を確かめてください。</p>
      )}
      <details className="amount-guide">
        <summary>分量の目安（大さじ・少々など）</summary>
        <dl>
          {amountGuide.map(([name, note]) => (
            <div key={name}>
              <dt>{name}</dt>
              <dd>{note}</dd>
            </div>
          ))}
        </dl>
      </details>
    </>
  )
}
