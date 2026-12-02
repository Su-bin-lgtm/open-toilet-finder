package com.example.restroom.repository;

import com.example.restroom.model.Restroom;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RestroomRepository {

    // 데이터베이스에서 모든 화장실 목록 조회 / Get all restrooms from database
    public List<Restroom> findAll() {
        List<Restroom> restrooms = new ArrayList<>();
        String query = "SELECT * FROM restrooms";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Restroom r = new Restroom(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("address"),
                    rs.getDouble("latitude"),
                    rs.getDouble("longitude"),
                    rs.getBoolean("is_available"),
                    rs.getString("cleanliness")
                );
                restrooms.add(r);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return restrooms;
    }

    // 이름으로 화장실 검색 / Search restroom by name
    public Restroom findByName(String name) {
        String query = "SELECT * FROM restrooms WHERE name = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, name);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Restroom(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("address"),
                        rs.getDouble("latitude"),
                        rs.getDouble("longitude"),
                        rs.getBoolean("is_available"),
                        rs.getString("cleanliness")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // 새로운 화장실을 데이터베이스에 저장 / Save a new restroom to database
    public void save(Restroom restroom) {
        String query = "INSERT INTO restrooms (name, address, latitude, longitude, is_available, cleanliness) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, restroom.getName());
            pstmt.setString(2, restroom.getAddress());
            pstmt.setDouble(3, restroom.getLatitude());
            pstmt.setDouble(4, restroom.getLongitude());
            pstmt.setBoolean(5, restroom.isAvailable());
            pstmt.setString(6, restroom.getCleanliness());

            pstmt.executeUpdate();
            System.out.println("데이터베이스에 화장실이 성공적으로 저장되었습니다. / Saved to database successfully.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}