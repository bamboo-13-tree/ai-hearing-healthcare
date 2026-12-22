import { request, resourceId } from './api.js'

export const resourceApi = {
    list: (path, params) => request('GET', path, undefined, params),
    get: (path, id) => request('GET', path + '/' + resourceId(id)),
    create: (path, body) => request('POST', path, body),
    patch: (path, id, body) => request('PATCH', path + '/' + resourceId(id), body),
    remove: (path, id) => request('DELETE', path + '/' + resourceId(id))
}
