package com.example.qrattendsystem;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterStudentActivity extends AppCompatActivity {

    private EditText edtStudentId, edtStudentName, edtDepartment;
    private Button btnRegister;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_student);

        // Link XML IDs
        edtStudentId = findViewById(R.id.edtStudentId);
        edtStudentName = findViewById(R.id.edtStudentName);
        edtDepartment = findViewById(R.id.edtDepartment);
        btnRegister = findViewById(R.id.btnRegisterStudent);

        db = new DatabaseHelper(this);

        btnRegister.setOnClickListener(view -> {
            String studentId = edtStudentId.getText().toString().trim().toUpperCase();
            String studentName = edtStudentName.getText().toString().trim();
            String department = edtDepartment.getText().toString().trim().toUpperCase();

            // Validate student ID format: UG20XXXYYYY
            if (!studentId.matches("UG\\d{2}[A-Z]{3}\\d{3,4}")) {
                Toast.makeText(this, "Invalid ID format. Example: UG20ICT1041", Toast.LENGTH_SHORT).show();
                return;
            }

            if (studentName.isEmpty() || department.isEmpty()) {
                Toast.makeText(this, "Please enter name and department", Toast.LENGTH_SHORT).show();
                return;
            }

            // Save student in database
            if (db.studentExists(studentId)) {
                Toast.makeText(this, "Student already exists", Toast.LENGTH_SHORT).show();
            } else {
                boolean added = db.addStudent(studentId, studentName, department);
                if (added) {
                    Toast.makeText(this, "Student registered successfully", Toast.LENGTH_SHORT).show();
                    edtStudentId.setText("");
                    edtStudentName.setText("");
                    edtDepartment.setText("");
                } else {
                    Toast.makeText(this, "Failed to register student", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
