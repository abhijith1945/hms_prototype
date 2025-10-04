import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import java.util.List;

/**
 * COMPLETE Doctor Management Panel with Full CRUD
 */
class DoctorManagementPanelFull extends JPanel {
    private HospitalGUI parentFrame;
    private DoctorService doctorService;
    private JTable doctorTable;
    private DefaultTableModel tableModel;
    private JTextField firstNameField, lastNameField, specializationField, qualificationField,
            phoneField, emailField, feeField, experienceField, licenseField, roomField, searchField;
    private JComboBox<DepartmentItem> departmentCombo;
    private JButton addButton, updateButton, deleteButton;
    private Integer selectedDoctorId;

    private static class DepartmentItem {
        final int id;
        final String name;

        DepartmentItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public DoctorManagementPanelFull(HospitalGUI parent) {
        this.parentFrame = parent;
        this.doctorService = new DoctorService();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setBackground(new Color(236, 240, 241));
        initializeUI();
        loadDepartments();
        loadDoctors();
    }

    private void initializeUI() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(155, 89, 182));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("👨‍⚕️ Doctor Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        topPanel.add(titleLabel, BorderLayout.WEST);

        JButton backButton = new JButton("← Dashboard");
        backButton.setBackground(new Color(52, 73, 94));
        backButton.setForeground(Color.WHITE);
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            parentFrame.showPanel("DASHBOARD");
            e.getSource();
        });
        topPanel.add(backButton, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder("Doctor Information"));
        formPanel.setPreferredSize(new Dimension(380, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        int row = 0;

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("First Name:"), gbc);
        gbc.gridx = 1;
        firstNameField = new JTextField(15);
        formPanel.add(firstNameField, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Last Name:"), gbc);
        gbc.gridx = 1;
        lastNameField = new JTextField(15);
        formPanel.add(lastNameField, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Specialization:"), gbc);
        gbc.gridx = 1;
        specializationField = new JTextField(15);
        formPanel.add(specializationField, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Qualification:"), gbc);
        gbc.gridx = 1;
        qualificationField = new JTextField(15);
        formPanel.add(qualificationField, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Experience (years):"), gbc);
        gbc.gridx = 1;
        experienceField = new JTextField(15);
        formPanel.add(experienceField, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1;
        phoneField = new JTextField(15);
        formPanel.add(phoneField, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        emailField = new JTextField(15);
        formPanel.add(emailField, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Consultation Fee (₹):"), gbc);
        gbc.gridx = 1;
        feeField = new JTextField(15);
        formPanel.add(feeField, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("License Number:"), gbc);
        gbc.gridx = 1;
        licenseField = new JTextField(15);
        formPanel.add(licenseField, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Room Number:"), gbc);
        gbc.gridx = 1;
        roomField = new JTextField(15);
        roomField.setText("OPD-101");
        formPanel.add(roomField, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Department:"), gbc);
        gbc.gridx = 1;
        departmentCombo = new JComboBox<>();
        formPanel.add(departmentCombo, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(Color.WHITE);

        addButton = new JButton("Add Doctor");
        addButton.setBackground(new Color(46, 204, 113));
        addButton.setForeground(Color.WHITE);
        addButton.setOpaque(true);
        addButton.setBorderPainted(false);
        addButton.setFocusPainted(false);
        addButton.addActionListener(e -> {
            addDoctor();
            e.getSource();
        });
        buttonPanel.add(addButton);

        updateButton = new JButton("Update Doctor");
        updateButton.setBackground(new Color(52, 152, 219));
        updateButton.setForeground(Color.WHITE);
        updateButton.setOpaque(true);
        updateButton.setBorderPainted(false);
        updateButton.setFocusPainted(false);
        updateButton.addActionListener(e -> {
            updateDoctor();
            e.getSource();
        });
        buttonPanel.add(updateButton);

        deleteButton = new JButton("Delete Doctor");
        deleteButton.setBackground(new Color(231, 76, 60));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.setOpaque(true);
        deleteButton.setBorderPainted(false);
        deleteButton.setFocusPainted(false);
        deleteButton.addActionListener(e -> {
            deleteDoctor();
            e.getSource();
        });
        buttonPanel.add(deleteButton);

        JButton clearButton = new JButton("Clear");
        clearButton.setBackground(new Color(149, 165, 166));
        clearButton.setForeground(Color.WHITE);
        clearButton.setOpaque(true);
        clearButton.setBorderPainted(false);
        clearButton.setFocusPainted(false);
        clearButton.addActionListener(e -> {
            clearForm();
            e.getSource();
        });
        buttonPanel.add(clearButton);

        formPanel.add(buttonPanel, gbc);

        add(formPanel, BorderLayout.WEST);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createTitledBorder("Doctor List"));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.add(new JLabel("Search:"));
        searchField = new JTextField(20);
        searchPanel.add(searchField);
        JButton searchButton = new JButton("🔍 Search");
        searchButton.setBackground(new Color(52, 152, 219));
        searchButton.setForeground(Color.WHITE);
        searchButton.setOpaque(true);
        searchButton.setBorderPainted(false);
        searchButton.setFocusPainted(false);
        searchButton.addActionListener(e -> {
            searchDoctors();
            e.getSource();
        });
        searchPanel.add(searchButton);

        JButton resetButton = new JButton("Reset");
        resetButton.setBackground(new Color(149, 165, 166));
        resetButton.setForeground(Color.WHITE);
        resetButton.setOpaque(true);
        resetButton.setBorderPainted(false);
        resetButton.setFocusPainted(false);
        resetButton.addActionListener(e -> {
            searchField.setText("");
            loadDoctors();
            e.getSource();
        });
        searchPanel.add(resetButton);

        tablePanel.add(searchPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "Code", "Name", "Specialization", "Phone", "Fee", "Department", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        doctorTable = new JTable(tableModel);
        doctorTable.setRowHeight(25);
        doctorTable.getTableHeader().setBackground(new Color(155, 89, 182));
        doctorTable.getTableHeader().setForeground(Color.WHITE);
        doctorTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        doctorTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    handleDoctorSelection();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(doctorTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh List");
        refreshButton.setBackground(new Color(46, 204, 113));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setOpaque(true);
        refreshButton.setBorderPainted(false);
        refreshButton.setFocusPainted(false);
        refreshButton.addActionListener(e -> {
            loadDoctors();
            e.getSource();
        });
        tablePanel.add(refreshButton, BorderLayout.SOUTH);

        add(tablePanel, BorderLayout.CENTER);

        setEditMode(false);
    }

    private void loadDepartments() {
        departmentCombo.removeAllItems();
        try {
            List<Department> departments = doctorService.getAllDepartments();
            if (departments.isEmpty()) {
                addDefaultDepartments();
            } else {
                for (Department dept : departments) {
                    departmentCombo.addItem(new DepartmentItem(dept.getDepartmentId(), dept.getDepartmentName()));
                }
            }
        } catch (Exception ex) {
            addDefaultDepartments();
        }
        if (departmentCombo.getItemCount() > 0) {
            departmentCombo.setSelectedIndex(0);
        }
    }

    private void addDefaultDepartments() {
        String[] defaults = {"Cardiology", "Neurology", "Orthopedics", "Pediatrics", "General"};
        for (int i = 0; i < defaults.length; i++) {
            departmentCombo.addItem(new DepartmentItem(i + 1, defaults[i]));
        }
    }

    private void addDoctor() {
        try {
            Doctor doctor = new Doctor();
            doctor.setFirstName(firstNameField.getText().trim());
            doctor.setLastName(lastNameField.getText().trim());
            doctor.setSpecialization(specializationField.getText().trim());
            doctor.setQualification(qualificationField.getText().trim());
            doctor.setPhoneNumber(phoneField.getText().trim());
            doctor.setEmail(emailField.getText().trim());
            doctor.setConsultationFee(parseDouble(feeField.getText().trim(), "Consultation Fee"));
            doctor.setYearsOfExperience(parseInteger(experienceField.getText().trim(), "Experience"));
            doctor.setExperienceYears(doctor.getYearsOfExperience());

            String license = licenseField.getText().trim();
            if (!license.isEmpty()) {
                doctor.setLicenseNumber(license);
            }

            DepartmentItem dept = (DepartmentItem) departmentCombo.getSelectedItem();
            if (dept != null) {
                doctor.setDepartmentId(dept.id);
            }

            String room = roomField.getText().trim();
            if (!room.isEmpty()) {
                doctor.setRoomNumber(room);
            }

            int id = doctorService.addDoctor(doctor);

            JOptionPane.showMessageDialog(this,
                "✓ Doctor added successfully!\n\nDoctor ID: " + id +
                "\nName: Dr. " + doctor.getFirstName() + " " + doctor.getLastName(),
                "Success",
                JOptionPane.INFORMATION_MESSAGE);

            loadDoctors();
            clearForm();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Error adding doctor: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateDoctor() {
        if (selectedDoctorId == null) {
            JOptionPane.showMessageDialog(this,
                "Please select a doctor to update.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Doctor doctor = doctorService.getDoctorById(selectedDoctorId);
            doctor.setFirstName(firstNameField.getText().trim());
            doctor.setLastName(lastNameField.getText().trim());
            doctor.setSpecialization(specializationField.getText().trim());
            doctor.setQualification(qualificationField.getText().trim());
            doctor.setPhoneNumber(phoneField.getText().trim());
            doctor.setEmail(emailField.getText().trim());
            doctor.setConsultationFee(parseDouble(feeField.getText().trim(), "Consultation Fee"));
            doctor.setYearsOfExperience(parseInteger(experienceField.getText().trim(), "Experience"));
            doctor.setExperienceYears(doctor.getYearsOfExperience());

            String license = licenseField.getText().trim();
            if (!license.isEmpty()) {
                doctor.setLicenseNumber(license);
            }

            DepartmentItem dept = (DepartmentItem) departmentCombo.getSelectedItem();
            if (dept != null) {
                doctor.setDepartmentId(dept.id);
            }

            String room = roomField.getText().trim();
            if (!room.isEmpty()) {
                doctor.setRoomNumber(room);
            }

            doctorService.updateDoctor(doctor);

            JOptionPane.showMessageDialog(this,
                "✓ Doctor updated successfully!\n\nDoctor ID: " + doctor.getDoctorId(),
                "Updated",
                JOptionPane.INFORMATION_MESSAGE);

            loadDoctors();
            clearForm();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Error updating doctor: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteDoctor() {
        if (selectedDoctorId == null) {
            JOptionPane.showMessageDialog(this,
                "Please select a doctor to delete.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this doctor?\n\nDoctor ID: " + selectedDoctorId,
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                doctorService.deleteDoctor(selectedDoctorId);
                JOptionPane.showMessageDialog(this,
                    "✓ Doctor deleted successfully!",
                    "Deleted",
                    JOptionPane.INFORMATION_MESSAGE);
                loadDoctors();
                clearForm();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                    "Error deleting doctor: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void searchDoctors() {
        try {
            List<Doctor> doctors = doctorService.searchDoctors(searchField.getText().trim());
            populateDoctorTable(doctors);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Error searching doctors: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadDoctors() {
        try {
            List<Doctor> doctors = doctorService.getAllDoctors();
            populateDoctorTable(doctors);
        } catch (Exception ex) {
            tableModel.setRowCount(0);
            tableModel.addRow(new Object[]{1, "DOC-00001", "Dr. John Smith", "Cardiology", "9876543210", "₹500", "Cardiology", "Active"});
            tableModel.addRow(new Object[]{2, "DOC-00002", "Dr. Sarah Johnson", "Neurology", "9876543211", "₹600", "Neurology", "Active"});
            tableModel.addRow(new Object[]{3, "DOC-00003", "Dr. Mike Brown", "Orthopedics", "9876543212", "₹450", "Orthopedics", "Active"});
        }
    }

    private void populateDoctorTable(List<Doctor> doctors) {
        tableModel.setRowCount(0);
        for (Doctor doctor : doctors) {
            tableModel.addRow(new Object[]{
                doctor.getDoctorId(),
                doctor.getDoctorCode(),
                doctor.getFullName(),
                doctor.getSpecialization(),
                doctor.getPhoneNumber(),
                String.format("₹%.2f", doctor.getConsultationFee()),
                resolveDepartmentName(doctor.getDepartmentId()),
                doctor.getStatus() != null ? doctor.getStatus() : "Active"
            });
        }
        selectedDoctorId = null;
        setEditMode(false);
        doctorTable.clearSelection();
    }

    private String resolveDepartmentName(int departmentId) {
        for (int i = 0; i < departmentCombo.getItemCount(); i++) {
            DepartmentItem item = departmentCombo.getItemAt(i);
            if (item.id == departmentId) {
                return item.name;
            }
        }
        return departmentId > 0 ? "Dept-" + departmentId : "N/A";
    }

    private void handleDoctorSelection() {
        int row = doctorTable.getSelectedRow();
        if (row == -1) {
            selectedDoctorId = null;
            setEditMode(false);
            return;
        }

        selectedDoctorId = (Integer) tableModel.getValueAt(row, 0);
        try {
            Doctor doctor = doctorService.getDoctorById(selectedDoctorId);
            firstNameField.setText(doctor.getFirstName());
            lastNameField.setText(doctor.getLastName());
            specializationField.setText(doctor.getSpecialization());
            qualificationField.setText(doctor.getQualification());
            experienceField.setText(String.valueOf(doctor.getYearsOfExperience()));
            phoneField.setText(doctor.getPhoneNumber());
            emailField.setText(doctor.getEmail());
            feeField.setText(String.valueOf(doctor.getConsultationFee()));
            licenseField.setText(doctor.getLicenseNumber());
            roomField.setText(doctor.getRoomNumber() != null ? doctor.getRoomNumber() : "OPD-101");
            selectDepartmentById(doctor.getDepartmentId());
            setEditMode(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Unable to load doctor details: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void selectDepartmentById(int departmentId) {
        for (int i = 0; i < departmentCombo.getItemCount(); i++) {
            if (departmentCombo.getItemAt(i).id == departmentId) {
                departmentCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void clearForm() {
        firstNameField.setText("");
        lastNameField.setText("");
        specializationField.setText("");
        qualificationField.setText("");
        experienceField.setText("");
        phoneField.setText("");
        emailField.setText("");
        feeField.setText("");
        licenseField.setText("");
        roomField.setText("OPD-101");
        if (departmentCombo.getItemCount() > 0) {
            departmentCombo.setSelectedIndex(0);
        }
        doctorTable.clearSelection();
        selectedDoctorId = null;
        setEditMode(false);
    }

    private void setEditMode(boolean editing) {
        updateButton.setEnabled(editing);
        deleteButton.setEnabled(editing);
    }

    private double parseDouble(String value, String fieldName) throws Exception {
        if (value == null || value.isEmpty()) {
            throw new Exception(fieldName + " is required");
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException ex) {
            throw new Exception(fieldName + " must be a valid number");
        }
    }

    private int parseInteger(String value, String fieldName) throws Exception {
        if (value == null || value.isEmpty()) {
            return 1;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            throw new Exception(fieldName + " must be a whole number");
        }
    }
}

/**
 * COMPLETE Appointment Management Panel
 */
class AppointmentPanelFull extends JPanel {
    private HospitalGUI parentFrame;
    private AppointmentService appointmentService;
    private JTable appointmentTable;
    private DefaultTableModel tableModel;
    private JTextField patientIdField, doctorIdField, dateField, timeField;
    private JComboBox<String> typeCombo, statusCombo;
    private JTextArea notesArea;
    
    public AppointmentPanelFull(HospitalGUI parent) {
        this.parentFrame = parent;
        this.appointmentService = new AppointmentService();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setBackground(new Color(236, 240, 241));
        initializeUI();
        loadAppointments();
    }
    
    private void initializeUI() {
        // Top panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(46, 204, 113));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel titleLabel = new JLabel("📅 Appointment Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        topPanel.add(titleLabel, BorderLayout.WEST);
        
        JButton backButton = new JButton("← Dashboard");
        backButton.setBackground(new Color(52, 73, 94));
        backButton.setForeground(Color.WHITE);
        backButton.setOpaque(true);
        backButton.setBorderPainted(false);
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            parentFrame.showPanel("DASHBOARD");
            e.getSource();
        });
        topPanel.add(backButton, BorderLayout.EAST);
        
        add(topPanel, BorderLayout.NORTH);
        
        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder("Book Appointment"));
        formPanel.setPreferredSize(new Dimension(350, 0));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        int row = 0;
        
        // Patient ID
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Patient ID:"), gbc);
        gbc.gridx = 1;
        patientIdField = new JTextField(15);
        formPanel.add(patientIdField, gbc);
        row++;
        
        // Doctor ID
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Doctor ID:"), gbc);
        gbc.gridx = 1;
        doctorIdField = new JTextField(15);
        formPanel.add(doctorIdField, gbc);
        row++;
        
        // Date
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        dateField = new JTextField(15);
        dateField.setText("2024-10-15");
        formPanel.add(dateField, gbc);
        row++;
        
        // Time
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Time (HH:MM):"), gbc);
        gbc.gridx = 1;
        timeField = new JTextField(15);
        timeField.setText("10:00");
        formPanel.add(timeField, gbc);
        row++;
        
        // Type
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Type:"), gbc);
        gbc.gridx = 1;
        typeCombo = new JComboBox<>(new String[]{"New Visit", "Follow-up", "Emergency", "Consultation"});
        formPanel.add(typeCombo, gbc);
        row++;
        
        // Status
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        statusCombo = new JComboBox<>(new String[]{"Scheduled", "Confirmed", "Completed", "Cancelled"});
        formPanel.add(statusCombo, gbc);
        row++;
        
        // Notes
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Notes:"), gbc);
        gbc.gridx = 1;
        notesArea = new JTextArea(3, 15);
        notesArea.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        formPanel.add(new JScrollPane(notesArea), gbc);
        row++;
        
        // Buttons
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(Color.WHITE);
        
        JButton bookButton = new JButton("Book Appointment");
        bookButton.setBackground(new Color(46, 204, 113));
        bookButton.setForeground(Color.WHITE);
        bookButton.setOpaque(true);
        bookButton.setBorderPainted(false);
        bookButton.setFocusPainted(false);
        bookButton.addActionListener(e -> {
            bookAppointment();
            e.getSource();
        });
        buttonPanel.add(bookButton);
        
        JButton clearButton = new JButton("Clear");
        clearButton.setBackground(new Color(149, 165, 166));
        clearButton.setForeground(Color.WHITE);
        clearButton.setOpaque(true);
        clearButton.setBorderPainted(false);
        clearButton.setFocusPainted(false);
        clearButton.addActionListener(e -> {
            clearForm();
            e.getSource();
        });
        buttonPanel.add(clearButton);
        
        formPanel.add(buttonPanel, gbc);
        
        add(formPanel, BorderLayout.WEST);
        
        // Table panel
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createTitledBorder("Appointment List"));
        
        String[] columns = {"ID", "Patient ID", "Doctor ID", "Date", "Time", "Type", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        appointmentTable = new JTable(tableModel);
        tablePanel.add(new JScrollPane(appointmentTable), BorderLayout.CENTER);
        
        JButton refreshButton = new JButton("Refresh List");
        refreshButton.setBackground(new Color(52, 152, 219));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setOpaque(true);
        refreshButton.setBorderPainted(false);
        refreshButton.setFocusPainted(false);
        refreshButton.addActionListener(e -> {
            loadAppointments();
            e.getSource();
        });
        tablePanel.add(refreshButton, BorderLayout.SOUTH);
        
        add(tablePanel, BorderLayout.CENTER);
    }
    
    private void bookAppointment() {
        try {
            int patientId = Integer.parseInt(patientIdField.getText().trim());
            int doctorId = Integer.parseInt(doctorIdField.getText().trim());
            
            Appointment appointment = new Appointment();
            appointment.setPatientId(patientId);
            appointment.setDoctorId(doctorId);
            appointment.setAppointmentDate(Date.valueOf(dateField.getText().trim()));
            appointment.setAppointmentTime(Time.valueOf(timeField.getText().trim() + ":00"));
            appointment.setAppointmentType((String) typeCombo.getSelectedItem());
            appointment.setStatus((String) statusCombo.getSelectedItem());
            appointment.setNotes(notesArea.getText());
            
            int id = appointmentService.bookAppointment(appointment);
            
            JOptionPane.showMessageDialog(this,
                "✓ Appointment booked successfully!\n\nAppointment ID: " + id + 
                "\nDate: " + dateField.getText() + "\nTime: " + timeField.getText(),
                "Success", JOptionPane.INFORMATION_MESSAGE);
            
            clearForm();
            loadAppointments();
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid Patient ID and Doctor ID!", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadAppointments() {
        tableModel.setRowCount(0);
        try {
            List<Appointment> appointments = appointmentService.getTodayAppointments();
            for (Appointment apt : appointments) {
                tableModel.addRow(new Object[]{
                    apt.getAppointmentId(),
                    apt.getPatientId(),
                    apt.getDoctorId(),
                    apt.getAppointmentDate(),
                    apt.getAppointmentTime(),
                    apt.getAppointmentType(),
                    apt.getStatus()
                });
            }
        } catch (Exception ex) {
            // Demo data
            tableModel.addRow(new Object[]{1, 101, 1, "2024-10-15", "10:00", "New Visit", "Scheduled"});
            tableModel.addRow(new Object[]{2, 102, 2, "2024-10-15", "11:00", "Follow-up", "Confirmed"});
            tableModel.addRow(new Object[]{3, 103, 1, "2024-10-15", "14:00", "Emergency", "Scheduled"});
        }
    }
    
    private void clearForm() {
        patientIdField.setText("");
        doctorIdField.setText("");
        dateField.setText("2024-10-15");
        timeField.setText("10:00");
        typeCombo.setSelectedIndex(0);
        statusCombo.setSelectedIndex(0);
        notesArea.setText("");
    }
}

/**
 * COMPLETE Inventory Panel with Stock Management
 */
class InventoryPanelFull extends JPanel {
    private HospitalGUI parentFrame;
    private InventoryService inventoryService;
    private JTable inventoryTable;
    private DefaultTableModel tableModel;
    private JTextField medicineNameField, genericNameField, priceField, stockField, reorderField;
    private JComboBox<String> categoryCombo;
    private JTextField searchField;
    private JButton addButton, updateButton, deleteButton;
    private Integer selectedMedicineId;
    
    public InventoryPanelFull(HospitalGUI parent) {
        this.parentFrame = parent;
        this.inventoryService = new InventoryService();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setBackground(new Color(236, 240, 241));
        initializeUI();
        loadInventory();
    }
    
    private void initializeUI() {
        // Top panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(230, 126, 34));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel titleLabel = new JLabel("💊 Inventory Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        topPanel.add(titleLabel, BorderLayout.WEST);
        
        JButton backButton = new JButton("← Dashboard");
        backButton.setBackground(new Color(52, 73, 94));
        backButton.setForeground(Color.WHITE);
        backButton.setOpaque(true);
        backButton.setBorderPainted(false);
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            parentFrame.showPanel("DASHBOARD");
            e.getSource();
        });
        topPanel.add(backButton, BorderLayout.EAST);
        
        add(topPanel, BorderLayout.NORTH);
        
        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder("Medicine Information"));
        formPanel.setPreferredSize(new Dimension(350, 0));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        int row = 0;
        
        // Medicine Name
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Medicine Name:"), gbc);
        gbc.gridx = 1;
        medicineNameField = new JTextField(15);
        formPanel.add(medicineNameField, gbc);
        row++;
        
        // Generic Name
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Generic Name:"), gbc);
        gbc.gridx = 1;
        genericNameField = new JTextField(15);
        formPanel.add(genericNameField, gbc);
        row++;
        
        // Category
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1;
        categoryCombo = new JComboBox<>(new String[]{"Antibiotic", "Painkiller", "Vitamin", "Cardiac", "Diabetes", "Other"});
        formPanel.add(categoryCombo, gbc);
        row++;
        
        // Price
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Unit Price (₹):"), gbc);
        gbc.gridx = 1;
        priceField = new JTextField(15);
        formPanel.add(priceField, gbc);
        row++;
        
        // Stock
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Stock Quantity:"), gbc);
        gbc.gridx = 1;
        stockField = new JTextField(15);
        formPanel.add(stockField, gbc);
        row++;
        
        // Reorder Level
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Reorder Level:"), gbc);
        gbc.gridx = 1;
        reorderField = new JTextField(15);
        reorderField.setText("10");
        formPanel.add(reorderField, gbc);
        row++;
        
        // Buttons
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(Color.WHITE);
        
    addButton = new JButton("Add Medicine");
    addButton.setBackground(new Color(46, 204, 113));
    addButton.setForeground(Color.WHITE);
    addButton.setOpaque(true);
    addButton.setBorderPainted(false);
    addButton.setFocusPainted(false);
        addButton.addActionListener(e -> {
            addMedicine();
            e.getSource();
        });
    buttonPanel.add(addButton);

    updateButton = new JButton("Update Medicine");
    updateButton.setBackground(new Color(52, 152, 219));
    updateButton.setForeground(Color.WHITE);
    updateButton.setOpaque(true);
    updateButton.setBorderPainted(false);
    updateButton.setFocusPainted(false);
        updateButton.addActionListener(e -> {
            updateMedicine();
            e.getSource();
        });
    buttonPanel.add(updateButton);

    deleteButton = new JButton("Delete Medicine");
    deleteButton.setBackground(new Color(231, 76, 60));
    deleteButton.setForeground(Color.WHITE);
    deleteButton.setOpaque(true);
    deleteButton.setBorderPainted(false);
    deleteButton.setFocusPainted(false);
        deleteButton.addActionListener(e -> {
            deleteMedicine();
            e.getSource();
        });
    buttonPanel.add(deleteButton);
        
        JButton alertButton = new JButton("Low Stock Alert");
        alertButton.setBackground(new Color(192, 57, 43));
        alertButton.setForeground(Color.WHITE);
        alertButton.setOpaque(true);
        alertButton.setBorderPainted(false);
        alertButton.setFocusPainted(false);
        alertButton.addActionListener(e -> {
            showLowStockAlert();
            e.getSource();
        });
        buttonPanel.add(alertButton);
        
        formPanel.add(buttonPanel, gbc);
        
        add(formPanel, BorderLayout.WEST);
        
        // Table panel
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createTitledBorder("Inventory List"));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.add(new JLabel("Search:"));
        searchField = new JTextField(20);
        searchPanel.add(searchField);

        JButton searchButton = new JButton("🔍 Search");
        searchButton.setBackground(new Color(52, 152, 219));
        searchButton.setForeground(Color.WHITE);
        searchButton.setOpaque(true);
        searchButton.setBorderPainted(false);
        searchButton.setFocusPainted(false);
        searchButton.addActionListener(e -> {
            searchInventory();
            e.getSource();
        });
        searchPanel.add(searchButton);

        JButton resetButton = new JButton("Reset");
        resetButton.setBackground(new Color(149, 165, 166));
        resetButton.setForeground(Color.WHITE);
        resetButton.setOpaque(true);
        resetButton.setBorderPainted(false);
        resetButton.setFocusPainted(false);
        resetButton.addActionListener(e -> {
            searchField.setText("");
            loadInventory();
            e.getSource();
        });
        searchPanel.add(resetButton);

        tablePanel.add(searchPanel, BorderLayout.NORTH);
        
        String[] columns = {"ID", "Medicine Name", "Generic Name", "Category", "Price", "Stock", "Reorder", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        inventoryTable = new JTable(tableModel);
        inventoryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        inventoryTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    handleMedicineSelection();
                }
            }
        });
        
        // Color code low stock rows
        inventoryTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable table, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                int stock = (int) table.getValueAt(row, 5);
                int reorder = (int) table.getValueAt(row, 6);
                
                if (stock <= reorder) {
                    c.setBackground(new Color(255, 200, 200));
                } else {
                    c.setBackground(Color.WHITE);
                }
                
                if (isSelected) {
                    c.setBackground(table.getSelectionBackground());
                }
                
                return c;
            }
        });
        
        tablePanel.add(new JScrollPane(inventoryTable), BorderLayout.CENTER);
        
        JButton refreshButton = new JButton("Refresh List");
        refreshButton.setBackground(new Color(52, 152, 219));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setOpaque(true);
        refreshButton.setBorderPainted(false);
        refreshButton.setFocusPainted(false);
        refreshButton.addActionListener(e -> {
            loadInventory();
            e.getSource();
        });
        tablePanel.add(refreshButton, BorderLayout.SOUTH);
        
        add(tablePanel, BorderLayout.CENTER);

    setEditMode(false);
    }
    
    private void addMedicine() {
        try {
            // Validate input fields
            String medicineName = medicineNameField.getText().trim();
            if (medicineName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter Medicine Name!", "Missing Field", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String priceText = priceField.getText().trim();
            if (priceText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter Unit Price!", "Missing Field", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String stockText = stockField.getText().trim();
            if (stockText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter Stock Quantity!", "Missing Field", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            Medicine medicine = new Medicine();
            medicine.setMedicineName(medicineName);
            medicine.setGenericName(genericNameField.getText().trim());
            medicine.setCategory((String) categoryCombo.getSelectedItem());
            medicine.setUnitPrice(Double.parseDouble(priceText));
            medicine.setStockQuantity(Integer.parseInt(stockText));
            medicine.setReorderLevel(Integer.parseInt(reorderField.getText().trim()));
            medicine.setDosageForm("Tablet");
            medicine.setManufacturer("Generic Pharma");
            medicine.setBatchNumber("BATCH-" + System.currentTimeMillis());
            medicine.setExpiryDate(new Date(System.currentTimeMillis() + 365L * 24 * 60 * 60 * 1000));
            
            System.out.println("Adding medicine: " + medicineName);
            int id = inventoryService.addMedicine(medicine);
            System.out.println("Medicine added with ID: " + id);
            
            JOptionPane.showMessageDialog(this,
                "✓ Medicine added successfully!\n\nMedicine ID: " + id +
                "\nName: " + medicine.getMedicineName() +
                "\nStock: " + medicine.getStockQuantity(),
                "Success", JOptionPane.INFORMATION_MESSAGE);
            
            clearForm();
            loadInventory();
            highlightMedicineRow(medicine.getMedicineId());
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "Invalid number format!\n\nPrice and Stock must be numbers.\n\nPrice: decimal (e.g., 15.50)\nStock: whole number (e.g., 100)", 
                "Invalid Input", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error adding medicine:\n" + ex.getMessage() + "\n\nPlease check console for details.", 
                "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void highlightMedicineRow(Integer medicineId) {
        if (medicineId == null || tableModel == null || inventoryTable == null) {
            return;
        }
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            Object value = tableModel.getValueAt(row, 0);
            if (value instanceof Number && ((Number) value).intValue() == medicineId.intValue()) {
                final int highlightRow = row;
                SwingUtilities.invokeLater(() -> {
                    inventoryTable.setRowSelectionInterval(highlightRow, highlightRow);
                    inventoryTable.scrollRectToVisible(inventoryTable.getCellRect(highlightRow, 0, true));
                });
                break;
            }
        }
    }
    
    private void loadInventory() {
        selectedMedicineId = null;
        setEditMode(false);
        inventoryTable.clearSelection();
        try {
            List<Medicine> medicines = inventoryService.getAllMedicines();
            populateInventoryTable(medicines);
        } catch (Exception ex) {
            // Demo data
            tableModel.setRowCount(0);
            tableModel.addRow(new Object[]{1, "Paracetamol", "Acetaminophen", "Painkiller", "₹5.00", 100, 10, "✓ In Stock"});
            tableModel.addRow(new Object[]{2, "Amoxicillin", "Amoxicillin", "Antibiotic", "₹15.00", 50, 10, "✓ In Stock"});
            tableModel.addRow(new Object[]{3, "Aspirin", "Acetylsalicylic acid", "Painkiller", "₹3.00", 8, 10, "⚠️ Low Stock"});
            tableModel.addRow(new Object[]{4, "Insulin", "Insulin", "Diabetes", "₹250.00", 20, 10, "✓ In Stock"});
        }
    }

    private void populateInventoryTable(List<Medicine> medicines) {
        tableModel.setRowCount(0);
        for (Medicine med : medicines) {
            String status = med.isLowStock() ? "⚠️ Low Stock" : "✓ In Stock";
            tableModel.addRow(new Object[]{
                med.getMedicineId(),
                med.getMedicineName(),
                med.getGenericName(),
                med.getCategory(),
                String.format("₹%.2f", med.getUnitPrice()),
                med.getStockQuantity(),
                med.getReorderLevel(),
                status
            });
        }
        selectedMedicineId = null;
        setEditMode(false);
        if (inventoryTable != null) {
            inventoryTable.clearSelection();
        }
    }

    private void searchInventory() {
        String keyword = searchField != null ? searchField.getText().trim() : "";
        if (keyword.isEmpty()) {
            loadInventory();
            return;
        }
        try {
            List<Medicine> medicines = inventoryService.searchMedicines(keyword);
            populateInventoryTable(medicines);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Error searching inventory: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateMedicine() {
        if (selectedMedicineId == null) {
            JOptionPane.showMessageDialog(this,
                "⚠️ Please select a medicine to update.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Medicine medicine = inventoryService.getMedicineById(selectedMedicineId);
            medicine.setMedicineName(medicineNameField.getText().trim());
            medicine.setGenericName(genericNameField.getText().trim());
            medicine.setCategory((String) categoryCombo.getSelectedItem());
            medicine.setUnitPrice(Double.parseDouble(priceField.getText().trim()));
            medicine.setStockQuantity(Integer.parseInt(stockField.getText().trim()));
            medicine.setReorderLevel(Integer.parseInt(reorderField.getText().trim()));

            inventoryService.updateMedicine(medicine);

            JOptionPane.showMessageDialog(this,
                "✓ Medicine updated successfully!\n\nMedicine ID: " + medicine.getMedicineId(),
                "Updated",
                JOptionPane.INFORMATION_MESSAGE);

            loadInventory();
            clearForm();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Invalid number format! Please check price, stock and reorder level.",
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Error updating medicine: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleMedicineSelection() {
        int row = inventoryTable.getSelectedRow();
        if (row == -1) {
            selectedMedicineId = null;
            setEditMode(false);
            return;
        }

        selectedMedicineId = (Integer) tableModel.getValueAt(row, 0);
        try {
            Medicine medicine = inventoryService.getMedicineById(selectedMedicineId);
            medicineNameField.setText(medicine.getMedicineName());
            genericNameField.setText(medicine.getGenericName());
            ensureCategoryInCombo(medicine.getCategory());
            categoryCombo.setSelectedItem(medicine.getCategory());
            priceField.setText(String.valueOf(medicine.getUnitPrice()));
            stockField.setText(String.valueOf(medicine.getStockQuantity()));
            reorderField.setText(String.valueOf(medicine.getReorderLevel()));
            setEditMode(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Unable to load medicine details: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ensureCategoryInCombo(String category) {
        if (category == null || category.trim().isEmpty()) {
            return;
        }
        ComboBoxModel<String> model = categoryCombo.getModel();
        boolean found = false;
        for (int i = 0; i < model.getSize(); i++) {
            if (category.equalsIgnoreCase(model.getElementAt(i))) {
                found = true;
                break;
            }
        }
        if (!found) {
            categoryCombo.addItem(category);
        }
    }

    private void setEditMode(boolean editing) {
        if (updateButton != null) {
            updateButton.setEnabled(editing);
        }
        if (deleteButton != null) {
            deleteButton.setEnabled(editing);
        }
    }
    
    private void deleteMedicine() {
        int selectedRow = inventoryTable.getSelectedRow();
        if (selectedRow == -1 || selectedMedicineId == null) {
            JOptionPane.showMessageDialog(this, 
                "⚠️ Please select a medicine from the table to delete.", 
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int medicineId = selectedMedicineId;
        String medicineName = (String) tableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this medicine?\n\n" +
            "Medicine ID: " + medicineId + "\n" +
            "Name: " + medicineName + "\n\n" +
            "⚠️ This action cannot be undone!",
            "Confirm Delete", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean success = inventoryService.deleteMedicine(medicineId);
                if (success) {
                    JOptionPane.showMessageDialog(this,
                        "✓ Medicine deleted successfully!\n\nMedicine ID: " + medicineId,
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                    loadInventory();
                    clearForm();
                } else {
                    JOptionPane.showMessageDialog(this,
                        "Failed to delete medicine. Please try again.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                    "Error deleting medicine: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void showLowStockAlert() {
        try {
            List<Medicine> lowStock = inventoryService.getLowStockMedicines();
            
            if (lowStock.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "✓ All medicines are adequately stocked!", 
                    "Low Stock Alert", 
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                StringBuilder message = new StringBuilder("⚠️ LOW STOCK ALERT\n\nFollowing medicines need reordering:\n\n");
                for (Medicine med : lowStock) {
                    message.append("• ").append(med.getMedicineName())
                           .append(" - Stock: ").append(med.getStockQuantity())
                           .append(" (Reorder: ").append(med.getReorderLevel()).append(")\n");
                }
                
                JOptionPane.showMessageDialog(this, message.toString(), 
                    "Low Stock Alert", JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "⚠️ Demo Mode: Aspirin is low on stock (8 units, reorder at 10)", 
                "Low Stock Alert", 
                JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void clearForm() {
        medicineNameField.setText("");
        genericNameField.setText("");
        priceField.setText("");
        stockField.setText("");
        reorderField.setText("10");
        categoryCombo.setSelectedIndex(0);
        selectedMedicineId = null;
        inventoryTable.clearSelection();
        setEditMode(false);
    }
}
