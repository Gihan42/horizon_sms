package com.horizon.sms.model;

public class Module {
    private String moduleCode;
    private String moduleName;
    private String degreeProgram;
    private int credits;

    public Module() {}

    public Module(String moduleCode, String moduleName, String degreeProgram, int credits) {
        this.moduleCode = moduleCode;
        this.moduleName = moduleName;
        this.degreeProgram = degreeProgram;
        this.credits = credits;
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

    public String getDegreeProgram() {
        return degreeProgram;
    }

    public void setDegreeProgram(String degreeProgram) {
        this.degreeProgram = degreeProgram;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }
}
