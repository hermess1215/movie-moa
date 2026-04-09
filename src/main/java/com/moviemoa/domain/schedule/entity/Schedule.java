package com.moviemoa.domain.schedule.entity;

import com.moviemoa.domain.cinema.entity.Cinema;
import com.moviemoa.domain.movie.entity.Movie;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "schedule")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Schedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "schedule_id")
    private Long scheduleId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cinema_id", nullable = false)
    private Cinema cinema;

    @Column(name = "screen_name", length = 100)
    private String screenName;

    @Convert(converter = ScreenType.ScreenTypeConverter.class)
    @Column(name = "screen_type", nullable = false, length = 20)
    @Builder.Default
    private ScreenType screenType = ScreenType.NORMAL;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "total_seats")
    private Integer totalSeats;

    @Column(name = "remaining_seats")
    private Integer remainingSeats;

    @Column(name = "booking_link")
    private String bookingLink;

    @Column(name = "crawled_at")
    private LocalDateTime crawledAt;
}
