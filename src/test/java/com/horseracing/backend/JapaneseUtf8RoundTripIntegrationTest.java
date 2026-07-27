package com.horseracing.backend;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.horseracing.backend.dto.app.HorseSaveRequestDto;
import com.horseracing.backend.repository.HorseRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class JapaneseUtf8RoundTripIntegrationTest {

    private static final String HORSE_ID = "JP_UTF8_AUDIT_20260720";
    private static final String JAPANESE_NAME = "ハーレーダビッドソン東京さくら";

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private HorseRepository horseRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${app.api.key}")
    private String apiKey;

    @Test
    void horseNameRoundTripsJapaneseTextThroughHttpJpaAndMysql() throws Exception {
        horseRepository.findByHorseId(HORSE_ID).ifPresent(horseRepository::delete);

        HorseSaveRequestDto request = HorseSaveRequestDto.builder()
                .horseId(HORSE_ID)
                .name(JAPANESE_NAME)
                .engName("Harley Davidson Tokyo Sakura")
                .birthday(LocalDate.of(2020, 5, 1))
                .origin("日本")
                .build();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(new MediaType(MediaType.APPLICATION_JSON, StandardCharsets.UTF_8));
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        headers.set("X-API-KEY", apiKey);

        ResponseEntity<String> postResponse = restTemplate.postForEntity(
                "/horse/save",
                new HttpEntity<>(request, headers),
                String.class);

        assertThat(postResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        JsonNode postJson = objectMapper.readTree(postResponse.getBody());
        assertThat(postJson.get("name").asText()).isEqualTo(JAPANESE_NAME);

        ResponseEntity<String> getResponse = restTemplate.exchange(
                "/horse/find-horse?id={horseId}",
                HttpMethod.GET,
                new HttpEntity<>(headers),
                String.class,
                HORSE_ID);

        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        JsonNode getJson = objectMapper.readTree(getResponse.getBody());
        String receivedName = getJson.get("name").asText();

        System.out.println("UTF8_ROUNDTRIP_SENT=" + JAPANESE_NAME);
        System.out.println("UTF8_ROUNDTRIP_RECEIVED=" + receivedName);
        System.out.println("UTF8_ROUNDTRIP_SENT_ESCAPED=" + toUnicodeEscapes(JAPANESE_NAME));
        System.out.println("UTF8_ROUNDTRIP_RECEIVED_ESCAPED=" + toUnicodeEscapes(receivedName));
        System.out.println("UTF8_ROUNDTRIP_SENT_CODEPOINTS=" + toCodePoints(JAPANESE_NAME));
        System.out.println("UTF8_ROUNDTRIP_RECEIVED_CODEPOINTS=" + toCodePoints(receivedName));

        assertThat(receivedName).isEqualTo(JAPANESE_NAME);
    }

    private static String toUnicodeEscapes(String value) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            builder.append(String.format("\\u%04X", (int) value.charAt(i)));
        }
        return builder.toString();
    }

    private static String toCodePoints(String value) {
        StringBuilder builder = new StringBuilder();
        value.codePoints().forEach(codePoint -> {
            if (!builder.isEmpty()) {
                builder.append(' ');
            }
            builder.append(String.format("U+%04X", codePoint));
        });
        return builder.toString();
    }
}
