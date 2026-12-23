import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { request, resourceId } from '../api/api.js'
import { ErrorMessage } from '../components/FormFields.jsx'

const analyses = [
    ['noise-environment', '소음 환경 분류', 'NOISE_ENVIRONMENT_CLASSIFICATION'],
    ['hearing-change', '청력 변화 예측', 'HEARING_CHANGE_PREDICTION'],
    ['setting-recommendation', '보청기 설정 추천', 'HEARING_AID_SETTING_RECOMMENDATION'],
    ['device-anomaly', '보청기 이상 감지', 'HEARING_AID_ANOMALY_DETECTION'],
    ['hearing-pattern', '청력 변화 패턴 탐색', 'HEARING_CHANGE_PATTERN'],
    ['user-environment', '사용자 생활환경 분석', 'USER_ENVIRONMENT_ANALYSIS'],
    ['abnormal-usage', '비정상 사용 패턴 감지', 'ABNORMAL_USAGE_PATTERN']
]
const labels = {
    environment_code: '환경 유형', model_score: '모델 점수', predicted_change_db: '90일 예측 변화량 (dB HL)',
    predicted_threshold_db: '예측 역치 (dB HL)', prediction_horizon_days: '예측 기간 (일)',
    recommended_profile_code: '교육용 프로파일', program_name: '프로그램', volume_level: '볼륨 단계',
    noise_reduction_level: '소음 감소 단계', predicted_fault_status: '예측 상태', fault_score: '모델 고장 점수',
    educational_model: '교육용 모델', dataset_version: '데이터 버전', feature_schema_version: 'Feature 버전',
    cluster_id: '군집 번호', cluster_summary: '군집 설명', is_anomaly: '모델 이상 패턴 감지'
}

export function MlHomePage() {
    return <section className="surface"><h1>분석</h1>
        <p>교육용 모델의 분석 결과를 확인할 수 있습니다. 의료적 진단이나 자동 기기 제어를 제공하지 않습니다.</p>
        <div className="home-grid">{analyses.map(([path, name]) =>
            <Link className="home-card" key={path} to={'/ml/' + path}><h2>{name}</h2></Link>)}</div>
        <div className="d-flex gap-3 mt-3"><Link to="/ml/results">분석 이력</Link><Link to="/recommendations">추천 결과</Link></div>
    </section>
}

export default function MlPage({ kind }) {
    const [path, title, analysisType] = analyses.find(item => item[0] === kind)
    const [mode, setMode] = useState('educational')
    const [noise, setNoise] = useState('')
    const [aid, setAid] = useState('')
    const [test, setTest] = useState('')
    const [record, setRecord] = useState('')
    const [ear, setEar] = useState('LEFT')
    const [frequency, setFrequency] = useState('500')
    const [environment, setEnvironment] = useState('QUIET')
    const [date, setDate] = useState('')
    const [aids, setAids] = useState([])
    const [tests, setTests] = useState([])
    const [records, setRecords] = useState([])
    const [result, setResult] = useState(null)
    const [error, setError] = useState(null)
    const [busy, setBusy] = useState(false)
    const [loading, setLoading] = useState(false)
    const needsAid = kind === 'setting-recommendation' || kind === 'device-anomaly' || kind === 'noise-environment' && mode === 'record'
    const needsTest = kind === 'hearing-change' || kind === 'setting-recommendation' || kind === 'hearing-pattern'
    const needsDate = kind === 'user-environment' || kind === 'abnormal-usage'
    const needsRecord = kind === 'device-anomaly' || kind === 'noise-environment' && mode === 'record'
    useEffect(() => {
        let active = true
        if (needsAid) request('GET', '/hearing-aids').then(data => { if (active) setAids(data) }).catch(e => { if (active) setError(e) })
        if (needsTest) request('GET', '/hearing-tests').then(data => { if (active) setTests(data) }).catch(e => { if (active) setError(e) })
        return () => { active = false }
    }, [needsAid, needsTest])
    useEffect(() => {
        let active = true
        setRecords([]); setRecord(''); setLoading(false)
        if (needsRecord && aid) {
            setLoading(true)
            request('GET', '/hearing-aids/' + resourceId(aid) + (kind === 'device-anomaly' ? '/status-logs' : '/usage-logs'))
                .then(data => { if (active) setRecords(data) })
                .catch(e => { if (active) setError(e) })
                .finally(() => { if (active) setLoading(false) })
        }
        return () => { active = false }
    }, [aid, needsRecord, kind])
    const numericNoise = /^\d{1,3}(\.\d{1,2})?$/.test(noise) && Number(noise) <= 140
    const valid = (!needsAid || aid) && (!needsTest || test) && (!needsRecord || record)
        && (!needsDate || /^\d{4}-\d{2}-\d{2}$/.test(date))
        && (kind !== 'noise-environment' || mode !== 'educational' || numericNoise)
    async function submit(event) {
        event.preventDefault()
        if (!valid || busy || loading) return
        setBusy(true); setError(null); setResult(null)
        try {
            const body = { analysis_type: analysisType }
            if (kind === 'noise-environment') {
                if (mode === 'record') body.usage_log_id = resourceId(record)
                else body.noise_level_db = Number(noise)
            } else {
                if (needsAid) body.hearing_aid_id = resourceId(aid)
                if (needsTest) body.hearing_test_id = resourceId(test)
                if (kind === 'hearing-change') { body.ear_side = ear; body.frequency_hz = Number(frequency) }
                if (kind === 'hearing-pattern') body.ear_side = ear
                if (kind === 'user-environment') body.reference_date = date
                if (kind === 'abnormal-usage') body.target_date = date
                if (kind === 'setting-recommendation') body.environment_code = environment
                if (kind === 'device-anomaly') body.status_log_id = resourceId(record)
            }
            setResult(await request('POST', '/ml/analyses', body))
        } catch (failure) { setError(failure) }
        finally { setBusy(false) }
    }
    const select = (label, value, onChange, options) => <label className="form-label d-block mt-3">{label}
        <select className="form-select mt-1" value={value} onChange={e => onChange(e.target.value)} disabled={busy} required>
            <option value="">선택하세요</option>{options.map(([id, text]) => <option key={id} value={id}>{text}</option>)}
        </select></label>
    return <section className="surface">
        <div className="page-heading"><h1>{title}</h1><Link to="/ml">분석 메뉴</Link></div>
        <p>교육용 모델 결과이며 의료적 사실 또는 실제 적합 설정을 의미하지 않습니다.</p>
        <ErrorMessage error={error} />
        <form onSubmit={submit}>
            {kind === 'noise-environment' && <>
                {select('데이터 출처', mode, setMode, [['educational', '교육용 소음값'], ['record', '내 사용 기록']])}
                {mode === 'educational' ? <label className="form-label d-block mt-3">교육용 소음값 (0~140)
                    <input className="form-control" type="number" min="0" max="140" step="0.01" value={noise}
                        onChange={e => setNoise(e.target.value)} disabled={busy} required />
                </label> : <p>측정 근거가 확인되지 않는 사용 기록은 분석할 수 없습니다.</p>}
            </>}
            {needsAid && select('보청기', aid, value => { setAid(value); setRecord('') }, aids.map(item =>
                [item.hearing_aid_id, item.hearing_aid_id + ' · ' + (item.nickname || item.model_name || '')]))}
            {needsTest && select('청력검사', test, setTest, tests.map(item => [item.hearing_test_id, item.hearing_test_id + ' · ' + item.test_date]))}
            {needsRecord && select(kind === 'device-anomaly' ? '상태 기록' : '사용 기록', record, setRecord, records.map(item => {
                const id = item.status_log_id || item.usage_log_id
                return [id, id + ' · ' + (item.measured_at || item.started_at)]
            }))}
            {kind === 'hearing-change' && <>
                {select('귀 방향', ear, setEar, [['LEFT', '왼쪽'], ['RIGHT', '오른쪽']])}
                {select('주파수 (Hz)', frequency, setFrequency, [500, 1000, 2000, 4000].map(hz => [String(hz), String(hz)]))}
            </>}
            {kind === 'hearing-pattern' && select('귀 방향', ear, setEar, [['LEFT', '왼쪽'], ['RIGHT', '오른쪽']])}
            {needsDate && <label className="form-label d-block mt-3">{kind === 'user-environment' ? '기준일' : '분석 대상일'}
                <input className="form-control" type="date" value={date} onChange={e => setDate(e.target.value)} disabled={busy} required />
            </label>}
            {kind === 'setting-recommendation' && select('환경 코드', environment, setEnvironment,
                ['QUIET', 'CONVERSATION', 'NOISY', 'OTHER'].map(code => [code, code]))}
            <button className="btn btn-primary mt-3" disabled={!valid || busy || loading}>
                {busy ? '분석 중…' : '분석하기'}</button>
        </form>
        {busy && <p role="status" className="mt-3">분석 중입니다.</p>}
        {result && <div className="mt-4" aria-live="polite"><h2>분석 결과</h2>
            <p>모델 버전 {result.model_version} · 데이터 출처 {result.data_source}</p>
            <dl className="detail-grid">{Object.entries(result.result_data ?? {}).map(([key, value]) =>
                <div key={key}><dt>{labels[key] || key}</dt><dd>{typeof value === 'boolean' ? (value ? '예' : '아니요') : String(value)}</dd></div>)}</dl>
            <Link to="/ml/results">분석 이력</Link>
            {kind === 'setting-recommendation' && <Link className="ms-3" to="/recommendations">추천 결과</Link>}
        </div>}
    </section>
}
