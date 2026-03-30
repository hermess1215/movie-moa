import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import styles from './AuthPage.module.css';

export default function LoginPage() {
  const navigate = useNavigate();
  const [form, setForm] = useState({ email: '', password: '' });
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
    if (!form.password) errs.password = '비밀번호를 입력해 주세요.';
    return errs;
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    const errs = validate();
    if (Object.keys(errs).length > 0) { setErrors(errs); return; }
    // TODO: POST /api/v1/auth/login
    navigate('/');
  };

  return (
    <main className={styles.main}>
      <div className={styles.card}>
        <Link to="/" className={styles.logo}>🎬 영화모아</Link>
        <h1 className={styles.title}>로그인</h1>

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
            <label className={styles.label} htmlFor="password">비밀번호</label>
            <input
              id="password"
              name="password"
              type="password"
              className={`${styles.input} ${errors.password ? styles.inputError : ''}`}
              placeholder="비밀번호를 입력하세요"
              value={form.password}
              onChange={handleChange}
            />
            {errors.password && <p className={styles.errorMsg}>{errors.password}</p>}
          </div>

          <button type="submit" className={styles.submitBtn}>로그인</button>
        </form>

        <div className={styles.divider}><span>또는</span></div>

        <button className={styles.kakaoBtn}>
          <span className={styles.kakaoIcon}>💬</span>
          카카오 로그인
        </button>

        <p className={styles.switchText}>
          계정이 없으신가요?{' '}
          <Link to="/signup" className={styles.switchLink}>회원가입</Link>
        </p>
      </div>
    </main>
  );
}
