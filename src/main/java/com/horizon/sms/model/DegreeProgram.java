package com.horizon.sms.model;

public class DegreeProgram {
    private String programCode;
    private String programName;
    private int durationYears;
    private String faculty;

    public DegreeProgram() {}

    public DegreeProgram(String programCode, String programName, int durationYears, String faculty) {
        this.programCode = programCode;
        this.programName = programName;
        this.durationYears = durationYears;
        this.faculty = faculty;
    }

    public String getProgramCode() {
        return programCode;
    }

    public void setProgramCode(String programCode) {
        this.programCode = programCode;
    }

    public String getProgramName() {
        return programName;
    }

    public void setProgramName(String programName) {
        this.programName = programName;
    }

    public int getDurationYears() {
        return durationYears;
    }

    public void setDurationYears(int durationYears) {
        this.durationYears = durationYears;
    }

    public String getFaculty() {
        return faculty;
    }

    public void setFaculty(String faculty) {
        this.faculty = faculty;
    }
}
