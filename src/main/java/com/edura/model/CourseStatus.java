package com.edura.model;

public class CourseStatus {

	private String courseId;
	private String title;
	private String totalModule;
	private String mileStoneCompleted;
	private String startDate;
	
	
	
	public CourseStatus() {
		super();
	}
	
	public String getCourseId() {
		return courseId;
	}
	public void setCourseId(String courseId) {
		this.courseId = courseId;
	}
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public String getTotalModule() {
		return totalModule;
	}
	public void setTotalModule(String totalModule) {
		this.totalModule = totalModule;
	}
	public String getMileStoneCompleted() {
		return mileStoneCompleted;
	}
	public void setMileStoneCompleted(String mileStoneCompleted) {
		this.mileStoneCompleted = mileStoneCompleted;
	}
	public String getStartDate() {
		return startDate;
	}
	public void setStartDate(String startDate) {
		this.startDate = startDate;
	}
	
	
	
	
}
