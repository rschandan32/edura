package com.edura.model;

import java.util.List;

public class CourseModule {

    private String moduleName;
    private List<SubModule> subModules;
    private String duration;
    
	public CourseModule() {
		super();
	}
	public String getModuleName() {
		return moduleName;
	}
	public void setModuleName(String moduleName) {
		this.moduleName = moduleName;
	}
	public List<SubModule> getSubModules() {
		return subModules;
	}
	public void setSubModules(List<SubModule> subModules) {
		this.subModules = subModules;
	}
	public String getDuration() {
		return duration;
	}
	public void setDuration(String duration) {
		this.duration = duration;
	}
    
    
}
