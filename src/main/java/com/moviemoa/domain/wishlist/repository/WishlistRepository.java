package com.moviemoa.domain.wishlist.repository;

import com.moviemoa.domain.wishlist.entity.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WishlistRepository extends JpaRepository<Wishlist, Long> {

    @Query("SELECT w FROM Wishlist w JOIN FETCH w.movie WHERE w.user.userId = :userId ORDER BY w.createdAt DESC")
    List<Wishlist> findAllByUserIdWithMovie(@Param("userId") Long userId);

    Optional<Wishlist> findByUserUserIdAndMovieMovieId(Long userId, Long movieId);

    boolean existsByUserUserIdAndMovieMovieId(Long userId, Long movieId);

    void deleteByUserUserIdAndMovieMovieId(Long userId, Long movieId);
}
