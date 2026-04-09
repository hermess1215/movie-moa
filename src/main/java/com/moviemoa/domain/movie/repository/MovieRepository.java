package com.moviemoa.domain.movie.repository;

import com.moviemoa.domain.movie.entity.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MovieRepository extends JpaRepository<Movie, Long> {

    @Query("SELECT m FROM Movie m WHERE m.isShowing = true")
    Page<Movie> findAllShowing(Pageable pageable);

    @Query("SELECT m FROM Movie m WHERE m.title LIKE %:title% OR m.titleEn LIKE %:title%")
    Page<Movie> findByTitleContaining(@Param("title") String title, Pageable pageable);

    java.util.Optional<Movie> findByTitle(String title);

    @Query("SELECT m FROM Movie m WHERE LOWER(m.title) = LOWER(:title)")
    java.util.Optional<Movie> findByTitleIgnoreCase(@Param("title") String title);
}
