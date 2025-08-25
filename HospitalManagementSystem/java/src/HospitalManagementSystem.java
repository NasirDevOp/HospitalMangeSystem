import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class HospitalManagementSystem {

    // Database connection setup
    private static final String DB_URL = "jdbc:sqlite:hospital.db";

    private Connection connect() {
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(DB_URL);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Database connection failed!\n" + e.getMessage());
        }
        return conn;
    }

    // Initialize database tables
    private void initializeDatabase() {
        String createUsersTable = "CREATE TABLE IF NOT EXISTS users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT NOT NULL UNIQUE, " +
                "password TEXT NOT NULL);";

        String createPatientsTable = "CREATE TABLE IF NOT EXISTS patients (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "age INTEGER, " +
                "gender TEXT, " +
                "diagnosis TEXT);";

        String createDoctorsTable = "CREATE TABLE IF NOT EXISTS doctors (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "specialization TEXT NOT NULL, " +
                "contact TEXT);";

        String createAppointmentsTable = "CREATE TABLE IF NOT EXISTS appointments (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "patient_id INTEGER NOT NULL, " +
                "doctor_id INTEGER NOT NULL, " +
                "appointment_date TEXT NOT NULL, " +
                "FOREIGN KEY(patient_id) REFERENCES patients(id), " +
                "FOREIGN KEY(doctor_id) REFERENCES doctors(id));";

        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.execute(createUsersTable);
            stmt.execute(createPatientsTable);
            stmt.execute(createDoctorsTable);
            stmt.execute(createAppointmentsTable);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Failed to initialize database!\n" + e.getMessage());
        }
    }

    public HospitalManagementSystem() {
        initializeDatabase();
        showLoginScreen();
    }

    private void showLoginScreen() {
        JFrame loginFrame = new JFrame("Login/Register");
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loginFrame.setSize(400, 300);
        loginFrame.setLayout(new GridLayout(4, 2, 10, 10));

        JLabel usernameLabel = new JLabel("Username:");
        JTextField usernameField = new JTextField();

        JLabel passwordLabel = new JLabel("Password:");
        JPasswordField passwordField = new JPasswordField();

        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register");

        loginFrame.add(usernameLabel);
        loginFrame.add(usernameField);
        loginFrame.add(passwordLabel);
        loginFrame.add(passwordField);
        loginFrame.add(new JLabel());
        loginFrame.add(loginButton);
        loginFrame.add(new JLabel());
        loginFrame.add(registerButton);

        loginFrame.setLocationRelativeTo(null);
        loginFrame.setVisible(true);

        loginButton.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(loginFrame, "Username and password cannot be empty!");
                return;
            }

            if (authenticateUser(username, password)) {
                loginFrame.dispose();
                showMainSystem();
            } else {
                JOptionPane.showMessageDialog(loginFrame, "Invalid username or password!");
            }
        });

        registerButton.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(loginFrame, "Username and password cannot be empty!");
                return;
            }

            if (registerUser(username, password)) {
                JOptionPane.showMessageDialog(loginFrame, "Registration successful! You can now log in.");
                usernameField.setText("");
                passwordField.setText("");
            } else {
                JOptionPane.showMessageDialog(loginFrame, "Registration failed! Username might already exist.");
            }
        });
    }

    private boolean authenticateUser(String username, String password) {
        String query = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Authentication failed!\n" + e.getMessage());
            return false;
        }
    }

    private boolean registerUser(String username, String password) {
        String insertQuery = "INSERT INTO users (username, password) VALUES (?, ?)";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Registration failed!\n" + e.getMessage());
            return false;
        }
    }

    private void showMainSystem() {
        JFrame frame = new JFrame("Hospital Management System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);

        // Tabs for Patients, Doctors, and Appointments
        JTabbedPane tabbedPane = new JTabbedPane();

        // Add "Patients" tab
        tabbedPane.addTab("Patients", createPatientsPanel());

        // Add "Doctors" tab
        tabbedPane.addTab("Doctors", createDoctorsPanel());

        // Add "Appointments" tab
        tabbedPane.addTab("Appointments", createAppointmentsPanel());

        frame.add(tabbedPane);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private JPanel createPatientsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Table to display patients
        DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Name", "Age", "Gender", "Diagnosis"}, 0);
        JTable table = new JTable(model);
        loadPatients(model);

        // Form to add new patients
        JPanel formPanel = new JPanel(new GridLayout(5, 2));
        JTextField nameField = new JTextField();
        JTextField ageField = new JTextField();
        JTextField genderField = new JTextField();
        JTextField diagnosisField = new JTextField();
        JButton addButton = new JButton("Add Patient");

        formPanel.add(new JLabel("Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Age:"));
        formPanel.add(ageField);
        formPanel.add(new JLabel("Gender:"));
        formPanel.add(genderField);
        formPanel.add(new JLabel("Diagnosis:"));
        formPanel.add(diagnosisField);
        formPanel.add(new JLabel());
        formPanel.add(addButton);

        addButton.addActionListener(e -> {
            String name = nameField.getText();
            String age = ageField.getText();
            String gender = genderField.getText();
            String diagnosis = diagnosisField.getText();

            if (name.isEmpty() || age.isEmpty() || gender.isEmpty() || diagnosis.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "All fields must be filled out!");
                return;
            }

            String insertQuery = "INSERT INTO patients (name, age, gender, diagnosis) VALUES (?, ?, ?, ?)";
            try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {
                pstmt.setString(1, name);
                pstmt.setInt(2, Integer.parseInt(age));
                pstmt.setString(3, gender);
                pstmt.setString(4, diagnosis);
                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(panel, "Patient added successfully!");
                model.setRowCount(0);
                loadPatients(model);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(panel, "Failed to add patient!\n" + ex.getMessage());
            }
        });

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(formPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createDoctorsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Table to display doctors
        DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Name", "Specialization", "Contact"}, 0);
        JTable table = new JTable(model);
        loadDoctors(model);

        // Form to add new doctors
        JPanel formPanel = new JPanel(new GridLayout(4, 2));
        JTextField nameField = new JTextField();
        JTextField specializationField = new JTextField();
        JTextField contactField = new JTextField();
        JButton addButton = new JButton("Add Doctor");

        formPanel.add(new JLabel("Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Specialization:"));
        formPanel.add(specializationField);
        formPanel.add(new JLabel("Contact:"));
        formPanel.add(contactField);
        formPanel.add(new JLabel());
        formPanel.add(addButton);

        addButton.addActionListener(e -> {
            String name = nameField.getText();
            String specialization = specializationField.getText();
            String contact = contactField.getText();

            if (name.isEmpty() || specialization.isEmpty() || contact.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "All fields must be filled out!");
                return;
            }

            String insertQuery = "INSERT INTO doctors (name, specialization, contact) VALUES (?, ?, ?)";
            try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {
                pstmt.setString(1, name);
                pstmt.setString(2, specialization);
                pstmt.setString(3, contact);
                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(panel, "Doctor added successfully!");
                model.setRowCount(0);
                loadDoctors(model);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(panel, "Failed to add doctor!\n" + ex.getMessage());
            }
        });

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(formPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createAppointmentsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Table to display appointments
        DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Patient ID", "Doctor ID", "Appointment Date"}, 0);
        JTable table = new JTable(model);
        loadAppointments(model);

        // Form to add new appointments
        JPanel formPanel = new JPanel(new GridLayout(4, 2));
        JTextField patientIdField = new JTextField();
        JTextField doctorIdField = new JTextField();
        JTextField dateField = new JTextField();
        JButton addButton = new JButton("Add Appointment");

        formPanel.add(new JLabel("Patient ID:"));
        formPanel.add(patientIdField);
        formPanel.add(new JLabel("Doctor ID:"));
        formPanel.add(doctorIdField);
        formPanel.add(new JLabel("Date (YYYY-MM-DD):"));
        formPanel.add(dateField);
        formPanel.add(new JLabel());
        formPanel.add(addButton);

        addButton.addActionListener(e -> {
            String patientId = patientIdField.getText();
            String doctorId = doctorIdField.getText();
            String date = dateField.getText();

            if (patientId.isEmpty() || doctorId.isEmpty() || date.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "All fields must be filled out!");
                return;
            }

            String insertQuery = "INSERT INTO appointments (patient_id, doctor_id, appointment_date) VALUES (?, ?, ?)";
            try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {
                pstmt.setInt(1, Integer.parseInt(patientId));
                pstmt.setInt(2, Integer.parseInt(doctorId));
                pstmt.setString(3, date);
                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(panel, "Appointment added successfully!");
                model.setRowCount(0);
                loadAppointments(model);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(panel, "Failed to add appointment!\n" + ex.getMessage());
            }
        });

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(formPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void loadPatients(DefaultTableModel model) {
        String query = "SELECT * FROM patients";
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                model.addRow(new Object[]{rs.getInt("id"), rs.getString("name"), rs.getInt("age"), rs.getString("gender"), rs.getString("diagnosis")});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Failed to load patients!\n" + e.getMessage());
        }
    }

    private void loadDoctors(DefaultTableModel model) {
        String query = "SELECT * FROM doctors";
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                model.addRow(new Object[]{rs.getInt("id"), rs.getString("name"), rs.getString("specialization"), rs.getString("contact")});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Failed to load doctors!\n" + e.getMessage());
        }
    }

    private void loadAppointments(DefaultTableModel model) {
        String query = "SELECT * FROM appointments";
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                model.addRow(new Object[]{rs.getInt("id"), rs.getInt("patient_id"), rs.getInt("doctor_id"), rs.getString("appointment_date")});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Failed to load appointments!\n" + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(HospitalManagementSystem::new);
    }
}

