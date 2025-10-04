import java.sql.Date;
import java.sql.Time;
import java.util.List;

/**
 * Service layer for Doctor operations. Handles validation and delegates to DAO.
 */
public class DoctorService {
    private final DoctorDAO doctorDAO;
    private final DepartmentDAO departmentDAO;

    public DoctorService() {
        this.doctorDAO = new DoctorDAO();
        this.departmentDAO = new DepartmentDAO();
    }

    /**
     * Register a new doctor after validation and default preparation.
     */
    public int addDoctor(Doctor doctor) throws Exception {
        validateDoctorForSave(doctor);
        ensureDefaultValues(doctor);
        return doctorDAO.addDoctor(doctor);
    }

    /**
     * Update existing doctor information.
     */
    public boolean updateDoctor(Doctor doctor) throws Exception {
        if (doctor.getDoctorId() <= 0) {
            throw new Exception("Doctor ID is required for update");
        }
        validateDoctorForSave(doctor);
        ensureDefaultValues(doctor);

        Doctor existing = doctorDAO.getDoctorById(doctor.getDoctorId());
        if (existing == null) {
            throw new Exception("Doctor not found with ID: " + doctor.getDoctorId());
        }
        return doctorDAO.updateDoctor(doctor);
    }

    /**
     * Soft delete a doctor.
     */
    public boolean deleteDoctor(int doctorId) throws Exception {
        if (doctorId <= 0) {
            throw new Exception("Invalid doctor ID");
        }
        Doctor existing = doctorDAO.getDoctorById(doctorId);
        if (existing == null) {
            throw new Exception("Doctor not found with ID: " + doctorId);
        }
        return doctorDAO.deleteDoctor(doctorId);
    }

    public Doctor getDoctorById(int doctorId) throws Exception {
        Doctor doctor = doctorDAO.getDoctorById(doctorId);
        if (doctor == null) {
            throw new Exception("Doctor not found with ID: " + doctorId);
        }
        return doctor;
    }

    public List<Doctor> getAllDoctors() throws Exception {
        return doctorDAO.getAllDoctors();
    }

    public List<Doctor> searchDoctors(String keyword) throws Exception {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllDoctors();
        }
        return doctorDAO.searchDoctors(keyword.trim());
    }

    public List<Department> getAllDepartments() throws Exception {
        return departmentDAO.getAllDepartments();
    }

    private void validateDoctorForSave(Doctor doctor) throws Exception {
        if (doctor.getFirstName() == null || doctor.getFirstName().trim().isEmpty()) {
            throw new Exception("First name is required");
        }
        if (doctor.getLastName() == null || doctor.getLastName().trim().isEmpty()) {
            throw new Exception("Last name is required");
        }
        if (doctor.getSpecialization() == null || doctor.getSpecialization().trim().isEmpty()) {
            throw new Exception("Specialization is required");
        }
        if (doctor.getPhoneNumber() == null || doctor.getPhoneNumber().trim().isEmpty()) {
            throw new Exception("Phone number is required");
        }
        if (!doctor.getPhoneNumber().matches("\\d{10}")) {
            throw new Exception("Phone number must be 10 digits");
        }
        if (doctor.getConsultationFee() <= 0) {
            throw new Exception("Consultation fee must be greater than 0");
        }
    }

    private void ensureDefaultValues(Doctor doctor) {
        if (doctor.getLicenseNumber() == null || doctor.getLicenseNumber().trim().isEmpty()) {
            doctor.setLicenseNumber("LIC-" + System.currentTimeMillis());
        }
        if (doctor.getQualification() == null || doctor.getQualification().trim().isEmpty()) {
            doctor.setQualification("MBBS");
        }
        if (doctor.getJoiningDate() == null) {
            doctor.setJoiningDate(new Date(System.currentTimeMillis()));
        }
        if (doctor.getShiftStartTime() == null) {
            doctor.setShiftStartTime(Time.valueOf("09:00:00"));
        }
        if (doctor.getShiftEndTime() == null) {
            doctor.setShiftEndTime(Time.valueOf("17:00:00"));
        }
        if (doctor.getRoomNumber() == null || doctor.getRoomNumber().trim().isEmpty()) {
            doctor.setRoomNumber("OPD-101");
        }
        if (doctor.getStatus() == null || doctor.getStatus().trim().isEmpty()) {
            doctor.setStatus("Active");
        }
        if (doctor.getYearsOfExperience() <= 0) {
            doctor.setYearsOfExperience(Math.max(doctor.getExperienceYears(), 1));
        }
        if (doctor.getYearsOfExperience() <= 0) {
            doctor.setYearsOfExperience(Math.max(doctor.getExperienceYears(), 1));
        }
        if (doctor.getExperienceYears() <= 0) {
            doctor.setExperienceYears(doctor.getYearsOfExperience());
        }
        // Ensure availability defaults to weekdays
        doctor.setAvailableMonday(true);
        doctor.setAvailableTuesday(true);
        doctor.setAvailableWednesday(true);
        doctor.setAvailableThursday(true);
        doctor.setAvailableFriday(true);
        doctor.setAvailableSaturday(false);
        doctor.setAvailableSunday(false);
    }
}
