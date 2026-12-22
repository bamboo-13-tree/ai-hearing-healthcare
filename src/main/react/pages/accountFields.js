export function signupPayload(values) {
    const login = values.login_id.trim().toLowerCase()
    const name = values.member_name.trim()
    const email = values.email.trim().toLowerCase()
    if (!/^[a-z0-9_]{4,50}$/.test(login)) throw { message: '아이디는 영문·숫자·밑줄 4~50자로 입력하세요.' }
    if (!name || [...name].length > 50) throw { message: '이름은 1~50자로 입력하세요.' }
    if (!email || email.length > 254 || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) throw { message: '이메일 형식을 확인하세요.' }
    if ([...values.password].length < 15 || [...values.password].length > 128 || !values.password.trim()) throw { message: '비밀번호는 공백만으로 구성할 수 없으며 15~128자여야 합니다.' }
    if (values.password !== values.password_confirm) throw { message: '비밀번호 확인값이 일치해야 합니다.' }
    return { login_id: login, member_name: name, email, password: values.password, password_confirm: values.password_confirm }
}
