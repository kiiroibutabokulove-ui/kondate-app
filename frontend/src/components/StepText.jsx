import { useState } from 'react'
import { cookingWords } from '../data/cookingWords'

// 「粗いみじん切り」を「みじん切り」より先に見つけるため、長い言葉から順に並べる
const words = Object.keys(cookingWords).sort((a, b) => b.length - a.length)
// 「まぶ」だけで切れないように、「まぶす」「まぶし」の送りがなも1文字まで含める
const pattern = new RegExp(`((?:${words.join('|')})[るりすしむみてた]?)`)

const explain = (word) => cookingWords[words.find((w) => word.startsWith(w))]

/** 作り方の1手順。料理の言葉を押すと、説明が下に出る */
export default function StepText({ text }) {
  const [opened, setOpened] = useState(null)

  return (
    <>
      {text.split(pattern).map((part, i) =>
        i % 2 === 1 ? ( // 区切った奇数番目が、見つかった言葉
          <button key={i} type="button" className="word" aria-expanded={opened === part}
            onClick={() => setOpened(opened === part ? null : part)}>{part}</button>
        ) : part,
      )}
      <span role="status">
        {opened && <span className="word-note"><b>{opened}</b>{explain(opened)}</span>}
      </span>
    </>
  )
}
