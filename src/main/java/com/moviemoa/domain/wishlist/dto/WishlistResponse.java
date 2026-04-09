package com.moviemoa.domain.wishlist.dto;

import com.moviemoa.domain.wishlist.entity.Wishlist;

import java.time.LocalDateTime;

public record WishlistResponse(
        Long wishlistId,
        Long movieId,
        String movieTitle,
        String moviePosterUrl,
        LocalDateTime createdAt
) {
    public static WishlistResponse from(Wishlist wishlist) {
        return new WishlistResponse(
                wishlist.getWishlistId(),
                wishlist.getMovie().getMovieId(),
                wishlist.getMovie().getTitle(),
                wishlist.getMovie().getPosterUrl(),
                wishlist.getCreatedAt()
        );
    }
}
