package com.moviemoa.domain.movie.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MovieRating {
    ALL("ALL"),
    RATING_12("12"),
    RATING_15("15"),
    RATING_19("19");

    private final String dbValue;

    public static MovieRating fromDbValue(String dbValue) {
        for (MovieRating r : values()) {
            if (r.dbValue.equals(dbValue)) return r;
        }
        return ALL;
    }

    @Converter(autoApply = true)
    public static class MovieRatingConverter implements AttributeConverter<MovieRating, String> {
        @Override
        public String convertToDatabaseColumn(MovieRating attribute) {
            return attribute == null ? null : attribute.getDbValue();
        }

        @Override
        public MovieRating convertToEntityAttribute(String dbData) {
            return dbData == null ? null : MovieRating.fromDbValue(dbData);
        }
    }
}
