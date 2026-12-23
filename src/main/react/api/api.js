import axios from 'axios'

const client = axios.create({
    baseURL: '/api',
    headers: { Accept: 'application/json' },
    withCredentials: true
})

export function errorMessage(error) {
    const status = error.status
    const guidance = {
        400: '입력값을 확인해 주세요.',
        401: '로그인이 필요합니다.',
        403: '요청 권한이 없습니다.',
        404: '요청한 데이터를 찾을 수 없습니다.',
        409: '중복 또는 참조 관계를 확인해 주세요.',
        429: '잠시 후 다시 시도해 주세요.'
    }
    return error.message || guidance[status] || '요청에 실패했습니다. 잠시 후 다시 시도해 주세요.'
}

export async function request(method, path, data, params) {
    try {
        const mutation = ['POST', 'PATCH', 'DELETE', 'PUT'].includes(method)
        let headers
        if (mutation) {
            const csrf = await client.get('/auth/csrf')
            if (typeof csrf.data?.csrf_token !== 'string' || !csrf.data.csrf_token) {
                throw { status: 0, message: '요청 인증 값을 받지 못했습니다.' }
            }
            headers = { 'X-CSRF-TOKEN': csrf.data.csrf_token }
        }
        const response = await client.request({
            method, url: path, data, params, headers, ...(path === '/ai/chat' ? { timeout: 280000 } : path === '/ml/analyses' && method === 'POST' ? { timeout: 140000 } : {})
        })
        if (response.status === 204) return null
        if (!response.headers['content-type']?.includes('application/json')) {
            throw { status: response.status, message: '서버에서 JSON 응답을 받지 못했습니다. 연동 상태를 확인해 주세요.' }
        }
        return response.data
    } catch (error) {
        if (!error.response) {
            if (typeof error.status === 'number') throw error
            throw { status: 0, message: '서버 연결에 실패했습니다.' }
        }
        const body = error.response.data
        if (body?.code === 'UNAUTHENTICATED' && typeof window !== 'undefined') {
            window.dispatchEvent(new Event('hearing-session-expired'))
        }
        throw {
            status: error.response.status,
            code: typeof body?.code === 'string' ? body.code : null,
            message: typeof body?.message === 'string' ? body.message : '',
            fields: body?.field_errors
        }
    }
}

export function resourceId(value) {
    if (typeof value !== 'string' || !/^[1-9][0-9]{0,18}$/.test(value) ||
        (value.length === 19 && value > '9223372036854775807')) {
        throw { status: 400, message: '올바른 문자열 ID를 입력해 주세요.' }
    }
    return value
}
