import { useEffect, useState } from 'react'
import { BrowserRouter, Link, Navigate, Route, Routes } from 'react-router-dom'
import { authApi } from './api/authApi.js'
import { Guard, Layout } from './components/Layout.jsx'
import ResourcePage from './pages/ResourcePage.jsx'
import AiPage from './pages/AiPage.jsx'
import MlPage, { MlHomePage } from './pages/MlPage.jsx'
import StatusVerificationPage from './pages/StatusVerificationPage.jsx'
import { LoginPage, MyPage, PasswordPage, SignupPage, WithdrawPage } from './pages/AccountPages.jsx'
import './styles.css'

const guest = { authenticated: false, role: null }
const publicRoutes = [['products', 'products'], ['notices', 'notices'], ['faqs', 'faqs'], ['company-info', 'company']]
const userRoutes = [['hearing-aids', 'aids'], ['hearing-aids/:id/settings', 'settings'], ['hearing-aids/:id/usage-logs', 'usages'],
    ['hearing-aids/:id/status-logs', 'statuses'], ['hearing-tests', 'tests'], ['hearing-tests/:id/results', 'results'],
    ['feedbacks', 'feedbacks'], ['inquiries', 'inquiries'], ['ml/results', 'analyses'], ['recommendations', 'recommendations']]

function HomePage() {
    return <>
        <section className="hero"><div className="hero-copy"><p className="hero-kicker">청력 건강 관리</p><h1>더 편안한 일상,<br />나의 청력 건강과 함께</h1><p>보청기 정보와 사용 기록, 청력검사 결과를 한 곳에서 관리하는 서비스입니다.</p><Link className="btn btn-light" to="/products">보청기 상품 보기</Link></div>
            <div className="hero-visual" aria-hidden="true"><div className="sound-wave"><i/><i/><i/><i/><i/><i/><i/><i/><i/></div></div></section>
        <div className="page-heading mt-4"><div><h2>서비스 안내</h2></div></div>
        <div className="home-grid">{[['/products','보청기 상품','제품 제조사, 모델, 유형을 확인하세요.'],['/notices','공지사항','서비스의 최신 소식을 확인하세요.'],['/faqs','자주 묻는 질문','서비스와 보청기에 대한 궁금증을 확인하세요.'],['/company-info','회사 소개','서비스를 제공하는 회사 정보를 확인하세요.']].map(([url,title,description]) => <Link key={url} to={url} className="surface home-card"><h3>{title}</h3><p>{description}</p><span>자세히 보기 →</span></Link>)}</div>
    </>
}

function AdminPage() {
    return <><div className="page-heading"><h1>관리자 메뉴</h1></div><div className="home-grid">{[['products','상품 관리'],['notices','공지사항 관리'],['faqs','FAQ 관리'],['company-info','회사 소개 관리'],['inquiries','문의 답변'],['status-verification','고장 확인']].map(([url,title]) => <Link className="surface home-card" key={url} to={'/admin/' + url}><h2>{title}</h2><span>관리 화면 →</span></Link>)}</div></>
}

function App() {
    const [session, setSession] = useState({ ...guest, loading: true })
    const [sessionVersion, setSessionVersion] = useState(0)
    const onSessionRefresh = () => setSessionVersion(version => version + 1)
    useEffect(() => {
        let active = true
        authApi.session().then(data => {
            if (active) setSession(data?.authenticated === true && ['USER','ADMIN'].includes(data.role) ? data : guest)
        }).catch(() => { if (active) setSession(guest) })
        return () => { active = false }
    }, [sessionVersion])
    useEffect(() => {
        const expired = () => { setSession(guest); setSessionVersion(version => version + 1) }
        const refresh = () => setSessionVersion(version => version + 1)
        window.addEventListener('hearing-session-expired', expired)
        window.addEventListener('focus', refresh)
        return () => {
            window.removeEventListener('hearing-session-expired', expired)
            window.removeEventListener('focus', refresh)
        }
    }, [])

    const protect = (element, role) => <Guard session={session} role={role}>{element}</Guard>
    const endSession = () => { setSession(guest); onSessionRefresh() }
    return <BrowserRouter><Routes><Route element={<Layout session={session} onLogout={endSession} />}>
        <Route index element={<HomePage />} />
        <Route path="signup" element={session.authenticated ? <Navigate to="/" replace /> : <SignupPage />} />
        <Route path="login" element={session.authenticated ? <Navigate to="/" replace /> : <LoginPage onLogin={data => { setSession(data); onSessionRefresh() }} />} />
        <Route path="mypage" element={protect(<MyPage session={session} onSessionRefresh={onSessionRefresh} />)} />
        <Route path="mypage/password" element={protect(<PasswordPage onChanged={endSession} />)} />
        <Route path="mypage/withdraw" element={protect(<WithdrawPage onWithdraw={endSession} />, 'USER')} />
        {publicRoutes.map(([path, key]) => <Route key={path} path={path} element={<ResourcePage resourceKey={key} session={session} />} />)}
        {userRoutes.map(([path, key]) => <Route key={path} path={path} element={protect(<ResourcePage resourceKey={key} session={session} />, 'USER')} />)}
        <Route path="ai" element={protect(<AiPage />, 'USER')} />
        <Route path="ml" element={protect(<MlHomePage />, 'USER')} />
        {['noise-environment', 'hearing-change', 'setting-recommendation', 'device-anomaly', 'hearing-pattern', 'user-environment', 'abnormal-usage'].map(kind => <Route key={kind} path={'ml/' + kind} element={protect(<MlPage key={kind} kind={kind} />, 'USER')} />)}
        <Route path="admin" element={protect(<AdminPage />, 'ADMIN')} />
        {publicRoutes.map(([path, key]) => <Route key={'admin/' + path} path={'admin/' + path} element={protect(<ResourcePage resourceKey={key} session={session} />, 'ADMIN')} />)}
        <Route path="admin/inquiries" element={protect(<ResourcePage resourceKey="inquiries" session={session} />, 'ADMIN')} />
        <Route path="admin/status-verification" element={protect(<StatusVerificationPage />, 'ADMIN')} />
        <Route path="*" element={<section className="surface empty"><h1>페이지를 찾을 수 없습니다</h1><Link to="/">홈으로 이동</Link></section>} />
    </Route></Routes></BrowserRouter>
}

export default App
