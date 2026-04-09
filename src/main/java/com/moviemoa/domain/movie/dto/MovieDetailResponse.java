package com.moviemoa.domain.movie.dto;

import com.moviemoa.domain.movie.entity.Movie;
import com.moviemoa.domain.movie.entity.MovieRating;

import java.time.LocalDate;
import java.util.List;

public record MovieDetailResponse(
        Long movieId,
        String title,
        String titleEn,
        String director,
        MovieRating rating,
        Integer runningTime,
        String posterUrl,
        String description,
        LocalDate releaseDate,
        boolean isShowing,
        List<String> genres
) {
    public static MovieDetailResponse from(Movie movie) {
        List<String> genreNames = movie.getMovieGenres().stream()
                .map(mg -> mg.getGenre().getName())
                .toList();

        return new MovieDetailResponse(
                movie.getMovieId(),
                movie.getTitle(),
                movie.getTitleEn(),
                movie.getDirector(),
                movie.getRating(),
                movie.getRunningTime(),
                movie.getPosterUrl(),
                movie.getDescription(),
                movie.getReleaseDate(),
                movie.isShowing(),
                genreNames
        );
    }
}
