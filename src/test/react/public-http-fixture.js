import { createServer } from 'node:http'

// Read-only UI fixture. It supplies no authenticated session and performs no DB work.
const product = {
    product_id: '9223372036854775807', product_name: '테스트 보청기',
    manufacturer: '테스트 제조사', model_name: 'TEST', hearing_aid_type: 'RIC',
    description: '공개 화면 검증용 데이터', status: 'ACTIVE'
}
const notice = { notice_id: '1', title: '검증용 공지', content: '공개 공지 상세', status: 'PUBLISHED' }

export function publicFixtureServer() {
    return createServer((req, res) => {
        const path = new URL(req.url, 'http://localhost').pathname
        let status = 200
        let body
        if (req.method !== 'GET') {
            status = 403
            body = { code: 'FORBIDDEN', message: '테스트 fixture는 조회만 허용합니다.' }
        } else if (path === '/api/products') body = [product]
        else if (path === '/api/products/' + product.product_id) body = product
        else if (path === '/api/notices') body = [notice]
        else if (path === '/api/notices/1') body = notice
        else if (path === '/api/faqs') body = []
        else if (path === '/api/company-info') {
            status = 500
            body = { code: 'INTERNAL_SERVER_ERROR', message: '서버 처리 중 오류가 발생했습니다.' }
        } else {
            status = 404
            body = { code: 'RESOURCE_NOT_FOUND', message: '요청한 데이터를 찾을 수 없습니다.' }
        }
        res.writeHead(status, { 'Content-Type': 'application/json; charset=utf-8' })
        res.end(JSON.stringify(body))
    })
}
