package com.horizon.sms.model;

import java.sql.Date;

public class Student {
    private String studentId;
    private String fullName;
    private String nic;
    private String faculty;
    private String courseProgram;
    private String yearOfStudy;
    private String contactInfo;
    private Date dateOfAdmission;

    public Student() {}

    public Student(String studentId, String fullName, String nic, String faculty, String courseProgram, 
                   String yearOfStudy, String contactInfo, Date dateOfAdmission) {
        this.studentId = studentId;
        this.fullName = fullName;
        this.nic = nic;
        this.faculty = faculty;
        this.courseProgram = courseProgram;
        this.yearOfStudy = yearOfStudy;
        this.contactInfo = contactInfo;
        this.dateOfAdmission = dateOfAdmission;
    }

    // Getters and Setters
    public String getNic() {
        return nic;
    }

    public void setNic(String nic) {
        this.nic = nic;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getFaculty() {
        return faculty;
    }

    public void setFaculty(String faculty) {
        this.faculty = faculty;
    }

    public String getCourseProgram() {
        return courseProgram;
    }

    public void setCourseProgram(String courseProgram) {
        this.courseProgram = courseProgram;
    }

    public String getYearOfStudy() {
        return yearOfStudy;
    }

    public void setYearOfStudy(String yearOfStudy) {
        this.yearOfStudy = yearOfStudy;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }

    public Date getDateOfAdmission() {
        return dateOfAdmission;
    }

    public void setDateOfAdmission(Date dateOfAdmission) {
        this.dateOfAdmission = dateOfAdmission;
    }
}
