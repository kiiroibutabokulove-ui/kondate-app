import { useEffect, useState } from 'react'
import { useFetch } from '../hooks/useFetch'
import { splitWords } from '../data/splitWords'

const WAIT_MS = 500

/** 苦手な食材の入力欄。書くと、どの材料が外れるかが下に出る */
export default function DislikedField({ value, onChange }) {
  const [checked, setChecked] = useState(value)

  // 1文字ごとに通信しないよう、手が止まってから調べる
  useEffect(() => {
    const timer = setTimeout(() => setChecked(value), WAIT_MS)
    return () => clearTimeout(timer)
  }, [value])

  const words = splitWords(checked)
  return (
    <>
      <label htmlFor="disliked">苦手な食材（20個まで）</label>
      <input id="disliked" value={value} maxLength={300} placeholder="例：なす、きのこ" onChange={(e) => onChange(e.target.value)} />
      {words.length > 0 && <DislikedResult words={words} />}
      <p className="hint">
        この食材を使う料理を、おまかせで選びません。自分で選ぶ時は入れられます。
        加工品の中身までは分からないので、アレルギーのある方は必ず食品の表示を確かめてください。
      </p>
    </>
  )
}

function DislikedResult({ words }) {
  const query = words.map((word) => `words=${encodeURIComponent(word)}`).join('&')
  const { data, error } = useFetch(`/api/dishes/disliked-check?${query}`)
  if (error) return <p className="error" role="alert">{error.message}</p>
  if (!data) return null
  return (
    <div className="disliked-result" role="status">
      <ul>
        {data.matches.map(({ word, ingredients }) => (
          <li key={word}>
            <b>{word}</b>
            {ingredients.length > 0 ? ingredients.join('・') : '当てはまる材料がありません。書き方を変えてみてください'}
          </li>
        ))}
      </ul>
      <p>{data.allDishes}品のうち{data.excludedDishes}品が、おまかせで出なくなります</p>
    </div>
  )
}
