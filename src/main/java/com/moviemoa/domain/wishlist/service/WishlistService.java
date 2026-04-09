package com.moviemoa.domain.wishlist.service;

import com.moviemoa.domain.movie.dto.MovieSummaryResponse;
import com.moviemoa.domain.movie.entity.Movie;
import com.moviemoa.domain.movie.service.MovieService;
import com.moviemoa.domain.user.entity.User;
import com.moviemoa.domain.user.service.UserService;
import com.moviemoa.domain.wishlist.dto.WishlistResponse;
import com.moviemoa.domain.wishlist.entity.RecentView;
import com.moviemoa.domain.wishlist.entity.Wishlist;
import com.moviemoa.domain.wishlist.repository.RecentViewRepository;
import com.moviemoa.domain.wishlist.repository.WishlistRepository;
import com.moviemoa.global.exception.BusinessException;
import com.moviemoa.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final RecentViewRepository recentViewRepository;
    private final UserService userService;
    private final MovieService movieService;

    public WishlistResponse addWishlist(Long userId, Long movieId) {
        if (wishlistRepository.existsByUserUserIdAndMovieMovieId(userId, movieId)) {
            throw new BusinessException(ErrorCode.WISHLIST_ALREADY_EXISTS);
        }

        User user = userService.getUserEntity(userId);
        Movie movie = movieService.getMovieEntity(movieId);

        Wishlist wishlist = Wishlist.builder()
                .user(user)
                .movie(movie)
                .build();

        return WishlistResponse.from(wishlistRepository.save(wishlist));
    }

    public void removeWishlist(Long userId, Long movieId) {
        if (!wishlistRepository.existsByUserUserIdAndMovieMovieId(userId, movieId)) {
            throw new BusinessException(ErrorCode.WISHLIST_NOT_FOUND);
        }
        wishlistRepository.deleteByUserUserIdAndMovieMovieId(userId, movieId);
    }

    @Transactional(readOnly = true)
    public List<WishlistResponse> getWishlist(Long userId) {
        return wishlistRepository.findAllByUserIdWithMovie(userId).stream()
                .map(WishlistResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MovieSummaryResponse> getRecentViews(Long userId) {
        return recentViewRepository.findAllByUserIdWithMovie(userId).stream()
                .map(rv -> MovieSummaryResponse.from(rv.getMovie()))
                .toList();
    }

    public void recordRecentView(Long userId, Long movieId) {
        User user = userService.getUserEntity(userId);
        Movie movie = movieService.getMovieEntity(movieId);

        recentViewRepository.findByUserUserIdAndMovieMovieId(userId, movieId)
                .ifPresentOrElse(
                        RecentView::updateViewedAt,
                        () -> recentViewRepository.save(
                                RecentView.builder()
                                        .user(user)
                                        .movie(movie)
                                        .viewedAt(LocalDateTime.now())
                                        .build()
                        )
                );
    }
}
