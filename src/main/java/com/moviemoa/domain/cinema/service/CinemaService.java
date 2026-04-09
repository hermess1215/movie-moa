package com.moviemoa.domain.cinema.service;

import com.moviemoa.domain.cinema.dto.CinemaDetailResponse;
import com.moviemoa.domain.cinema.dto.CinemaResponse;
import com.moviemoa.domain.cinema.entity.Cinema;
import com.moviemoa.domain.cinema.repository.CinemaRepository;
import com.moviemoa.global.exception.BusinessException;
import com.moviemoa.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CinemaService {

    private final CinemaRepository cinemaRepository;

    public List<CinemaResponse> getCinemasNearby(double lat, double lng, double radius) {
        List<Object[]> results = cinemaRepository.findCinemasWithinRadius(lat, lng, radius);
        List<Long> cinemaIds = results.stream()
                .map(row -> ((Number) row[0]).longValue())
                .toList();

        if (cinemaIds.isEmpty()) {
            return List.of();
        }

        List<Cinema> cinemas = cinemaRepository.findAllById(cinemaIds);
        List<CinemaResponse> responses = new ArrayList<>();

        for (Object[] row : results) {
            Long cinemaId = ((Number) row[0]).longValue();
            Double distanceKm = ((Number) row[9]).doubleValue();

            cinemas.stream()
                    .filter(c -> c.getCinemaId().equals(cinemaId))
                    .findFirst()
                    .ifPresent(cinema -> responses.add(CinemaResponse.from(cinema, distanceKm)));
        }

        return responses;
    }

    public CinemaDetailResponse getCinemaDetail(Long cinemaId) {
        Cinema cinema = cinemaRepository.findById(cinemaId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CINEMA_NOT_FOUND));
        return CinemaDetailResponse.from(cinema);
    }

    public List<Long> getCinemaIdsByRadius(double lat, double lng, double radius) {
        List<Object[]> results = cinemaRepository.findCinemasWithinRadius(lat, lng, radius);
        return results.stream()
                .map(row -> ((Number) row[0]).longValue())
                .toList();
    }
}
