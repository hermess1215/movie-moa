package com.moviemoa.domain.crawl.crawler;

import com.moviemoa.domain.movie.entity.Movie;
import com.moviemoa.domain.movie.entity.MovieRating;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * CGV 현재 상영작 영화 정보 크롤러
 * URL: https://www.cgv.co.kr/movies/?lt=1&ft=0
 * 영화 제목, 포스터, 등급, 개봉일, 상영시간 등을 수집하여 Movie 엔티티로 반환
 */
@Slf4j
@Component
public class MovieInfoCrawler {

    private static final String MOVIE_LIST_URL = "https://www.cgv.co.kr/movies/?lt=1&ft=0";
    private static final String CGV_BASE = "https://www.cgv.co.kr";
    private static final int TIMEOUT_MS = 15_000;

    public List<MovieCrawlData> crawlCurrentMovies() {
        List<MovieCrawlData> results = new ArrayList<>();
        try {
            Document doc = Jsoup.connect(MOVIE_LIST_URL)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/120.0 Safari/537.36")
                    .header("Accept-Language", "ko-KR,ko;q=0.9")
                    .header("Referer", CGV_BASE)
                    .timeout(TIMEOUT_MS)
                    .get();

            // CGV 현재 상영작 목록: ol.sect-movie-chart li
            Elements movieItems = doc.select("ol.sect-movie-chart > li");
            if (movieItems.isEmpty()) {
                // 대체 selector
                movieItems = doc.select("ul.sect-movie-chart > li");
            }
            if (movieItems.isEmpty()) {
                movieItems = doc.select(".sect-movie-chart li");
            }

            log.info("CGV 영화 목록 파싱: {}개 항목", movieItems.size());

            for (Element item : movieItems) {
                try {
                    MovieCrawlData data = parseMovieItem(item);
                    if (data != null && !data.title().isBlank()) {
                        results.add(data);
                    }
                } catch (Exception e) {
                    log.debug("CGV 영화 항목 파싱 실패: {}", e.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("CGV 영화 목록 크롤링 실패: {}", e.getMessage());
        }
        log.info("CGV 영화 크롤링 완료: {}건", results.size());
        return results;
    }

    private MovieCrawlData parseMovieItem(Element item) {
        // 영화 제목
        String title = item.select("strong.title").text().trim();
        if (title.isEmpty()) {
            title = item.select("div.box-contents strong.title").text().trim();
        }
        if (title.isEmpty()) {
            title = item.select(".title").text().trim();
        }
        if (title.isEmpty()) return null;

        // 포스터
        String posterUrl = null;
        Element posterImg = item.selectFirst("a.thumb-image img, .thumb img, .poster img");
        if (posterImg != null) {
            posterUrl = posterImg.attr("src");
            if (posterUrl.isEmpty()) posterUrl = posterImg.attr("data-src");
        }
        if (posterUrl != null && posterUrl.startsWith("//")) {
            posterUrl = "https:" + posterUrl;
        }

        // 등급 파싱
        MovieRating rating = MovieRating.ALL;
        String ratingText = item.select(".spec .level, span.age, .ico-grade").text().trim();
        if (ratingText.isEmpty()) {
            ratingText = item.select(".info-movie span").text().trim();
        }
        rating = parseRating(ratingText);

        // 개봉일
        LocalDate releaseDate = null;
        String releaseDateText = extractSpecValue(item, "개봉");
        if (releaseDateText != null) {
            releaseDate = parseDate(releaseDateText);
        }

        // 상영시간
        Integer runningTime = null;
        String runningTimeText = extractSpecValue(item, "러닝타임");
        if (runningTimeText != null) {
            runningTime = parseRunningTime(runningTimeText);
        }

        // 감독
        String director = extractSpecValue(item, "감독");

        // 상세 페이지 링크에서 movCode 추출
        String detailLink = null;
        Element anchor = item.selectFirst("a.thumb-image, a[href*=movCode]");
        if (anchor != null) {
            detailLink = anchor.attr("href");
            if (detailLink.startsWith("/")) detailLink = CGV_BASE + detailLink;
        }

        return new MovieCrawlData(title, posterUrl, rating, releaseDate, runningTime, director, detailLink);
    }

    private String extractSpecValue(Element item, String label) {
        // <dt>개봉</dt><dd>2024.01.01</dd> 패턴
        Elements dts = item.select("dt");
        for (Element dt : dts) {
            if (dt.text().contains(label)) {
                Element dd = dt.nextElementSibling();
                if (dd != null && dd.tagName().equals("dd")) {
                    return dd.text().trim();
                }
            }
        }
        return null;
    }

    private MovieRating parseRating(String text) {
        if (text == null || text.isBlank()) return MovieRating.ALL;
        if (text.contains("19") || text.contains("청불") || text.contains("청소년")) return MovieRating.RATING_19;
        if (text.contains("15")) return MovieRating.RATING_15;
        if (text.contains("12")) return MovieRating.RATING_12;
        return MovieRating.ALL;
    }

    private LocalDate parseDate(String text) {
        if (text == null || text.isBlank()) return null;
        String[] formats = {"yyyy.MM.dd", "yyyy-MM-dd", "yyyy.MM", "yyyy"};
        for (String fmt : formats) {
            try {
                if (fmt.equals("yyyy.MM") && text.length() == 7) {
                    return LocalDate.parse(text + ".01", DateTimeFormatter.ofPattern("yyyy.MM.dd"));
                }
                if (fmt.equals("yyyy") && text.length() == 4) {
                    return LocalDate.parse(text + ".01.01", DateTimeFormatter.ofPattern("yyyy.MM.dd"));
                }
                return LocalDate.parse(text.substring(0, fmt.length()), DateTimeFormatter.ofPattern(fmt));
            } catch (Exception ignored) {}
        }
        return null;
    }

    private Integer parseRunningTime(String text) {
        if (text == null) return null;
        try {
            String digits = text.replaceAll("[^0-9]", "");
            if (!digits.isEmpty()) return Integer.parseInt(digits);
        } catch (Exception ignored) {}
        return null;
    }

    /**
     * 크롤링된 영화 데이터를 Movie 엔티티로 변환
     */
    public Movie toMovieEntity(MovieCrawlData data) {
        return Movie.builder()
                .title(data.title())
                .posterUrl(data.posterUrl())
                .rating(data.rating() != null ? data.rating() : MovieRating.ALL)
                .releaseDate(data.releaseDate())
                .runningTime(data.runningTime())
                .director(data.director())
                .isShowing(true)
                .build();
    }

    public record MovieCrawlData(
            String title,
            String posterUrl,
            MovieRating rating,
            LocalDate releaseDate,
            Integer runningTime,
            String director,
            String detailLink
    ) {}
}
