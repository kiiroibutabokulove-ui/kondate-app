import { request } from './client'

export const createDish = (dish) => request('POST', '/api/dishes', dish)
export const updateDish = (id, dish) => request('PUT', `/api/dishes/${id}`, dish)
export const deleteDish = (id) => request('DELETE', `/api/dishes/${id}`)
