import { resourceId } from '../api/api.js'

const field = (name, label, options = {}) => ({ name, label, type: 'text', ...options })
const required = (name, label, max) => field(name, label, { required: true, max })
const optional = (name, label, max) => field(name, label, { nullable: true, max })
const choice = (name, label, values, options = {}) => field(name, label, { type: 'select', values, ...options })
const number = (name, label, min, max, options = {}) => field(name, label, { type: 'number', min, max, ...options })
const id = (name, label, options = {}) => field(name, label, { type: 'id', ...options })
const date = (name, label, options = {}) => field(name, label, { type: 'date', ...options })
const datetime = (name, label) => field(name, label, { type: 'datetime-local', required: true })
const active = choice('status', '상태', ['ACTIVE', 'INACTIVE'], { default: 'ACTIVE' })
const visibility = choice('status', '공개 상태', ['PUBLISHED', 'HIDDEN'], { default: 'PUBLISHED' })
const ear = choice('ear_side', '착용 귀', ['LEFT', 'RIGHT'], { required: true })
const category = choice('category', '분류', ['ACCOUNT', 'HEARING_AID', 'HEARING_TEST', 'AI_ML', 'OTHER'], { required: true })
const displayOrder = number('display_order', '표시 순서', 0, 2147483647, { integer: true, default: '0' })
const content = (name, label, mandatory = false) => field(name, label, { type: 'textarea', required: mandatory, nullable: !mandatory })

export const resources = {
    products: { title: '보청기 상품', id: 'product_id', path: '/products', public: true, writer: 'ADMIN',
        columns: ['product_name', 'manufacturer', 'model_name', 'hearing_aid_type', 'status'],
        fields: [required('manufacturer', '제조사', 100), required('product_name', '상품명', 100), required('model_name', '모델명', 100),
            choice('hearing_aid_type', '유형', ['BTE', 'RIC', 'ITE', 'ITC', 'CIC', 'IIC', 'OTHER'], { required: true }),
            content('description', '상품 설명'), active] },
    aids: { title: '내 보청기', id: 'hearing_aid_id', path: '/hearing-aids', writer: 'USER',
        columns: ['nickname', 'manufacturer', 'model_name', 'ear_side', 'status'],
        fields: [id('product_id', '상품 ID', { nullable: true }), optional('manufacturer', '직접 입력 제조사', 100),
            optional('model_name', '직접 입력 모델명', 100), optional('nickname', '별명', 50), ear,
            date('purchase_date', '구매일', { nullable: true }), active] },
    settings: { title: '보청기 설정', id: 'setting_id', nested: 'settings', writer: 'USER',
        columns: ['setting_at', 'program_name', 'volume_level', 'noise_reduction_level'],
        fields: [number('volume_level', '음량', 0, 100, { required: true }), number('noise_reduction_level', '소음 감소', 0, 100, { required: true }),
            optional('program_name', '프로그램', 50), optional('memo', '메모', 500), datetime('setting_at', '설정 시각')] },
    usages: { title: '사용 기록', id: 'usage_log_id', nested: 'usage-logs', writer: 'USER',
        columns: ['started_at', 'ended_at', 'environment_type', 'noise_level'],
        fields: [id('setting_id', '설정 ID', { nullable: true }), datetime('started_at', '시작 시각'), datetime('ended_at', '종료 시각'),
            choice('environment_type', '환경', ['QUIET', 'CONVERSATION', 'NOISY', 'OTHER', 'UNKNOWN'], { nullable: true }),
            number('noise_level', '소음 수준(dB)', 0, 140, { nullable: true }), optional('memo', '메모', 500)] },
    statuses: { title: '상태 기록', id: 'status_log_id', nested: 'status-logs', writer: 'USER',
        columns: ['measured_at', 'device_status', 'battery_level', 'verified_fault_status'],
        fields: [number('battery_level', '배터리 잔량', 0, 100, { nullable: true }), choice('device_status', '기기 상태', ['NORMAL', 'ABNORMAL', 'UNKNOWN'], { required: true }),
            optional('error_code', '오류 코드', 50), optional('symptom', '증상', 500), datetime('measured_at', '측정 시각')] },
    tests: { title: '청력검사', id: 'hearing_test_id', path: '/hearing-tests', writer: 'USER',
        columns: ['test_date', 'test_type', 'test_provider', 'result_summary'],
        fields: [choice('test_type', '검사 유형', ['ONLINE', 'PROFESSIONAL'], { required: true }), date('test_date', '검사일', { required: true }),
            optional('test_provider', '검사 기관', 100), content('result_summary', '결과 요약'), optional('memo', '메모', 500)] },
    results: { title: '청력검사 결과', id: 'hearing_test_result_id', nested: 'results', writer: 'USER',
        columns: ['ear_side', 'frequency_hz', 'hearing_threshold', 'measurement_method', 'result_status'],
        fields: [ear, number('frequency_hz', '주파수(Hz)', 1, 8000, { integer: true, required: true }),
            number('hearing_threshold', '청력 역치(dB)', -10, 120, { nullable: true }),
            choice('measurement_method', '측정 방식', ['AIR', 'BONE'], { required: true }),
            choice('result_status', '결과 상태', ['MEASURED', 'NO_RESPONSE'], { default: 'MEASURED' }),
            number('output_limit_db', '출력 한계(dB)', -10, 120, { nullable: true })] },
    feedbacks: { title: '사용자 피드백', id: 'feedback_id', path: '/feedbacks', writer: 'USER',
        columns: ['feedback_date', 'hearing_aid_id', 'satisfaction_score', 'content'],
        fields: [id('hearing_aid_id', '보청기 ID', { required: true, createOnly: true }), id('setting_id', '설정 ID', { nullable: true }),
            id('usage_log_id', '사용 기록 ID', { nullable: true }), number('satisfaction_score', '만족도', 1, 5, { required: true, integer: true }),
            content('content', '피드백'), date('feedback_date', '작성일', { required: true })] },
    notices: { title: '공지사항', id: 'notice_id', path: '/notices', public: true, writer: 'ADMIN',
        columns: ['title', 'created_at', 'status'], fields: [required('title', '제목', 200), content('content', '내용', true), visibility] },
    faqs: { title: '자주 묻는 질문', id: 'faq_id', path: '/faqs', public: true, writer: 'ADMIN',
        columns: ['category', 'question', 'display_order', 'status'], fields: [category, required('question', '질문', 500), content('answer', '답변', true), displayOrder, visibility] },
    inquiries: { title: '문의', id: 'inquiry_id', path: '/inquiries', writer: 'USER',
        columns: ['category', 'title', 'status', 'created_at'], fields: [category, required('title', '제목', 200), content('content', '내용', true)] },
    company: { title: '회사 소개', id: 'company_info_id', path: '/company-info', public: true, writer: 'ADMIN',
        columns: ['title', 'display_order', 'status'], fields: [required('title', '제목', 200), content('content', '내용', true), displayOrder, visibility] },
    analyses: { title: '분석 이력', id: 'analysis_id', path: '/ml/analyses', writer: 'USER', deleteOnly: true,
        columns: ['analysis_type', 'learning_type', 'model_version', 'data_source', 'analyzed_at'], fields: [] },
    recommendations: { title: '추천 결과', id: 'recommendation_id', path: '/recommendations', readOnly: true,
        columns: ['hearing_aid_id', 'analysis_id', 'volume_level', 'noise_reduction_level', 'created_at'], fields: [] }
}

export const fieldLabels = Object.fromEntries(Object.values(resources).flatMap(resource => resource.fields.map(f => [f.name, f.label])))

export function initialValues(fields, record = null) {
    return Object.fromEntries(fields.map(f => [f.name, record ? (record[f.name] == null ? '' : String(record[f.name])) : (f.default ?? '')]))
}

export function payload(fields, values, original = null) {
    const body = {}
    for (const f of fields) {
        if (original && f.createOnly) continue
        const raw = values[f.name] ?? ''
        if (original && raw === original[f.name]) continue
        if (raw === '') {
            if (original && f.nullable) body[f.name] = null
            else if (f.required || original) throw { message: f.label + '을(를) 입력해 주세요.' }
            continue
        }
        if (f.type === 'id') body[f.name] = resourceId(raw)
        else if (f.type === 'number') {
            const pattern = f.integer ? /^-?\d+$/ : /^-?\d+(\.\d+)?$/
            if (!pattern.test(raw) || (!f.integer && (raw.split('.')[1] || '').replace(/0+$/, '').length > 2)) {
                throw { message: f.label + '의 숫자 형식을 확인해 주세요.' }
            }
            const value = Number(raw)
            if (!Number.isFinite(value) || value < f.min || value > f.max) throw { message: f.label + '의 범위를 확인해 주세요.' }
            body[f.name] = value
        } else {
            if (!raw.trim() || (f.max && [...raw].length > f.max)) throw { message: f.label + '의 길이와 입력값을 확인해 주세요.' }
            if (f.type === 'select' && !f.values.includes(raw)) throw { message: f.label + '의 선택값을 확인해 주세요.' }
            body[f.name] = f.type === 'datetime-local' && raw.length === 16 ? raw + ':00' : raw
        }
    }
    return body
}

export function validateResource(key, body, previous = {}) {
    const value = { ...previous, ...body }
    if (key === 'aids' && (value.product_id ? value.manufacturer || value.model_name : !value.manufacturer || !value.model_name)) {
        throw { message: '상품 ID 또는 직접 입력 제조사·모델명 중 한 방식만 선택해 주세요.' }
    }
    if (key === 'usages' && value.started_at >= value.ended_at) throw { message: '종료 시각은 시작 시각 이후여야 합니다.' }
    if (key === 'results') {
        const frequencies = value.measurement_method === 'BONE' ? [250, 500, 1000, 2000, 4000] : [250, 500, 1000, 2000, 3000, 4000, 6000, 8000]
        if (!frequencies.includes(value.frequency_hz)) throw { message: '측정 방식에 맞는 주파수를 입력해 주세요.' }
        if ((value.result_status === 'NO_RESPONSE') !== (value.hearing_threshold == null)) throw { message: '결과 상태와 청력 역치를 확인해 주세요.' }
        if (value.hearing_threshold != null && value.output_limit_db != null && value.hearing_threshold > value.output_limit_db) throw { message: '역치는 출력 한계를 넘을 수 없습니다.' }
    }
}
