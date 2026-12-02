package com.opentoilet.service;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Optional;

// 네이버 클라우드 플랫폼 Geocoding API 클라이언트 (백엔드 환경변수 전용)
@Component
@RequiredArgsConstructor
@Slf4j
public class NaverGeocodingClient implements AddressGeocoder {

    private final RestClient.Builder restClientBuilder;

    @Value("${NAVER_GEOCODING_CLIENT_ID:}")
    private String clientId;

    @Value("${NAVER_GEOCODING_CLIENT_SECRET:}")
    private String clientSecret;

    @Value("${naver.geocoding.api-url:https://maps.apigw.ntruss.com/map-geocode/v2/geocode}")
    private String apiUrl;

    public boolean isConfigured() {
        return clientId != null && !clientId.isBlank()
                && clientSecret != null && !clientSecret.isBlank();
    }

    @Override
    public Optional<Coordinates> geocode(String address) {
        if (!isConfigured()) {
            throw new IllegalStateException("NAVER_GEOCODING_CLIENT_ID 또는 NAVER_GEOCODING_CLIENT_SECRET 환경변수가 설정되지 않았습니다.");
        }
        if (address == null || address.isBlank()) {
            return Optional.empty();
        }

        try {
            JsonNode root = restClientBuilder.build()
                    .get()
                    .uri(apiUrl + "?query={query}", address.trim())
                    .header("X-NCP-APIGW-API-KEY-ID", clientId.trim())
                    .header("X-NCP-APIGW-API-KEY", clientSecret.trim())
                    .header("Accept", "application/json")
                    .retrieve()
                    .body(JsonNode.class);

            if (root == null || !"OK".equalsIgnoreCase(root.path("status").asText())) {
                return Optional.empty();
            }
            JsonNode addresses = root.path("addresses");
            if (!addresses.isArray() || addresses.isEmpty()) {
                return Optional.empty();
            }

            JsonNode first = addresses.get(0);
            String xText = first.path("x").asText("").trim();
            String yText = first.path("y").asText("").trim();
            if (xText.isEmpty() || yText.isEmpty()) {
                return Optional.empty();
            }

            double longitude = Double.parseDouble(xText);
            double latitude = Double.parseDouble(yText);
            if (!isValidKoreaCoordinate(latitude, longitude)) {
                return Optional.empty();
            }
            return Optional.of(new Coordinates(latitude, longitude));
        } catch (RestClientException | NumberFormatException e) {
            log.warn("Geocoding 요청 실패 (address={}): {}", address, e.getMessage());
            return Optional.empty();
        }
    }

    private boolean isValidKoreaCoordinate(double latitude, double longitude) {
        return Double.isFinite(latitude) && Double.isFinite(longitude)
                && latitude >= 33.0 && latitude <= 39.7
                && longitude >= 124.0 && longitude <= 132.0;
    }
}
