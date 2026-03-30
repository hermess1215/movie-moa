import { useState, useMemo } from 'react';
import { mockCinemas } from '../mock/schedules';
import styles from './MapPage.module.css';

const COMPANY_TABS = ['전체', 'CGV', '롯데시네마', '메가박스'];

export default function MapPage() {
  const [activeCompany, setActiveCompany] = useState('전체');
  const [selectedCinema, setSelectedCinema] = useState(null);
  const [address, setAddress] = useState('');
  const [geoStatus, setGeoStatus] = useState('idle');

  const filtered = useMemo(
    () => activeCompany === '전체'
      ? mockCinemas
      : mockCinemas.filter((c) => c.company === activeCompany),
    [activeCompany]
  );

  const handleGeo = () => {
    if (!navigator.geolocation) return;
    setGeoStatus('loading');
    navigator.geolocation.getCurrentPosition(
      () => setGeoStatus('success'),
      () => setGeoStatus('error')
    );
  };

  return (
    <main className={styles.main}>
      <div className={styles.header}>
        <h1 className={styles.pageTitle}>상영관 지도</h1>
        <p className={styles.pageSub}>현재 위치 또는 주소를 기준으로 주변 상영관을 찾아보세요.</p>
      </div>

      <div className={styles.layout}>
        {/* ─── 좌측 패널 ─── */}
        <aside className={styles.panel}>
          {/* 위치 입력 */}
          <div className={styles.locationBox}>
            <div className={styles.addressRow}>
              <input
                type="text"
                className={styles.addressInput}
                placeholder="주소를 입력하세요"
                value={address}
                onChange={(e) => setAddress(e.target.value)}
              />
              <button className={styles.findBtn} disabled={!address.trim()}>검색</button>
            </div>
            <button
              className={`${styles.geoBtn} ${geoStatus === 'success' ? styles.geoBtnActive : ''}`}
              onClick={handleGeo}
              disabled={geoStatus === 'loading'}
            >
              {geoStatus === 'loading' ? '⏳ 위치 확인 중...'
                : geoStatus === 'success' ? '✓ 내 위치 사용 중'
                : '📍 내 위치 사용'}
            </button>
          </div>

          {/* 예매처 필터 */}
          <div className={styles.companyTabs}>
            {COMPANY_TABS.map((c) => (
              <button
                key={c}
                className={`${styles.companyTab} ${activeCompany === c ? styles.companyTabActive : ''} ${
                  c === 'CGV' ? styles.tabCgv
                  : c === '롯데시네마' ? styles.tabLotte
                  : c === '메가박스' ? styles.tabMega
                  : ''
                }`}
                onClick={() => setActiveCompany(c)}
              >
                {c}
              </button>
            ))}
          </div>

          {/* 상영관 목록 */}
          <div className={styles.cinemaList}>
            <p className={styles.listCount}>총 {filtered.length}개 상영관</p>
            {filtered.map((cinema) => (
              <div
                key={cinema.cinemaId}
                className={`${styles.cinemaItem} ${selectedCinema === cinema.cinemaId ? styles.cinemaItemActive : ''}`}
                onClick={() => setSelectedCinema(cinema.cinemaId)}
              >
                <div className={styles.cinemaTop}>
                  <span
                    className={`${styles.companyBadge} ${
                      cinema.company === 'CGV' ? styles.badgeCgv
                      : cinema.company === '롯데시네마' ? styles.badgeLotte
                      : styles.badgeMega
                    }`}
                  >
                    {cinema.company === '롯데시네마' ? '롯데' : cinema.company}
                  </span>
                  <span className={styles.cinemaName}>{cinema.name}</span>
                  <span className={styles.distance}>{cinema.distance}km</span>
                </div>
                <p className={styles.cinemaAddr}>{cinema.address}</p>
              </div>
            ))}
          </div>
        </aside>

        {/* ─── 지도 영역 ─── */}
        <div className={styles.mapArea}>
          <div className={styles.mapPlaceholder}>
            <div className={styles.mapInner}>
              <span className={styles.mapIcon}>🗺️</span>
              <p className={styles.mapTitle}>카카오맵 API 연동 예정</p>
              <p className={styles.mapDesc}>
                백엔드 구현 후 카카오맵 API를 연동하면<br />
                이 영역에 실제 지도와 상영관 핀이 표시됩니다.
              </p>
              {selectedCinema && (() => {
                const cinema = mockCinemas.find((c) => c.cinemaId === selectedCinema);
                return cinema ? (
                  <div className={styles.selectedInfo}>
                    <span className={styles.selectedPin}>📍</span>
                    <span className={styles.selectedName}>{cinema.name}</span>
                    <span className={styles.selectedAddr}>{cinema.address}</span>
                  </div>
                ) : null;
              })()}
            </div>
          </div>
        </div>
      </div>
    </main>
  );
}
