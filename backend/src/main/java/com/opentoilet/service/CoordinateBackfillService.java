package com.opentoilet.service;

import com.opentoilet.entity.Toilet;
import com.opentoilet.repository.ToiletRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// 좌표 누락 화장실에 대해 소량 배치로 주소를 위도·경도로 보강하는 서비스
@Service
@RequiredArgsConstructor
@Slf4j
public class CoordinateBackfillService {

    public static final int DEFAULT_BATCH_SIZE = 50;
    public static final int MAX_BATCH_SIZE = 200;
    public static final long DEFAULT_DELAY_MS = 100L;
    public static final long MAX_DELAY_MS = 5000L;
    private static final int MAX_FAILURE_SAMPLES = 10;

    private final ToiletRepository toiletRepository;
    private final AddressGeocoder addressGeocoder;

    // 건별 즉시 커밋을 위해 메서드 전체에 단일 @Transactional을 걸지 않는다.
    public BackfillResult backfillMissingCoordinates(int batchSize, long afterId, long delayMs) {
        int safeBatchSize = Math.max(1, Math.min(batchSize, MAX_BATCH_SIZE));
        long safeAfterId = Math.max(0L, afterId);
        long safeDelayMs = Math.max(0L, Math.min(delayMs, MAX_DELAY_MS));

        List<Toilet> targets = toiletRepository.findMissingCoordinatesAfterId(
                safeAfterId, PageRequest.of(0, safeBatchSize));

        int attempted = 0;
        int updated = 0;
        int skippedAlreadyHasCoords = 0;
        int failed = 0;
        long lastProcessedId = safeAfterId;
        List<String> failureSamples = new ArrayList<>();

        for (Toilet toilet : targets) {
            lastProcessedId = toilet.getId();
            if (toilet.getLatitude() != null && toilet.getLongitude() != null) {
                skippedAlreadyHasCoords++;
                continue;
            }

            attempted++;
            Optional<AddressGeocoder.Coordinates> resolved = resolveCoordinates(toilet);
            if (resolved.isPresent()) {
                AddressGeocoder.Coordinates coords = resolved.get();
                if (toilet.fillMissingCoordinates(coords.latitude(), coords.longitude())) {
                    toiletRepository.save(toilet);
                    updated++;
                } else {
                    skippedAlreadyHasCoords++;
                }
            } else {
                failed++;
                if (failureSamples.size() < MAX_FAILURE_SAMPLES) {
                    failureSamples.add("id=" + toilet.getId() + " (" + safeAddressPreview(toilet.getAddress()) + ")");
                }
            }

            if (safeDelayMs > 0) {
                try {
                    Thread.sleep(safeDelayMs);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    log.warn("좌표 보강 배치 처리가 중단되었습니다. lastProcessedId={}", lastProcessedId);
                    break;
                }
            }
        }

        long remainingMissingCount = toiletRepository.countMissingCoordinates();
        return new BackfillResult(
                safeBatchSize,
                safeAfterId,
                lastProcessedId,
                attempted,
                updated,
                skippedAlreadyHasCoords,
                failed,
                remainingMissingCount,
                failureSamples
        );
    }

    private Optional<AddressGeocoder.Coordinates> resolveCoordinates(Toilet toilet) {
        String roadAddress = normalizeAddress(toilet.getAddress());
        if (isUsableAddress(roadAddress)) {
            Optional<AddressGeocoder.Coordinates> result = addressGeocoder.geocode(roadAddress);
            if (result.isPresent()) {
                return result;
            }
        }

        String lotAddress = normalizeAddress(toilet.getLotAddress());
        if (isUsableAddress(lotAddress) && !lotAddress.equals(roadAddress)) {
            return addressGeocoder.geocode(lotAddress);
        }
        return Optional.empty();
    }

    private String normalizeAddress(String value) {
        return value == null ? "" : value.trim();
    }

    private boolean isUsableAddress(String address) {
        if (address.length() < 4) {
            return false;
        }
        // 숫자나 기호만으로 이루어진 불완전 주소는 API 호출을 건너뛴다.
        return address.chars().anyMatch(Character::isLetter);
    }

    private String safeAddressPreview(String address) {
        if (address == null || address.isBlank()) {
            return "주소 없음";
        }
        String trimmed = address.trim();
        return trimmed.length() <= 30 ? trimmed : trimmed.substring(0, 30) + "...";
    }

    public record BackfillResult(
            int requestedBatchSize,
            long startAfterId,
            long lastProcessedId,
            int attempted,
            int updated,
            int skippedAlreadyHasCoords,
            int failed,
            long remainingMissingCount,
            List<String> failureSamples
    ) {
    }
}
