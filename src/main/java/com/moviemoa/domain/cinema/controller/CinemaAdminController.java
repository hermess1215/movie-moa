package com.moviemoa.domain.cinema.controller;

import com.moviemoa.domain.cinema.service.CinemaInitService;
import com.moviemoa.domain.cinema.service.CinemaInitService.CinemaInitResult;
import com.moviemoa.global.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/cinemas")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "관리자 - 영화관", description = "영화관 초기 데이터 설정 API (ADMIN 전용)")
@SecurityRequirement(name = "BearerAuth")
public class CinemaAdminController {

    private final CinemaInitService cinemaInitService;

    @PostMapping("/init")
    @Operation(
            summary = "영화관 초기화",
            description = "카카오 로컬 API로 CGV·롯데시네마·메가박스 주요 지점의 주소와 좌표를 자동 수집하여 DB에 저장합니다. " +
                          "이미 존재하는 지점은 건너뜁니다."
    )
    public ResponseEntity<ApiResponse<CinemaInitResult>> initCinemas() {
        CinemaInitResult result = cinemaInitService.initAllCinemas();
        String message = String.format("영화관 초기화 완료: 저장 %d건, 스킵 %d건, 실패 %d건",
                result.saved(), result.skipped(), result.failed().size());
        return ResponseEntity.ok(ApiResponse.ok(message, result));
    }
}
