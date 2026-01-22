package com.edura.model;

public class EnquiryFollowupData {

    private String mode;
    private String track;
    private String duration;
    private String level;
    private String message;
    private String actionDate;
	
	
	
	public EnquiryFollowupData() {
		super();
	}
	public EnquiryFollowupData(String mode, String track, String duration, String level, String message,
			String actionDate) {
		super();
		this.mode = mode;
		this.track = track;
		this.duration = duration;
		this.level = level;
		this.message = message;
		this.actionDate = actionDate;
	}
	public String getMode() {
		return mode;
	}
	public void setMode(String mode) {
		this.mode = mode;
	}
	public String getTrack() {
		return track;
	}
	public void setTrack(String track) {
		this.track = track;
	}
	public String getDuration() {
		return duration;
	}
	public void setDuration(String duration) {
		this.duration = duration;
	}
	public String getLevel() {
		return level;
	}
	public void setLevel(String level) {
		this.level = level;
	}
	public String getMessage() {
		return message;
	}
	public void setMessage(String message) {
		this.message = message;
	}
	public String getActionDate() {
		return actionDate;
	}
	public void setActionDate(String actionDate) {
		this.actionDate = actionDate;
	}
	
	
	
}
