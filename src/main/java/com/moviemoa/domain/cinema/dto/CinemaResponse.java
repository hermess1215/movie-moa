package com.moviemoa.domain.cinema.dto;

import com.moviemoa.domain.cinema.entity.Cinema;

import java.math.BigDecimal;

public record CinemaResponse(
        Long cinemaId,
        Long companyId,
        String companyName,
        String name,
        String address,
        BigDecimal latitude,
        BigDecimal longitude,
        String phone,
        boolean parkingAvailable,
        Double distanceKm
) {
    public static CinemaResponse from(Cinema cinema, Double distanceKm) {
        return new CinemaResponse(
                cinema.getCinemaId(),
                cinema.getCompany().getCompanyId(),
                cinema.getCompany().getName(),
                cinema.getName(),
                cinema.getAddress(),
                cinema.getLatitude(),
                cinema.getLongitude(),
                cinema.getPhone(),
                cinema.isParkingAvailable(),
                distanceKm
        );
    }

    public static CinemaResponse from(Cinema cinema) {
        return from(cinema, null);
    }
}
