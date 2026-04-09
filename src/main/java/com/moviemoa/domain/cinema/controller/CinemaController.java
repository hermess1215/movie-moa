package com.moviemoa.domain.cinema.controller;

import com.moviemoa.domain.cinema.dto.CinemaDetailResponse;
import com.moviemoa.domain.cinema.dto.CinemaResponse;
import com.moviemoa.domain.cinema.service.CinemaService;
import com.moviemoa.global.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cinemas")
@RequiredArgsConstructor
@Tag(name = "영화관", description = "위치 기반 영화관 조회 API")
public class CinemaController {

    private final CinemaService cinemaService;

    @GetMapping
    @Operation(summary = "주변 영화관 조회", description = "위치 기반으로 반경 내 영화관을 거리순으로 반환합니다.")
    public ResponseEntity<ApiResponse<List<CinemaResponse>>> getCinemasNearby(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "5.0") double radius) {
        List<CinemaResponse> response = cinemaService.getCinemasNearby(lat, lng, radius);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/{cinemaId}")
    @Operation(summary = "영화관 상세 조회", description = "특정 영화관의 상세 정보를 반환합니다.")
    public ResponseEntity<ApiResponse<CinemaDetailResponse>> getCinemaDetail(@PathVariable Long cinemaId) {
        CinemaDetailResponse response = cinemaService.getCinemaDetail(cinemaId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }
}
