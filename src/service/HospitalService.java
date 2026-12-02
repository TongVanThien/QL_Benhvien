package service;

import database.AppointmentDB;
import database.MedicalRecordDB;
import database.PatientDB;
import model.Appointment;
import model.Patient;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

public class HospitalService {
    private PatientDB patientDB = new PatientDB();
    private AppointmentDB appointmentDB = new AppointmentDB();
    private MedicalRecordDB recordDB = new MedicalRecordDB();

    // --- NGHIỆP VỤ BỆNH NHÂN ---
    public List<Patient> getAllPatients() {
        return patientDB.getAllPatients();
    }

    public String addPatient(Patient p) {
        if (p.getPatientId().isEmpty() || p.getFullName().isEmpty()) {
            return "Mã bệnh nhân và Họ tên không được để trống!";
        }
        if (!p.getPhone().matches("\\d{9,11}")) {
            return "Số điện thoại không hợp lệ (phải gồm 9-11 chữ số)!";
        }
        return patientDB.addPatient(p) ? "SUCCESS" : "Thêm thất bại! Mã bệnh nhân đã tồn tại.";
    }

    public boolean deletePatient(String id) {
        return patientDB.deletePatient(id);
    }

    // --- NGHIỆP VỤ LỊCH KHÁM ---
    public List<Object[]> getAllAppointments() {
        return appointmentDB.getAllAppointmentsForTable();
    }

    public List<String> getAllDoctorsCombo() {
        return appointmentDB.getAllDoctorsCombo();
    }

    public String bookAppointment(Appointment app) {
        if (app.getAppointmentDate().isBefore(LocalDateTime.now())) {
            return "Không thể đặt lịch khám ở thời điểm trong quá khứ!";
        }
        if (appointmentDB.isDoctorBusy(app.getDoctorId(), Timestamp.valueOf(app.getAppointmentDate()))) {
            return "Bác sĩ đã có lịch khám trong khung giờ này (cách nhau < 30 phút)!";
        }
        return appointmentDB.addAppointment(app) ? "SUCCESS" : "Lỗi hệ thống khi lưu lịch khám!";
    }

    // --- NGHIỆP VỤ HỒ SƠ BỆNH ÁN ---
    public List<Object[]> getAllMedicalRecords() {
        return recordDB.getAllRecords();
    }

    public String saveMedicalRecord(int appId, String patientId, String doctorId, 
                                    String symptoms, String diagnosis, String prescription) {
        if (symptoms.isEmpty() || diagnosis.isEmpty()) {
            return "Vui lòng nhập đầy đủ Triệu chứng và Chẩn đoán bệnh!";
        }
        boolean ok = recordDB.saveMedicalRecord(appId, patientId, doctorId, symptoms, diagnosis, prescription);
        return ok ? "SUCCESS" : "Lưu hồ sơ bệnh án thất bại!";
    }
}