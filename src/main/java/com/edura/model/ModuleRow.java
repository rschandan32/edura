package com.edura.model;

public class ModuleRow {
    private int moduleNumber;
    private String moduleName;

    public ModuleRow(int moduleNumber, String moduleName) {
        this.moduleNumber = moduleNumber;
        this.moduleName = moduleName;
    }
    public int getModuleNumber() { return moduleNumber; }
    public String getModuleName() { return moduleName; }
}
