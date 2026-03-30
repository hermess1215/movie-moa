import { useState, useMemo } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { mockMovies } from '../mock/movies';
import { generateSchedules, MOVIE_SYNOPSES } from '../mock/schedules';
import styles from './MovieDetailPage.module.css';

const POSTER_GRADIENTS = [
  'linear-gradient(145deg, #1a0812 0%, #2d1020 100%)',
  'linear-gradient(145deg, #0d1526 0%, #152040 100%)',
  'linear-gradient(145deg, #0d1a0e 0%, #163020 100%)',
  'linear-gradient(145deg, #1a1508 0%, #2d2510 100%)',
  'linear-gradient(145deg, #160d1a 0%, #261030 100%)',
  'linear-gradient(145deg, #080d1a 0%, #101530 100%)',
];

function getNextDays(count = 7) {
  const dayNames = ['일', '월', '화', '수', '목', '금', '토'];
  return Array.from({ length: count }, (_, i) => {
    const d = new Date();
    d.setDate(d.getDate() + i);
    return {
      key: d.toISOString().slice(0, 10),
      label: i === 0 ? '오늘' : i === 1 ? '내일' : dayNames[d.getDay()],
      date: `${d.getMonth() + 1}/${d.getDate()}`,
    };
  });
}

export default function MovieDetailPage() {
  const { movieId } = useParams();
  const navigate = useNavigate();
  const [selectedDay, setSelectedDay] = useState(0);
  const [wishlisted, setWishlisted] = useState(false);

  const movie = mockMovies.find((m) => m.movieId === Number(movieId));
  const days = useMemo(() => getNextDays(), []);
  const schedules = useMemo(() => (movie ? generateSchedules(movie) : []), [movie]);

  if (!movie) {
    return (
      <main className={styles.main}>
        <div className={styles.notFound}>
          <p>영화를 찾을 수 없습니다.</p>
          <Link to="/" className={styles.backLink}>메인으로 돌아가기</Link>
        </div>
      </main>
    );
  }

  const gradient = POSTER_GRADIENTS[movie.movieId % POSTER_GRADIENTS.length];
  const synopsis = MOVIE_SYNOPSES[movie.movieId] ?? '시놉시스 준비 중입니다.';

  const grouped = ['CGV', '롯데시네마', '메가박스']
    .filter((c) => movie.cinemas.includes(c))
    .map((company) => ({
      company,
      cinemas: schedules.filter((s) => s.company === company),
    }));

  return (
    <main className={styles.main}>
      <button className={styles.backBtn} onClick={() => navigate(-1)}>
        ← 뒤로가기
      </button>

      {/* ─── 영화 정보 Hero ─── */}
      <section className={styles.hero}>
        <div className={styles.posterWrap}>
          <div className={styles.poster} style={{ background: gradient }}>
            <span className={styles.posterTitle}>{movie.title}</span>
          </div>
        </div>

        <div className={styles.info}>
          {movie.status === 'showing' ? (
            <span className={`${styles.badge} ${styles.badgeShowing}`}>상영중</span>
          ) : (
            <span className={`${styles.badge} ${styles.badgeUpcoming}`}>D-{movie.dDay}</span>
          )}

          <h1 className={styles.title}>{movie.title}</h1>

          <div className={styles.metaRow}>
            <span>{movie.genre}</span>
            <span className={styles.dot}>·</span>
            <span>{movie.rating}</span>
            <span className={styles.dot}>·</span>
            <span>{movie.runningTime}분</span>
            <span className={styles.dot}>·</span>
            <span>{movie.releaseDate} 개봉</span>
          </div>

          {movie.score && (
            <div className={styles.scoreRow}>
              <span className={styles.star}>★</span>
              <span className={styles.scoreVal}>{movie.score.toFixed(1)}</span>
              <span className={styles.scoreMax}>/10</span>
            </div>
          )}

          <p className={styles.synopsis}>{synopsis}</p>

          <div className={styles.cinemaChips}>
            {movie.cinemas.map((c) => (
              <span
                key={c}
                className={`${styles.chip} ${
                  c === 'CGV' ? styles.chipCgv
                  : c === '롯데시네마' ? styles.chipLotte
                  : styles.chipMega
                }`}
              >
                {c}
              </span>
            ))}
          </div>

          <button
            className={`${styles.wishBtn} ${wishlisted ? styles.wishlisted : ''}`}
            onClick={() => setWishlisted((v) => !v)}
          >
            {wishlisted ? '♥ 찜 완료' : '♡ 찜하기'}
          </button>
        </div>
      </section>

      {/* ─── 통합 시간표 ─── */}
      <section className={styles.scheduleSection}>
        <h2 className={styles.scheduleTitle}>통합 시간표</h2>

        {/* 날짜 선택 */}
        <div className={styles.datePicker}>
          {days.map((day, i) => (
            <button
              key={day.key}
              className={`${styles.dayBtn} ${selectedDay === i ? styles.dayBtnActive : ''}`}
              onClick={() => setSelectedDay(i)}
            >
              <span className={styles.dayLabel}>{day.label}</span>
              <span className={styles.dayDate}>{day.date}</span>
            </button>
          ))}
        </div>

        {/* 예매처 × 상영관 × 시간표 */}
        <div className={styles.scheduleGroups}>
          {grouped.map(({ company, cinemas: cList }) => (
            <div key={company} className={styles.companyGroup}>
              <div
                className={`${styles.companyHeader} ${
                  company === 'CGV' ? styles.headerCgv
                  : company === '롯데시네마' ? styles.headerLotte
                  : styles.headerMega
                }`}
              >
                {company}
              </div>

              {cList.map((cinema) => (
                <div key={cinema.cinemaId} className={styles.cinemaRow}>
                  <div className={styles.cinemaInfo}>
                    <span className={styles.cinemaName}>{cinema.name}</span>
                    <span className={styles.cinemaAddr}>{cinema.address}</span>
                  </div>
                  <div className={styles.slots}>
                    {cinema.times.map((slot) => (
                      <a
                        key={slot.scheduleId}
                        href={slot.bookingLink}
                        className={`${styles.slot} ${
                          slot.screenType === 'IMAX' ? styles.slotImax
                          : slot.screenType === '4DX' ? styles.slot4dx
                          : ''
                        }`}
                        target="_blank"
                        rel="noreferrer"
                      >
                        <span className={styles.slotTime}>{slot.startTime}</span>
                        <span className={styles.slotMeta}>
                          {slot.screenType} &nbsp;~{slot.endTime}
                        </span>
                      </a>
                    ))}
                  </div>
                </div>
              ))}
            </div>
          ))}
        </div>
      </section>
    </main>
  );
}
