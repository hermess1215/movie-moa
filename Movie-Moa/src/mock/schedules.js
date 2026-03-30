// Mock 상영관 + 시간표 데이터

export const mockCinemas = [
  { cinemaId: 1, company: 'CGV', name: 'CGV 강남', address: '서울 강남구 강남대로 438', distance: 0.3 },
  { cinemaId: 2, company: 'CGV', name: 'CGV 홍대', address: '서울 마포구 양화로 188', distance: 1.4 },
  { cinemaId: 3, company: 'CGV', name: 'CGV 용산아이파크몰', address: '서울 용산구 한강대로 23길 55', distance: 2.1 },
  { cinemaId: 4, company: '롯데시네마', name: '롯데시네마 건대입구', address: '서울 광진구 능동로 90', distance: 0.8 },
  { cinemaId: 5, company: '롯데시네마', name: '롯데시네마 잠실', address: '서울 송파구 올림픽로 240', distance: 3.5 },
  { cinemaId: 6, company: '롯데시네마', name: '롯데시네마 월드타워', address: '서울 송파구 올림픽로 300', distance: 3.8 },
  { cinemaId: 7, company: '메가박스', name: '메가박스 코엑스', address: '서울 강남구 봉은사로 524', distance: 1.0 },
  { cinemaId: 8, company: '메가박스', name: '메가박스 강변', address: '서울 광진구 강변역로 50', distance: 2.3 },
  { cinemaId: 9, company: '메가박스', name: '메가박스 센트럴', address: '서울 중구 을지로 30', distance: 4.2 },
];

function addMinutes(timeStr, minutes) {
  const [h, m] = timeStr.split(':').map(Number);
  const total = h * 60 + m + minutes;
  const nh = Math.floor(total / 60) % 24;
  const nm = total % 60;
  return `${String(nh).padStart(2, '0')}:${String(nm).padStart(2, '0')}`;
}

const ALL_STARTS = ['09:30', '11:30', '13:30', '15:30', '17:30', '19:30', '21:30'];

// movieId + cinemaId 기반으로 결정론적 시간표 생성
export function generateSchedules(movie) {
  return mockCinemas.map((cinema) => {
    const offset = cinema.cinemaId % 3;
    const startSlots = ALL_STARTS.slice(offset, offset + 4);
    const times = startSlots.map((start, i) => {
      const screenType =
        cinema.company === 'CGV' && i === 1
          ? 'IMAX'
          : cinema.company === '메가박스' && i === 2
          ? '4DX'
          : '일반';
      return {
        scheduleId: cinema.cinemaId * 10 + i,
        startTime: start,
        endTime: addMinutes(start, movie.runningTime + 10), // 광고 10분 포함
        screenType,
        bookingLink: '#',
      };
    });
    return { ...cinema, times };
  });
}

export const MOVIE_SYNOPSES = {
  1: '광역수사대 강철중 형사는 서울 도심을 누비며 잔인한 연쇄 범죄 조직을 추격한다. 치밀한 두뇌싸움과 압도적 액션이 펼쳐지는 베테랑 시리즈 2탄.',
  2: '무덤을 잘못 건드린 가족에게 기이한 재앙이 닥치고, 풍수사와 무당이 파묘 의식을 집행한다. 한국 무속 공포의 정수를 담은 충격적인 이야기.',
  3: '광역범죄수사대 마석도 형사가 이번에는 더 거대하고 잔인한 범죄 조직을 상대한다. 통쾌한 액션과 절묘한 유머가 공존하는 시리즈 4탄.',
  4: '성장한 라일리의 머릿속에 새로운 감정 "불안"이 등장한다. 기존 감정들과 충돌하며 사춘기를 헤쳐 나가는 픽사의 감동적인 속편.',
  5: '남한으로 탈출하려는 북한 군인과 이를 막으려는 추격자. 목숨을 건 24시간의 탈주극이 38선을 배경으로 숨 막히게 펼쳐진다.',
  6: '데드풀과 울버린이 마블 멀티버스에서 처음 만난다. 두 안티히어로의 유쾌하고 폭발적인 케미스트리로 가득 찬 마블 최초의 R등급 작품.',
  7: '아서 플렉의 이야기가 뮤지컬 형식으로 계속된다. 조커와 할리 퀸의 광기 어린 사랑과 법정 드라마가 교차하는 파격적인 속편.',
  8: '옵티머스 프라임이 되기 전, 오리온 팩스의 이야기. 사이버트론 행성에서 시작된 오토봇과 디셉티콘 대립의 기원을 담은 애니메이션.',
  9: '우주 식민지에 고립된 생존자들이 에이리언의 공포와 사투를 벌인다. 시리즈의 공포와 긴장감을 되살린 신세대 에이리언 영화.',
  10: '1979년 12월 12일, 전두환의 군사 반란에 맞선 계엄사령관의 9시간. 대한민국 역사의 가장 비극적인 밤을 생생하게 재현한 역작.',
  11: '닥터 둠의 등장으로 마블 유니버스가 전례 없는 위기에 처한다. 멀티버스를 걸고 펼쳐지는 어벤져스의 운명적인 대결.',
  12: '17번째로 죽고 복제되는 미키는 점점 인간의 감정과 의지를 갖게 된다. 봉준호 감독의 독창적인 시선으로 그린 SF 블랙 코미디.',
};
