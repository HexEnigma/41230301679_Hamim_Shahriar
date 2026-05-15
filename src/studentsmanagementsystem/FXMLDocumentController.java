package studentsmanagementsystem;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.event.ActionEvent;
import javafx.scene.input.MouseEvent;

/**
 * Enhanced Controller for Students Management System
 * Includes input validation, false-positive console fixes, and field clear-down.
 */
public class FXMLDocumentController implements Initializable {

    @FXML
    private TableColumn<Students, Integer> colID;
    @FXML
    private TableColumn<Students, String> colName;
    @FXML
    private TableColumn<Students, String> colDept;
    @FXML
    private TableColumn<Students, Integer> colAge;
    @FXML
    private TableColumn<Students, String> colEmail;
    @FXML
    private TextField tfID;
    @FXML
    private TextField tfName;
    @FXML
    private TextField tfDept;
    @FXML
    private TextField tfAge;
    @FXML
    private TextField tfEmail;
    @FXML
    private Button btnInsert;
    @FXML
    private Button btnUpdate;
    @FXML
    private Button btnDelete;
    @FXML
    private TableView<Students> tvStudents;

    private boolean isFirstConnect = true;

    @FXML
    private void handleButtonAction(ActionEvent event) {
        if (event.getSource() == btnInsert) {
            insert();
        } else if (event.getSource() == btnUpdate) {
            update();
        } else if (event.getSource() == btnDelete) {
            delete();
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        showStudents();
    }

    public Connection getConnection() {
        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/university", "root", "");
            if (isFirstConnect) {
                System.out.println("DB Connected");
                isFirstConnect = false;
            }
            return conn;
        } catch (Exception e) {
            System.out.println("DB not Connected");
            System.err.println("Error: " + e.getMessage());
            return null;
        }
    }

    public ObservableList<Students> getStudentList() {
        ObservableList<Students> studentList = FXCollections.observableArrayList();
        String query = "SELECT * FROM students";

        try (Connection conn = getConnection();
             Statement st = (conn != null) ? conn.createStatement() : null;
             ResultSet rs = (st != null) ? st.executeQuery(query) : null) {

            if (rs != null) {
                while (rs.next()) {
                    Students student = new Students(
                        rs.getInt("id"), 
                        rs.getString("name"), 
                        rs.getString("dept"), 
                        rs.getInt("age"), 
                        rs.getString("email")
                    );
                    studentList.add(student);
                }
            }
        } catch (Exception e) {
            System.err.println("Error fetching student list: " + e.getMessage());
        }
        return studentList;
    }

    public void showStudents() {
        ObservableList<Students> list = getStudentList();
        colID.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colDept.setCellValueFactory(new PropertyValueFactory<>("dept"));
        colAge.setCellValueFactory(new PropertyValueFactory<>("age"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        tvStudents.setItems(list);
    }

    // Changing the return type to boolean allows us to verify if SQL genuinely succeeded
    public boolean executeQuery(String query) {
        try (Connection conn = getConnection();
             Statement st = (conn != null) ? conn.createStatement() : null) {
            
            if (st != null) {
                st.executeUpdate(query);
                return true;
            }
        } catch (Exception e) {
            System.err.println("Error executing query: " + e.getMessage());
        }
        return false;
    }

    /**
     * Core validation logic to handle incorrect data and empty values before hitting SQL
     */
    private boolean validateInputs() {
        // Prevent empty strings causing SQL syntax crashes
        if (tfID.getText().trim().isEmpty() || tfName.getText().trim().isEmpty() || 
            tfDept.getText().trim().isEmpty() || tfAge.getText().trim().isEmpty() || 
            tfEmail.getText().trim().isEmpty()) {
            System.out.println("Validation Error: All text fields must be filled.");
            return false;
        }

        // Prevent negative digits or non-numeric inputs
        try {
            int id = Integer.parseInt(tfID.getText().trim());
            int age = Integer.parseInt(tfAge.getText().trim());
            if (id <= 0 || age <= 0) {
                System.out.println("Validation Error: ID and Age must be positive numbers.");
                return false;
            }
        } catch (NumberFormatException e) {
            System.out.println("Validation Error: ID and Age must be valid whole numbers.");
            return false;
        }

        // Standard Email Structure Validation Check
        String email = tfEmail.getText().trim();
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            System.out.println("Validation Error: Invalid email address format.");
            return false;
        }

        return true;
    }

    private void clearFields() {
        tfID.clear();
        tfName.clear();
        tfDept.clear();
        tfAge.clear();
        tfEmail.clear();
    }

    public void insert() {
        if (!validateInputs()) return;

        String query = "INSERT INTO students VALUES(" + tfID.getText().trim() + ",'" + tfName.getText().trim() + "','" + tfDept.getText().trim() + "'," + tfAge.getText().trim() + ",'" + tfEmail.getText().trim() + "')";
        if (executeQuery(query)) {
            System.out.println("Data inserted successfully.");
            clearFields();
            showStudents();
        }
    }

    public void update() {
        if (!validateInputs()) return;

        String query = "UPDATE students SET name = '" + tfName.getText().trim() + "', dept='" + tfDept.getText().trim() + "', age = " + tfAge.getText().trim() + ", email = '" + tfEmail.getText().trim() + "' WHERE id = " + tfID.getText().trim();
        if (executeQuery(query)) {
            System.out.println("Data updated successfully.");
            clearFields();
            showStudents();
        }
    }

    public void delete() {
        if (tfID.getText().trim().isEmpty()) {
            System.out.println("Validation Error: ID field is required to execute delete.");
            return;
        }
        
        String query = "DELETE FROM students WHERE id = " + tfID.getText().trim();
        if (executeQuery(query)) {
            System.out.println("Data deleted.");
            clearFields();
            showStudents();
        }
    }

    @FXML
    private void onMouseClick(MouseEvent event) {
        Students students = tvStudents.getSelectionModel().getSelectedItem();
        if (students == null) {
            return;
        }
        tfID.setText(String.valueOf(students.getId()));
        tfName.setText(students.getName());
        tfDept.setText(students.getDept());
        tfAge.setText(String.valueOf(students.getAge()));
        tfEmail.setText(students.getEmail());
    }
}