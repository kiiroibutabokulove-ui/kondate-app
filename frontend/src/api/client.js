// バックエンドとの通信は、すべてこのファイルの request を通す

export class ApiError extends Error {
  constructor(status, message) {
    super(message)
    this.status = status
  }
}

let notifySessionExpired = () => {}

/** ログインの期限が切れた時に呼ぶ関数を登録する */
export function setSessionExpiredHandler(handler) {
  notifySessionExpired = handler
}

function readCsrfToken() {
  const cookie = document.cookie.split('; ').find((c) => c.startsWith('XSRF-TOKEN='))
  return cookie ? decodeURIComponent(cookie.slice('XSRF-TOKEN='.length)) : null
}

async function send(path, options) {
  try {
    return await fetch(path, options)
  } catch {
    throw new ApiError(0, 'サーバーにつながりません。少し待ってからもう一度お試しください')
  }
}

export async function request(method, path, body) {
  const headers = {}

  // データを変える通信には、CSRFトークンを付ける
  if (method !== 'GET') {
    if (!readCsrfToken()) await send('/api/csrf')
    headers['X-XSRF-TOKEN'] = readCsrfToken() ?? ''
  }
  if (body !== undefined) headers['Content-Type'] = 'application/json'

  const response = await send(path, {
    method,
    headers,
    body: body === undefined ? undefined : JSON.stringify(body),
  })

  // 返事が空（204）の時や、JSONでない時は null になる
  const data = await response.json().catch(() => null)
  if (response.ok) return data

  if (response.status === 401) notifySessionExpired()
  throw new ApiError(response.status, data?.message ?? 'うまくいきませんでした。もう一度お試しください')
}
