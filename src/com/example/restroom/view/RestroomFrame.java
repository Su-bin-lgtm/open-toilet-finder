package com.example.restroom.view;

import com.example.restroom.model.Restroom;
import com.example.restroom.repository.RestroomRepository;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class RestroomFrame extends JFrame {
    private JTable table;
    private DefaultTableModel tableModel;
    private RestroomRepository repository;

    public RestroomFrame() {
        repository = new RestroomRepository();

        // 윈도우 기본 설정
        setTitle("아산 스마트 공중화장실 앱 (Asan Smart Public Restroom)");
        setSize(900, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 상단 타이틀 패널
        JLabel titleLabel = new JLabel("=== 아산시 공중화장실 현황 목록 ===", JLabel.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        add(titleLabel, BorderLayout.NORTH);

        // 테이블 열 이름 설정
        String[] columnNames = {"ID", "화장실 이름 (Name)", "주소 (Address)", "위도 (Lat)", "경도 (Lng)", "사용 여부 (Available)", "청결 상태 (Cleanliness)"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 셀 수정 불가 처리
            }
        };
        
        table = new JTable(tableModel);
        table.setRowHeight(28); // 행 높이 넓게 조정하여 가독성 향상
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        
        // 테이블 스크롤 Pane 추가
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        add(scrollPane, BorderLayout.CENTER);

        // 하단 새로고침 버튼 패널
        JButton refreshButton = new JButton("데이터 새로고침 (Refresh)");
        refreshButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        refreshButton.setFocusPainted(false);
        refreshButton.addActionListener(e -> loadRestroomData());
        
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(15, 10, 20, 10));
        bottomPanel.add(refreshButton);
        add(bottomPanel, BorderLayout.SOUTH);

        // 데이터 불러오기 실행
        loadRestroomData();
    }

    // 데이터베이스에서 데이터를 불러와 테이블에 채우는 메서드
    private void loadRestroomData() {
        tableModel.setRowCount(0); // 기존 데이터 초기화
        List<Restroom> restrooms = repository.findAll(); // 데이터 조회

        for (Restroom r : restrooms) {
            Object[] row = {
                r.getId(),
                r.getName(),
                r.getAddress(),
                r.getLatitude(),
                r.getLongitude(),
                r.isAvailable() ? "사용 가능 (Open)" : "점검중 (Closed)",
                r.getCleanliness()
            };
            tableModel.addRow(row);
        }
    }
}