package com.moviemoa.domain.cinema.repository;

import com.moviemoa.domain.cinema.entity.Cinema;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CinemaRepository extends JpaRepository<Cinema, Long> {

    @Query(value = """
            SELECT c.cinema_id, c.company_id, c.name, c.address,
                   c.latitude, c.longitude, c.phone, c.parking_available, c.created_at,
                   ST_Distance_Sphere(POINT(c.longitude, c.latitude), POINT(:lng, :lat)) / 1000 AS distance_km
            FROM cinema c
            WHERE ST_Distance_Sphere(POINT(c.longitude, c.latitude), POINT(:lng, :lat)) / 1000 <= :radius
            ORDER BY distance_km
            """, nativeQuery = true)
    List<Object[]> findCinemasWithinRadius(@Param("lat") double lat,
                                           @Param("lng") double lng,
                                           @Param("radius") double radius);

    @Query("SELECT c FROM Cinema c JOIN FETCH c.company WHERE c.company.companyId = :companyId")
    List<Cinema> findAllByCompanyId(@Param("companyId") Long companyId);
}
