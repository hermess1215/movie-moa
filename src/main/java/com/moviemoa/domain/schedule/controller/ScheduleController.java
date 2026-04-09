package com.moviemoa.domain.schedule.controller;

import com.moviemoa.domain.schedule.dto.ScheduleGroupResponse;
import com.moviemoa.domain.schedule.service.ScheduleService;
import com.moviemoa.global.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/schedules")
@RequiredArgsConstructor
@Tag(name = "상영 시간표", description = "위치/날짜 기반 상영 시간표 조회 API")
public class ScheduleController {

    private final ScheduleService scheduleService;

    @GetMapping
    @Operation(summary = "상영 시간표 조회", description = "영화 ID, 날짜, 위치를 기준으로 상영 시간표를 조회합니다.")
    public ResponseEntity<ApiResponse<List<ScheduleGroupResponse>>> getSchedules(
            @RequestParam(required = false) Long movieId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng,
            @RequestParam(required = false, defaultValue = "5.0") Double radius) {
        List<ScheduleGroupResponse> response = scheduleService.getSchedules(movieId, date, lat, lng, radius);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/cinema/{cinemaId}")
    @Operation(summary = "영화관별 상영 시간표 조회", description = "특정 영화관의 날짜별 상영 시간표를 조회합니다.")
    public ResponseEntity<ApiResponse<List<ScheduleGroupResponse>>> getSchedulesByCinema(
            @PathVariable Long cinemaId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<ScheduleGroupResponse> response = scheduleService.getSchedulesByCinema(cinemaId, date);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }
}
