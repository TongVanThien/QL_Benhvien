package database;

import config.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicalRecordDB {
    // Lưu bệnh án + Cập nhật trạng thái lịch khám thành "Đã khám"
    public boolean saveMedicalRecord(int appointmentId, String patientId, String doctorId, 
                                     String symptoms, String diagnosis, String prescription) {
        String insertSql = "INSERT INTO MedicalRecords (appointment_id, patient_id, doctor_id, symptoms, diagnosis, prescription) VALUES (?, ?, ?, ?, ?, ?)";
        String updateAppSql = "UPDATE Appointments SET status = N'Đã khám' WHERE appointment_id = ?";
        
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Bắt đầu Transaction

            try (PreparedStatement ps1 = conn.prepareStatement(insertSql)) {
                ps1.setInt(1, appointmentId);
                ps1.setString(2, patientId);
                ps1.setString(3, doctorId);
                ps1.setString(4, symptoms);
                ps1.setString(5, diagnosis);
                ps1.setString(6, prescription);
                ps1.executeUpdate();
            }

            try (PreparedStatement ps2 = conn.prepareStatement(updateAppSql)) {
                ps2.setInt(1, appointmentId);
                ps2.executeUpdate();
            }

            conn.commit(); // Xác nhận lưu cả 2 bảng
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    // Lấy danh sách bệnh án đã khám
    public List<Object[]> getAllRecords() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT m.record_id, m.patient_id, p.full_name AS patient_name, " +
                    "d.full_name AS doctor_name, m.symptoms, m.diagnosis, m.prescription, m.created_at " +
                    "FROM MedicalRecords m " +
                    "JOIN Patients p ON m.patient_id = p.patient_id " +
                    "JOIN Doctors d ON m.doctor_id = d.doctor_id " +
                    "ORDER BY m.created_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getInt("record_id"),
                    rs.getString("patient_id"), // Lấy Mã BN thay cho Mã Lịch
                    rs.getString("patient_name"),
                    rs.getString("doctor_name"),
                    rs.getString("symptoms"),
                    rs.getString("diagnosis"),
                    rs.getString("prescription"),
                    rs.getTimestamp("created_at")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}