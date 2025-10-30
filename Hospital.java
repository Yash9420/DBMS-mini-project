import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.sql.*;
import java.util.Vector;

public class Hospital extends JFrame {

    Connection con;
    PreparedStatement pst;
    ResultSet rs;

    JTextField txtId, txtName, txtAge, txtDob, txtContact, txtDisease;
    JButton btnAdd, btnUpdate, btnDelete, btnClear;
    JTable table;
    DefaultTableModel model;

    Hospital() {
        setTitle("Hospital Management System");
        setSize(850, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);
        setLocationRelativeTo(null);

        JLabel lblTitle = new JLabel("Hospital Management System");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setBounds(250, 10, 400, 30);
        add(lblTitle);

        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(null);
        inputPanel.setBorder(BorderFactory.createTitledBorder("Patient Information"));
        inputPanel.setBounds(20, 50, 300, 390);
        add(inputPanel);

        JLabel lblId = new JLabel("Patient ID:");
        lblId.setBounds(20, 30, 100, 30);
        inputPanel.add(lblId);
        txtId = new JTextField();
        txtId.setBounds(120, 30, 150, 25);
        txtId.setEditable(false);
        txtId.setBackground(new Color(230, 230, 230));
        inputPanel.add(txtId);

        JLabel lblName = new JLabel("Name:");
        lblName.setBounds(20, 70, 100, 30);
        inputPanel.add(lblName);
        txtName = new JTextField();
        txtName.setBounds(120, 70, 150, 25);
        inputPanel.add(txtName);

        JLabel lblAge = new JLabel("Age:");
        lblAge.setBounds(20, 110, 100, 30);
        inputPanel.add(lblAge);
        txtAge = new JTextField();
        txtAge.setBounds(120, 110, 150, 25);
        inputPanel.add(txtAge);

        JLabel lblDob = new JLabel("DOB (Y-M-D):");
        lblDob.setBounds(20, 150, 100, 30);
        inputPanel.add(lblDob);
        txtDob = new JTextField();
        txtDob.setBounds(120, 150, 150, 25);
        inputPanel.add(txtDob);

        JLabel lblContact = new JLabel("Contact:");
        lblContact.setBounds(20, 190, 100, 30);
        inputPanel.add(lblContact);
        txtContact = new JTextField();
        txtContact.setBounds(120, 190, 150, 25);
        inputPanel.add(txtContact);

        JLabel lblDisease = new JLabel("Disease:");
        lblDisease.setBounds(20, 230, 100, 30);
        inputPanel.add(lblDisease);
        txtDisease = new JTextField();
        txtDisease.setBounds(120, 230, 150, 25);
        inputPanel.add(txtDisease);

        btnAdd = new JButton("Add");
        btnAdd.setBounds(20, 280, 120, 30);
        inputPanel.add(btnAdd);
        btnUpdate = new JButton("Update");
        btnUpdate.setBounds(150, 280, 120, 30);
        inputPanel.add(btnUpdate);
        btnDelete = new JButton("Delete");
        btnDelete.setBounds(20, 320, 120, 30);
        inputPanel.add(btnDelete);
        btnClear = new JButton("Clear");
        btnClear.setBounds(150, 320, 120, 30);
        inputPanel.add(btnClear);

        String[] columnNames = {"ID", "Name", "Age", "DOB", "Contact", "Disease"};
        model = new DefaultTableModel(columnNames, 0);
        table = new JTable(model);
        table.setFillsViewportHeight(true);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(340, 50, 480, 390);
        add(scrollPane);

        connect();
        viewPatients();

        btnAdd.addActionListener(e -> addPatient());
        btnDelete.addActionListener(e -> deletePatient());
        btnUpdate.addActionListener(e -> updatePatient());
        btnClear.addActionListener(e -> clearFields());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int selectedRow = table.getSelectedRow();
                txtId.setText(model.getValueAt(selectedRow, 0).toString());
                txtName.setText(model.getValueAt(selectedRow, 1).toString());
                txtAge.setText(model.getValueAt(selectedRow, 2).toString());
                txtDob.setText(model.getValueAt(selectedRow, 3).toString());
                txtContact.setText(model.getValueAt(selectedRow, 4).toString());
                txtDisease.setText(model.getValueAt(selectedRow, 5).toString());
            }
        });

        setVisible(true);
    }

    void connect() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection("jdbc:mysql://localhost/hospital_db", "root", "root");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Database Connection Failed: " + e.getMessage());
        }
    }

    void addPatient() {
        try {
            if(txtName.getText().isEmpty() || txtAge.getText().isEmpty() || txtDob.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name, Age, and DOB are required!");
                return;
            }
            int age = Integer.parseInt(txtAge.getText());
            Date dob = Date.valueOf(txtDob.getText());

            pst = con.prepareStatement("INSERT INTO patient(patient_name, age, dob, contact_number, disease) VALUES (?,?,?,?,?)");
            pst.setString(1, txtName.getText());
            pst.setInt(2, age);
            pst.setDate(3, dob);
            pst.setString(4, txtContact.getText());
            pst.setString(5, txtDisease.getText());
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Patient Added Successfully!");
            clearFields();
            viewPatients();
        } catch(NumberFormatException e){
            JOptionPane.showMessageDialog(this, "Age must be a number!");
        } catch(IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Invalid Date Format. Please use YYYY-MM-DD.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    void viewPatients() {
        try {
            pst = con.prepareStatement("SELECT * FROM patient");
            rs = pst.executeQuery();
            model.setRowCount(0);
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("patient_id"));
                row.add(rs.getString("patient_name"));
                row.add(rs.getInt("age"));
                row.add(rs.getDate("dob"));
                row.add(rs.getString("contact_number"));
                row.add(rs.getString("disease"));
                model.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    void deletePatient() {
        if(txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a patient from the table to delete!");
            return;
        }
        try {
            int id = Integer.parseInt(txtId.getText());
            pst = con.prepareStatement("DELETE FROM patient WHERE patient_id=?");
            pst.setInt(1, id);
            int rows = pst.executeUpdate();
            if(rows > 0){
                JOptionPane.showMessageDialog(this, "Patient Deleted Successfully!");
                clearFields();
                viewPatients();
            } else {
                JOptionPane.showMessageDialog(this, "Patient not found. Please refresh.");
            }
        } catch(Exception e){
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    void updatePatient() {
        if(txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a patient from the table to update!");
            return;
        }
        try {
            int id = Integer.parseInt(txtId.getText());
            int age = Integer.parseInt(txtAge.getText());
            Date dob = Date.valueOf(txtDob.getText());

            pst = con.prepareStatement("UPDATE patient SET patient_name=?, age=?, dob=?, contact_number=?, disease=? WHERE patient_id=?");
            pst.setString(1, txtName.getText());
            pst.setInt(2, age);
            pst.setDate(3, dob);
            pst.setString(4, txtContact.getText());
            pst.setString(5, txtDisease.getText());
            pst.setInt(6, id);
            int rows = pst.executeUpdate();
            if(rows > 0){
                JOptionPane.showMessageDialog(this, "Patient Updated Successfully!");
                clearFields();
                viewPatients();
            } else {
                JOptionPane.showMessageDialog(this, "Patient not found. Please refresh.");
            }
        } catch(NumberFormatException e){
            JOptionPane.showMessageDialog(this, "ID and Age must be numbers!");
        } catch(IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Invalid Date Format. Please use YYYY-MM-DD.");
        } catch(Exception e){
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    void clearFields() {
        txtId.setText("");
        txtName.setText("");
        txtAge.setText("");
        txtDob.setText("");
        txtContact.setText("");
        txtDisease.setText("");
        table.clearSelection();
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        new Hospital();
    }
}
