package com.moviemoa.domain.movie.repository;

import com.moviemoa.domain.movie.entity.Movie;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

import static com.moviemoa.domain.movie.entity.QMovie.movie;
import static com.moviemoa.domain.movie.entity.QMovieGenre.movieGenre;
import static com.moviemoa.domain.movie.entity.QGenre.genre;

@Repository
@RequiredArgsConstructor
public class MovieQueryRepository {

    private final JPAQueryFactory queryFactory;

    public Page<Movie> findShowingMoviesWithGenres(Pageable pageable) {
        List<Movie> movies = queryFactory
                .selectFrom(movie)
                .leftJoin(movie.movieGenres, movieGenre).fetchJoin()
                .leftJoin(movieGenre.genre, genre).fetchJoin()
                .where(movie.isShowing.isTrue())
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        Long total = queryFactory
                .select(movie.count())
                .from(movie)
                .where(movie.isShowing.isTrue())
                .fetchOne();

        return new PageImpl<>(movies, pageable, total != null ? total : 0);
    }

    public Page<Movie> searchMovies(String title, Pageable pageable) {
        List<Movie> movies = queryFactory
                .selectFrom(movie)
                .leftJoin(movie.movieGenres, movieGenre).fetchJoin()
                .leftJoin(movieGenre.genre, genre).fetchJoin()
                .where(movie.title.containsIgnoreCase(title)
                        .or(movie.titleEn.containsIgnoreCase(title)))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        Long total = queryFactory
                .select(movie.count())
                .from(movie)
                .where(movie.title.containsIgnoreCase(title)
                        .or(movie.titleEn.containsIgnoreCase(title)))
                .fetchOne();

        return new PageImpl<>(movies, pageable, total != null ? total : 0);
    }
}
