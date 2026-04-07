package com.example.qrattendsystem;

public class AttendanceModel {

    private String name;
    private String regNo;
    private String time;
    private String date;
    private String photoPath;

    public AttendanceModel(String name, String regNo, String time, String date, String photoPath) {
        this.name = name;
        this.regNo = regNo;
        this.time = time;
        this.date = date;
        this.photoPath = photoPath;
    }

    public String getName() {
        return name;
    }

    public String getRegNo() {
        return regNo;
    }

    public String getTime() {
        return time;
    }

    public String getDate() {
        return date;
    }

    public String getPhotoPath() {
        return photoPath;
    }
}
