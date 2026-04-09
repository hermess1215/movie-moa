package com.moviemoa.domain.movie.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "movie")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "movie_id")
    private Long movieId;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "title_en", length = 200)
    private String titleEn;

    @Column(name = "director", length = 100)
    private String director;

    @Convert(converter = MovieRating.MovieRatingConverter.class)
    @Column(name = "rating", nullable = false, length = 20)
    @Builder.Default
    private MovieRating rating = MovieRating.ALL;

    @Column(name = "running_time")
    private Integer runningTime;

    @Column(name = "poster_url")
    private String posterUrl;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "release_date")
    private LocalDate releaseDate;

    @Column(name = "is_showing", columnDefinition = "TINYINT(1) DEFAULT 0")
    @Builder.Default
    private boolean isShowing = false;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<MovieGenre> movieGenres = new ArrayList<>();

    public void updateShowingStatus(boolean isShowing) {
        this.isShowing = isShowing;
    }

    public void updateInfo(String posterUrl, MovieRating rating, Integer runningTime,
                           LocalDate releaseDate, String director) {
        if (posterUrl != null && !posterUrl.isBlank()) this.posterUrl = posterUrl;
        if (rating != null) this.rating = rating;
        if (runningTime != null) this.runningTime = runningTime;
        if (releaseDate != null) this.releaseDate = releaseDate;
        if (director != null && !director.isBlank()) this.director = director;
    }
}
