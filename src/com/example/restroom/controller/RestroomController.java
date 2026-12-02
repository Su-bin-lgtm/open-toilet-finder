package com.example.restroom.controller;

import com.example.restroom.model.Restroom;
import com.example.restroom.repository.RestroomRepository;
import java.util.List;

public class RestroomController {
    private RestroomRepository repository = new RestroomRepository();

    // 화장실 목록 가져오기 / Get list of restrooms
    public List<Restroom> getRestrooms() {
        return repository.findAll();
    }

    // 새로운 화장실 추가하기 / Add a new restroom
    public void addNewRestroom(int id, String name, String address, double lat, double lon) {
        Restroom newRestroom = new Restroom(id, name, address, lat, lon, true, "보통");
        repository.save(newRestroom);
    }

    // 이름으로 화장실 검색하기 / Search restroom by name
    public Restroom searchRestroom(String name) {
        return repository.findByName(name);
    }
}