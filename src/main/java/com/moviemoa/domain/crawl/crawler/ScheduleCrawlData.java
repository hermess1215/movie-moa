package com.moviemoa.domain.crawl.crawler;

import com.moviemoa.domain.schedule.entity.ScreenType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class ScheduleCrawlData {
    private String movieTitle;
    private String cinemaName;
    private String screenName;
    private ScreenType screenType;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer totalSeats;
    private Integer remainingSeats;
    private String bookingLink;
}
