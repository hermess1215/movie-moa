package com.moviemoa.domain.crawl.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QCrawlLog is a Querydsl query type for CrawlLog
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QCrawlLog extends EntityPathBase<CrawlLog> {

    private static final long serialVersionUID = -1394146551L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QCrawlLog crawlLog = new QCrawlLog("crawlLog");

    public final com.moviemoa.domain.cinema.entity.QCinemaCompany company;

    public final NumberPath<Integer> crawledCount = createNumber("crawledCount", Integer.class);

    public final DateTimePath<java.time.LocalDateTime> endedAt = createDateTime("endedAt", java.time.LocalDateTime.class);

    public final StringPath errorMessage = createString("errorMessage");

    public final NumberPath<Long> logId = createNumber("logId", Long.class);

    public final DateTimePath<java.time.LocalDateTime> startedAt = createDateTime("startedAt", java.time.LocalDateTime.class);

    public final EnumPath<CrawlStatus> status = createEnum("status", CrawlStatus.class);

    public QCrawlLog(String variable) {
        this(CrawlLog.class, forVariable(variable), INITS);
    }

    public QCrawlLog(Path<? extends CrawlLog> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QCrawlLog(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QCrawlLog(PathMetadata metadata, PathInits inits) {
        this(CrawlLog.class, metadata, inits);
    }

    public QCrawlLog(Class<? extends CrawlLog> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.company = inits.isInitialized("company") ? new com.moviemoa.domain.cinema.entity.QCinemaCompany(forProperty("company")) : null;
    }

}

