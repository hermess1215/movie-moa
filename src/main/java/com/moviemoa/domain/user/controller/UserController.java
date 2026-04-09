package com.moviemoa.domain.user.controller;

import com.moviemoa.domain.movie.dto.MovieSummaryResponse;
import com.moviemoa.domain.user.dto.UserInfoResponse;
import com.moviemoa.domain.user.service.UserService;
import com.moviemoa.domain.wishlist.dto.WishlistResponse;
import com.moviemoa.domain.wishlist.service.WishlistService;
import com.moviemoa.global.response.ApiResponse;
import com.moviemoa.global.util.SecurityUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "마이페이지", description = "사용자 정보, 위시리스트, 최근 본 영화 API")
@SecurityRequirement(name = "BearerAuth")
public class UserController {

    private final UserService userService;
    private final WishlistService wishlistService;

    @GetMapping("/me")
    @Operation(summary = "내 정보 조회", description = "현재 로그인한 사용자의 정보를 반환합니다.")
    public ResponseEntity<ApiResponse<UserInfoResponse>> getMyInfo() {
        Long userId = SecurityUtil.getCurrentUserId();
        UserInfoResponse response = userService.getUserInfo(userId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PostMapping("/wishlist/{movieId}")
    @Operation(summary = "위시리스트 추가", description = "영화를 위시리스트에 추가합니다.")
    public ResponseEntity<ApiResponse<WishlistResponse>> addWishlist(@PathVariable Long movieId) {
        Long userId = SecurityUtil.getCurrentUserId();
        WishlistResponse response = wishlistService.addWishlist(userId, movieId);
        return ResponseEntity.ok(ApiResponse.ok("위시리스트에 추가되었습니다.", response));
    }

    @DeleteMapping("/wishlist/{movieId}")
    @Operation(summary = "위시리스트 삭제", description = "위시리스트에서 영화를 삭제합니다.")
    public ResponseEntity<ApiResponse<Void>> removeWishlist(@PathVariable Long movieId) {
        Long userId = SecurityUtil.getCurrentUserId();
        wishlistService.removeWishlist(userId, movieId);
        return ResponseEntity.ok(ApiResponse.ok("위시리스트에서 삭제되었습니다.", null));
    }

    @GetMapping("/wishlist")
    @Operation(summary = "위시리스트 조회", description = "위시리스트에 담긴 영화 목록을 반환합니다.")
    public ResponseEntity<ApiResponse<List<WishlistResponse>>> getWishlist() {
        Long userId = SecurityUtil.getCurrentUserId();
        List<WishlistResponse> response = wishlistService.getWishlist(userId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/recent")
    @Operation(summary = "최근 본 영화 조회", description = "최근에 조회한 영화 목록을 반환합니다.")
    public ResponseEntity<ApiResponse<List<MovieSummaryResponse>>> getRecentViews() {
        Long userId = SecurityUtil.getCurrentUserId();
        List<MovieSummaryResponse> response = wishlistService.getRecentViews(userId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }
}
