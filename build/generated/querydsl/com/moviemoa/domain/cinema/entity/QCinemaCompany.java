package com.moviemoa.domain.cinema.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;


/**
 * QCinemaCompany is a Querydsl query type for CinemaCompany
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QCinemaCompany extends EntityPathBase<CinemaCompany> {

    private static final long serialVersionUID = -1244209754L;

    public static final QCinemaCompany cinemaCompany = new QCinemaCompany("cinemaCompany");

    public final StringPath bookingBaseUrl = createString("bookingBaseUrl");

    public final NumberPath<Long> companyId = createNumber("companyId", Long.class);

    public final BooleanPath crawlEnabled = createBoolean("crawlEnabled");

    public final StringPath logoUrl = createString("logoUrl");

    public final StringPath name = createString("name");

    public QCinemaCompany(String variable) {
        super(CinemaCompany.class, forVariable(variable));
    }

    public QCinemaCompany(Path<? extends CinemaCompany> path) {
        super(path.getType(), path.getMetadata());
    }

    public QCinemaCompany(PathMetadata metadata) {
        super(CinemaCompany.class, metadata);
    }

}

