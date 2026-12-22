import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { resourceId, request } from '../api/api.js'
import { ErrorMessage, FormFields } from '../components/FormFields.jsx'
import { Details } from './ResourcePage.jsx'
import { initialValues, payload, resources } from './resourceFields.js'

export default function StatusVerificationPage() {
    const [aid, setAid] = useState('')
    const [log, setLog] = useState('')
    const [status, setStatus] = useState('FAULT')
    const [note, setNote] = useState('')
    const [values, setValues] = useState(initialValues(resources.statuses.fields))
    const [clearFields, setClearFields] = useState({})
    const [result, setResult] = useState(null)
    const [busy, setBusy] = useState(false)
    const [error, setError] = useState(null)
    const navigate = useNavigate()
    async function submit(event, action) {
        event.preventDefault(); setBusy(true); setError(null); setResult(null)
        try {
            const path = '/hearing-aids/' + resourceId(aid) + '/status-logs/' + resourceId(log) + '/' + action
            let body
            if (action === 'verification') {
                if (!note.trim() || [...note].length > 500) throw { message: '전문가 확인 근거를 1~500자로 입력하세요.' }
                body = { verified_fault_status: status, fault_verification_note: note }
            } else {
                body = payload(resources.statuses.fields.filter(field => !clearFields[field.name]).map(field => ({ ...field, required: false })), values)
                for (const field of resources.statuses.fields) if (field.nullable && clearFields[field.name]) body[field.name] = null
                if (!Object.keys(body).length) throw { message: '정정할 필드를 입력하세요.' }
            }
            setResult(await request('PATCH', path, body))
        } catch (failure) { setError(failure); if (failure.status === 401) navigate('/login') }
        finally { setBusy(false) }
    }
    return <section className="surface"><h1>고장 확인 및 정정</h1><p>전문가 근거가 확보된 특정 상태 기록만 처리합니다.</p><ErrorMessage error={error} />
        <div className="form-grid mb-4"><div><label htmlFor="aid" className="form-label">보청기 ID</label><input id="aid" className="form-control" inputMode="numeric" value={aid} onChange={e => setAid(e.target.value)} disabled={busy} /></div>
            <div><label htmlFor="log" className="form-label">상태 기록 ID</label><input id="log" className="form-control" inputMode="numeric" value={log} onChange={e => setLog(e.target.value)} disabled={busy} /></div></div>
        <form onSubmit={event => submit(event, 'verification')}><h2>전문가 검증</h2><label htmlFor="verified" className="form-label">확인 결과</label><select id="verified" className="form-select" value={status} onChange={e => setStatus(e.target.value)} disabled={busy}><option>FAULT</option><option>NORMAL</option></select>
            <label htmlFor="note" className="form-label mt-2">확인 근거</label><textarea id="note" className="form-control" value={note} required onChange={e => setNote(e.target.value)} disabled={busy} /><button className="btn btn-primary mt-3" disabled={busy}>검증 저장</button></form>
        <form className="mt-4" onSubmit={event => submit(event, 'correction')}><h2>원본 정정</h2><p>변경할 값만 입력합니다.</p>
            <FormFields fields={resources.statuses.fields.map(field => ({ ...field, required: false }))} values={values} setValues={setValues} disabled={busy} />
            <div className="d-flex gap-3 flex-wrap mt-3">{resources.statuses.fields.filter(field => field.nullable).map(field => <label key={field.name}><input type="checkbox" className="form-check-input me-1" disabled={busy} checked={Boolean(clearFields[field.name])} onChange={event => setClearFields(previous => ({ ...previous, [field.name]: event.target.checked }))} />{field.label} 값 삭제</label>)}</div>
            <button className="btn btn-primary mt-3" disabled={busy}>정정 저장</button></form>
        {result && <div className="mt-4"><h2>반영 결과</h2><Details record={result} /></div>}
    </section>
}
