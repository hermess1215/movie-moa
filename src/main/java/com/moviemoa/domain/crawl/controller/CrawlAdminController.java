package com.moviemoa.domain.crawl.controller;

import com.moviemoa.domain.cinema.entity.CinemaCompany;
import com.moviemoa.domain.cinema.repository.CinemaCompanyRepository;
import com.moviemoa.domain.crawl.entity.CrawlLog;
import com.moviemoa.domain.crawl.repository.CrawlLogRepository;
import com.moviemoa.domain.crawl.service.CrawlerService;
import com.moviemoa.global.exception.BusinessException;
import com.moviemoa.global.exception.ErrorCode;
import com.moviemoa.global.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/admin/crawl")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "관리자 - 크롤링", description = "크롤링 수동 실행 및 로그 조회 API (ADMIN 전용)")
@SecurityRequirement(name = "BearerAuth")
public class CrawlAdminController {

    private final CrawlerService crawlerService;
    private final CrawlLogRepository crawlLogRepository;
    private final CinemaCompanyRepository cinemaCompanyRepository;

    @PostMapping
    @Operation(summary = "전체 크롤링 실행", description = "크롤링이 활성화된 모든 예매처를 크롤링합니다.")
    public ResponseEntity<ApiResponse<Void>> crawlAll() {
        crawlerService.crawlAll();
        return ResponseEntity.ok(ApiResponse.ok("전체 크롤링이 완료되었습니다.", null));
    }

    @PostMapping("/{companyId}")
    @Operation(summary = "특정 예매처 크롤링", description = "지정한 예매처 ID에 대해 크롤링을 실행합니다.")
    public ResponseEntity<ApiResponse<Void>> crawlByCompany(@PathVariable Long companyId) {
        crawlerService.crawlByCompany(companyId);
        return ResponseEntity.ok(ApiResponse.ok("크롤링이 완료되었습니다.", null));
    }

    @PostMapping("/movies")
    @Operation(summary = "영화 정보 크롤링", description = "CGV에서 현재 상영작 영화 정보를 크롤링하여 DB에 upsert합니다.")
    public ResponseEntity<ApiResponse<String>> crawlMovies() {
        int count = crawlerService.crawlMovieInfo();
        return ResponseEntity.ok(ApiResponse.ok(count + "건의 영화 정보가 업데이트되었습니다.", null));
    }

    @DeleteMapping("/schedules/cleanup")
    @Operation(summary = "오래된 스케줄 정리", description = "지정한 일수(기본 1일) 이전의 스케줄 데이터를 삭제합니다.")
    public ResponseEntity<ApiResponse<Void>> cleanupSchedules(
            @RequestParam(defaultValue = "1") int days) {
        crawlerService.cleanupOldSchedules(days);
        return ResponseEntity.ok(ApiResponse.ok(days + "일 이전 스케줄 정리가 완료되었습니다.", null));
    }

    @PatchMapping("/companies/{companyId}/toggle")
    @Operation(summary = "예매처 크롤링 활성화 토글", description = "특정 예매처의 crawlEnabled 상태를 전환합니다.")
    public ResponseEntity<ApiResponse<CompanyStatusResponse>> toggleCrawlEnabled(
            @PathVariable Long companyId) {
        CinemaCompany company = cinemaCompanyRepository.findById(companyId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CINEMA_COMPANY_NOT_FOUND));
        company.setCrawlEnabled(!company.isCrawlEnabled());
        cinemaCompanyRepository.save(company);
        return ResponseEntity.ok(ApiResponse.ok(
                CompanyStatusResponse.from(company)));
    }

    @GetMapping("/logs")
    @Operation(summary = "크롤링 로그 조회", description = "크롤링 실행 로그를 페이지네이션으로 조회합니다.")
    public ResponseEntity<ApiResponse<Page<CrawlLogResponse>>> getLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<CrawlLog> logs = crawlLogRepository.findAllWithCompany(pageable);
        Page<CrawlLogResponse> response = logs.map(CrawlLogResponse::from);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    public record CrawlLogResponse(
            Long logId,
            String companyName,
            String status,
            Integer crawledCount,
            String errorMessage,
            LocalDateTime startedAt,
            LocalDateTime endedAt
    ) {
        public static CrawlLogResponse from(CrawlLog log) {
            return new CrawlLogResponse(
                    log.getLogId(),
                    log.getCompany().getName(),
                    log.getStatus().name(),
                    log.getCrawledCount(),
                    log.getErrorMessage(),
                    log.getStartedAt(),
                    log.getEndedAt()
            );
        }
    }

    public record CompanyStatusResponse(Long companyId, String name, boolean crawlEnabled) {
        public static CompanyStatusResponse from(CinemaCompany company) {
            return new CompanyStatusResponse(
                    company.getCompanyId(), company.getName(), company.isCrawlEnabled());
        }
    }
}
