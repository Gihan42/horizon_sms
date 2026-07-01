package com.horizon.sms.model;

public class Mark {
    private int id;
    private String studentId;
    private String studentName;      // Join helper
    private String degreeProgram;    // Join helper
    private String moduleCode;
    private String moduleName;       // Join helper
    private int credits;             // Join helper
    private int marksObtained;
    private String grade;
    private double attendancePercentage;

    public Mark() {}

    public Mark(int id, String studentId, String moduleCode, int marksObtained, String grade, double attendancePercentage) {
        this.id = id;
        this.studentId = studentId;
        this.moduleCode = moduleCode;
        this.marksObtained = marksObtained;
        this.grade = grade;
        this.attendancePercentage = attendancePercentage;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getDegreeProgram() {
        return degreeProgram;
    }

    public void setDegreeProgram(String degreeProgram) {
        this.degreeProgram = degreeProgram;
    }

    public String getModuleCode() {
        return moduleCode;
    }

    public void setModuleCode(String moduleCode) {
        this.moduleCode = moduleCode;
    }

    public String getModuleName() {
        return moduleName;
    }

    public void setModuleName(String moduleName) {
        this.moduleName = moduleName;
    }

    public int getMarksObtained() {
        return marksObtained;
    }

    public void setMarksObtained(int marksObtained) {
        this.marksObtained = marksObtained;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public double getAttendancePercentage() {
        return attendancePercentage;
    }

    public void setAttendancePercentage(double attendancePercentage) {
        this.attendancePercentage = attendancePercentage;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }
}
