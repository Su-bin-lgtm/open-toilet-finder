package com.opentoilet.service;

import java.util.Optional;

// 주소를 WGS84 위도·경도 좌표로 변환하는 지오코더 인터페이스
public interface AddressGeocoder {

    Optional<Coordinates> geocode(String address);

    record Coordinates(double latitude, double longitude) {
    }
}
