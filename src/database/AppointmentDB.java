package database;

import config.DatabaseConnection;
import model.Appointment;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDB {
    // Kiểm tra bác sĩ có lịch khám nào cách giờ đặt dưới 30 phút không
    public boolean isDoctorBusy(String doctorId, Timestamp time) {
        String sql = "SELECT COUNT(*) FROM Appointments WHERE doctor_id = ? " +
                     "AND status != N'Đã hủy' " +
                     "AND ABS(DATEDIFF(MINUTE, appointment_date, ?)) < 30";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, doctorId);
            ps.setTimestamp(2, time);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean addAppointment(Appointment app) {
        String sql = "INSERT INTO Appointments (patient_id, doctor_id, appointment_date, status, note) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, app.getPatientId());
            ps.setString(2, app.getDoctorId());
            ps.setTimestamp(3, Timestamp.valueOf(app.getAppointmentDate()));
            ps.setString(4, app.getStatus());
            ps.setString(5, app.getNote());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    // Thêm vào trong class AppointmentDB
    public List<Object[]> getAllAppointmentsForTable() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT a.appointment_id, p.patient_id, p.full_name AS patient_name, " +
                    "d.doctor_id, d.full_name AS doctor_name, a.appointment_date, a.status, a.note " +
                    "FROM Appointments a " +
                    "JOIN Patients p ON a.patient_id = p.patient_id " +
                    "JOIN Doctors d ON a.doctor_id = d.doctor_id " +
                    "ORDER BY a.appointment_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getInt("appointment_id"),
                    rs.getString("patient_id") + " - " + rs.getString("patient_name"),
                    rs.getString("doctor_id") + " - " + rs.getString("doctor_name"),
                    rs.getTimestamp("appointment_date"),
                    rs.getString("status"),
                    rs.getString("note")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Lấy danh sách bác sĩ để đổ vào JComboBox
    public List<String> getAllDoctorsCombo() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT doctor_id, full_name, specialty FROM Doctors";
        try (Connection conn = DatabaseConnection.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(rs.getString("doctor_id") + " - " + rs.getString("full_name") + " (" + rs.getString("specialty") + ")");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}