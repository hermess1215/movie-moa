package com.moviemoa.domain.movie.controller;

import com.moviemoa.domain.movie.dto.MovieDetailResponse;
import com.moviemoa.domain.movie.dto.MovieSummaryResponse;
import com.moviemoa.domain.movie.service.MovieService;
import com.moviemoa.global.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/movies")
@RequiredArgsConstructor
@Tag(name = "영화", description = "현재 상영작 조회, 영화 상세 조회, 영화 검색 API")
public class MovieController {

    private final MovieService movieService;

    @GetMapping
    @Operation(summary = "현재 상영작 목록 조회", description = "현재 상영 중인 영화 목록을 페이지네이션으로 반환합니다.")
    public ResponseEntity<ApiResponse<Page<MovieSummaryResponse>>> getShowingMovies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<MovieSummaryResponse> response = movieService.getShowingMovies(pageable);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/{movieId}")
    @Operation(summary = "영화 상세 조회", description = "특정 영화의 상세 정보를 반환합니다.")
    public ResponseEntity<ApiResponse<MovieDetailResponse>> getMovieDetail(@PathVariable Long movieId) {
        MovieDetailResponse response = movieService.getMovieDetail(movieId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/search")
    @Operation(summary = "영화 검색", description = "제목으로 영화를 검색합니다.")
    public ResponseEntity<ApiResponse<Page<MovieSummaryResponse>>> searchMovies(
            @RequestParam String title,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<MovieSummaryResponse> response = movieService.searchMovies(title, pageable);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }
}
