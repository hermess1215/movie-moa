package com.moviemoa.domain.schedule.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ScreenType {
    NORMAL("NORMAL"),
    IMAX("IMAX"),
    FOUR_DX("4DX"),
    SCREENX("SCREENX");

    private final String dbValue;

    public static ScreenType fromDbValue(String dbValue) {
        for (ScreenType t : values()) {
            if (t.dbValue.equals(dbValue)) return t;
        }
        return NORMAL;
    }

    @Converter(autoApply = true)
    public static class ScreenTypeConverter implements AttributeConverter<ScreenType, String> {
        @Override
        public String convertToDatabaseColumn(ScreenType attribute) {
            return attribute == null ? null : attribute.getDbValue();
        }

        @Override
        public ScreenType convertToEntityAttribute(String dbData) {
            return dbData == null ? null : ScreenType.fromDbValue(dbData);
        }
    }
}
