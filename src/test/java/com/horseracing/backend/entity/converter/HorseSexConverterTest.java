package com.horseracing.backend.entity.converter;

import com.horseracing.backend.entity.enums.HorseSex;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("HorseSexConverter Unit Tests")
class HorseSexConverterTest {

    private HorseSexConverter converter;

    @BeforeEach
    void setUp() {
        converter = new HorseSexConverter();
    }

    @Test
    @DisplayName("convertToDatabaseColumn() — return null khi attribute null")
    void convertToDatabaseColumn_shouldReturnNull_whenAttributeIsNull() {
        assertThat(converter.convertToDatabaseColumn(null)).isNull();
    }

    @ParameterizedTest
    @CsvSource({
            "MALE, 1",
            "FEMALE, 2",
            "GELDING, 3"
    })
    @DisplayName("convertToDatabaseColumn() — return mã Integer tương ứng")
    void convertToDatabaseColumn_shouldReturnCorrectCode(HorseSex sex, Integer expectedCode) {
        assertThat(converter.convertToDatabaseColumn(sex)).isEqualTo(expectedCode);
    }

    @Test
    @DisplayName("convertToEntityAttribute() — return null khi dbData null")
    void convertToEntityAttribute_shouldReturnNull_whenDbDataIsNull() {
        assertThat(converter.convertToEntityAttribute(null)).isNull();
    }

    @ParameterizedTest
    @CsvSource({
            "1, MALE",
            "2, FEMALE",
            "3, GELDING"
    })
    @DisplayName("convertToEntityAttribute() — return Enum tương ứng với mã Integer")
    void convertToEntityAttribute_shouldReturnCorrectEnum(Integer dbData, HorseSex expectedSex) {
        assertThat(converter.convertToEntityAttribute(dbData)).isEqualTo(expectedSex);
    }

    @Test
    @DisplayName("convertToEntityAttribute() — return null khi dbData không hợp lệ")
    void convertToEntityAttribute_shouldReturnNull_whenDbDataIsInvalid() {
        assertThat(converter.convertToEntityAttribute(99)).isNull();
    }
}
