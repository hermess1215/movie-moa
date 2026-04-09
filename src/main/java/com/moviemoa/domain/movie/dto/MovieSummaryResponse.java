package com.moviemoa.domain.movie.dto;

import com.moviemoa.domain.movie.entity.Movie;
import com.moviemoa.domain.movie.entity.MovieRating;

import java.time.LocalDate;
import java.util.List;

public record MovieSummaryResponse(
        Long movieId,
        String title,
        String titleEn,
        String director,
        MovieRating rating,
        Integer runningTime,
        String posterUrl,
        LocalDate releaseDate,
        boolean isShowing,
        List<String> genres
) {
    public static MovieSummaryResponse from(Movie movie) {
        List<String> genreNames = movie.getMovieGenres().stream()
                .map(mg -> mg.getGenre().getName())
                .toList();

        return new MovieSummaryResponse(
                movie.getMovieId(),
                movie.getTitle(),
                movie.getTitleEn(),
                movie.getDirector(),
                movie.getRating(),
                movie.getRunningTime(),
                movie.getPosterUrl(),
                movie.getReleaseDate(),
                movie.isShowing(),
                genreNames
        );
    }
}
