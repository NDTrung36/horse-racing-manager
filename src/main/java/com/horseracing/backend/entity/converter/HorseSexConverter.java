package com.horseracing.backend.entity.converter;

import com.horseracing.backend.entity.enums.HorseSex;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * JPA AttributeConverter tự động ánh xạ giữa HorseSex Enum (Java) và Integer (MySQL TINYINT).
 */
@Converter(autoApply = true)
public class HorseSexConverter implements AttributeConverter<HorseSex, Integer> {

    @Override
    public Integer convertToDatabaseColumn(HorseSex attribute) {
        if (attribute == null) {
            return null;
        }
        return attribute.getCode();
    }

    @Override
    public HorseSex convertToEntityAttribute(Integer dbData) {
        if (dbData == null) {
            return null;
        }
        return HorseSex.fromCode(dbData);
    }
}
