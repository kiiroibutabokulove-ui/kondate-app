import { request } from './client'

/** week は 'this'（今週）か 'next'（来週） */
export const generatePlan = (week, ingredients) => request('POST', `/api/plans/generate?week=${week}`, { ingredients })
/** 献立の1品を変える。dishId が null なら「なし」にする */
export const changeItem = (itemId, dishId) => request('PUT', `/api/plans/items/${itemId}`, { dishId })
export const changeItemAtRandom = (itemId) => request('POST', `/api/plans/items/${itemId}/random`)
export const saveSettings = (settings) => request('PUT', '/api/me/settings', settings)
