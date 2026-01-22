package com.edura.model;


import java.time.LocalDateTime;

public class LeadFollowupRequest {

    private String leadId;
    private String remark;
    private String followupStatus;
    private LocalDateTime nextFollowupAt;

    // Getters & Setters
  

    public String getRemark() {
        return remark;
    }

    public LeadFollowupRequest() {
		super();
	}

	public String getLeadId() {
		return leadId;
	}

	public void setLeadId(String leadId) {
		this.leadId = leadId;
	}

	public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getFollowupStatus() {
        return followupStatus;
    }

    public void setFollowupStatus(String followupStatus) {
        this.followupStatus = followupStatus;
    }

    public LocalDateTime getNextFollowupAt() {
        return nextFollowupAt;
    }

    public void setNextFollowupAt(LocalDateTime nextFollowupAt) {
        this.nextFollowupAt = nextFollowupAt;
    }
}

