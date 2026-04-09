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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 메가박스 크롤러
 *
 * 시간표 API (POST, form-data)
 *   URL: https://www.megabox.co.kr/on/oh/ohc/Brch/schedulePage.do
 *   Params: masterType=brch, brchNo={지점번호}, brchNo1={지점번호}, firstAt=Y, playDe={YYYYMMDD}
 *   Response JSON: { "megaMap": { "movieFormList": [ { "movieNo", "movieNm", "brchNm",
 *                   "playStartTime", "playEndTime", "screenDiv", "totalSeatCnt", "restSeatCnt",
 *                   "seatBookingLink" } ] } }
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MegaboxCrawler implements CinemaCrawler {

    private static final String SCHEDULE_URL =
            "https://www.megabox.co.kr/on/oh/ohc/Brch/schedulePage.do";
    private static final String BOOKING_BASE = "https://www.megabox.co.kr";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    /**
     * 주요 메가박스 지점 번호 (brchNo → 표시명)
     */
    private static final Map<String, String> BRANCH_MAP = new LinkedHashMap<>();

    static {
        BRANCH_MAP.put("0013", "코엑스");
        BRANCH_MAP.put("0062", "강남");
        BRANCH_MAP.put("0031", "홍대");
        BRANCH_MAP.put("0020", "영등포");
        BRANCH_MAP.put("0004", "목동");
        BRANCH_MAP.put("0017", "상암월드컵경기장");
        BRANCH_MAP.put("0030", "신촌");
        BRANCH_MAP.put("0016", "강동");
        BRANCH_MAP.put("0086", "수원");
        BRANCH_MAP.put("0049", "부산해운대");
        BRANCH_MAP.put("0059", "부산서면");
        BRANCH_MAP.put("0067", "대구");
        BRANCH_MAP.put("0080", "광주");
        BRANCH_MAP.put("0065", "대전");
        BRANCH_MAP.put("0047", "인천");
    }

    @Override
    public String getCompanyName() {
        return "메가박스";
    }

    @Override
    public List<ScheduleCrawlData> crawl(Long companyId) {
        List<ScheduleCrawlData> results = new ArrayList<>();
        String playDe = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        LocalDate today = LocalDate.now();

        for (Map.Entry<String, String> entry : BRANCH_MAP.entrySet()) {
            String brchNo = entry.getKey();
            String branchDisplayName = entry.getValue();

            try {
                List<ScheduleCrawlData> schedules = crawlBranch(brchNo, branchDisplayName, playDe, today);
                results.addAll(schedules);
                log.debug("메가박스 {} 크롤링: {}건", branchDisplayName, schedules.size());
                Thread.sleep(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                log.warn("메가박스 {} 크롤링 실패: {}", branchDisplayName, e.getMessage());
            }
        }

        log.info("메가박스 크롤링 완료: 총 {}건", results.size());
        return results;
    }

    private List<ScheduleCrawlData> crawlBranch(String brchNo, String branchDisplayName,
                                                  String playDe, LocalDate today) {
        List<ScheduleCrawlData> results = new ArrayList<>();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.set("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
        headers.set("Referer", "https://www.megabox.co.kr");
        headers.set("X-Requested-With", "XMLHttpRequest");

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("masterType", "brch");
        body.add("brchNo", brchNo);
        body.add("brchNo1", brchNo);
        body.add("firstAt", "Y");
        body.add("playDe", playDe);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);
        String responseStr = restTemplate.postForObject(SCHEDULE_URL, request, String.class);

        if (responseStr == null || responseStr.isBlank()) return results;

        try {
            JsonNode root = objectMapper.readTree(responseStr);
            JsonNode movieList = root.path("megaMap").path("movieFormList");

            if (!movieList.isArray()) return results;

            for (JsonNode movie : movieList) {
                try {
                    String movieTitle = movie.path("movieNm").asText("").trim();
                    if (movieTitle.isEmpty()) continue;

                    String startTimeStr = movie.path("playStartTime").asText("").trim();
                    String endTimeStr = movie.path("playEndTime").asText("").trim();
                    String screenDiv = movie.path("screenDiv").asText("").trim();
                    String screenName = movie.path("screenNm").asText(screenDiv).trim();
                    int totalSeats = movie.path("totalSeatCnt").asInt(0);
                    int restSeats = movie.path("restSeatCnt").asInt(0);
                    String movieNo = movie.path("movieNo").asText("");

                    if (startTimeStr.length() < 4) continue;

                    // 시간 형식 정규화: "1430" 또는 "14:30"
                    String normalizedStart = normalizeTime(startTimeStr);
                    if (normalizedStart == null) continue;

                    LocalTime startTime = LocalTime.parse(normalizedStart,
                            DateTimeFormatter.ofPattern("HH:mm"));
                    LocalDateTime startDt = LocalDateTime.of(today, startTime);

                    LocalDateTime endDt = null;
                    String normalizedEnd = normalizeTime(endTimeStr);
                    if (normalizedEnd != null) {
                        try {
                            LocalTime endTime = LocalTime.parse(normalizedEnd,
                                    DateTimeFormatter.ofPattern("HH:mm"));
                            endDt = LocalDateTime.of(today, endTime);
                            if (endDt.isBefore(startDt)) endDt = endDt.plusDays(1);
                        } catch (Exception ignored) {}
                    }

                    // 예매 링크
                    String bookingLink = BOOKING_BASE + "/booking/steps"
                            + "?brchNo=" + brchNo
                            + "&playDate=" + playDe
                            + "&movieNo=" + movieNo;

                    results.add(ScheduleCrawlData.builder()
                            .movieTitle(movieTitle)
                            .cinemaName("메가박스 " + branchDisplayName)
                            .screenName(screenName)
                            .screenType(parseScreenType(screenDiv + " " + screenName))
                            .startTime(startDt)
                            .endTime(endDt)
                            .totalSeats(totalSeats > 0 ? totalSeats : null)
                            .remainingSeats(restSeats > 0 ? restSeats : null)
                            .bookingLink(bookingLink)
                            .build());
                } catch (Exception e) {
                    log.debug("메가박스 영화 파싱 실패: {}", e.getMessage());
                }
            }
        } catch (Exception e) {
            log.warn("메가박스 {} 응답 파싱 실패: {}", branchDisplayName, e.getMessage());
        }
        return results;
    }

    /**
     * "1430" → "14:30", "14:30" → "14:30", 그 외 → null
     */
    private String normalizeTime(String raw) {
        if (raw == null || raw.isBlank()) return null;
        String digits = raw.replaceAll("[^0-9]", "");
        if (digits.length() == 4) {
            return digits.substring(0, 2) + ":" + digits.substring(2, 4);
        }
        if (raw.contains(":") && raw.length() >= 5) {
            return raw.substring(0, 5);
        }
        return null;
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
