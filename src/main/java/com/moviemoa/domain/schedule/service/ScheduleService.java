package com.moviemoa.domain.schedule.service;

import com.moviemoa.domain.cinema.service.CinemaService;
import com.moviemoa.domain.schedule.dto.ScheduleGroupResponse;
import com.moviemoa.domain.schedule.dto.ScheduleResponse;
import com.moviemoa.domain.schedule.entity.Schedule;
import com.moviemoa.domain.schedule.repository.ScheduleQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ScheduleService {

    private final ScheduleQueryRepository scheduleQueryRepository;
    private final CinemaService cinemaService;

    public List<ScheduleGroupResponse> getSchedules(Long movieId, LocalDate date,
                                                      Double lat, Double lng, Double radius) {
        List<Long> cinemaIds = null;
        if (lat != null && lng != null && radius != null) {
            cinemaIds = cinemaService.getCinemaIdsByRadius(lat, lng, radius);
            if (cinemaIds.isEmpty()) {
                return List.of();
            }
        }

        List<Schedule> schedules = scheduleQueryRepository.findSchedules(movieId, date, cinemaIds);
        return groupByCinema(schedules);
    }

    public List<ScheduleGroupResponse> getSchedulesByCinema(Long cinemaId, LocalDate date) {
        if (date == null) {
            date = LocalDate.now();
        }
        List<Schedule> schedules = scheduleQueryRepository.findByCinemaAndDate(cinemaId, date);
        return groupByCinema(schedules);
    }

    private List<ScheduleGroupResponse> groupByCinema(List<Schedule> schedules) {
        Map<Long, List<Schedule>> groupedByCinema = schedules.stream()
                .collect(Collectors.groupingBy(s -> s.getCinema().getCinemaId()));

        return groupedByCinema.entrySet().stream()
                .map(entry -> {
                    List<Schedule> cinemaSchedules = entry.getValue();
                    Schedule first = cinemaSchedules.get(0);
                    return new ScheduleGroupResponse(
                            first.getCinema().getCompany().getName(),
                            first.getCinema().getCinemaId(),
                            first.getCinema().getName(),
                            first.getCinema().getAddress(),
                            cinemaSchedules.stream()
                                    .map(ScheduleResponse::from)
                                    .toList()
                    );
                })
                .sorted((a, b) -> a.companyName().compareTo(b.companyName()))
                .toList();
    }
}
