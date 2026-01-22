package com.edura.model;

import java.util.List;

public class EnquiryFollowup {

	    private String lead_id;
	    private String enqBy;
	    private String emailId;
	    private String phoneNo;
	    private String enqFor;
	    private String enq_msg;
	    private String enqOn;

	    private List<EnquiryFollowupData> followUpData;
	
	
	
	public EnquiryFollowup() {
		super();
	}
	public String getLead_id() {
		return lead_id;
	}
	public void setLead_id(String lead_id) {
		this.lead_id = lead_id;
	}
	public String getEmailId() {
		return emailId;
	}
	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}
	public String getPhoneNo() {
		return phoneNo;
	}
	public void setPhoneNo(String phoneNo) {
		this.phoneNo = phoneNo;
	}
	public String getEnqFor() {
		return enqFor;
	}
	public void setEnqFor(String enqFor) {
		this.enqFor = enqFor;
	}
	public String getEnq_msg() {
		return enq_msg;
	}
	public void setEnq_msg(String enq_msg) {
		this.enq_msg = enq_msg;
	}
	public List<EnquiryFollowupData> getFollowUpData() {
		return followUpData;
	}
	public void setFollowUpData(List<EnquiryFollowupData> followUpData) {
		this.followUpData = followUpData;
	}
	public String getEnqOn() {
		return enqOn;
	}
	public void setEnqOn(String enqOn) {
		this.enqOn = enqOn;
	}
	public String getEnqBy() {
		return enqBy;
	}
	public void setEnqBy(String enqBy) {
		this.enqBy = enqBy;
	}
	
	
	
}
