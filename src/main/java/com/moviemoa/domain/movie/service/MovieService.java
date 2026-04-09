package com.moviemoa.domain.movie.service;

import com.moviemoa.domain.movie.dto.MovieDetailResponse;
import com.moviemoa.domain.movie.dto.MovieSummaryResponse;
import com.moviemoa.domain.movie.entity.Movie;
import com.moviemoa.domain.movie.repository.MovieQueryRepository;
import com.moviemoa.domain.movie.repository.MovieRepository;
import com.moviemoa.global.exception.BusinessException;
import com.moviemoa.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MovieService {

    private final MovieRepository movieRepository;
    private final MovieQueryRepository movieQueryRepository;

    public Page<MovieSummaryResponse> getShowingMovies(Pageable pageable) {
        return movieQueryRepository.findShowingMoviesWithGenres(pageable)
                .map(MovieSummaryResponse::from);
    }

    public MovieDetailResponse getMovieDetail(Long movieId) {
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MOVIE_NOT_FOUND));
        return MovieDetailResponse.from(movie);
    }

    public Page<MovieSummaryResponse> searchMovies(String title, Pageable pageable) {
        return movieQueryRepository.searchMovies(title, pageable)
                .map(MovieSummaryResponse::from);
    }

    public Movie getMovieEntity(Long movieId) {
        return movieRepository.findById(movieId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MOVIE_NOT_FOUND));
    }
}
