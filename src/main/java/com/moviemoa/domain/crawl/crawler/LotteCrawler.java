package com.moviemoa.domain.crawl.crawler;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.moviemoa.domain.schedule.entity.ScreenType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 롯데시네마 크롤러
 *
 * 극장 목록 API
 *   POST http://www.lottecinema.co.kr/LCWS/Cinema/CinemaData.aspx
 *   Body: ParamList={"MethodName":"GetCinemaItems","channelType":"MW","osType":"","osVersion":""}
 *   Response: { "Cinemas": { "Items": [ { "CinemaID": "...", "CinemaName": "...", ... } ] } }
 *
 * 상영 시간표 API
 *   POST http://www.lottecinema.co.kr/LCWS/Ticketing/TicketingData.aspx
 *   Body: ParamList={"MethodName":"GetPlaySequence","playDate":"YYYY-MM-DD","cinemaID":"...","representationMovieCode":"","channelType":"MW","osType":"","osVersion":""}
 *   Response: { "PlaySeqsHeader": [...], "PlaySeqs": [...] }
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LotteCrawler implements CinemaCrawler {

    private static final String CINEMA_LIST_URL =
            "http://www.lottecinema.co.kr/LCWS/Cinema/CinemaData.aspx";
    private static final String SCHEDULE_URL =
            "http://www.lottecinema.co.kr/LCWS/Ticketing/TicketingData.aspx";
    private static final String BOOKING_BASE =
            "https://www.lottecinema.co.kr/NLCHS/Ticketing/ScheduleView";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public String getCompanyName() {
        return "롯데시네마";
    }

    @Override
    public List<ScheduleCrawlData> crawl(Long companyId) {
        List<ScheduleCrawlData> results = new ArrayList<>();
        LocalDate today = LocalDate.now();
        String playDate = today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        // 1단계: 극장 목록 조회
        List<LotteCinemaInfo> cinemaList = fetchCinemaList();
        if (cinemaList.isEmpty()) {
            log.warn("롯데시네마 극장 목록을 가져오지 못했습니다.");
            return results;
        }

        log.info("롯데시네마 극장 목록: {}개", cinemaList.size());

        // 2단계: 극장별 시간표 조회
        for (LotteCinemaInfo cinema : cinemaList) {
            try {
                List<ScheduleCrawlData> schedules = fetchSchedule(cinema, playDate, today);
                results.addAll(schedules);
                log.debug("롯데시네마 {} 크롤링: {}건", cinema.name, schedules.size());
                Thread.sleep(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                log.warn("롯데시네마 {} 크롤링 실패: {}", cinema.name, e.getMessage());
            }
        }

        log.info("롯데시네마 크롤링 완료: 총 {}건", results.size());
        return results;
    }

    private List<LotteCinemaInfo> fetchCinemaList() {
        List<LotteCinemaInfo> list = new ArrayList<>();
        try {
            String paramJson = "{\"MethodName\":\"GetCinemaItems\",\"channelType\":\"MW\","
                    + "\"osType\":\"\",\"osVersion\":\"\"}";

            String responseStr = postFormRequest(CINEMA_LIST_URL, paramJson);
            JsonNode root = objectMapper.readTree(responseStr);
            JsonNode items = root.path("Cinemas").path("Items");

            if (!items.isArray()) return list;

            for (JsonNode item : items) {
                String cinemaId = item.path("CinemaID").asText("");
                String cinemaName = item.path("CinemaNameKR").asText(
                        item.path("CinemaName").asText(""));
                String divCode = item.path("DivisionCode").asText("");
                String detailDivCode = item.path("DetailDivisionCode").asText("");

                if (!cinemaId.isEmpty() && !cinemaName.isEmpty()) {
                    list.add(new LotteCinemaInfo(cinemaId, cinemaName, divCode, detailDivCode));
                }
            }
        } catch (Exception e) {
            log.error("롯데시네마 극장 목록 조회 실패: {}", e.getMessage());
        }
        return list;
    }

    private List<ScheduleCrawlData> fetchSchedule(LotteCinemaInfo cinema,
                                                    String playDate, LocalDate today) {
        List<ScheduleCrawlData> results = new ArrayList<>();
        try {
            String paramJson = String.format(
                    "{\"MethodName\":\"GetPlaySequence\","
                            + "\"channelType\":\"MW\","
                            + "\"osType\":\"\","
                            + "\"osVersion\":\"\","
                            + "\"playDate\":\"%s\","
                            + "\"cinemaID\":\"%s\","
                            + "\"representationMovieCode\":\"\"}",
                    playDate, cinema.id);

            String responseStr = postFormRequest(SCHEDULE_URL, paramJson);
            JsonNode root = objectMapper.readTree(responseStr);

            // 영화 제목 목록: PlaySeqsHeader
            JsonNode headers = root.path("PlaySeqsHeader");
            // 상영 회차 목록: PlaySeqs
            JsonNode playSeqs = root.path("PlaySeqs");

            if (!playSeqs.isArray()) return results;

            // movieCode -> title 매핑
            java.util.Map<String, String> movieTitleMap = new java.util.HashMap<>();
            if (headers.isArray()) {
                for (JsonNode header : headers) {
                    String code = header.path("RepresentationMovieCode").asText("");
                    String title = header.path("MovieNameKR").asText(
                            header.path("MovieName").asText(""));
                    if (!code.isEmpty()) movieTitleMap.put(code, title);
                }
            }

            for (JsonNode seq : playSeqs) {
                try {
                    String movieCode = seq.path("RepresentationMovieCode").asText("");
                    String movieTitle = movieTitleMap.getOrDefault(movieCode,
                            seq.path("MovieNameKR").asText(seq.path("MovieName").asText("")));
                    if (movieTitle.isEmpty()) continue;

                    String startTimeStr = seq.path("StartTime").asText("").trim();
                    String endTimeStr = seq.path("EndTime").asText("").trim();
                    String screenName = seq.path("ScreenNameKR").asText(
                            seq.path("ScreenName").asText(""));
                    int totalSeats = seq.path("TotalSeatCount").asInt(0);
                    int remainSeats = seq.path("RemainSeatCount").asInt(0);

                    if (startTimeStr.length() < 5) continue;

                    LocalTime startTime = LocalTime.parse(
                            startTimeStr.substring(0, 5),
                            DateTimeFormatter.ofPattern("HH:mm"));
                    LocalDateTime startDt = LocalDateTime.of(today, startTime);

                    LocalDateTime endDt = null;
                    if (endTimeStr.length() >= 5) {
                        try {
                            LocalTime endTime = LocalTime.parse(
                                    endTimeStr.substring(0, 5),
                                    DateTimeFormatter.ofPattern("HH:mm"));
                            endDt = LocalDateTime.of(today, endTime);
                            if (endDt.isBefore(startDt)) endDt = endDt.plusDays(1);
                        } catch (Exception ignored) {}
                    }

                    String bookingLink = BOOKING_BASE
                            + "?playDe=" + playDate.replace("-", "")
                            + "&cinemaID=" + cinema.id;

                    results.add(ScheduleCrawlData.builder()
                            .movieTitle(movieTitle)
                            .cinemaName("롯데시네마 " + cinema.name)
                            .screenName(screenName)
                            .screenType(parseScreenType(screenName))
                            .startTime(startDt)
                            .endTime(endDt)
                            .totalSeats(totalSeats > 0 ? totalSeats : null)
                            .remainingSeats(remainSeats > 0 ? remainSeats : null)
                            .bookingLink(bookingLink)
                            .build());
                } catch (Exception e) {
                    log.debug("롯데시네마 회차 파싱 실패: {}", e.getMessage());
                }
            }
        } catch (Exception e) {
            log.warn("롯데시네마 {} 시간표 조회 실패: {}", cinema.name, e.getMessage());
        }
        return results;
    }

    /**
     * form-urlencoded POST 요청: ParamList={json}
     */
    private String postFormRequest(String url, String paramJson) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.set("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
        headers.set("Referer", "https://www.lottecinema.co.kr");

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("ParamList", paramJson);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);
        return restTemplate.postForObject(url, request, String.class);
    }

    private ScreenType parseScreenType(String text) {
        if (text == null) return ScreenType.NORMAL;
        String upper = text.toUpperCase();
        if (upper.contains("IMAX")) return ScreenType.IMAX;
        if (upper.contains("4DX")) return ScreenType.FOUR_DX;
        if (upper.contains("SCREENX")) return ScreenType.SCREENX;
        return ScreenType.NORMAL;
    }

    private record LotteCinemaInfo(String id, String name, String divCode, String detailDivCode) {}
}
