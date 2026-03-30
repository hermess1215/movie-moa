import { useState, useMemo } from 'react';
import { mockMovies } from '../mock/movies';
import MovieCard from '../components/movie/MovieCard';
import styles from './MainPage.module.css';

const FILTER_TABS = [
  { id: 'all', label: '전체' },
  { id: 'popular', label: '인기순' },
  { id: 'recent', label: '최신순' },
  { id: '액션', label: '액션' },
  { id: '드라마', label: '드라마' },
  { id: '공포', label: '공포' },
  { id: 'SF', label: 'SF' },
  { id: '애니메이션', label: '애니메이션' },
];

export default function MainPage() {
  const [activeTab, setActiveTab] = useState('all');
  const [address, setAddress] = useState('');
  const [geoStatus, setGeoStatus] = useState('idle'); // idle | loading | success | error
  const [geoText, setGeoText] = useState('');

  const filteredMovies = useMemo(() => {
    let list = [...mockMovies];
    if (activeTab === 'popular') {
      list = list.filter((m) => m.score !== null).sort((a, b) => b.score - a.score);
    } else if (activeTab === 'recent') {
      list = list.sort((a, b) => new Date(b.releaseDate) - new Date(a.releaseDate));
    } else if (activeTab !== 'all') {
      list = list.filter((m) => m.genre.includes(activeTab));
    }
    return list;
  }, [activeTab]);

  const handleGeoLocation = () => {
    if (!navigator.geolocation) {
      setGeoStatus('error');
      setGeoText('이 브라우저에서는 위치 기능을 지원하지 않습니다.');
      return;
    }
    setGeoStatus('loading');
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        setGeoStatus('success');
        setGeoText(
          `위도 ${pos.coords.latitude.toFixed(4)}, 경도 ${pos.coords.longitude.toFixed(4)} — 주변 상영관 검색 준비 완료`
        );
      },
      () => {
        setGeoStatus('error');
        setGeoText('위치 정보를 가져올 수 없습니다. 직접 주소를 입력해 주세요.');
      }
    );
  };

  return (
    <main className={styles.main}>
      {/* ─── 현재 상영작 섹션 ─── */}
      <section className={styles.moviesSection}>
        <div className={styles.sectionHeader}>
          <h2 className={styles.sectionTitle}>현재 상영작</h2>
          <p className={styles.sectionSub}>CGV · 롯데시네마 · 메가박스 통합 상영 정보</p>
        </div>

        {/* 필터 탭 */}
        <div className={styles.filterTabs}>
          {FILTER_TABS.map((tab) => (
            <button
              key={tab.id}
              className={`${styles.tab} ${activeTab === tab.id ? styles.tabActive : ''}`}
              onClick={() => setActiveTab(tab.id)}
            >
              {tab.label}
            </button>
          ))}
        </div>

        {/* 영화 그리드 */}
        {filteredMovies.length > 0 ? (
          <div className={styles.movieGrid}>
            {filteredMovies.map((movie) => (
              <MovieCard key={movie.movieId} movie={movie} />
            ))}
          </div>
        ) : (
          <div className={styles.empty}>
            <span className={styles.emptyIcon}>🎬</span>
            <p>해당 조건의 영화가 없습니다.</p>
          </div>
        )}
      </section>

      {/* ─── 위치 기반 상영관 찾기 섹션 ─── */}
      <section className={styles.locationSection}>
        <div className={styles.locationCard}>
          <div className={styles.locationLeft}>
            <div className={styles.locationIconWrap}>
              <span className={styles.locationIcon}>📍</span>
            </div>
          </div>
          <div className={styles.locationBody}>
            <h2 className={styles.locationTitle}>가까운 상영관 찾기</h2>
            <p className={styles.locationDesc}>
              현재 위치 또는 주소를 입력하면 주변 CGV · 롯데시네마 · 메가박스를
              거리순으로 찾아드려요.
            </p>

            {geoStatus === 'success' && (
              <p className={styles.geoSuccess}>✓ {geoText}</p>
            )}
            {geoStatus === 'error' && (
              <p className={styles.geoError}>✕ {geoText}</p>
            )}

            <div className={styles.locationControls}>
              <div className={styles.addressRow}>
                <input
                  type="text"
                  className={styles.addressInput}
                  placeholder="예) 서울 강남구 역삼동"
                  value={address}
                  onChange={(e) => setAddress(e.target.value)}
                  onKeyDown={(e) => e.key === 'Enter' && address.trim() && console.log('주소 검색:', address)}
                />
                <button
                  className={styles.findBtn}
                  disabled={!address.trim()}
                  onClick={() => console.log('주소 검색:', address)}
                >
                  찾기
                </button>
              </div>

              <div className={styles.orDivider}>
                <span>또는</span>
              </div>

              <button
                className={styles.geoBtn}
                onClick={handleGeoLocation}
                disabled={geoStatus === 'loading'}
              >
                {geoStatus === 'loading' ? (
                  <>⏳ 위치 확인 중...</>
                ) : (
                  <>📍 내 현재 위치 사용하기</>
                )}
              </button>
            </div>
          </div>
        </div>
      </section>
    </main>
  );
}
