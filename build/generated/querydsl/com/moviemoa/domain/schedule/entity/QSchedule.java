package com.moviemoa.domain.schedule.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QSchedule is a Querydsl query type for Schedule
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QSchedule extends EntityPathBase<Schedule> {

    private static final long serialVersionUID = 2028384931L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QSchedule schedule = new QSchedule("schedule");

    public final StringPath bookingLink = createString("bookingLink");

    public final com.moviemoa.domain.cinema.entity.QCinema cinema;

    public final DateTimePath<java.time.LocalDateTime> crawledAt = createDateTime("crawledAt", java.time.LocalDateTime.class);

    public final DateTimePath<java.time.LocalDateTime> endTime = createDateTime("endTime", java.time.LocalDateTime.class);

    public final com.moviemoa.domain.movie.entity.QMovie movie;

    public final NumberPath<Integer> remainingSeats = createNumber("remainingSeats", Integer.class);

    public final NumberPath<Long> scheduleId = createNumber("scheduleId", Long.class);

    public final StringPath screenName = createString("screenName");

    public final EnumPath<ScreenType> screenType = createEnum("screenType", ScreenType.class);

    public final DateTimePath<java.time.LocalDateTime> startTime = createDateTime("startTime", java.time.LocalDateTime.class);

    public final NumberPath<Integer> totalSeats = createNumber("totalSeats", Integer.class);

    public QSchedule(String variable) {
        this(Schedule.class, forVariable(variable), INITS);
    }

    public QSchedule(Path<? extends Schedule> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QSchedule(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QSchedule(PathMetadata metadata, PathInits inits) {
        this(Schedule.class, metadata, inits);
    }

    public QSchedule(Class<? extends Schedule> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.cinema = inits.isInitialized("cinema") ? new com.moviemoa.domain.cinema.entity.QCinema(forProperty("cinema"), inits.get("cinema")) : null;
        this.movie = inits.isInitialized("movie") ? new com.moviemoa.domain.movie.entity.QMovie(forProperty("movie")) : null;
    }

}

