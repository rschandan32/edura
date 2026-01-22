package com.edura.model;

import java.util.List;

public class CourseReadMoreDto {

	   private String courseId;     // for safety on UI
	    private String title;
	    private String duration;
	    private String imagePath;
	    private Integer price;
	    private List<CourseModule> modules;
	    
	    
	    
		public CourseReadMoreDto() {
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
		public String getDuration() {
			return duration;
		}
		public void setDuration(String duration) {
			this.duration = duration;
		}
		public String getImagePath() {
			return imagePath;
		}
		public void setImagePath(String imagePath) {
			this.imagePath = imagePath;
		}
		public Integer getPrice() {
			return price;
		}
		public void setPrice(Integer price) {
			this.price = price;
		}
		public List<CourseModule> getModules() {
			return modules;
		}
		public void setModules(List<CourseModule> modules) {
			this.modules = modules;
		}
	
	    
	    
	    
}
