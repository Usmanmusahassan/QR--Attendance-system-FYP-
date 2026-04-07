package com.example.qrattendsystem;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ScanQRActivity extends AppCompatActivity {

    private TextView txtName, txtRegNo;
    private ImageView imgStudent;
    private Button btnScanQR, btnCapturePhoto;

    private static final int CAMERA_REQUEST = 101;

    private String scannedName = "";
    private String scannedRegNo = "";

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan_qractivity);

        // Bind views
        txtName = findViewById(R.id.txtName);
        txtRegNo = findViewById(R.id.txtRegNo);
        imgStudent = findViewById(R.id.imgStudent);
        btnScanQR = findViewById(R.id.btnScanQR);
        btnCapturePhoto = findViewById(R.id.btnCapturePhoto);

        databaseHelper = new DatabaseHelper(this);

        btnScanQR.setOnClickListener(v -> startQRScanner());

        btnCapturePhoto.setOnClickListener(v -> {
            if (scannedRegNo.isEmpty()) {
                Toast.makeText(this, "Scan QR first", Toast.LENGTH_SHORT).show();
            } else {
                openCamera();
            }
        });
    }

    private void startQRScanner() {
        IntentIntegrator integrator = new IntentIntegrator(this);
        integrator.setPrompt("Scan Student QR Code");
        integrator.setBeepEnabled(true);
        integrator.setOrientationLocked(true);
        integrator.initiateScan();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // QR Result
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null && result.getContents() != null) {

            String qrData = result.getContents();

            // Expected format: Name|RegNo
            String[] parts = qrData.split("\\|");
            if (parts.length == 2) {
                scannedName = parts[0];
                scannedRegNo = parts[1];

                txtName.setText("Name: " + scannedName);
                txtRegNo.setText("Reg No: " + scannedRegNo);
            } else {
                Toast.makeText(this, "Invalid QR Code", Toast.LENGTH_SHORT).show();
            }
            return;
        }

        // Camera Result
        if (requestCode == CAMERA_REQUEST && resultCode == RESULT_OK && data != null) {
            Bitmap photo = (Bitmap) data.getExtras().get("data");
            imgStudent.setImageBitmap(photo);

            // Save photo to internal storage
            String photoPath = savePhoto(photo, scannedRegNo);

            // Get current date and time
            String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            String time = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());

            // Insert into database
            boolean inserted = databaseHelper.insertAttendance(scannedName, scannedRegNo, date, time, photoPath);

            if (inserted) {
                Toast.makeText(this, "Attendance Saved", Toast.LENGTH_SHORT).show();
                // Clear scanned info for next student
                scannedName = "";
                scannedRegNo = "";
                txtName.setText("Name: ");
                txtRegNo.setText("Reg No: ");
                imgStudent.setImageResource(R.drawable.ic_launcher_background); // optional placeholder
            } else {
                Toast.makeText(this, "Failed to save attendance", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void openCamera() {
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(cameraIntent, CAMERA_REQUEST);
    }

    private String savePhoto(Bitmap bitmap, String regNo) {
        try {
            File file = new File(getFilesDir(), regNo + "_" + System.currentTimeMillis() + ".png");
            FileOutputStream fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.close();
            return file.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }
}
