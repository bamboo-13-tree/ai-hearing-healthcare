import { useState } from 'react'
import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom'
import { authApi } from '../api/authApi.js'
import { ErrorMessage } from './FormFields.jsx'

const publicLinks = [['/products', '보청기 상품'], ['/notices', '공지사항'], ['/faqs', '자주 묻는 질문'], ['/company-info', '회사 소개']]
const memberLinks = [['/ai', 'AI 기록 조회'], ['/mypage', '내 정보'], ['/hearing-aids', '내 보청기'], ['/hearing-tests', '청력검사'], ['/feedbacks', '사용자 피드백'], ['/inquiries', '문의'], ['/ml', '분석'], ['/ml/results', '분석 이력'], ['/recommendations', '추천 결과']]
const adminLinks = [['/admin', '관리자 메뉴'], ['/admin/products', '상품 관리'], ['/admin/notices', '공지사항 관리'], ['/admin/faqs', 'FAQ 관리'], ['/admin/company-info', '회사 정보 관리'], ['/admin/inquiries', '문의 답변'], ['/admin/status-verification', '고장 확인']]

export function Layout({ session, onLogout }) {
    const links = session.role === 'ADMIN' ? adminLinks : session.role === 'USER' ? memberLinks : []
    const [busy, setBusy] = useState(false)
    const [error, setError] = useState(null)
    const navigate = useNavigate()
    async function logout() {
        setBusy(true); setError(null)
        try { await authApi.logout(); onLogout(); navigate('/') }
        catch (failure) { setError(failure) }
        finally { setBusy(false) }
    }
    return <div className="app-shell">
        <header className="app-header">
            <Link to="/" className="brand"><span className="brand-mark" aria-hidden="true">H</span><span>Hearing Healthcare<small>보청기 헬스케어</small></span></Link>
            <div className="header-actions">
                {session.authenticated ? <><Link to="/mypage">{session.member_name || '내 정보'}</Link><button className="btn btn-outline-primary" disabled={busy} onClick={logout}>{busy ? '종료 중…' : '로그아웃'}</button></> : <><Link to="/signup">회원가입</Link><Link className="btn btn-primary" to="/login">로그인</Link></>}
            </div>
        </header>
        <div className="app-body">
            <aside className="sidebar">
                <NavLink end to="/">홈</NavLink>
                <h2>서비스</h2>
                {publicLinks.map(([url, title]) => <NavLink key={url} to={url}>{title}</NavLink>)}
                {links.length > 0 && <><h2>{session.role === 'ADMIN' ? '관리' : '나의 기록'}</h2>{links.map(([url, title]) => <NavLink key={url} to={url}>{title}</NavLink>)}</>}
            </aside>
            <main className="workspace"><ErrorMessage error={error} /><Outlet /></main>
        </div>
    </div>
}

export function Guard({ session, role, children }) {
    if (session.loading) return <p role="status">세션 확인 중입니다.</p>
    if (!session.authenticated) return <div className="surface empty"><h1>로그인이 필요합니다</h1><Link to="/login" className="btn btn-primary">로그인 화면</Link></div>
    if (role && role !== session.role) return <div className="surface empty"><h1>접근 권한이 없습니다</h1><Link to="/">홈으로 이동</Link></div>
    return children
}
