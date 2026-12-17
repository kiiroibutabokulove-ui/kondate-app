import { request } from './client'

/** week は 'this'（今週）か 'next'（来週） */
export const generatePlan = (week, ingredients) => request('POST', `/api/plans/generate?week=${week}`, { ingredients })
export const saveSettings = (settings) => request('PUT', '/api/me/settings', settings)
