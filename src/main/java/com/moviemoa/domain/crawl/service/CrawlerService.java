package com.moviemoa.domain.crawl.service;

import com.moviemoa.domain.cinema.entity.Cinema;
import com.moviemoa.domain.cinema.entity.CinemaCompany;
import com.moviemoa.domain.cinema.repository.CinemaCompanyRepository;
import com.moviemoa.domain.cinema.repository.CinemaRepository;
import com.moviemoa.domain.crawl.crawler.CinemaCrawler;
import com.moviemoa.domain.crawl.crawler.MovieInfoCrawler;
import com.moviemoa.domain.crawl.crawler.MovieInfoCrawler.MovieCrawlData;
import com.moviemoa.domain.crawl.crawler.ScheduleCrawlData;
import com.moviemoa.domain.crawl.entity.CrawlLog;
import com.moviemoa.domain.crawl.entity.CrawlStatus;
import com.moviemoa.domain.crawl.repository.CrawlLogRepository;
import com.moviemoa.domain.movie.entity.Movie;
import com.moviemoa.domain.movie.repository.MovieRepository;
import com.moviemoa.domain.schedule.entity.Schedule;
import com.moviemoa.domain.schedule.repository.ScheduleRepository;
import com.moviemoa.global.exception.BusinessException;
import com.moviemoa.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CrawlerService {

    private final List<CinemaCrawler> crawlers;
    private final MovieInfoCrawler movieInfoCrawler;
    private final CinemaCompanyRepository cinemaCompanyRepository;
    private final CinemaRepository cinemaRepository;
    private final MovieRepository movieRepository;
    private final ScheduleRepository scheduleRepository;
    private final CrawlLogRepository crawlLogRepository;

    public void crawlAll() {
        List<CinemaCompany> enabledCompanies = cinemaCompanyRepository.findAllByCrawlEnabledTrue();
        Map<String, CinemaCompany> companyMap = enabledCompanies.stream()
                .collect(Collectors.toMap(CinemaCompany::getName, Function.identity()));

        for (CinemaCrawler crawler : crawlers) {
            CinemaCompany company = companyMap.get(crawler.getCompanyName());
            if (company != null) {
                crawlCompany(company, crawler);
            } else {
                log.warn("크롤러에 해당하는 회사를 찾을 수 없습니다: {}", crawler.getCompanyName());
            }
        }
    }

    public void crawlByCompany(Long companyId) {
        CinemaCompany company = cinemaCompanyRepository.findById(companyId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CINEMA_COMPANY_NOT_FOUND));

        crawlers.stream()
                .filter(c -> c.getCompanyName().equals(company.getName()))
                .findFirst()
                .ifPresentOrElse(
                        crawler -> crawlCompany(company, crawler),
                        () -> log.warn("회사 '{}'에 해당하는 크롤러를 찾을 수 없습니다.", company.getName())
                );
    }

    @Transactional
    public void crawlCompany(CinemaCompany company, CinemaCrawler crawler) {
        LocalDateTime startedAt = LocalDateTime.now();
        int crawledCount = 0;
        String errorMessage = null;
        CrawlStatus status = CrawlStatus.SUCCESS;

        log.info("{} 크롤링 시작", company.getName());

        try {
            // 오늘 날짜 스케줄 먼저 삭제 (중복 방지)
            LocalDateTime todayStart = LocalDate.now().atStartOfDay();
            LocalDateTime todayEnd = todayStart.plusDays(1);
            scheduleRepository.deleteByCompanyIdAndDateRange(company.getCompanyId(), todayStart, todayEnd);
            log.debug("{} 오늘 스케줄 초기화 완료", company.getName());

            List<ScheduleCrawlData> crawlDataList = crawler.crawl(company.getCompanyId());
            List<Cinema> cinemas = cinemaRepository.findAllByCompanyId(company.getCompanyId());
            Map<String, Cinema> cinemaMap = cinemas.stream()
                    .collect(Collectors.toMap(
                            c -> c.getName().toLowerCase().trim(),
                            Function.identity(),
                            (a, b) -> a
                    ));

            // 기존 영화 목록 로드 (소문자 제목 → Movie)
            List<Movie> movies = movieRepository.findAll();
            Map<String, Movie> movieMap = movies.stream()
                    .collect(Collectors.toMap(
                            m -> m.getTitle().toLowerCase().trim(),
                            Function.identity(),
                            (a, b) -> a
                    ));

            for (ScheduleCrawlData data : crawlDataList) {
                try {
                    Cinema cinema = findMatchingCinema(cinemaMap, data.getCinemaName());
                    if (cinema == null) {
                        log.debug("매칭되는 영화관 없음: {}", data.getCinemaName());
                        continue;
                    }

                    // 영화 조회 또는 자동 생성
                    Movie movie = findOrCreateMovie(movieMap, data.getMovieTitle());
                    if (movie == null) continue;

                    // endTime 없으면 runningTime으로 계산, 그것도 없으면 startTime + 2시간 기본값
                    LocalDateTime endTime = data.getEndTime();
                    if (endTime == null) {
                        int minutes = (movie.getRunningTime() != null && movie.getRunningTime() > 0)
                                ? movie.getRunningTime() : 120;
                        endTime = data.getStartTime().plusMinutes(minutes);
                    }

                    // screenName, bookingLink null 방어
                    String screenName = (data.getScreenName() != null && !data.getScreenName().isBlank())
                            ? data.getScreenName() : "-";
                    String bookingLink = (data.getBookingLink() != null && !data.getBookingLink().isBlank())
                            ? data.getBookingLink() : "";

                    Schedule schedule = Schedule.builder()
                            .movie(movie)
                            .cinema(cinema)
                            .screenName(screenName)
                            .screenType(data.getScreenType())
                            .startTime(data.getStartTime())
                            .endTime(endTime)
                            .totalSeats(data.getTotalSeats())
                            .remainingSeats(data.getRemainingSeats())
                            .bookingLink(bookingLink)
                            .crawledAt(LocalDateTime.now())
                            .build();

                    scheduleRepository.save(schedule);
                    crawledCount++;
                } catch (Exception e) {
                    log.warn("스케줄 저장 실패: {}", e.getMessage());
                    status = CrawlStatus.PARTIAL;
                }
            }

            if (crawledCount == 0 && !crawlDataList.isEmpty()) {
                status = CrawlStatus.PARTIAL;
            }

        } catch (Exception e) {
            log.error("{} 크롤링 실패: {}", company.getName(), e.getMessage(), e);
            status = CrawlStatus.FAIL;
            errorMessage = e.getMessage();
        }

        CrawlLog crawlLog = CrawlLog.builder()
                .company(company)
                .status(status)
                .crawledCount(crawledCount)
                .errorMessage(errorMessage)
                .startedAt(startedAt)
                .endedAt(LocalDateTime.now())
                .build();

        crawlLogRepository.save(crawlLog);
        log.info("{} 크롤링 완료: 상태={}, 저장건수={}", company.getName(), status, crawledCount);
    }

    /**
     * CGV에서 현재 상영작 영화 정보를 크롤링하여 DB에 upsert.
     * 기존 영화는 포스터/등급/상영시간 등을 업데이트하고, 새 영화는 isShowing=true로 생성.
     */
    @Transactional
    public int crawlMovieInfo() {
        log.info("영화 정보 크롤링 시작");
        List<MovieCrawlData> crawlDataList = movieInfoCrawler.crawlCurrentMovies();
        int upsertCount = 0;

        // 현재 상영중인 모든 영화 isShowing=false로 초기화
        List<Movie> showingMovies = movieRepository.findAll().stream()
                .filter(Movie::isShowing)
                .toList();
        for (Movie m : showingMovies) {
            m.updateShowingStatus(false);
        }
        movieRepository.saveAll(showingMovies);

        for (MovieCrawlData data : crawlDataList) {
            try {
                Optional<Movie> existing = movieRepository.findByTitleIgnoreCase(data.title());
                if (existing.isPresent()) {
                    // 기존 영화 업데이트
                    Movie movie = existing.get();
                    updateMovieInfo(movie, data);
                    movieRepository.save(movie);
                } else {
                    // 신규 영화 생성
                    Movie newMovie = movieInfoCrawler.toMovieEntity(data);
                    movieRepository.save(newMovie);
                }
                upsertCount++;
            } catch (Exception e) {
                log.warn("영화 정보 저장 실패 ({}): {}", data.title(), e.getMessage());
            }
        }

        log.info("영화 정보 크롤링 완료: {}건 처리", upsertCount);
        return upsertCount;
    }

    /**
     * 오래된 스케줄 정리 (cutoffDays일 이전 crawledAt)
     */
    @Transactional
    public void cleanupOldSchedules(int cutoffDays) {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(cutoffDays);
        scheduleRepository.deleteOldSchedules(cutoff);
        log.info("오래된 스케줄 정리 완료 (기준: {}일 이전)", cutoffDays);
    }

    private Cinema findMatchingCinema(Map<String, Cinema> cinemaMap, String crawledName) {
        if (crawledName == null) return null;
        String normalized = crawledName.toLowerCase().trim();

        // 정확 매칭
        Cinema exact = cinemaMap.get(normalized);
        if (exact != null) return exact;

        // 부분 매칭
        return cinemaMap.entrySet().stream()
                .filter(e -> normalized.contains(e.getKey()) || e.getKey().contains(normalized))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null);
    }

    /**
     * 제목으로 영화를 찾거나, 없으면 제목만 가지고 기본 Movie를 자동 생성.
     * 생성된 Movie는 movieMap에 추가되어 이후 중복 생성을 방지.
     */
    private Movie findOrCreateMovie(Map<String, Movie> movieMap, String crawledTitle) {
        if (crawledTitle == null || crawledTitle.isBlank()) return null;
        String normalized = crawledTitle.toLowerCase().trim();

        // 정확 매칭
        Movie exact = movieMap.get(normalized);
        if (exact != null) return exact;

        // 부분 매칭
        Optional<Movie> partial = movieMap.entrySet().stream()
                .filter(e -> normalized.contains(e.getKey()) || e.getKey().contains(normalized))
                .map(Map.Entry::getValue)
                .findFirst();
        if (partial.isPresent()) return partial.get();

        // 없으면 제목만으로 기본 생성
        Movie newMovie = Movie.builder()
                .title(crawledTitle.trim())
                .isShowing(true)
                .build();
        newMovie = movieRepository.save(newMovie);
        movieMap.put(normalized, newMovie);
        log.debug("신규 영화 자동 생성: {}", crawledTitle);
        return newMovie;
    }

    private void updateMovieInfo(Movie movie, MovieCrawlData data) {
        movie.updateShowingStatus(true);
        movie.updateInfo(data.posterUrl(), data.rating(), data.runningTime(),
                data.releaseDate(), data.director());
    }
}
