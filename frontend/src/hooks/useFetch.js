import { useEffect, useState } from 'react'
import { request } from '../api/client'

/** 画面を開いた時にデータを取ってくる。path が変わったら取り直す */
export function useFetch(path) {
  const [result, setResult] = useState({ path: null, data: null, error: null })

  useEffect(() => {
    let ignore = false // 古い通信の返事が、あとから届いても使わない
    request('GET', path)
      .then((data) => !ignore && setResult({ path, data, error: null }))
      .catch((error) => !ignore && setResult({ path, data: null, error }))
    return () => {
      ignore = true
    }
  }, [path])

  // 取り直している間は、前のデータを出したまま loading だけ true にする
  // 画面の操作でデータが変わったら、setData で入れ替える
  // （保存を待つ間に別の週へ移っていたら、今の画面のデータは変えない）
  const setData = (data) => setResult((now) => (now.path === path ? { path, data, error: null } : now))
  return { data: result.data, error: result.error, loading: result.path !== path, setData }
}
