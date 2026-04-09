package com.moviemoa.domain.crawl.crawler;

import com.moviemoa.domain.schedule.entity.ScreenType;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * CGV 크롤러
 * URL: http://www.cgv.co.kr/common/showtimes/iframeTheater.aspx?areacode={}&theatercode={}&date={}
 * 응답: HTML → Jsoup으로 파싱
 */
@Slf4j
@Component
public class CgvCrawler implements CinemaCrawler {

    private static final String CGV_SCHEDULE_URL =
            "http://www.cgv.co.kr/common/showtimes/iframeTheater.aspx";
    private static final String CGV_BOOKING_BASE = "https://www.cgv.co.kr";
    private static final int TIMEOUT_MS = 15_000;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    /**
     * 주요 CGV 극장 코드 (theatercode → 표시명)
     * areacode: 01=서울, 02=경기, 03=인천, ...
     */
    private static final Map<String, String[]> THEATER_MAP = new LinkedHashMap<>();

    static {
        // {theatercode, areacode, displayName}
        THEATER_MAP.put("0056", new String[]{"01", "CGV강남"});
        THEATER_MAP.put("0013", new String[]{"01", "CGV용산아이파크몰"});
        THEATER_MAP.put("0101", new String[]{"01", "CGV왕십리"});
        THEATER_MAP.put("0216", new String[]{"01", "CGV홍대"});
        THEATER_MAP.put("0214", new String[]{"01", "CGV잠실"});
        THEATER_MAP.put("0068", new String[]{"01", "CGV영등포"});
        THEATER_MAP.put("0118", new String[]{"01", "CGV신촌아트레온"});
        THEATER_MAP.put("0036", new String[]{"01", "CGV강동"});
        THEATER_MAP.put("0058", new String[]{"01", "CGV목동"});
        THEATER_MAP.put("0228", new String[]{"01", "CGV마포"});
        THEATER_MAP.put("0001", new String[]{"01", "CGV강변"});
        THEATER_MAP.put("0221", new String[]{"02", "CGV수원"});
        THEATER_MAP.put("0153", new String[]{"02", "CGV부천"});
        THEATER_MAP.put("0203", new String[]{"02", "CGV판교"});
        THEATER_MAP.put("0077", new String[]{"04", "CGV대전터미널"});
        THEATER_MAP.put("0079", new String[]{"05", "CGV광주터미널"});
        THEATER_MAP.put("0082", new String[]{"06", "CGV부산서면"});
        THEATER_MAP.put("0086", new String[]{"06", "CGV센텀시티"});
        THEATER_MAP.put("0174", new String[]{"07", "CGV대구현대"});
    }

    @Override
    public String getCompanyName() {
        return "CGV";
    }

    @Override
    public List<ScheduleCrawlData> crawl(Long companyId) {
        List<ScheduleCrawlData> results = new ArrayList<>();
        String dateStr = LocalDate.now().format(DATE_FMT);

        for (Map.Entry<String, String[]> entry : THEATER_MAP.entrySet()) {
            String theaterCode = entry.getKey();
            String areaCode = entry.getValue()[0];
            String displayName = entry.getValue()[1];

            try {
                List<ScheduleCrawlData> theaterData = crawlTheater(theaterCode, areaCode, displayName, dateStr);
                results.addAll(theaterData);
                log.debug("CGV {} 크롤링: {}건", displayName, theaterData.size());
                Thread.sleep(300); // 요청 간 딜레이
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                log.warn("CGV {} 크롤링 실패: {}", displayName, e.getMessage());
            }
        }

        log.info("CGV 크롤링 완료: 총 {}건", results.size());
        return results;
    }

    private List<ScheduleCrawlData> crawlTheater(String theaterCode, String areaCode,
                                                   String displayName, String dateStr) throws Exception {
        List<ScheduleCrawlData> results = new ArrayList<>();
        LocalDate today = LocalDate.now();

        String url = CGV_SCHEDULE_URL
                + "?areacode=" + areaCode
                + "&theatercode=" + theaterCode
                + "&date=" + dateStr;

        Document doc = Jsoup.connect(url)
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/120.0 Safari/537.36")
                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                .header("Accept-Language", "ko-KR,ko;q=0.9")
                .header("Referer", "https://www.cgv.co.kr")
                .timeout(TIMEOUT_MS)
                .get();

        // 영화별 섹션: body > div > div.sect-showtimes > ul > li
        Elements movieSections = doc.select("div.sect-showtimes > ul > li");

        for (Element movieSection : movieSections) {
            // 영화 제목
            String movieTitle = movieSection.select("div.info-movie > a > strong").text().trim();
            if (movieTitle.isEmpty()) {
                movieTitle = movieSection.select("div.info-movie strong").text().trim();
            }
            if (movieTitle.isEmpty()) continue;

            // 상영관(홀) 별 순회
            Elements hallDivs = movieSection.select("div.type-hall");
            for (Element hallDiv : hallDivs) {
                // 상영관 정보: ul > li 에 hall_type, hall_name, hall_total_seat 순서로 있음
                Elements hallInfoItems = hallDiv.select("div.info-hall ul li");
                String hallType = hallInfoItems.size() > 0 ? hallInfoItems.get(0).text().trim() : "";
                String hallName = hallInfoItems.size() > 1 ? hallInfoItems.get(1).text().trim() : "";
                ScreenType screenType = parseScreenType(hallType + " " + hallName);

                // 상영 시간 목록
                Elements timeItems = hallDiv.select("div.info-timetable ul li");
                for (Element timeItem : timeItems) {
                    Element anchor = timeItem.selectFirst("a");
                    if (anchor == null) continue;

                    String fullText = anchor.text().trim();
                    if (fullText.length() < 5) continue;

                    // fullText 형식: "14:30100" → 앞 5자리 = 시간, 나머지 = 잔여좌석
                    String startTimeStr = fullText.substring(0, 5);
                    String seatsStr = fullText.length() > 5 ? fullText.substring(5).replaceAll("[^0-9]", "") : "";

                    String href = anchor.attr("href");
                    String bookingLink = href.startsWith("http") ? href : CGV_BOOKING_BASE + href;
                    if (bookingLink.equals(CGV_BOOKING_BASE)) {
                        bookingLink = CGV_BOOKING_BASE + "/ticket/Booking.aspx?theaterCode=" + theaterCode;
                    }

                    try {
                        LocalTime startTime = LocalTime.parse(startTimeStr, DateTimeFormatter.ofPattern("HH:mm"));
                        LocalDateTime startDt = LocalDateTime.of(today, startTime);

                        Integer remaining = seatsStr.isEmpty() ? null : Integer.parseInt(seatsStr);

                        results.add(ScheduleCrawlData.builder()
                                .movieTitle(movieTitle)
                                .cinemaName(displayName)
                                .screenName(hallName.isEmpty() ? hallType : hallName)
                                .screenType(screenType)
                                .startTime(startDt)
                                .endTime(null) // CGV HTML에서는 종료시간 미제공
                                .totalSeats(null)
                                .remainingSeats(remaining)
                                .bookingLink(bookingLink)
                                .build());
                    } catch (Exception e) {
                        log.debug("CGV 시간 파싱 실패 ({}): {}", displayName, fullText);
                    }
                }
            }
        }
        return results;
    }

    private ScreenType parseScreenType(String text) {
        if (text == null) return ScreenType.NORMAL;
        String upper = text.toUpperCase();
        if (upper.contains("IMAX")) return ScreenType.IMAX;
        if (upper.contains("4DX")) return ScreenType.FOUR_DX;
        if (upper.contains("SCREENX")) return ScreenType.SCREENX;
        return ScreenType.NORMAL;
    }
}
