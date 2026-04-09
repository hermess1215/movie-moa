package com.moviemoa.domain.cinema.service;

import com.moviemoa.domain.cinema.entity.Cinema;
import com.moviemoa.domain.cinema.entity.CinemaCompany;
import com.moviemoa.domain.cinema.repository.CinemaCompanyRepository;
import com.moviemoa.domain.cinema.repository.CinemaRepository;
import com.moviemoa.infra.kakao.KakaoLocalService;
import com.moviemoa.infra.kakao.KakaoLocalService.KakaoPlaceResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CinemaInitService {

    private final CinemaRepository cinemaRepository;
    private final CinemaCompanyRepository cinemaCompanyRepository;
    private final KakaoLocalService kakaoLocalService;

    // CGV 크롤러 THEATER_MAP의 극장명과 동일하게 유지
    private static final List<String> CGV_CINEMAS = List.of(
            "CGV강남", "CGV용산아이파크몰", "CGV왕십리", "CGV홍대",
            "CGV잠실", "CGV영등포", "CGV신촌아트레온", "CGV강동",
            "CGV목동", "CGV마포", "CGV강변", "CGV수원",
            "CGV부천", "CGV판교", "CGV대전터미널",
            "CGV광주터미널", "CGV부산서면", "CGV센텀시티", "CGV대구현대"
    );

    // 메가박스 크롤러 BRANCH_MAP의 displayName과 동일하게 유지 → "메가박스 {name}"
    private static final Map<String, String> MEGABOX_CINEMAS = new LinkedHashMap<>();
    static {
        MEGABOX_CINEMAS.put("코엑스", "메가박스 코엑스");
        MEGABOX_CINEMAS.put("강남", "메가박스 강남");
        MEGABOX_CINEMAS.put("홍대", "메가박스 홍대");
        MEGABOX_CINEMAS.put("영등포", "메가박스 영등포");
        MEGABOX_CINEMAS.put("목동", "메가박스 목동");
        MEGABOX_CINEMAS.put("상암월드컵경기장", "메가박스 상암월드컵경기장");
        MEGABOX_CINEMAS.put("신촌", "메가박스 신촌");
        MEGABOX_CINEMAS.put("강동", "메가박스 강동");
        MEGABOX_CINEMAS.put("수원", "메가박스 수원");
        MEGABOX_CINEMAS.put("부산해운대", "메가박스 부산해운대");
        MEGABOX_CINEMAS.put("부산서면", "메가박스 부산서면");
        MEGABOX_CINEMAS.put("대구", "메가박스 대구");
        MEGABOX_CINEMAS.put("광주", "메가박스 광주");
        MEGABOX_CINEMAS.put("대전", "메가박스 대전");
        MEGABOX_CINEMAS.put("인천", "메가박스 인천");
    }

    @Transactional
    public CinemaInitResult initAllCinemas() {
        int saved = 0;
        int skipped = 0;
        List<String> failed = new ArrayList<>();

        CinemaCompany cgv = findCompany("CGV");
        CinemaCompany lotte = findCompany("롯데시네마");
        CinemaCompany megabox = findCompany("메가박스");

        // CGV
        if (cgv != null) {
            for (String name : CGV_CINEMAS) {
                CinemaInitItem result = saveCinema(cgv, name, name);
                if (result == CinemaInitItem.SAVED) saved++;
                else if (result == CinemaInitItem.SKIPPED) skipped++;
                else failed.add(name);
                sleep(150);
            }
        }

        // 메가박스
        if (megabox != null) {
            for (Map.Entry<String, String> entry : MEGABOX_CINEMAS.entrySet()) {
                String dbName = entry.getValue();           // "메가박스 코엑스"
                String searchQuery = "메가박스 " + entry.getKey(); // 카카오 검색어
                CinemaInitItem result = saveCinema(megabox, dbName, searchQuery);
                if (result == CinemaInitItem.SAVED) saved++;
                else if (result == CinemaInitItem.SKIPPED) skipped++;
                else failed.add(dbName);
                sleep(150);
            }
        }

        // 롯데시네마: 카카오에 "롯데시네마 {지점명}"으로 검색
        // LotteCrawler가 API에서 동적으로 극장 목록을 가져오므로,
        // 주요 지점만 미리 등록
        if (lotte != null) {
            for (String name : LOTTE_CINEMAS) {
                String dbName = "롯데시네마 " + name;
                CinemaInitItem result = saveCinema(lotte, dbName, "롯데시네마 " + name);
                if (result == CinemaInitItem.SAVED) saved++;
                else if (result == CinemaInitItem.SKIPPED) skipped++;
                else failed.add(dbName);
                sleep(150);
            }
        }

        log.info("영화관 초기화 완료: 저장={}, 스킵={}, 실패={}", saved, skipped, failed.size());
        return new CinemaInitResult(saved, skipped, failed);
    }

    private CinemaInitItem saveCinema(CinemaCompany company, String dbName, String searchQuery) {
        // 이미 존재하면 스킵
        boolean exists = cinemaRepository.findAllByCompanyId(company.getCompanyId())
                .stream()
                .anyMatch(c -> c.getName().equals(dbName));
        if (exists) {
            log.debug("이미 존재하는 영화관 스킵: {}", dbName);
            return CinemaInitItem.SKIPPED;
        }

        Optional<KakaoPlaceResult> result = kakaoLocalService.searchPlace(searchQuery);
        if (result.isEmpty()) {
            log.warn("카카오 검색 실패: {}", searchQuery);
            return CinemaInitItem.FAILED;
        }

        KakaoPlaceResult place = result.get();
        Cinema cinema = Cinema.builder()
                .company(company)
                .name(dbName)
                .address(place.address())
                .latitude(place.latitude())
                .longitude(place.longitude())
                .phone(place.phone().isBlank() ? null : place.phone())
                .build();

        cinemaRepository.save(cinema);
        log.debug("영화관 저장: {} ({})", dbName, place.address());
        return CinemaInitItem.SAVED;
    }

    private CinemaCompany findCompany(String name) {
        return cinemaCompanyRepository.findByName(name).orElseGet(() -> {
            log.warn("예매처를 찾을 수 없습니다: {}", name);
            return null;
        });
    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private enum CinemaInitItem { SAVED, SKIPPED, FAILED }

    // 롯데시네마 주요 지점
    private static final List<String> LOTTE_CINEMAS = List.of(
            "건대입구", "홍대입구", "신림", "구로", "노원",
            "강남", "잠실", "월드타워", "수원", "인천",
            "부평", "대전", "대구", "부산광복", "해운대",
            "광주", "전주", "창원"
    );

    public record CinemaInitResult(int saved, int skipped, List<String> failed) {}
}
