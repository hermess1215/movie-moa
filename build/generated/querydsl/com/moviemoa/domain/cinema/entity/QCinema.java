package com.moviemoa.domain.cinema.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QCinema is a Querydsl query type for Cinema
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QCinema extends EntityPathBase<Cinema> {

    private static final long serialVersionUID = 968287959L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QCinema cinema = new QCinema("cinema");

    public final StringPath address = createString("address");

    public final NumberPath<Long> cinemaId = createNumber("cinemaId", Long.class);

    public final QCinemaCompany company;

    public final DateTimePath<java.time.LocalDateTime> createdAt = createDateTime("createdAt", java.time.LocalDateTime.class);

    public final NumberPath<java.math.BigDecimal> latitude = createNumber("latitude", java.math.BigDecimal.class);

    public final NumberPath<java.math.BigDecimal> longitude = createNumber("longitude", java.math.BigDecimal.class);

    public final StringPath name = createString("name");

    public final BooleanPath parkingAvailable = createBoolean("parkingAvailable");

    public final StringPath phone = createString("phone");

    public QCinema(String variable) {
        this(Cinema.class, forVariable(variable), INITS);
    }

    public QCinema(Path<? extends Cinema> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QCinema(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QCinema(PathMetadata metadata, PathInits inits) {
        this(Cinema.class, metadata, inits);
    }

    public QCinema(Class<? extends Cinema> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.company = inits.isInitialized("company") ? new QCinemaCompany(forProperty("company")) : null;
    }

}

