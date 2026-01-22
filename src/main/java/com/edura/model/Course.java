package com.edura.model;

import java.math.BigDecimal;

public class Course {
    private String courseId;
    private String title;
    private BigDecimal price;
    private String imagePath;
    private String instructor;
    private String duration;
    private String batchSize;
    private String mileStoneCompleted;
    private String isPurchased;
    private String courseType; 
    private String startDate;
	public Course() {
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
	public BigDecimal getPrice() {
		return price;
	}
	public void setPrice(BigDecimal price) {
		this.price = price;
	}
	public String getImagePath() {
		return imagePath;
	}
	public void setImagePath(String imagePath) {
		this.imagePath = imagePath;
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
	public String getBatchSize() {
		return batchSize;
	}
	public void setBatchSize(String batchSize) {
		this.batchSize = batchSize;
	}

	public String getMileStoneCompleted() {
		return mileStoneCompleted;
	}

	public void setMileStoneCompleted(String mileStoneCompleted) {
		this.mileStoneCompleted = mileStoneCompleted;
	}

	public String getIsPurchased() {
		return isPurchased;
	}

	public void setIsPurchased(String isPurchased) {
		this.isPurchased = isPurchased;
	}

	public String getCourseType() {
		return courseType;
	}

	public void setCourseType(String courseType) {
		this.courseType = courseType;
	}

	public String getStartDate() {
		return startDate;
	}

	public void setStartDate(String startDate) {
		this.startDate = startDate;
	}

    // Getters & Setters
}
