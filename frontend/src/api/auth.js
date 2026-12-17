import { request } from './client'

export const fetchMe = () => request('GET', '/api/me')
export const signup = (username, password) => request('POST', '/api/signup', { username, password })
export const login = (username, password) => request('POST', '/api/login', { username, password })
export const logout = () => request('POST', '/api/logout')
