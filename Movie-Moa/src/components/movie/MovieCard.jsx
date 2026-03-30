import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import styles from './MovieCard.module.css';

// 포스터 플레이스홀더 그라데이션 (6가지 순환)
const POSTER_GRADIENTS = [
  'linear-gradient(145deg, #1a0812 0%, #2d1020 100%)',
  'linear-gradient(145deg, #0d1526 0%, #152040 100%)',
  'linear-gradient(145deg, #0d1a0e 0%, #163020 100%)',
  'linear-gradient(145deg, #1a1508 0%, #2d2510 100%)',
  'linear-gradient(145deg, #160d1a 0%, #261030 100%)',
  'linear-gradient(145deg, #080d1a 0%, #101530 100%)',
];

const CINEMA_STYLE = {
  CGV: styles.tagCgv,
  롯데시네마: styles.tagLotte,
  메가박스: styles.tagMega,
};

export default function MovieCard({ movie }) {
  const [wishlisted, setWishlisted] = useState(false);
  const navigate = useNavigate();

  const gradient = POSTER_GRADIENTS[movie.movieId % POSTER_GRADIENTS.length];

  const handleWish = (e) => {
    e.stopPropagation();
    setWishlisted((prev) => !prev);
  };

  const handleScheduleClick = (e) => {
    e.stopPropagation();
    navigate(`/movies/${movie.movieId}`);
  };

  return (
    <div className={styles.card} onClick={() => navigate(`/movies/${movie.movieId}`)}>
      {/* 포스터 영역 */}
      <div className={styles.poster} style={{ background: gradient }}>
        {/* 상태 뱃지 */}
        {movie.status === 'showing' ? (
          <span className={`${styles.badge} ${styles.badgeShowing}`}>상영중</span>
        ) : (
          <span className={`${styles.badge} ${styles.badgeUpcoming}`}>D-{movie.dDay}</span>
        )}

        {/* 찜 버튼 */}
        <button
          className={`${styles.wishBtn} ${wishlisted ? styles.wishlisted : ''}`}
          onClick={handleWish}
          aria-label={wishlisted ? '찜 해제' : '찜하기'}
        >
          {wishlisted ? '♥' : '♡'}
        </button>

        {/* 포스터 제목 오버레이 */}
        <div className={styles.posterTitle}>{movie.title}</div>

        {/* 호버 오버레이 */}
        <div className={styles.overlay}>
          <button className={styles.scheduleBtn} onClick={handleScheduleClick}>
            시간표 보기
          </button>
        </div>
      </div>

      {/* 정보 영역 */}
      <div className={styles.info}>
        <h3 className={styles.title}>{movie.title}</h3>
        <p className={styles.genre}>{movie.genre}</p>
        <div className={styles.meta}>
          <span>{movie.rating}</span>
          <span className={styles.dot}>·</span>
          <span>{movie.runningTime}분</span>
        </div>
        {movie.score && (
          <div className={styles.score}>
            <span className={styles.star}>★</span>
            <span className={styles.scoreVal}>{movie.score.toFixed(1)}</span>
          </div>
        )}
        <div className={styles.cinemas}>
          {movie.cinemas.map((c) => (
            <span
              key={c}
              className={`${styles.cinemaTag} ${CINEMA_STYLE[c] ?? ''}`}
            >
              {c === '롯데시네마' ? '롯데' : c}
            </span>
          ))}
        </div>
      </div>
    </div>
  );
}
