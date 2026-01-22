package com.edura.model;

import java.util.List;

public class AssessmentSummaryResponse {

	private String courseId;
    private String courseTitle; // for header badge
    private List<AssessmentRow> items;
    
    
	public AssessmentSummaryResponse() {
		super();
	}
	public String getCourseId() {
		return courseId;
	}
	public void setCourseId(String courseId) {
		this.courseId = courseId;
	}
	public String getCourseTitle() {
		return courseTitle;
	}
	public void setCourseTitle(String courseTitle) {
		this.courseTitle = courseTitle;
	}
	public List<AssessmentRow> getItems() {
		return items;
	}
	public void setItems(List<AssessmentRow> items) {
		this.items = items;
	}
    
    
}
