const WEEKS = [
  { value: 'this', label: '今週' },
  { value: 'next', label: '来週' },
]

/** 今週と来週の切りかえ */
export default function WeekTabs({ week, onChange }) {
  return (
    <fieldset className="segments">
      <legend className="visually-hidden">週</legend>
      {WEEKS.map((w) => (
        <label key={w.value}>
          <input type="radio" name="week" checked={week === w.value} onChange={() => onChange(w.value)} />
          <span>{w.label}</span>
        </label>
      ))}
    </fieldset>
  )
}
