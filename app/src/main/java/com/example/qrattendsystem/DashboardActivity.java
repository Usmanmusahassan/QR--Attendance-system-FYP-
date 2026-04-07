package com.example.qrattendsystem;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class DashboardActivity extends AppCompatActivity {

    private Button btnRegisterStudent, btnGenerateQR, btnScanAttendance, btnViewRecords;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Link XML IDs
        btnRegisterStudent = findViewById(R.id.btnRegisterStudent);
        btnGenerateQR = findViewById(R.id.btnGenerateQR);
        btnScanAttendance = findViewById(R.id.btnScanAttendance);
        btnViewRecords = findViewById(R.id.btnViewRecords);

        // Button click listeners
        btnRegisterStudent.setOnClickListener(view -> startActivity(new Intent(DashboardActivity.this, RegisterStudentActivity.class)));

        btnGenerateQR.setOnClickListener(view -> startActivity(new Intent(DashboardActivity.this, GenerateQRActivity.class)));

        btnScanAttendance.setOnClickListener(view -> startActivity(new Intent(DashboardActivity.this, ScanQRActivity.class)));

        btnViewRecords.setOnClickListener(view -> startActivity(new Intent(DashboardActivity.this, AttendanceRecordsActivity.class)));
    }
}
