package com.moviemoa.domain.cinema.dto;

import com.moviemoa.domain.cinema.entity.Cinema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CinemaDetailResponse(
        Long cinemaId,
        Long companyId,
        String companyName,
        String companyLogoUrl,
        String bookingBaseUrl,
        String name,
        String address,
        BigDecimal latitude,
        BigDecimal longitude,
        String phone,
        boolean parkingAvailable,
        LocalDateTime createdAt
) {
    public static CinemaDetailResponse from(Cinema cinema) {
        return new CinemaDetailResponse(
                cinema.getCinemaId(),
                cinema.getCompany().getCompanyId(),
                cinema.getCompany().getName(),
                cinema.getCompany().getLogoUrl(),
                cinema.getCompany().getBookingBaseUrl(),
                cinema.getName(),
                cinema.getAddress(),
                cinema.getLatitude(),
                cinema.getLongitude(),
                cinema.getPhone(),
                cinema.isParkingAvailable(),
                cinema.getCreatedAt()
        );
    }
}
