package com.moviemoa.domain.crawl.scheduler;

import com.moviemoa.domain.crawl.service.CrawlerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CrawlScheduler {

    private final CrawlerService crawlerService;

    /** 매시 정각: 상영 시간표 크롤링 */
    @Scheduled(cron = "0 0 * * * *")
    public void scheduledCrawl() {
        log.info("스케줄 크롤링 시작");
        try {
            crawlerService.crawlAll();
            log.info("스케줄 크롤링 완료");
        } catch (Exception e) {
            log.error("스케줄 크롤링 중 예외 발생: {}", e.getMessage(), e);
        }
    }

    /** 매일 오전 8시: 현재 상영작 영화 정보 갱신 */
    @Scheduled(cron = "0 0 8 * * *")
    public void scheduledMovieCrawl() {
        log.info("영화 정보 크롤링 시작");
        try {
            int count = crawlerService.crawlMovieInfo();
            log.info("영화 정보 크롤링 완료: {}건", count);
        } catch (Exception e) {
            log.error("영화 정보 크롤링 중 예외 발생: {}", e.getMessage(), e);
        }
    }

    /** 매일 새벽 3시: 2일 이전 오래된 스케줄 정리 */
    @Scheduled(cron = "0 0 3 * * *")
    public void scheduledCleanup() {
        log.info("오래된 스케줄 정리 시작");
        try {
            crawlerService.cleanupOldSchedules(2);
            log.info("오래된 스케줄 정리 완료");
        } catch (Exception e) {
            log.error("스케줄 정리 중 예외 발생: {}", e.getMessage(), e);
        }
    }
}
