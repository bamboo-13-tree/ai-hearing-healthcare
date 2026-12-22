import test from 'node:test'
import assert from 'node:assert/strict'
import { resourceId, errorMessage } from '../../main/react/api/api.js'
import { initialValues, payload, resources, validateResource } from '../../main/react/pages/resourceFields.js'
import { signupPayload, passwordChangePayload } from '../../main/react/pages/accountFields.js'

test('external identifiers preserve Long precision and reject invalid values', () => {
    assert.equal(resourceId('9223372036854775807'), '9223372036854775807')
    for (const id of [9007199254740992, '9223372036854775808', '01', '0', '-1', '1e5', '1/2']) {
        assert.throws(() => resourceId(id))
    }
})

test('PATCH omits unchanged and read-only fields, serializes clear and changed values', () => {
    const fields = resources.feedbacks.fields
    const original = initialValues(fields, { hearing_aid_id: '9223372036854775807', setting_id: '12',
        usage_log_id: null, satisfaction_score: 4, content: 'before', feedback_date: '2026-12-22' })
    const changed = { ...original, hearing_aid_id: '5', setting_id: '', satisfaction_score: '5' }
    assert.deepEqual(payload(fields, changed, original), { setting_id: null, satisfaction_score: 5 })
    assert.deepEqual(payload(fields, original, original), {})
})

test('POST uses actual JSON field names and preserves large reference strings', () => {
    const fields = resources.feedbacks.fields
    const values = { ...initialValues(fields), hearing_aid_id: '9223372036854775807', satisfaction_score: '5', feedback_date: '2026-12-22' }
    assert.deepEqual(payload(fields, values), { hearing_aid_id: '9223372036854775807', satisfaction_score: 5, feedback_date: '2026-12-22' })
})

test('decimal and integer inputs reject out-of-range, exponent, fractional integer and scale violations', () => {
    const fields = resources.settings.fields
    const valid = { ...initialValues(fields), volume_level: '25.5000', noise_reduction_level: '100', setting_at: '2026-12-22T10:00' }
    assert.deepEqual(payload(fields, valid), { volume_level: 25.5, noise_reduction_level: 100, setting_at: '2026-12-22T10:00:00' })
    for (const volume_level of ['100.01', '12.345', '1e1', '-1', 'NaN']) assert.throws(() => payload(fields, { ...valid, volume_level }))
    const feedback = { ...initialValues(resources.feedbacks.fields), hearing_aid_id: '1', satisfaction_score: '4.0', feedback_date: '2026-12-22' }
    assert.throws(() => payload(resources.feedbacks.fields, feedback))
})

test('required, length and allowlisted enum validation', () => {
    const fields = resources.products.fields
    const valid = { ...initialValues(fields), manufacturer: 'fixture', product_name: 'fixture', model_name: 'fixture', hearing_aid_type: 'RIC' }
    assert.equal(payload(fields, valid).status, 'ACTIVE')
    assert.throws(() => payload(fields, { ...valid, manufacturer: '' }))
    assert.throws(() => payload(fields, { ...valid, model_name: 'a'.repeat(101) }))
    assert.throws(() => payload(fields, { ...valid, hearing_aid_type: 'INVALID' }))
})

test('hearing aid reference mode and PATCH switch are mutually exclusive', () => {
    assert.doesNotThrow(() => validateResource('aids', { product_id: '9' }))
    assert.doesNotThrow(() => validateResource('aids', { manufacturer: 'a', model_name: 'b' }))
    assert.throws(() => validateResource('aids', { product_id: '9', manufacturer: 'a', model_name: 'b' }))
    assert.doesNotThrow(() => validateResource('aids', { product_id: '9', manufacturer: null, model_name: null }, { manufacturer: 'a', model_name: 'b' }))
})

test('usage intervals and hearing-result policy are checked before sending', () => {
    assert.throws(() => validateResource('usages', { started_at: '2026-12-22T12:00:00', ended_at: '2026-12-22T11:00:00' }))
    assert.doesNotThrow(() => validateResource('results', { measurement_method: 'AIR', frequency_hz: 8000, result_status: 'MEASURED', hearing_threshold: 35, output_limit_db: 100 }))
    assert.throws(() => validateResource('results', { measurement_method: 'BONE', frequency_hz: 8000, result_status: 'MEASURED', hearing_threshold: 35 }))
    assert.throws(() => validateResource('results', { measurement_method: 'AIR', frequency_hz: 1000, result_status: 'NO_RESPONSE', hearing_threshold: 35 }))
    assert.doesNotThrow(() => validateResource('results', { measurement_method: 'AIR', frequency_hz: 1000, result_status: 'NO_RESPONSE', hearing_threshold: null }))
})

test('resource permissions and response error guidance reflect existing contract', () => {
    assert.equal(resources.products.public, true)
    assert.equal(resources.products.writer, 'ADMIN')
    assert.equal(resources.aids.writer, 'USER')
    assert.equal(resources.analyses.deleteOnly, true)
    assert.equal(resources.recommendations.readOnly, true)
    assert.match(errorMessage({ status: 401 }), /로그인/)
    assert.match(errorMessage({ status: 409 }), /참조/)
    assert.equal(errorMessage({ status: 400, message: '서버 오류' }), '서버 오류')
})

test('signup preserves Unicode password exactly and normalizes only approved identity fields', () => {
    const password = ' ' + '가😀'.repeat(7) + ' '
    const input = { login_id: ' Test_01 ', member_name: ' 테스트 ', email: ' FIXTURE@EXAMPLE.TEST ', password, password_confirm: password }
    assert.deepEqual(signupPayload(input), { login_id: 'test_01', member_name: '테스트', email: 'fixture@example.test', password, password_confirm: password })
    for (const invalid of ['가'.repeat(14), '😀'.repeat(129), ' '.repeat(15)]) {
        assert.throws(() => signupPayload({ ...input, password: invalid, password_confirm: invalid }))
    }
    assert.throws(() => signupPayload({ ...input, password_confirm: password.trim() }))
})

test('password change preserves original Unicode and rejects mismatches and unchanged values', () => {
    const current_password = '  Fixture password 15! 🔒  '
    const new_password = '  변경 비밀번호 fixture 15! 🎧  '
    const valid = { current_password, new_password, new_password_confirm: new_password }
    assert.deepEqual(passwordChangePayload(valid), valid)
    assert.throws(() => passwordChangePayload({ ...valid, new_password_confirm: new_password.trim() }))
    assert.throws(() => passwordChangePayload({ ...valid, new_password: current_password, new_password_confirm: current_password }))
})

test('every implemented CRUD form only permits the corresponding approved DTO fields', () => {
    const expected = {
        products: 'manufacturer product_name model_name hearing_aid_type description status',
        aids: 'product_id manufacturer model_name nickname ear_side purchase_date status',
        settings: 'volume_level noise_reduction_level program_name memo setting_at',
        usages: 'setting_id started_at ended_at environment_type noise_level memo',
        statuses: 'battery_level device_status error_code symptom measured_at',
        tests: 'test_type test_date test_provider result_summary memo',
        results: 'ear_side frequency_hz hearing_threshold measurement_method result_status output_limit_db',
        feedbacks: 'hearing_aid_id setting_id usage_log_id satisfaction_score content feedback_date',
        notices: 'title content status', faqs: 'category question answer display_order status',
        inquiries: 'category title content', company: 'title content display_order status',
        analyses: '', recommendations: ''
    }
    for (const [key, names] of Object.entries(expected)) {
        assert.equal(resources[key].fields.map(field => field.name).join(' '), names)
    }
})
