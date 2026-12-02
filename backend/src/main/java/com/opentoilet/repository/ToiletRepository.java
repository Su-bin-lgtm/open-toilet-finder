package com.opentoilet.repository;

import com.opentoilet.entity.Toilet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;

@Repository
public interface ToiletRepository extends JpaRepository<Toilet, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Toilet t WHERE t.id = :id")
    Optional<Toilet> findByIdForUpdate(@Param("id") Long id);

    // 사각 영역(Bounding Box) 내 화장실 1차 고속 검색
    @Query("SELECT t FROM Toilet t " +
           "WHERE t.latitude BETWEEN :minLat AND :maxLat " +
           "AND t.longitude BETWEEN :minLng AND :maxLng")
    List<Toilet> findWithinBoundingBox(
            @Param("minLat") Double minLat,
            @Param("maxLat") Double maxLat,
            @Param("minLng") Double minLng,
            @Param("maxLng") Double maxLng
    );

    // 시설명, 분류, 도로명 및 지번 주소를 대상으로 검색
    @Query("SELECT t FROM Toilet t WHERE " +
            "LOWER(t.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(t.address) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(COALESCE(t.lotAddress, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(COALESCE(t.facilityType, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Toilet> searchByKeyword(@Param("keyword") String keyword);

    // 지역명/주소 검색은 시설명이나 시설 분류에 우연히 포함된 타 지역 결과를 섞지 않는다.
    @Query("SELECT t FROM Toilet t WHERE " +
            "LOWER(t.address) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(COALESCE(t.lotAddress, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Toilet> searchByAddressKeyword(@Param("keyword") String keyword);

    boolean existsByNameAndAddressAndLatitudeAndLongitude(String name, String address, Double latitude, Double longitude);

    // 좌표가 누락된 화장실을 ID 오름차순으로 소량 배치 조회 (재개 가능 커서)
    @Query("SELECT t FROM Toilet t WHERE (t.latitude IS NULL OR t.longitude IS NULL) AND t.id > :afterId ORDER BY t.id ASC")
    List<Toilet> findMissingCoordinatesAfterId(@Param("afterId") Long afterId, org.springframework.data.domain.Pageable pageable);

    @Query("SELECT COUNT(t) FROM Toilet t WHERE t.latitude IS NULL OR t.longitude IS NULL")
    long countMissingCoordinates();
}
