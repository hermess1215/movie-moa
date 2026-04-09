package com.moviemoa.domain.cinema.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "cinema_company")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class CinemaCompany {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "company_id")
    private Long companyId;

    @Column(name = "name", unique = true, nullable = false, length = 50)
    private String name;

    @Column(name = "logo_url")
    private String logoUrl;

    @Column(name = "booking_base_url")
    private String bookingBaseUrl;

    @Column(name = "crawl_enabled", columnDefinition = "TINYINT(1) DEFAULT 1")
    @Builder.Default
    private boolean crawlEnabled = true;

    public void setCrawlEnabled(boolean crawlEnabled) {
        this.crawlEnabled = crawlEnabled;
    }
}
