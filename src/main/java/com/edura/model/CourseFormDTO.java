package com.edura.model;

public class CourseFormDTO {

	private String programType;
    private String title;
    private Double price;
    private String instructor;
    private String duration;
    private String batch_size;
    private String image_path;
    private String course_startdate;
    private String modulesJson;
    private String courseId;
    
	public CourseFormDTO() {
		super();
	}
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public Double getPrice() {
		return price;
	}
	public void setPrice(Double price) {
		this.price = price;
	}
	public String getInstructor() {
		return instructor;
	}
	public void setInstructor(String instructor) {
		this.instructor = instructor;
	}
	public String getDuration() {
		return duration;
	}
	public void setDuration(String duration) {
		this.duration = duration;
	}
	public String getBatch_size() {
		return batch_size;
	}
	public void setBatch_size(String batch_size) {
		this.batch_size = batch_size;
	}
	public String getImage_path() {
		return image_path;
	}
	public void setImage_path(String image_path) {
		this.image_path = image_path;
	}
	public String getModulesJson() {
		return modulesJson;
	}
	public void setModulesJson(String modulesJson) {
		this.modulesJson = modulesJson;
	}
	public String getProgramType() {
		return programType;
	}
	public void setProgramType(String programType) {
		this.programType = programType;
	}
	public String getCourse_startdate() {
		return course_startdate;
	}
	public void setCourse_startdate(String course_startdate) {
		this.course_startdate = course_startdate;
	}
	public String getCourseId() {
		return courseId;
	}
	public void setCourseId(String courseId) {
		this.courseId = courseId;
	}
    
    
}
