package com.edura.service;

import java.util.List;
import java.util.Map;

import com.edura.model.EnquiryFollowup;
import com.edura.model.FollowUpList;
import com.edura.model.InternshipApplyRequest;
import com.edura.model.LeadFollowupRequest;

public interface LeadModuleServices {

	String saveEnquiry(InternshipApplyRequest req);

	List<EnquiryFollowup> fetchEnqList();

	void saveFollowup(LeadFollowupRequest request);

	List<FollowUpList> fetchFollowupList();

	Map<String, Object> getDetails(String leadId);

	void updateFollowup(LeadFollowupRequest request);

}
