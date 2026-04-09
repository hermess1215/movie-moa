package com.moviemoa.domain.crawl.repository;

import com.moviemoa.domain.crawl.entity.CrawlLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CrawlLogRepository extends JpaRepository<CrawlLog, Long> {

    @Query("SELECT cl FROM CrawlLog cl JOIN FETCH cl.company ORDER BY cl.startedAt DESC")
    Page<CrawlLog> findAllWithCompany(Pageable pageable);
}
