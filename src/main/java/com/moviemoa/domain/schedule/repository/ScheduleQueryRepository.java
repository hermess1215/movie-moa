package com.moviemoa.domain.schedule.repository;

import com.moviemoa.domain.schedule.entity.Schedule;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static com.moviemoa.domain.schedule.entity.QSchedule.schedule;
import static com.moviemoa.domain.cinema.entity.QCinema.cinema;
import static com.moviemoa.domain.cinema.entity.QCinemaCompany.cinemaCompany;
import static com.moviemoa.domain.movie.entity.QMovie.movie;

@Repository
@RequiredArgsConstructor
public class ScheduleQueryRepository {

    private final JPAQueryFactory queryFactory;

    public List<Schedule> findSchedules(Long movieId, LocalDate date, List<Long> cinemaIds) {
        BooleanBuilder builder = new BooleanBuilder();

        if (movieId != null) {
            builder.and(schedule.movie.movieId.eq(movieId));
        }

        if (date != null) {
            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.plusDays(1).atStartOfDay();
            builder.and(schedule.startTime.goe(startOfDay));
            builder.and(schedule.startTime.lt(endOfDay));
        }

        if (cinemaIds != null && !cinemaIds.isEmpty()) {
            builder.and(schedule.cinema.cinemaId.in(cinemaIds));
        }

        return queryFactory
                .selectFrom(schedule)
                .join(schedule.cinema, cinema).fetchJoin()
                .join(cinema.company, cinemaCompany).fetchJoin()
                .join(schedule.movie, movie).fetchJoin()
                .where(builder)
                .orderBy(cinema.cinemaId.asc(), schedule.startTime.asc())
                .fetch();
    }

    public List<Schedule> findByCinemaAndDate(Long cinemaId, LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.plusDays(1).atStartOfDay();

        return queryFactory
                .selectFrom(schedule)
                .join(schedule.cinema, cinema).fetchJoin()
                .join(cinema.company, cinemaCompany).fetchJoin()
                .join(schedule.movie, movie).fetchJoin()
                .where(schedule.cinema.cinemaId.eq(cinemaId)
                        .and(schedule.startTime.goe(startOfDay))
                        .and(schedule.startTime.lt(endOfDay)))
                .orderBy(schedule.startTime.asc())
                .fetch();
    }
}
