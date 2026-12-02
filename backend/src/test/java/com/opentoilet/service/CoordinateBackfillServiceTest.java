package com.opentoilet.service;

import com.opentoilet.entity.Toilet;
import com.opentoilet.entity.enums.SourceType;
import com.opentoilet.repository.ToiletRepository;
import com.opentoilet.service.AddressGeocoder.Coordinates;
import com.opentoilet.service.CoordinateBackfillService.BackfillResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CoordinateBackfillServiceTest {

    @Mock
    private ToiletRepository toiletRepository;

    @Test
    void backfillResolvesValidAddressesAndSkipsInvalidOrExisting() {
        // 1. 도로명 주소 변환 성공 대상
        Toilet roadSuccess = Toilet.builder()
                .id(10L)
                .name("테스트 화장실 A")
                .address("충청남도 아산시 탕정면 선문로221번길 70")
                .sourceType(SourceType.PUBLIC_DATA)
                .build();

        // 2. 도로명 실패 후 지번 주소로 변환 성공 대상
        Toilet lotSuccess = Toilet.builder()
                .id(11L)
                .name("테스트 화장실 B")
                .address("상세주소 미기재")
                .lotAddress("충청남도 아산시 탕정면 갈산리 100")
                .sourceType(SourceType.PUBLIC_DATA)
                .build();

        // 3. 변환 실패 대상 (임의 좌표를 부여하지 않아야 함)
        Toilet unresolvable = Toilet.builder()
                .id(12L)
                .name("테스트 화장실 C")
                .address("123")
                .sourceType(SourceType.PUBLIC_DATA)
                .build();

        // 4. 이미 좌표가 존재하는 대상 (덮어쓰기 금지)
        Toilet alreadyHasCoords = Toilet.builder()
                .id(13L)
                .name("테스트 화장실 D")
                .address("서울특별시 중구 세종대로 110")
                .latitude(37.5665)
                .longitude(126.9780)
                .sourceType(SourceType.PUBLIC_DATA)
                .build();

        AddressGeocoder stubGeocoder = address -> switch (address) {
            case "충청남도 아산시 탕정면 선문로221번길 70" -> Optional.of(new Coordinates(36.7988, 127.0750));
            case "충청남도 아산시 탕정면 갈산리 100" -> Optional.of(new Coordinates(36.7995, 127.0760));
            default -> Optional.empty();
        };

        when(toiletRepository.findMissingCoordinatesAfterId(0L, PageRequest.of(0, 10)))
                .thenReturn(List.of(roadSuccess, lotSuccess, unresolvable, alreadyHasCoords));
        when(toiletRepository.countMissingCoordinates()).thenReturn(1L);

        CoordinateBackfillService service = new CoordinateBackfillService(toiletRepository, stubGeocoder);
        BackfillResult result = service.backfillMissingCoordinates(10, 0L, 0L);

        assertThat(result.attempted()).isEqualTo(3);
        assertThat(result.updated()).isEqualTo(2);
        assertThat(result.skippedAlreadyHasCoords()).isEqualTo(1);
        assertThat(result.failed()).isEqualTo(1);
        assertThat(result.lastProcessedId()).isEqualTo(13L);
        assertThat(result.remainingMissingCount()).isEqualTo(1L);

        // 성공 건은 실제 좌표가 저장됨
        assertThat(roadSuccess.getLatitude()).isEqualTo(36.7988);
        assertThat(roadSuccess.getLongitude()).isEqualTo(127.0750);
        assertThat(lotSuccess.getLatitude()).isEqualTo(36.7995);
        assertThat(lotSuccess.getLongitude()).isEqualTo(127.0760);

        // 실패 건은 null 유지 (임의 좌표 미부여)
        assertThat(unresolvable.getLatitude()).isNull();
        assertThat(unresolvable.getLongitude()).isNull();

        // 기존 좌표 건은 그대로 유지
        assertThat(alreadyHasCoords.getLatitude()).isEqualTo(37.5665);
        assertThat(alreadyHasCoords.getLongitude()).isEqualTo(126.9780);

        verify(toiletRepository, times(2)).save(any(Toilet.class));
    }
}
