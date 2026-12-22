import { request } from './api.js'

export const authApi = {
    session: () => request('GET', '/auth/session'),
    login: body => request('POST', '/auth/login', body),
    logout: () => request('POST', '/auth/logout'),
    signup: body => request('POST', '/members', body),
    me: () => request('GET', '/members/me'),
    changeName: body => request('PATCH', '/members/me', body),
    changeEmail: body => request('PATCH', '/members/me/email', body),
    changePassword: body => request('PATCH', '/members/me/password', body),
    withdraw: () => request('DELETE', '/members/me')
}
