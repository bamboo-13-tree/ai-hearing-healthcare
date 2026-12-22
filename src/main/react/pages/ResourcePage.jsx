import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { resourceApi } from '../api/resourceApi.js'
import { request, resourceId } from '../api/api.js'
import { ErrorMessage, FormFields } from '../components/FormFields.jsx'
import { fieldLabels, initialValues, payload, resources, validateResource } from './resourceFields.js'

const labels = { ...fieldLabels, product_id: '상품 ID', hearing_aid_id: '보청기 ID', created_at: '등록 시각', updated_at: '수정 시각', verified_fault_status: '검증 상태', analysis_type: '분석 유형', learning_type: '학습 유형', model_version: '모델 버전', data_source: '데이터 출처', analyzed_at: '분석 시각', analysis_id: '분석 ID' }
const display = value => value == null ? '—' : typeof value === 'object' ? JSON.stringify(value, null, 2) : String(value)

export function Details({ record, fields = [] }) {
    const localLabels = Object.fromEntries(fields.map(field => [field.name, field.label]))
    return <dl className="detail-grid">{Object.entries(record).map(([name, value]) =>
        <div key={name}><dt>{localLabels[name] || labels[name] || name}</dt><dd>{display(value)}</dd></div>)}</dl>
}

export default function ResourcePage({ resourceKey, session }) {
    const { id } = useParams()
    const config = resources[resourceKey]
    const navigate = useNavigate()
    let path
    try { path = config.path || (resourceKey === 'results' ? '/hearing-tests/' : '/hearing-aids/') + resourceId(id) + '/' + config.nested }
    catch (error) { return <ErrorMessage error={error} /> }
    return <ResourceView key={resourceKey + path} {...{ resourceKey, session, config, path, navigate }} />
}

function ResourceView({ resourceKey, session, config, path, navigate }) {
    const [rows, setRows] = useState(null)
    const [detail, setDetail] = useState(null)
    const [editing, setEditing] = useState(null)
    const [values, setValues] = useState({})
    const [error, setError] = useState(null)
    const [busy, setBusy] = useState(false)
    const [message, setMessage] = useState('')
    const [generation, setGeneration] = useState(0)
    const [answer, setAnswer] = useState(null)
    const [answerText, setAnswerText] = useState('')
    const [references, setReferences] = useState({})
    const [filter, setFilter] = useState('')
    const [appliedFilter, setAppliedFilter] = useState('')
    const canWrite = session.authenticated && session.role === config.writer && !config.readOnly
    const canEdit = canWrite && !config.deleteOnly && (resourceKey !== 'inquiries' || detail?.status === 'WAITING') &&
        (resourceKey !== 'statuses' || detail?.verified_fault_status === 'UNVERIFIED')
    const canDelete = canWrite && (resourceKey !== 'inquiries' || detail?.status === 'WAITING')

    function handleError(failure) {
        setError(failure)
        if (failure.status === 401 && !config.public) navigate('/login')
        if (failure.status === 404) { setDetail(null); setEditing(null); setGeneration(n => n + 1) }
    }

    useEffect(() => {
        let active = true
        setRows(null)
        const params = appliedFilter && resourceKey === 'analyses' ? { analysis_type: appliedFilter } :
            appliedFilter && resourceKey === 'recommendations' ? { hearing_aid_id: appliedFilter } : undefined
        resourceApi.list(path, params).then(result => {
            if (active) {
                if (!Array.isArray(result)) setError({ message: '목록 응답 형식이 올바르지 않습니다.' })
                else setRows(result)
            }
        }).catch(failure => { if (active) { setError(failure); if (failure.status === 401 && !config.public) navigate('/login') } })
        return () => { active = false }
    }, [path, generation, config.public, navigate, resourceKey, appliedFilter])

    const referenceAid = resourceKey === 'feedbacks' ? (values.hearing_aid_id || detail?.hearing_aid_id) : null
    useEffect(() => {
        if (!editing) return
        let active = true
        const queries = []
        if (resourceKey === 'aids') queries.push(['product_id', '/products', 'product_id', 'product_name'])
        if (resourceKey === 'feedbacks') {
            queries.push(['hearing_aid_id', '/hearing-aids', 'hearing_aid_id', 'nickname'])
            if (referenceAid) {
                try {
                    const aidPath = '/hearing-aids/' + resourceId(referenceAid)
                    queries.push(['setting_id', aidPath + '/settings', 'setting_id', 'setting_at'], ['usage_log_id', aidPath + '/usage-logs', 'usage_log_id', 'started_at'])
                } catch (failure) { setError(failure) }
            }
        }
        if (resourceKey === 'usages') queries.push(['setting_id', path.replace(/\/usage-logs$/, '/settings'), 'setting_id', 'setting_at'])
        setReferences({})
        Promise.all(queries.map(async ([name, url, idName, titleName]) => {
            const data = await resourceApi.list(url)
            return [name, data.map(row => ({ id: resourceId(row[idName]), label: (row[titleName] || row[idName]) + ' (' + row[idName] + ')' }))]
        })).then(options => { if (active) setReferences(Object.fromEntries(options)) })
            .catch(failure => { if (active) setError(failure) })
        return () => { active = false }
    }, [resourceKey, editing, referenceAid, path])

    async function select(row) {
        setBusy(true); setError(null); setEditing(null); setMessage(''); setAnswer(null); setAnswerText('')
        try {
            const found = await resourceApi.get(path, row[config.id])
            setDetail(found)
            if (resourceKey === 'inquiries' && found.status === 'ANSWERED') {
                const result = await request('GET', path + '/' + resourceId(found[config.id]) + '/answer')
                setAnswer(result); setAnswerText(result.content)
            }
        } catch (failure) { handleError(failure) }
        finally { setBusy(false) }
    }

    function start(mode) {
        setError(null); setMessage('')
        setValues(initialValues(config.fields, mode === 'edit' ? detail : null))
        setEditing(mode)
    }

    function changeValues(update) {
        setValues(previous => {
            const next = update(previous)
            if (resourceKey === 'feedbacks' && previous.hearing_aid_id !== next.hearing_aid_id) {
                next.setting_id = ''
                next.usage_log_id = ''
            }
            return next
        })
    }

    async function save(event) {
        event.preventDefault()
        setBusy(true); setError(null); setMessage('')
        try {
            const body = payload(config.fields, values, editing === 'edit' ? initialValues(config.fields, detail) : null)
            if (editing === 'edit' && Object.keys(body).length === 0) { setEditing(null); setMessage('변경된 내용이 없습니다.'); return }
            validateResource(resourceKey, body, editing === 'edit' ? detail : {})
            const saved = editing === 'edit' ? await resourceApi.patch(path, detail[config.id], body) : await resourceApi.create(path, body)
            setDetail(saved); setEditing(null); setGeneration(n => n + 1); setMessage('저장되었습니다.')
            if (!(resourceKey === 'products' && saved.status === 'INACTIVE')) {
                setDetail(await resourceApi.get(path, saved[config.id]))
            }
        } catch (failure) { handleError(failure) }
        finally { setBusy(false) }
    }

    async function remove() {
        if (!window.confirm('선택한 데이터를 삭제하시겠습니까?')) return
        setBusy(true); setError(null)
        try {
            await resourceApi.remove(path, detail[config.id])
            setDetail(null); setEditing(null); setAnswer(null); setGeneration(n => n + 1); setMessage('삭제되었습니다.')
        } catch (failure) { handleError(failure) }
        finally { setBusy(false) }
    }

    async function handleAnswer(method) {
        if (method === 'DELETE' && !window.confirm('답변을 삭제하시겠습니까?')) return
        if (method !== 'DELETE' && !answerText.trim()) { setError({ message: '답변을 입력해 주세요.' }); return }
        setBusy(true); setError(null)
        try {
            const result = await request(method, path + '/' + resourceId(detail[config.id]) + '/answer',
                method === 'DELETE' ? undefined : { content: answerText })
            setAnswer(result); setAnswerText(result?.content || '')
            setDetail(await resourceApi.get(path, detail[config.id])); setGeneration(n => n + 1)
            setMessage('답변이 반영되었습니다.')
        } catch (failure) { handleError(failure) }
        finally { setBusy(false) }
    }

    async function currentSetting() {
        setBusy(true); setError(null); setEditing(null)
        try { setDetail(await request('GET', path + '/current')) }
        catch (failure) { handleError(failure) }
        finally { setBusy(false) }
    }

    function filterList(event) {
        event.preventDefault()
        setError(null)
        try {
            if (resourceKey === 'recommendations' && filter) resourceId(filter)
            setAppliedFilter(filter); setDetail(null); setEditing(null)
        } catch (failure) { setError(failure) }
    }

    return <>
        <div className="page-heading"><div><h1>{config.title}</h1><p>{config.public ? '공개 정보를 확인하세요.' : '등록된 기록과 상세 정보를 관리하세요.'}</p></div>
            <div className="d-flex gap-2 flex-wrap">
                <button className="btn btn-outline-secondary" disabled={busy} onClick={() => { setError(null); setGeneration(n => n + 1); if (detail && !editing) select(detail) }}>새로고침</button>
                {resourceKey === 'settings' && <button className="btn btn-outline-primary" disabled={busy} onClick={currentSetting}>최신 설정</button>}
                {canWrite && !config.deleteOnly && <button className="btn btn-primary" disabled={busy} onClick={() => start('create')}>등록</button>}
            </div>
        </div>
        {resourceKey === 'tests' && <p className="mb-3"><a href="https://www.phonak.com/ko-kr/온라인-청력-검사" target="_blank" rel="noopener noreferrer">포낙 온라인 청력 검사 안내 ↗</a> · 검사 결과는 직접 등록해 주세요.</p>}
        {['analyses', 'recommendations'].includes(resourceKey) && <p className="alert alert-info">교육용 모델 결과 여부를 확인해 주세요. 분석·추천 결과는 의료적 진단이나 보청기 자동 적용에 사용되지 않습니다.</p>}
        {resourceKey === 'products' && session.role === 'ADMIN' && <p className="alert alert-info">현재 상품 조회 API는 ACTIVE 상품만 반환합니다. 비활성 상품의 전체 관리자 조회는 후속 연동이 필요합니다.</p>}
        <ErrorMessage error={error} />
        {message && <p className="alert alert-success" role="status">{message}</p>}
        <section className="surface">
            <div className="section-heading"><h2>목록</h2>{rows && <span>{rows.length}건</span>}</div>
            {['analyses','recommendations'].includes(resourceKey) && <form onSubmit={filterList} className="d-flex gap-2 align-items-end mb-3">
                <div><label className="form-label" htmlFor="resource-filter">{resourceKey === 'analyses' ? '분석 유형' : '보청기 ID'}</label>
                    {resourceKey === 'analyses' ? <select className="form-select" id="resource-filter" value={filter} onChange={e => setFilter(e.target.value)}>
                        <option value="">전체</option>{['NOISE_ENVIRONMENT_CLASSIFICATION','HEARING_CHANGE_PREDICTION','HEARING_AID_SETTING_RECOMMENDATION','HEARING_AID_ANOMALY_DETECTION','HEARING_CHANGE_PATTERN','USER_ENVIRONMENT_ANALYSIS','ABNORMAL_USAGE_PATTERN'].map(type => <option key={type}>{type}</option>)}
                    </select> : <input id="resource-filter" className="form-control" inputMode="numeric" value={filter} onChange={e => setFilter(e.target.value)} />}
                </div><button className="btn btn-outline-primary" type="submit">조회</button>
            </form>}
            {rows === null ? <p className="empty" role="status">{error ? '목록을 불러오지 못했습니다.' : '불러오는 중입니다.'}</p> : rows.length === 0 ? <p className="empty">등록된 데이터가 없습니다.</p> :
            <div className="table-responsive"><table className="table align-middle mb-0"><thead><tr>{config.columns.map(column => <th key={column}>{config.fields.find(field => field.name === column)?.label || labels[column] || column}</th>)}<th>상세</th></tr></thead>
                <tbody>{rows.map(row => <tr key={row[config.id]}>{config.columns.map(column => <td key={column}>{display(row[column])}</td>)}<td><button className="btn btn-sm btn-outline-primary" disabled={busy} onClick={() => select(row)}>보기</button></td></tr>)}</tbody>
            </table></div>}
        </section>
        {editing && <section className="surface mt-4"><h2>{editing === 'create' ? '등록' : '수정'}</h2><form onSubmit={save}>
            <FormFields fields={config.fields} values={values} setValues={changeValues} disabled={busy} editing={editing === 'edit'} references={references} />
            <div className="form-actions"><button disabled={busy} className="btn btn-primary" type="submit">{busy ? '저장 중…' : '저장'}</button><button type="button" disabled={busy} className="btn btn-outline-secondary" onClick={() => setEditing(null)}>취소</button></div>
        </form></section>}
        {detail && !editing && <section className="surface mt-4">
            <div className="section-heading"><h2>상세 정보</h2><div className="d-flex gap-2">
                {canEdit && !config.deleteOnly && <button className="btn btn-outline-primary" disabled={busy} onClick={() => start('edit')}>수정</button>}
                {canDelete && <button className="btn btn-outline-danger" disabled={busy} onClick={remove}>삭제</button>}
            </div></div>
            <Details record={detail} fields={config.fields} />
            {resourceKey === 'aids' && <div className="d-flex gap-2 flex-wrap">{[['settings','설정'],['usage-logs','사용 기록'],['status-logs','상태 기록']].map(([suffix, title]) => <Link key={suffix} className="btn btn-outline-primary" to={'/hearing-aids/' + detail[config.id] + '/' + suffix}>{title}</Link>)}</div>}
            {resourceKey === 'tests' && <Link className="btn btn-outline-primary" to={'/hearing-tests/' + detail[config.id] + '/results'}>검사 결과</Link>}
            {resourceKey === 'inquiries' && <div className="mt-4"><h3>문의 답변</h3>
                {answer ? <Details record={answer} /> : <p>답변 대기 중입니다.</p>}
                {session.role === 'ADMIN' && <><label htmlFor="answer" className="form-label">답변 내용</label><textarea id="answer" className="form-control" value={answerText} onChange={e => setAnswerText(e.target.value)} disabled={busy} />
                    <div className="form-actions"><button className="btn btn-primary" disabled={busy} onClick={() => handleAnswer(answer ? 'PATCH' : 'POST')}>답변 저장</button>{answer && <button className="btn btn-outline-danger" disabled={busy} onClick={() => handleAnswer('DELETE')}>답변 삭제</button>}</div></>}
            </div>}
        </section>}
    </>
}
