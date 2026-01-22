package com.edura.model;

public class AssessmentRow {

	   private Long assessmentId;     // a.id
	    private String courseName;     // courses.title
	    private String assessmentNo;   // a.course_module_for
	    private Integer totalScore;    // a.total_score
	    private Integer obtainedScore; // a.obtained_score
	    private java.sql.Timestamp attemptOn; // a.attempt_on
	    private String status;
	    
	    
		public AssessmentRow() {
			super();
		}
		public Long getAssessmentId() {
			return assessmentId;
		}
		public void setAssessmentId(Long assessmentId) {
			this.assessmentId = assessmentId;
		}
		public String getCourseName() {
			return courseName;
		}
		public void setCourseName(String courseName) {
			this.courseName = courseName;
		}
		public String getAssessmentNo() {
			return assessmentNo;
		}
		public void setAssessmentNo(String assessmentNo) {
			this.assessmentNo = assessmentNo;
		}
		public Integer getTotalScore() {
			return totalScore;
		}
		public void setTotalScore(Integer totalScore) {
			this.totalScore = totalScore;
		}
		public Integer getObtainedScore() {
			return obtainedScore;
		}
		public void setObtainedScore(Integer obtainedScore) {
			this.obtainedScore = obtainedScore;
		}
		public java.sql.Timestamp getAttemptOn() {
			return attemptOn;
		}
		public void setAttemptOn(java.sql.Timestamp attemptOn) {
			this.attemptOn = attemptOn;
		}
		public String getStatus() {
			return status;
		}
		public void setStatus(String status) {
			this.status = status;
		}
	    
	    
}
