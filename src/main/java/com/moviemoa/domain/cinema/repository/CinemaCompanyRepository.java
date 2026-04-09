package com.moviemoa.domain.cinema.repository;

import com.moviemoa.domain.cinema.entity.CinemaCompany;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CinemaCompanyRepository extends JpaRepository<CinemaCompany, Long> {
    Optional<CinemaCompany> findByName(String name);
    List<CinemaCompany> findAllByCrawlEnabledTrue();
}
