import test from 'node:test'
import assert from 'node:assert/strict'
import { publicFixtureServer } from './public-http-fixture.js'

test('Vite forwards public HTTP lists, detail string ID, empty data, failures and read-only boundary', async () => {
    const server = publicFixtureServer()
    await new Promise((resolve, reject) => {
        server.once('error', reject)
        server.listen(8088, 'localhost', resolve)
    })
    try {
        const base = 'http://localhost:5174/api'
        const products = await fetch(base + '/products')
        assert.equal(products.status, 200)
        const [product] = await products.json()
        assert.equal(product.product_id, '9223372036854775807')
        const detail = await fetch(base + '/products/' + product.product_id)
        assert.equal(detail.status, 200)
        assert.deepEqual(await detail.json(), product)
        assert.equal((await (await fetch(base + '/notices')).json()).length, 1)
        assert.deepEqual(await (await fetch(base + '/faqs')).json(), [])
        const failure = await fetch(base + '/company-info')
        assert.equal(failure.status, 500)
        assert.equal((await failure.json()).code, 'INTERNAL_SERVER_ERROR')
        assert.equal((await fetch(base + '/auth/session')).status, 404)
        assert.equal((await fetch(base + '/products', { method: 'POST' })).status, 403)
    } finally {
        await new Promise(resolve => server.close(resolve))
    }
})
