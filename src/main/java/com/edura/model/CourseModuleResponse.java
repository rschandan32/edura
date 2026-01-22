package com.edura.model;

import java.util.List;

public class CourseModuleResponse {

	private String title;
    private String duration;
    private String moduleCompleted;
    private String courseStartDate;
    private List<CourseModule> modules;
	public CourseModuleResponse() {
		super();
	}
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public String getDuration() {
		return duration;
	}
	public void setDuration(String duration) {
		this.duration = duration;
	}
	public List<CourseModule> getModules() {
		return modules;
	}
	public void setModules(List<CourseModule> modules) {
		this.modules = modules;
	}
	public String getModuleCompleted() {
		return moduleCompleted;
	}
	public void setModuleCompleted(String moduleCompleted) {
		this.moduleCompleted = moduleCompleted;
	}
	public String getCourseStartDate() {
		return courseStartDate;
	}
	public void setCourseStartDate(String courseStartDate) {
		this.courseStartDate = courseStartDate;
	}

    
    
}
