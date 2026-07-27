package com.horseracing.backend.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Enum đại diện cho Giới tính con ngựa.
 * 1: Đực (Male / 牡)
 * 2: Cái (Female / 牝)
 * 3: Bị thiến (Gelding / セン)
 */
@Getter
@RequiredArgsConstructor
public enum HorseSex {

    MALE(1, "Male"),
    FEMALE(2, "Female"),
    GELDING(3, "Gelding");

    @JsonValue
    private final Integer code;
    private final String description;

    /**
     * Parse an toàn từ mã Integer sang HorseSex Enum.
     *
     * @param code Mã số giới tính (1, 2, 3)
     * @return Enum HorseSex tương ứng hoặc null nếu không tìm thấy
     */
    @JsonCreator
    public static HorseSex fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (HorseSex sex : HorseSex.values()) {
            if (sex.getCode().equals(code)) {
                return sex;
            }
        }
        return null;
    }
}
