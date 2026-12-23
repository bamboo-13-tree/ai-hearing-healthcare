import { useState } from 'react'
import { request, errorMessage } from '../api/api.js'

export default function AiPage() {
    const [question, setQuestion] = useState('')
    const [answer, setAnswer] = useState('')
    const [busy, setBusy] = useState(false)
    const [error, setError] = useState('')
    const length = Array.from(question).length

    async function submit(event) {
        event.preventDefault()
        if (busy || !question.trim() || length > 1000) return
        setBusy(true)
        setAnswer('')
        setError('')
        try {
            const result = await request('POST', '/ai/chat', { question })
            if (typeof result?.answer !== 'string') throw { message: 'AI 응답 형식이 올바르지 않습니다.' }
            setAnswer(result.answer)
        } catch (failure) {
            setError(errorMessage(failure))
        } finally {
            setBusy(false)
        }
    }

    return <section className="surface">
        <div className="page-heading"><h1>AI 기록 조회</h1></div>
        <p>나의 보청기, 청력검사, 피드백, 분석 및 추천 기록을 질문할 수 있습니다. 조회 대상이 한 개이면 자동 선택합니다. 여러 대상 중 하나를 조회하려면 보청기 ID 또는 청력검사 ID를 포함해 질문해 주세요.</p>
        <form onSubmit={submit}>
            <label className="form-label" htmlFor="ai-question">질문</label>
            <textarea id="ai-question" className="form-control" rows={4} value={question}
                onChange={event => setQuestion(event.target.value)} disabled={busy} required />
            <div className="d-flex justify-content-between align-items-center mt-2">
                <span className={length > 1000 ? 'text-danger' : 'text-muted'}>{length}/1000</span>
                <button className="btn btn-primary" disabled={busy || !question.trim() || length > 1000}>
                    {busy ? '조회 중…' : '질문하기'}
                </button>
            </div>
        </form>
        {busy && <p role="status" className="mt-3">개인 기록을 조회하고 있습니다.</p>}
        {error && <p role="alert" className="alert alert-danger mt-3">{error}</p>}
        {answer && <div className="mt-4" aria-live="polite"><h2>답변</h2><p style={{ whiteSpace: 'pre-wrap' }}>{answer}</p></div>}
        <p className="text-muted mt-4">AI 답변은 기록 조회용이며 의료적 진단이나 기기 제어를 제공하지 않습니다.</p>
    </section>
}
