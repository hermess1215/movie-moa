package com.moviemoa.domain.schedule.dto;

import java.util.List;

public record ScheduleGroupResponse(
        String companyName,
        Long cinemaId,
        String cinemaName,
        String cinemaAddress,
        List<ScheduleResponse> schedules
) {}
