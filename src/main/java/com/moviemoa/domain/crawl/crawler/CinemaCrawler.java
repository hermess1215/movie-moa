package com.moviemoa.domain.crawl.crawler;

import java.util.List;

public interface CinemaCrawler {
    String getCompanyName();
    List<ScheduleCrawlData> crawl(Long companyId);
}
