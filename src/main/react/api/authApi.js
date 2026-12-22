import { request } from './api.js'

export const authApi = {
    session: () => request('GET', '/auth/session'),
    signup: body => request('POST', '/members', body),
    me: () => request('GET', '/members/me'),
    changeName: body => request('PATCH', '/members/me', body),
    changeEmail: body => request('PATCH', '/members/me/email', body),
    withdraw: () => request('DELETE', '/members/me')
}
