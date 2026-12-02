package model;

import java.time.LocalDateTime;

public class Appointment {
    private int appointmentId;
    private String patientId;
    private String doctorId;
    private LocalDateTime appointmentDate;
    private String status;
    private String note;

    // Constructor, Getters & Setters
    public Appointment() {}

    public Appointment(String patientId, String doctorId, LocalDateTime appointmentDate, String status, String note) {
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.appointmentDate = appointmentDate;
        this.status = status;
        this.note = note;
    }

    public String getPatientId() { return patientId; }
    public String getDoctorId() { return doctorId; }
    public LocalDateTime getAppointmentDate() { return appointmentDate; }
    public String getStatus() { return status; }
    public String getNote() { return note; }
    public int getAppointmentId() { return appointmentId; }
    public void setAppointmentId(int appointmentId) { this.appointmentId = appointmentId; }
}
