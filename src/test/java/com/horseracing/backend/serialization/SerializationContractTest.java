package com.horseracing.backend.serialization;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.horseracing.backend.dto.app.BreederResponseDto;
import com.horseracing.backend.dto.app.HorseResponseDto;
import com.horseracing.backend.dto.app.JockeyResponseDto;
import com.horseracing.backend.dto.app.OwnerResponseDto;
import com.horseracing.backend.dto.app.RaceDetailResponseDto;
import com.horseracing.backend.dto.app.RaceResponseDto;
import com.horseracing.backend.dto.app.RaceSaveRequestDto;
import com.horseracing.backend.dto.app.TrainerResponseDto;
import com.horseracing.backend.exception.ErrorResponse;
import com.horseracing.backend.security.ApiKeyFilter;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SerializationContractTest {

    private static final ObjectMapper CONTRACT_MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @Test
    void raceResponseDto_serializesCamelCaseFields() {
        RaceResponseDto dto = RaceResponseDto.builder()
                .raceId("race-001")
                .rNumber("11R")
                .build();

        JsonNode json = CONTRACT_MAPPER.valueToTree(dto);

        assertAll(
                () -> assertCamelCaseField(json, "raceId"),
                () -> assertCamelCaseField(json, "rNumber"),
                () -> assertEquals("11R", json.get("rNumber").asText())
        );
    }

    @Test
    void raceSaveRequestDto_deserializesCamelCaseFields() throws Exception {
        RaceSaveRequestDto dto = CONTRACT_MAPPER.readValue(
                "{\"raceId\":\"race-001\",\"rNumber\":\"11R\"}",
                RaceSaveRequestDto.class);

        assertAll(
                () -> assertEquals("race-001", dto.getRaceId()),
                () -> assertEquals("11R", dto.getRNumber())
        );
    }

    @Test
    void coreResponseDtos_serializesCamelCaseIdFields() {
        assertFieldNames(CONTRACT_MAPPER.valueToTree(HorseResponseDto.builder()
                        .horseId("horse-001")
                        .breederId("breeder-001")
                        .ownerId("owner-001")
                        .trainerId("trainer-001")
                        .birthday(LocalDate.of(2026, 7, 24))
                        .createdAt(LocalDateTime.of(2026, 7, 24, 12, 0))
                        .build()),
                "horseId", "breederId", "ownerId", "trainerId");

        assertFieldNames(CONTRACT_MAPPER.valueToTree(TrainerResponseDto.builder()
                        .trainerId("trainer-001")
                        .birthday(LocalDate.of(2026, 7, 24))
                        .createdAt(LocalDateTime.of(2026, 7, 24, 12, 0))
                        .build()),
                "trainerId");

        assertFieldNames(CONTRACT_MAPPER.valueToTree(OwnerResponseDto.builder()
                        .ownerId("owner-001")
                        .createdAt(LocalDateTime.of(2026, 7, 24, 12, 0))
                        .build()),
                "ownerId");

        assertFieldNames(CONTRACT_MAPPER.valueToTree(BreederResponseDto.builder()
                        .breederId("breeder-001")
                        .createdAt(LocalDateTime.of(2026, 7, 24, 12, 0))
                        .build()),
                "breederId");

        assertFieldNames(CONTRACT_MAPPER.valueToTree(JockeyResponseDto.builder()
                        .jockeyId("jockey-001")
                        .birthday(LocalDate.of(2026, 7, 24))
                        .createdAt(LocalDateTime.of(2026, 7, 24, 12, 0))
                        .build()),
                "jockeyId");

        assertFieldNames(CONTRACT_MAPPER.valueToTree(RaceDetailResponseDto.builder()
                        .raceId("race-001")
                        .horseId("horse-001")
                        .jockeyId("jockey-001")
                        .trainerId("trainer-001")
                        .createdAt(LocalDateTime.of(2026, 7, 24, 12, 0))
                        .build()),
                "raceId", "horseId", "jockeyId", "trainerId");
    }

    @Test
    void nestedWebResponseDtos_serializesCamelCaseFieldNames() {
        JsonNode raceDetailJson = CONTRACT_MAPPER.valueToTree(
                com.horseracing.backend.dto.web.RaceDetailListResponseDto.RaceDetailDto.builder()
                        .tableRaceId(101L)
                        .horseId("horse-001")
                        .jockeyId("jockey-001")
                        .trainerId("trainer-001")
                        .horseName("Thunder")
                        .jockeyName("Rider")
                        .trainerName("Coach")
                        .build());

        JsonNode errorJson = CONTRACT_MAPPER.valueToTree(ErrorResponse.builder()
                .status(401)
                .message("Unauthorized")
                .timestamp(LocalDateTime.of(2026, 7, 24, 12, 0))
                .build());

        assertAll(
                () -> assertCamelCaseField(raceDetailJson, "tableRaceId"),
                () -> assertCamelCaseField(raceDetailJson, "horseId"),
                () -> assertCamelCaseField(raceDetailJson, "jockeyId"),
                () -> assertCamelCaseField(raceDetailJson, "trainerId"),
                () -> assertCamelCaseField(raceDetailJson, "horseName"),
                () -> assertCamelCaseField(raceDetailJson, "jockeyName"),
                () -> assertCamelCaseField(raceDetailJson, "trainerName"),
                () -> assertJsonField(errorJson, "timestamp")
        );
    }

    @Test
    void apiKeyFilter_usesInjectedMapperForErrorResponseSerialization() throws Exception {
        ObjectMapper injectedMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        ApiKeyFilter filter = new ApiKeyFilter(injectedMapper);
        ReflectionTestUtils.setField(filter, "configuredApiKey", "secret");

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/race/save");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = (servletRequest, servletResponse) -> {
            throw new AssertionError("Filter chain must not continue for missing API key");
        };

        filter.doFilter(request, response, chain);

        JsonNode json = CONTRACT_MAPPER.readTree(response.getContentAsString());

        assertAll(
                () -> assertEquals(401, response.getStatus()),
                () -> assertJsonField(json, "status"),
                () -> assertJsonField(json, "message"),
                () -> assertJsonField(json, "timestamp"),
                () -> assertTrue(json.get("timestamp").isTextual()),
                () -> assertFalse(json.get("timestamp").isArray())
        );
    }

    private static void assertFieldNames(JsonNode json, String... fieldNames) {
        for (String fieldName : fieldNames) {
            assertCamelCaseField(json, fieldName);
        }
    }

    private static void assertJsonField(JsonNode json, String fieldName) {
        assertTrue(json.has(fieldName), "Expected JSON field: " + fieldName);
    }

    private static void assertCamelCaseField(JsonNode json, String fieldName) {
        assertJsonField(json, fieldName);
        assertFalse(json.has(fieldName.toLowerCase(Locale.ROOT)),
                "Unexpected lower-case JSON field: " + fieldName.toLowerCase(Locale.ROOT));
    }
}
