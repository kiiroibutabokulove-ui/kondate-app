import { request } from './client'

/** 「洗剤、牛乳」のように、まとめて足せる。新しい一覧が返る */
export const addMemos = (names) => request('POST', '/api/shopping-memos', { names })
export const checkMemo = (id, bought) => request('PUT', `/api/shopping-memos/${id}`, { bought })
export const removeBoughtMemos = () => request('DELETE', '/api/shopping-memos/bought')
