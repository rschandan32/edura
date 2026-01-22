package com.edura.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.edura.model.InternshipApplyRequest;
import com.edura.model.LeadFollowupRequest;
import com.edura.service.LeadModuleServices;





@RestController
public class LeadModuleController {

	@Autowired 
	LeadModuleServices service;
	
    @PostMapping("/internship/apply")
    public ResponseEntity<?> applyInternship(@RequestBody InternshipApplyRequest req) {
    	HashMap<String, String> resultMap = new HashMap<String, String>();
    	try {
    		
             String leadId=service.saveEnquiry(req);
    		
             resultMap.put("message","Enquiry Application submitted successfully");
             resultMap.put("leadId", leadId);
             return new ResponseEntity<Object>(resultMap, HttpStatus.OK);
    		
    	}catch (Exception e) {
    		resultMap.put("status", "ERROR");
    		resultMap.put("message", "Something went wrong. Please try again.");
    		
    		 return new ResponseEntity<Object>(resultMap, HttpStatus.EXPECTATION_FAILED);
        }
    }
	
    
    @PostMapping("/leads/followup")
    public ResponseEntity<?> saveFollowup(@RequestBody LeadFollowupRequest request) {

        // Basic validation
        if ("NEXT_FOLLOWUP".equals(request.getFollowupStatus())
                && request.getNextFollowupAt() == null) {
            return ResponseEntity.badRequest()
                    .body("Next Follow-up date is required for NEXT_FOLLOWUP status");
        }

        service.saveFollowup(request);

        return ResponseEntity.ok("Follow-up saved successfully");
    }
    
   
    @PostMapping("/update-followup")
    public ResponseEntity<?> updateFollowup(@RequestBody LeadFollowupRequest request) {

        // Basic validation
        if ("NEXT_FOLLOWUP".equals(request.getFollowupStatus())
                && request.getNextFollowupAt() == null) {
            return ResponseEntity.badRequest()
                    .body("Next Follow-up date is required for NEXT_FOLLOWUP status");
        }

        service.updateFollowup(request);

        return ResponseEntity.ok("Follow-up updated successfully");
    }

    @GetMapping("/get-followup-details/{leadId}")
    public Map<String, Object> getFollowupDetails(@PathVariable String leadId) {
      return service.getDetails(leadId);
    }
    
    
	
}
