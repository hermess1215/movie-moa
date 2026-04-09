package com.moviemoa.infra.kakao;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * 카카오 로컬 API - 키워드 검색
 * GET https://dapi.kakao.com/v2/local/search/keyword.json?query={검색어}
 * Authorization: KakaoAK {REST_API_KEY}
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KakaoLocalService {

    private static final String KEYWORD_SEARCH_URL =
            "https://dapi.kakao.com/v2/local/search/keyword.json";

    @Value("${kakao.local.api-key:}")
    private String apiKey;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public Optional<KakaoPlaceResult> searchPlace(String query) {
        if (apiKey == null || apiKey.isBlank()) {
            log.warn("카카오 REST API 키가 설정되지 않았습니다. (kakao.local.api-key)");
            return Optional.empty();
        }

        try {
            String url = UriComponentsBuilder.fromHttpUrl(KEYWORD_SEARCH_URL)
                    .queryParam("query", query)
                    .queryParam("size", 1)
                    .build()
                    .toUriString();

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "KakaoAK " + apiKey);

            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.GET, new HttpEntity<>(headers), String.class);

            JsonNode root = objectMapper.readTree(response.getBody());
            JsonNode documents = root.path("documents");

            if (!documents.isArray() || documents.isEmpty()) {
                log.debug("카카오 검색 결과 없음: {}", query);
                return Optional.empty();
            }

            JsonNode place = documents.get(0);
            String placeName = place.path("place_name").asText("");
            String addressName = place.path("road_address_name").asText(
                    place.path("address_name").asText(""));
            String phone = place.path("phone").asText("");
            double x = place.path("x").asDouble(0); // longitude
            double y = place.path("y").asDouble(0); // latitude

            if (x == 0 || y == 0) return Optional.empty();

            return Optional.of(new KakaoPlaceResult(
                    placeName,
                    addressName,
                    phone,
                    BigDecimal.valueOf(y),  // latitude
                    BigDecimal.valueOf(x)   // longitude
            ));

        } catch (Exception e) {
            log.warn("카카오 장소 검색 실패 ({}): {}", query, e.getMessage());
            return Optional.empty();
        }
    }

    public record KakaoPlaceResult(
            String name,
            String address,
            String phone,
            BigDecimal latitude,
            BigDecimal longitude
    ) {}
}
