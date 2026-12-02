package com.example.restroom.model;

public class Restroom {
    private int id;
    private String name;
    private String address;
    private double latitude;
    private double longitude;
    private boolean isAvailable; // 사용 가능 여부 (Available status)
    private String cleanliness;  // 청결 상태 (Cleanliness: 상, 중, 하 / Good, Normal, Bad)

    // 생성자 / Constructor
    public Restroom(int id, String name, String address, double latitude, double longitude, boolean isAvailable, String cleanliness) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
        this.isAvailable = isAvailable;
        this.cleanliness = cleanliness;
    }

    public Restroom(int id, String name, String address, double latitude, double longitude) {
        this(id, name, address, latitude, longitude, true, "보통");
    }

    // Getter and Setter methods / Getter နှင့် Setter များ
    public int getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public boolean isAvailable() { return isAvailable; }
    public String getCleanliness() { return cleanliness; }

    public void setAvailable(boolean available) { isAvailable = available; }
    public void setCleanliness(String cleanliness) { this.cleanliness = cleanliness; }
}