import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import styles from './AuthPage.module.css';

export default function SignupPage() {
  const navigate = useNavigate();
  const [form, setForm] = useState({ email: '', nickname: '', password: '', passwordConfirm: '' });
  const [errors, setErrors] = useState({});

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm((prev) => ({ ...prev, [name]: value }));
    setErrors((prev) => ({ ...prev, [name]: '' }));
  };

  const validate = () => {
    const errs = {};
    if (!form.email) errs.email = '이메일을 입력해 주세요.';
    else if (!/\S+@\S+\.\S+/.test(form.email)) errs.email = '올바른 이메일 형식이 아닙니다.';
    if (!form.nickname) errs.nickname = '닉네임을 입력해 주세요.';
    else if (form.nickname.length < 2) errs.nickname = '닉네임은 2자 이상이어야 합니다.';
    if (!form.password) errs.password = '비밀번호를 입력해 주세요.';
    else if (form.password.length < 8) errs.password = '비밀번호는 8자 이상이어야 합니다.';
    if (!form.passwordConfirm) errs.passwordConfirm = '비밀번호 확인을 입력해 주세요.';
    else if (form.password !== form.passwordConfirm) errs.passwordConfirm = '비밀번호가 일치하지 않습니다.';
    return errs;
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    const errs = validate();
    if (Object.keys(errs).length > 0) { setErrors(errs); return; }
    // TODO: POST /api/v1/auth/signup
    navigate('/login');
  };

  return (
    <main className={styles.main}>
      <div className={styles.card}>
        <Link to="/" className={styles.logo}>🎬 영화모아</Link>
        <h1 className={styles.title}>회원가입</h1>

        <form className={styles.form} onSubmit={handleSubmit} noValidate>
          <div className={styles.field}>
            <label className={styles.label} htmlFor="email">이메일</label>
            <input
              id="email"
              name="email"
              type="email"
              className={`${styles.input} ${errors.email ? styles.inputError : ''}`}
              placeholder="example@email.com"
              value={form.email}
              onChange={handleChange}
            />
            {errors.email && <p className={styles.errorMsg}>{errors.email}</p>}
          </div>

          <div className={styles.field}>
            <label className={styles.label} htmlFor="nickname">닉네임</label>
            <input
              id="nickname"
              name="nickname"
              type="text"
              className={`${styles.input} ${errors.nickname ? styles.inputError : ''}`}
              placeholder="2자 이상 입력하세요"
              value={form.nickname}
              onChange={handleChange}
            />
            {errors.nickname && <p className={styles.errorMsg}>{errors.nickname}</p>}
          </div>

          <div className={styles.field}>
            <label className={styles.label} htmlFor="password">비밀번호</label>
            <input
              id="password"
              name="password"
              type="password"
              className={`${styles.input} ${errors.password ? styles.inputError : ''}`}
              placeholder="8자 이상 입력하세요"
              value={form.password}
              onChange={handleChange}
            />
            {errors.password && <p className={styles.errorMsg}>{errors.password}</p>}
          </div>

          <div className={styles.field}>
            <label className={styles.label} htmlFor="passwordConfirm">비밀번호 확인</label>
            <input
              id="passwordConfirm"
              name="passwordConfirm"
              type="password"
              className={`${styles.input} ${errors.passwordConfirm ? styles.inputError : ''}`}
              placeholder="비밀번호를 다시 입력하세요"
              value={form.passwordConfirm}
              onChange={handleChange}
            />
            {errors.passwordConfirm && <p className={styles.errorMsg}>{errors.passwordConfirm}</p>}
          </div>

          <button type="submit" className={styles.submitBtn}>가입하기</button>
        </form>

        <p className={styles.switchText}>
          이미 계정이 있으신가요?{' '}
          <Link to="/login" className={styles.switchLink}>로그인</Link>
        </p>
      </div>
    </main>
  );
}
