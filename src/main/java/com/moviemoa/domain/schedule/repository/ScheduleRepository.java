package com.moviemoa.domain.schedule.repository;

import com.moviemoa.domain.schedule.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

    @Modifying
    @Query("DELETE FROM Schedule s WHERE s.cinema.cinemaId = :cinemaId AND s.startTime >= :from AND s.startTime < :to")
    void deleteByCinemaIdAndDateRange(@Param("cinemaId") Long cinemaId,
                                      @Param("from") LocalDateTime from,
                                      @Param("to") LocalDateTime to);

    @Modifying
    @Query("DELETE FROM Schedule s WHERE s.crawledAt < :before")
    void deleteOldSchedules(@Param("before") LocalDateTime before);

    @Modifying
    @Query("DELETE FROM Schedule s WHERE s.cinema.company.companyId = :companyId " +
           "AND s.startTime >= :from AND s.startTime < :to")
    void deleteByCompanyIdAndDateRange(@Param("companyId") Long companyId,
                                      @Param("from") LocalDateTime from,
                                      @Param("to") LocalDateTime to);
}
