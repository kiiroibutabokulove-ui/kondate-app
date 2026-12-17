import { newRow } from './ingredientRow'

/** 材料の入力欄。行を足したり消したりできる */
export default function IngredientRows({ rows, onChange }) {
  const changeRow = (index, values) => onChange(rows.map((row, i) => (i === index ? { ...row, ...values } : row)))
  const addRow = () => onChange([...rows, newRow()])
  const removeRow = (index) => onChange(rows.filter((_, i) => i !== index))

  return (
    <fieldset className="ingredient-rows">
      <legend>材料</legend>
      {rows.map((row, i) => (
        <div key={row.key} className="ingredient-row">
          <input aria-label={`材料${i + 1}の名前`} placeholder="豚こま切れ肉" value={row.name} maxLength={50}
            onChange={(e) => changeRow(i, { name: e.target.value })} />
          <input aria-label={`材料${i + 1}の分量`} placeholder="400g" value={row.amount} maxLength={30}
            onChange={(e) => changeRow(i, { amount: e.target.value })} />
          <button type="button" className="button-quiet" aria-label={`材料${i + 1}を消す`} onClick={() => removeRow(i)}>×</button>
        </div>
      ))}
      <button type="button" className="button-quiet" onClick={addRow} disabled={rows.length >= 50}>材料を足す</button>
    </fieldset>
  )
}
