package com.example.qrattendsystem;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import com.journeyapps.barcodescanner.BarcodeEncoder;

import java.io.File;
import java.io.FileOutputStream;

public class GenerateQRActivity extends AppCompatActivity {

    private EditText edtName, edtRegNo;
    private Button btnGenerateQR, btnShareQR;
    private ImageView imgQR;
    private DatabaseHelper databaseHelper;
    private Bitmap qrBitmap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_generate_qractivity);

        edtName = findViewById(R.id.edtName);
        edtRegNo = findViewById(R.id.edtRegNo);
        btnGenerateQR = findViewById(R.id.btnGenerateQR);
        btnShareQR = findViewById(R.id.btnShareQR);
        imgQR = findViewById(R.id.imgQR);

        databaseHelper = new DatabaseHelper(this);

        btnGenerateQR.setOnClickListener(v -> generateQR());
        btnShareQR.setOnClickListener(v -> shareQR());
    }

    private void generateQR() {
        String name = edtName.getText().toString().trim();
        String regNo = edtRegNo.getText().toString().trim().toUpperCase();

        if (name.isEmpty() || regNo.isEmpty()) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!regNo.matches("^UG20[A-Z]{3}\\d{4}$")) {
            Toast.makeText(this, "Invalid Reg No (Example: UG20ICT1041)", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!databaseHelper.studentExists(regNo)) {
            Toast.makeText(this, "This student is not registered. Cannot generate QR.", Toast.LENGTH_SHORT).show();
            return;
        }

        String qrData = name + "|" + regNo;

        try {
            MultiFormatWriter writer = new MultiFormatWriter();
            BitMatrix matrix = writer.encode(qrData, BarcodeFormat.QR_CODE, 400, 400);

            BarcodeEncoder encoder = new BarcodeEncoder();
            qrBitmap = encoder.createBitmap(matrix);
            imgQR.setImageBitmap(qrBitmap);

            Toast.makeText(this, "QR Generated Successfully", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this, "QR Generation Failed", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private void shareQR() {
        if (qrBitmap == null) {
            Toast.makeText(this, "Generate QR first", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // Save QR in cache
            File cachePath = new File(getCacheDir(), "images");
            if (!cachePath.exists()) cachePath.mkdirs();

            File qrFile = new File(cachePath, "qr.png");
            if (qrFile.exists()) qrFile.delete(); // remove old

            FileOutputStream stream = new FileOutputStream(qrFile);
            qrBitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
            stream.flush();
            stream.close();

            // Get URI using FileProvider
            Uri qrUri = FileProvider.getUriForFile(this,
                    getPackageName() + ".fileprovider", qrFile);

            // Create share intent
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("image/png");
            shareIntent.putExtra(Intent.EXTRA_STREAM, qrUri);
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            // Grant temporary read permission to all apps
            shareIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(Intent.createChooser(shareIntent, "Share QR via"));

        } catch (Exception e) {
            Toast.makeText(this, "Sharing failed", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }
}
