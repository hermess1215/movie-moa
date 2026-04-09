package com.moviemoa.domain.schedule.dto;

import com.moviemoa.domain.schedule.entity.Schedule;
import com.moviemoa.domain.schedule.entity.ScreenType;

import java.time.LocalDateTime;

public record ScheduleResponse(
        Long scheduleId,
        Long movieId,
        String movieTitle,
        String moviePosterUrl,
        Long cinemaId,
        String cinemaName,
        String companyName,
        String screenName,
        ScreenType screenType,
        LocalDateTime startTime,
        LocalDateTime endTime,
        Integer totalSeats,
        Integer remainingSeats,
        String bookingLink
) {
    public static ScheduleResponse from(Schedule schedule) {
        return new ScheduleResponse(
                schedule.getScheduleId(),
                schedule.getMovie().getMovieId(),
                schedule.getMovie().getTitle(),
                schedule.getMovie().getPosterUrl(),
                schedule.getCinema().getCinemaId(),
                schedule.getCinema().getName(),
                schedule.getCinema().getCompany().getName(),
                schedule.getScreenName(),
                schedule.getScreenType(),
                schedule.getStartTime(),
                schedule.getEndTime(),
                schedule.getTotalSeats(),
                schedule.getRemainingSeats(),
                schedule.getBookingLink()
        );
    }
}
