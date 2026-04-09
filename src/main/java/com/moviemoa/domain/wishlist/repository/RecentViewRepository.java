package com.moviemoa.domain.wishlist.repository;

import com.moviemoa.domain.wishlist.entity.RecentView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RecentViewRepository extends JpaRepository<RecentView, Long> {

    @Query("SELECT r FROM RecentView r JOIN FETCH r.movie WHERE r.user.userId = :userId ORDER BY r.viewedAt DESC")
    List<RecentView> findAllByUserIdWithMovie(@Param("userId") Long userId);

    Optional<RecentView> findByUserUserIdAndMovieMovieId(Long userId, Long movieId);
}
