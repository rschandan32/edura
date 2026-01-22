package com.edura.model;



import java.util.Date;

public class CourseProgressDTO {

    private String courseId;
    private String modules;              // JSON string from course_details.modules
    private Date startDate;
    private int milestoneCompleted;      // Number of completed modules
    private Date lastUpdated;            // Optional for auditing
     
    private String isCourseCompleted;
    // Constructors
    public CourseProgressDTO() {}

    public CourseProgressDTO(String courseId, String modules, Date startDate, int milestoneCompleted) {
        this.courseId = courseId;
        this.modules = modules;
        this.startDate = startDate;
        this.milestoneCompleted = milestoneCompleted;
    }

    // Getters and Setters
    public String getCourseId() {
        return courseId;
    }
    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public String getModules() {
        return modules;
    }
    public void setModules(String modules) {
        this.modules = modules;
    }

    public Date getStartDate() {
        return startDate;
    }
    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public int getMilestoneCompleted() {
        return milestoneCompleted;
    }
    public void setMilestoneCompleted(int milestoneCompleted) {
        this.milestoneCompleted = milestoneCompleted;
    }

    public Date getLastUpdated() {
        return lastUpdated;
    }
    public void setLastUpdated(Date lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public String getIsCourseCompleted() {
		return isCourseCompleted;
	}

	public void setIsCourseCompleted(String isCourseCompleted) {
		this.isCourseCompleted = isCourseCompleted;
	}

	@Override
    public String toString() {
        return "CourseProgressDTO{" +
                "courseId='" + courseId + '\'' +
                ", milestoneCompleted=" + milestoneCompleted +
                ", startDate=" + startDate +
                '}';
    }
}
