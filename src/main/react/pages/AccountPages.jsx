import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { authApi } from '../api/authApi.js'
import { ErrorMessage } from '../components/FormFields.jsx'
import { signupPayload, passwordChangePayload } from './accountFields.js'

export function SignupPage() {
    const [values, setValues] = useState({ login_id: '', member_name: '', email: '', password: '', password_confirm: '' })
    const [busy, setBusy] = useState(false)
    const [error, setError] = useState(null)
    const navigate = useNavigate()
    const fields = [['login_id','아이디','text'],['member_name','이름','text'],['email','이메일','email'],['password','비밀번호','password'],['password_confirm','비밀번호 확인','password']]
    async function submit(event) {
        event.preventDefault(); setBusy(true); setError(null)
        try { await authApi.signup(signupPayload(values)); navigate('/login') }
        catch (failure) { setError(failure) }
        finally { setValues(previous => ({ ...previous, password: '', password_confirm: '' })); setBusy(false) }
    }
    return <section className="surface account"><h1>회원가입</h1><p>서비스 이용을 위한 회원 정보를 입력하세요.</p><ErrorMessage error={error} />
        <form onSubmit={submit}>{fields.map(([name,label,type]) => <div key={name} className="mb-3"><label className="form-label" htmlFor={name}>{label}</label>
            <input required className="form-control" id={name} type={type} autoComplete={type === 'password' ? 'new-password' : name === 'login_id' ? 'username' : name === 'email' ? 'email' : 'name'} value={values[name]} disabled={busy} onChange={event => setValues(previous => ({ ...previous, [name]: event.target.value }))} /></div>)}
            <button disabled={busy} className="btn btn-primary w-100">{busy ? '가입 중…' : '가입'}</button>
        </form></section>
}

export function LoginPage({ onLogin }) {
    const [loginId, setLoginId] = useState('')
    const [password, setPassword] = useState('')
    const [busy, setBusy] = useState(false)
    const [error, setError] = useState(null)
    const navigate = useNavigate()
    async function submit(event) {
        event.preventDefault(); setBusy(true); setError(null)
        try {
            const session = await authApi.login({ login_id: loginId, password })
            if (!session?.authenticated) throw { message: '세션 응답을 확인할 수 없습니다.' }
            onLogin(session); navigate('/')
        } catch (failure) { setError(failure) }
        finally { setPassword(''); setBusy(false) }
    }
    return <section className="surface account"><h1>로그인</h1><ErrorMessage error={error} />
        <form onSubmit={submit}>
            <div className="mb-3"><label htmlFor="login-id" className="form-label">아이디</label><input id="login-id" autoComplete="username" className="form-control" value={loginId} required disabled={busy} onChange={e => setLoginId(e.target.value)} /></div>
            <div className="mb-3"><label htmlFor="login-password" className="form-label">비밀번호</label><input id="login-password" autoComplete="current-password" type="password" className="form-control" value={password} required disabled={busy} onChange={e => setPassword(e.target.value)} /></div>
            <button className="btn btn-primary w-100" disabled={busy}>{busy ? '로그인 중…' : '로그인'}</button>
        </form>
        <p className="mt-3">계정이 없으신가요? <Link to="/signup">회원가입</Link></p></section>
}

export function MyPage({ session, onSessionRefresh }) {
    const [member, setMember] = useState(null)
    const [name, setName] = useState('')
    const [email, setEmail] = useState('')
    const [error, setError] = useState(null)
    const [busy, setBusy] = useState(false)
    const navigate = useNavigate()
    function apply(record) { setMember(record); setName(record.member_name); setEmail(record.email) }
    useEffect(() => {
        let active = true
        authApi.me().then(record => { if (active) apply(record) }).catch(failure => { if (active) { setError(failure); if (failure.status === 401) navigate('/login') } })
        return () => { active = false }
    }, [navigate])
    async function save(event, field) {
        event.preventDefault(); setError(null); setBusy(true)
        try {
            if (field === 'name') {
                const value = name.trim()
                if (!value || [...value].length > 50) throw { message: '이름은 1~50자로 입력하세요.' }
                await authApi.changeName({ member_name: value })
            } else {
                const value = email.trim().toLowerCase()
                if (value.length > 254 || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value)) throw { message: '이메일 형식을 확인하세요.' }
                await authApi.changeEmail({ email: value })
            }
            apply(await authApi.me())
            onSessionRefresh()
        } catch (failure) { setError(failure); if (failure.status === 401) navigate('/login') }
        finally { setBusy(false) }
    }
    return <section className="surface account"><h1>내 정보</h1><ErrorMessage error={error} />
        {!member ? <p role="status">{error ? '회원 정보를 불러오지 못했습니다.' : '불러오는 중입니다.'}</p> : <>
            <p>아이디 {member.login_id}</p><p>권한 {member.role}</p>
            <form onSubmit={event => save(event, 'name')} className="mb-4"><label className="form-label" htmlFor="member-name">이름</label><input id="member-name" className="form-control" value={name} required disabled={busy} onChange={e => setName(e.target.value)} /><button className="btn btn-primary mt-2" disabled={busy || name === member.member_name}>이름 변경</button></form>
            <form onSubmit={event => save(event, 'email')}><label className="form-label" htmlFor="member-email">이메일</label><input id="member-email" type="email" required className="form-control" value={email} disabled={busy} onChange={e => setEmail(e.target.value)} /><button className="btn btn-primary mt-2" disabled={busy || email === member.email}>이메일 변경</button></form>
            <div className="form-actions"><Link to="/mypage/password">비밀번호 변경</Link>{session.role === 'USER' && <Link to="/mypage/withdraw" className="text-danger">회원 탈퇴</Link>}</div>
        </>}
    </section>
}

export function PasswordPage({ onChanged }) {
    const empty = { current_password: '', new_password: '', new_password_confirm: '' }
    const [values, setValues] = useState(empty)
    const [busy, setBusy] = useState(false)
    const [error, setError] = useState(null)
    const navigate = useNavigate()
    async function submit(event) {
        event.preventDefault(); setBusy(true); setError(null)
        try {
            await authApi.changePassword(passwordChangePayload(values))
            onChanged(); navigate('/login')
        } catch (failure) {
            setError(failure)
            if (failure.code === 'UNAUTHENTICATED') navigate('/login')
        } finally { setValues(empty); setBusy(false) }
    }
    return <section className="surface account"><h1>비밀번호 변경</h1><p>변경 후 로그인 세션이 종료됩니다.</p><ErrorMessage error={error} />
        <form onSubmit={submit}>{[['current_password','현재 비밀번호'],['new_password','새 비밀번호'],['new_password_confirm','새 비밀번호 확인']].map(([name,label]) =>
            <div key={name} className="mb-3"><label className="form-label" htmlFor={name}>{label}</label><input id={name} className="form-control" type="password" autoComplete={name === 'current_password' ? 'current-password' : 'new-password'} required value={values[name]} disabled={busy} onChange={e => setValues(previous => ({ ...previous, [name]: e.target.value }))} /></div>)}
            <button className="btn btn-primary" disabled={busy}>{busy ? '변경 중…' : '비밀번호 변경'}</button> <Link className="btn btn-outline-secondary" to="/mypage">취소</Link></form>
    </section>
}

export function WithdrawPage({ onWithdraw }) {
    const [busy, setBusy] = useState(false)
    const [error, setError] = useState(null)
    const navigate = useNavigate()
    async function submit() {
        if (!window.confirm('회원 탈퇴 시 모든 회원정보 및 관련 데이터가 삭제되며, 삭제된 정보는 복구할 수 없습니다. 탈퇴하시겠습니까?')) return
        setError(null); setBusy(true)
        try { await authApi.withdraw(); onWithdraw(); navigate('/') }
        catch (failure) { setError(failure); if (failure.status === 401) navigate('/login') }
        finally { setBusy(false) }
    }
    return <section className="surface account"><h1>회원 탈퇴</h1><p>회원 탈퇴 시 모든 회원정보 및 관련 데이터가 삭제되며, 삭제된 정보는 복구할 수 없습니다.</p><ErrorMessage error={error} />
        <button className="btn btn-danger" disabled={busy} onClick={submit}>{busy ? '처리 중…' : '탈퇴 확인'}</button> <Link className="btn btn-outline-secondary" to="/mypage">취소</Link>
    </section>
}
