package com.example.qrattendsystem;

import android.app.DatePickerDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AttendanceRecordsActivity extends AppCompatActivity {

    private RecyclerView recyclerAttendance;
    private DatabaseHelper databaseHelper;
    private AttendanceAdapter adapter;
    private List<AttendanceModel> attendanceList;

    private Button btnExportCSV, btnPickDate;
    private TextView txtSelectedDate;

    private String selectedDate; // yyyy-MM-dd

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance_records);

        // Bind views
        recyclerAttendance = findViewById(R.id.recyclerAttendance);
        btnExportCSV = findViewById(R.id.btnExportPDF);
        btnPickDate = findViewById(R.id.btnPickDate);
        txtSelectedDate = findViewById(R.id.txtSelectedDate);

        recyclerAttendance.setLayoutManager(new LinearLayoutManager(this));

        databaseHelper = new DatabaseHelper(this);
        attendanceList = new ArrayList<>();

        // Default = today
        selectedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .format(new Date());

        txtSelectedDate.setText("Date: " + selectedDate);

        loadAttendanceByDate(selectedDate);

        adapter = new AttendanceAdapter(attendanceList);
        recyclerAttendance.setAdapter(adapter);

        btnPickDate.setOnClickListener(v -> showDatePicker());
        btnExportCSV.setOnClickListener(v -> exportToCSV());
    }

    // ================= LOAD ATTENDANCE BY DATE =================
    private void loadAttendanceByDate(String date) {
        attendanceList.clear();

        Cursor cursor = databaseHelper.getTodayAttendance(date);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ATT_NAME));
                String regNo = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ATT_REGNO));
                String attDate = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ATT_DATE));
                String time = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ATT_TIME));
                String photo = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ATT_PHOTO));

                attendanceList.add(
                        new AttendanceModel(name, regNo, time, attDate, photo)
                );

            } while (cursor.moveToNext());

            cursor.close();
        }

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    // ================= DATE PICKER =================
    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {

                    Calendar picked = Calendar.getInstance();
                    picked.set(year, month, dayOfMonth);

                    selectedDate = new SimpleDateFormat(
                            "yyyy-MM-dd", Locale.getDefault()
                    ).format(picked.getTime());

                    txtSelectedDate.setText("Date: " + selectedDate);
                    loadAttendanceByDate(selectedDate);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );

        dialog.show();
    }

    // ================= EXPORT CSV =================
    private void exportToCSV() {

        if (attendanceList.isEmpty()) {
            Toast.makeText(this, "No attendance to export", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            File downloadDir = new File(
                    android.os.Environment.getExternalStoragePublicDirectory(
                            android.os.Environment.DIRECTORY_DOWNLOADS),
                    "Attendance"
            );

            if (!downloadDir.exists()) {
                downloadDir.mkdirs();
            }

            String fileName = "Attendance_" + selectedDate + ".csv";
            File file = new File(downloadDir, fileName);

            FileWriter writer = new FileWriter(file);

            writer.append("Name,Reg No,Date,Time\n");

            for (AttendanceModel a : attendanceList) {
                writer.append(a.getName()).append(",")
                        .append(a.getRegNo()).append(",")
                        .append(a.getDate()).append(",")
                        .append(a.getTime()).append("\n");
            }

            writer.flush();
            writer.close();

            Toast.makeText(
                    this,
                    "CSV saved in Downloads/Attendance",
                    Toast.LENGTH_LONG
            ).show();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Export failed", Toast.LENGTH_SHORT).show();
        }
    }
}
