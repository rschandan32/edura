package com.edura.model;

public class FollowUpList {

	private String lead_id;
	private String source_form;
	private String next_followup_at;
	private String followUpDate;
	private String followCount;
	
	
	public FollowUpList() {
		super();
	}
	public String getLead_id() {
		return lead_id;
	}
	public void setLead_id(String lead_id) {
		this.lead_id = lead_id;
	}
	public String getSource_form() {
		return source_form;
	}
	public void setSource_form(String source_form) {
		this.source_form = source_form;
	}
	public String getNext_followup_at() {
		return next_followup_at;
	}
	public void setNext_followup_at(String next_followup_at) {
		this.next_followup_at = next_followup_at;
	}
	public String getFollowUpDate() {
		return followUpDate;
	}
	public void setFollowUpDate(String followUpDate) {
		this.followUpDate = followUpDate;
	}
	public String getFollowCount() {
		return followCount;
	}
	public void setFollowCount(String followCount) {
		this.followCount = followCount;
	}
	
	
	
	
	
	
}
