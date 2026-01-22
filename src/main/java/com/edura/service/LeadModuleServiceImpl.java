package com.edura.service;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.edura.model.EnquiryFollowup;
import com.edura.model.EnquiryFollowupData;
import com.edura.model.FollowUpList;
import com.edura.model.InternshipApplyRequest;
import com.edura.model.LeadFollowupRequest;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;


@Service
public class LeadModuleServiceImpl  implements LeadModuleServices{
	
	@Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ObjectMapper objectMapper;
    
    private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("ddMMyy");
	
    @Override
    public String saveEnquiry(InternshipApplyRequest req) {

        ObjectNode extra = objectMapper.createObjectNode();
        extra.put("track", safe(req.getTrack()));
        extra.put("duration", safe(req.getDuration()));
        if(req.getEnqType().equals("LIVE-PROJECT")) {
        	 extra.put("level", safe(req.getLevel()));
        } else {
        	extra.put("mode", safe(req.getMode()));
        }
       

        String sql = """
            INSERT INTO leads
            (
              lead_id,
              enq_by,
              email,
              phone,
              enq_message,
              source_form,
              extra_data,
              status
            )
            VALUES
            (?, ?, ?, ?, ?, ?, ?::jsonb, ?)
        """;

        int maxAttempts = 10;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {

            String leadId = generate(); // DDMMYY_XY12

            try {
                jdbcTemplate.update(
                    sql,
                    leadId,
                    req.getName(),
                    req.getEmail(),
                    req.getPhone(),
                    req.getMessage(),
                    req.getEnqType(),
                    extra.toString(),
                    "NEW"
                );

                // ✅ SUCCESS: insert done, return lead_id
                return leadId;

            } catch (org.springframework.dao.DuplicateKeyException ex) {
                // lead_id collision → retry
                if (attempt == maxAttempts) {
                    throw new RuntimeException(
                        "Unable to generate unique Lead ID after " + maxAttempts + " attempts", ex
                    );
                }
                // otherwise retry silently
            }
        }

        // logically unreachable
        throw new IllegalStateException("Unexpected error while saving enquiry");
    }

	
	 private String safe(String s) {
	        return s == null ? null : s.trim();
	    }

	 
	    public static String generate() {
	    	 String datePart = LocalDate.now().format(DATE_FMT);

	         StringBuilder randomPart = new StringBuilder(4);
	         for (int i = 0; i < 4; i++) {
	             randomPart.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
	         }

	         return datePart + "_" + randomPart;
	    }


		@Override
		public List<EnquiryFollowup> fetchEnqList() {
			
		    String query =
		            "SELECT lead_id, enq_by, email, phone, enq_message, " +
		            "       extra_data::text AS enq_data, " +
		            "       source_form, " +
		            "       TO_CHAR(created_at, 'DD-MM-YYYY') AS enq_on " +
		            "FROM leads " +
		            "WHERE status = 'NEW' " +
		            "ORDER BY created_at DESC";

		        return jdbcTemplate.query(query, (rs, rowNum) -> {

		            EnquiryFollowup ef = new EnquiryFollowup();

		            // --- Basic lead fields ---
		            ef.setLead_id(rs.getString("lead_id"));
		            ef.setEnqBy(rs.getString("enq_by"));
		            ef.setEmailId(rs.getString("email"));
		            ef.setPhoneNo(rs.getString("phone"));
		            ef.setEnq_msg(rs.getString("enq_message"));
		            ef.setEnqFor(rs.getString("source_form"));
		            ef.setEnqOn(rs.getString("enq_on"));

		            // --- Parse extra_data JSON ---
		            String extraDataJson = rs.getString("enq_data");
		            ef.setFollowUpData(parseExtraData(extraDataJson));

		            return ef;
		        });
		} 
	 
		
		  private List<EnquiryFollowupData> parseExtraData(String json) {

		        if (json == null || json.isBlank() || "{}".equals(json)) {
		            return Collections.emptyList();
		        }

		        try {
		            // Preferred: JSON ARRAY
		            return objectMapper.readValue(
		                json,
		                new TypeReference<List<EnquiryFollowupData>>() {}
		            );

		        } catch (Exception arrayEx) {
		            try {
		                // Fallback: SINGLE JSON OBJECT → wrap in List
		                EnquiryFollowupData single =
		                    objectMapper.readValue(json, EnquiryFollowupData.class);

		                return List.of(single);

		            } catch (Exception singleEx) {
		                // Safety fallback
		                return Collections.emptyList();
		            }
		        }
		    }


		  @Override
		  public void saveFollowup(LeadFollowupRequest request) {

		      // 1) Fetch enquiry details from leads
		      String query =
		              "SELECT lead_id, enq_by, email, phone, enq_message, " +
		              "       extra_data::text AS enq_data, " +
		              "       source_form, " +
		              "       TO_CHAR(created_at, 'DD-MM-YYYY') AS enq_on " +
		              "FROM leads " +
		              "WHERE lead_id = ?";

		      EnquiryFollowup efObj = jdbcTemplate.queryForObject(
		          query,
		          (rs, rowNum) -> {
		              EnquiryFollowup ef = new EnquiryFollowup();
		              ef.setLead_id(rs.getString("lead_id"));
		              ef.setEnqBy(rs.getString("enq_by"));
		              ef.setEmailId(rs.getString("email"));
		              ef.setPhoneNo(rs.getString("phone"));
		              ef.setEnq_msg(rs.getString("enq_message"));
		              ef.setEnqFor(rs.getString("source_form"));
		              ef.setEnqOn(rs.getString("enq_on"));

		              String extraDataJson = rs.getString("enq_data");
		              ef.setFollowUpData(parseExtraData(extraDataJson));
		              return ef;
		          },
		          request.getLeadId()
		      );

		      // Safely pick the first "extra" record if exists
		      EnquiryFollowupData extra0 = null;
		      if (efObj != null && efObj.getFollowUpData() != null && !efObj.getFollowUpData().isEmpty()) {
		          extra0 = efObj.getFollowUpData().get(0);
		      }

		      // 2) Create NOTES JSONB
		      // notes = { "enqData": {...}, "followupData": [...] }
		      ObjectNode notes = objectMapper.createObjectNode();

		      ObjectNode enqData = objectMapper.createObjectNode();
		      enqData.put("lead_id", safe(efObj.getLead_id()));
		      enqData.put("source_form", safe(efObj.getEnqFor()));
		      enqData.put("enq_by", safe(efObj.getEnqBy()));
		      enqData.put("email", safe(efObj.getEmailId()));
		      enqData.put("mobile", safe(efObj.getPhoneNo()));
		      enqData.put("enq_message", safe(efObj.getEnq_msg()));
		      enqData.put("enq_date", safe(efObj.getEnqOn()));

		      // from extra_data (if present)
		      enqData.put("mode", extra0 != null ? safe(extra0.getMode()) : "");
		      enqData.put("track", extra0 != null ? safe(extra0.getTrack()) : "");
		      enqData.put("duration", extra0 != null ? safe(extra0.getDuration()) : "");
		      enqData.put("level", extra0 != null ? safe(extra0.getLevel()) : "");

		      notes.set("enqData", enqData);

		      // followupData array
		      var followupArr = objectMapper.createArrayNode();
		      ObjectNode fu = objectMapper.createObjectNode();
		      fu.put("remark", safe(request.getRemark()));
		      fu.put("followupStatus", safe(request.getFollowupStatus()));
		      if (request.getNextFollowupAt() != null) {
		          // Keep ISO string in JSON notes (good for readability)
		          fu.put("nextFollowupAt", request.getNextFollowupAt().toString());
		      } else {
		          fu.putNull("nextFollowupAt");
		      }
		      fu.put("actionDate", java.time.LocalDateTime.now().toString());
		      followupArr.add(fu);

		      notes.set("followupData", followupArr);

		      // 3) Insert/Upsert into lead_followups (your table PK = lead_id)
		      // If you want multiple followups per lead, PK should be (lead_id, created_at) or a followup_id.
		      // With current PK, use UPSERT to update notes each time.
		      String upsert =
		          "INSERT INTO lead_followups " +
		          "(lead_id, source_form, action_type, notes, followup_status, next_followup_at, updated_by, enq_by, mobile) " +
		          "VALUES (?, ?, 'FOLLOW_UP', ?::jsonb, ?, ?, ?, ?, ?) " +
		          "ON CONFLICT (lead_id) DO UPDATE SET " +
		          "  source_form = EXCLUDED.source_form, " +
		          "  action_type = EXCLUDED.action_type, " +
		          "  notes = EXCLUDED.notes, " +
		          "  followup_status = EXCLUDED.followup_status, " +
		          "  next_followup_at = EXCLUDED.next_followup_at, " +
		          "  updated_by = EXCLUDED.updated_by, " +
		          "  enq_by = EXCLUDED.enq_by, " +
		          "  mobile = EXCLUDED.mobile, " +
		          "  created_at = lead_followups.created_at, " + // keep original created_at
		          "  updated_at = now()"; // IMPORTANT: add updated_at column if you want this

		      // NOTE: Your table DDL has updated_by but NOT updated_at.
		      // Either remove "updated_at = now()" OR add updated_at column in table.
		      // If you do NOT have updated_at column, use this SQL instead (provided below).

		      // Because your table does NOT have updated_at, use safe SQL:
		      String upsertNoUpdatedAt =
		          "INSERT INTO lead_followups " +
		          "(lead_id, source_form, action_type, notes, followup_status, next_followup_at, updated_by, enq_by, mobile) " +
		          "VALUES (?, ?, 'FOLLOW_UP', ?::jsonb, ?, ?, ?, ?, ?) " +
		          "ON CONFLICT (lead_id) DO UPDATE SET " +
		          "  source_form = EXCLUDED.source_form, " +
		          "  action_type = EXCLUDED.action_type, " +
		          "  notes = EXCLUDED.notes, " +
		          "  followup_status = EXCLUDED.followup_status, " +
		          "  next_followup_at = EXCLUDED.next_followup_at, " +
		          "  updated_by = EXCLUDED.updated_by, " +
		          "  enq_by = EXCLUDED.enq_by, " +
		          "  mobile = EXCLUDED.mobile";

		      // updated_by: if you have logged-in user, pass it here. For now keep null or "SYSTEM".
		      String updatedBy = "SYSTEM";

		      jdbcTemplate.update(
		          upsertNoUpdatedAt,
		          request.getLeadId(),
		          efObj.getEnqFor(),               // source_form
		          notes.toString(),                // notes jsonb
		          request.getFollowupStatus(),     // followup_status
		          request.getNextFollowupAt(),     // next_followup_at (timestamp with time zone)
		          updatedBy,                       // updated_by
		          efObj.getEnqBy(),                // enq_by
		          efObj.getPhoneNo()               // mobile
		      );
		      jdbcTemplate.update("UPDATE leads SET status=? WHERE lead_id=?", "IN_PROGRESS", request.getLeadId());
		      // 4) Optional: Update leads status (example)
		      // If CLOSED / NOT_INTERESTED you may want to close the lead, else keep NEW/IN_PROGRESS etc.
		      // Example:
		      /*
		      if ("CLOSED".equals(request.getFollowupStatus()) || "NOT_INTERESTED".equals(request.getFollowupStatus())) {
		          jdbcTemplate.update("UPDATE leads SET status=? WHERE lead_id=?", "CLOSED", request.getLeadId());
		      } else {
		          jdbcTemplate.update("UPDATE leads SET status=? WHERE lead_id=?", "IN_PROGRESS", request.getLeadId());
		      }
		      */
		  }


		  @Override
		  public List<FollowUpList> fetchFollowupList() {
			
			  String query="select lead_id, source_form,to_char(next_followup_at,'DD/MM/YYYY') as next_followup_at , to_char(created_at,'DD/MM/YYYY') as followUpDate, jsonb_array_length(notes->'followupData') AS followup_count "
			  		+ "from  lead_followups where followup_status='NEXT_FOLLOWUP'";
			  
			  
			  return jdbcTemplate.query(query, (rs, rowNum) -> {

				  FollowUpList f = new FollowUpList();

		           
		            f.setLead_id(rs.getString("lead_id"));
		            f.setSource_form(rs.getString("source_form"));
		            f.setNext_followup_at(rs.getString("next_followup_at"));
		            f.setFollowUpDate(rs.getString("followUpDate"));
                    f.setFollowCount(rs.getString("followup_count"));
		            return f;
		        });
			  
			
		  }


		  @Override
		  public Map<String, Object> getDetails(String leadId) {

		      String sql = "select notes::text from lead_followups where lead_id = ?";

		      List<String> rows = jdbcTemplate.query(
		              sql,
		              (rs, rowNum) -> rs.getString("notes"),
		              leadId
		      );

		      Map<String, Object> response = new LinkedHashMap<>();

		      // If no record found → return empty safe structure
		      if (rows.isEmpty() || rows.get(0) == null || rows.get(0).isBlank()) {

		          Map<String, Object> emptyEnq = new LinkedHashMap<>();
		          emptyEnq.put("lead_id", leadId);

		          response.put("enqData", emptyEnq);
		          response.put("followupData", new ArrayList<>());

		          return response;
		      }

		      try {
		          // Parse jsonb
		          JsonNode rootNode = objectMapper.readTree(rows.get(0));

		          // enqData
		          if (rootNode.has("enqData") && !rootNode.get("enqData").isNull()) {
		              response.put(
		                  "enqData",
		                  objectMapper.convertValue(rootNode.get("enqData"),
		                      new TypeReference<Map<String, Object>>() {})
		              );
		          } else {
		              response.put("enqData", Map.of("lead_id", leadId));
		          }

		          // followupData
		          if (rootNode.has("followupData") && rootNode.get("followupData").isArray()) {
		              response.put(
		                  "followupData",
		                  objectMapper.convertValue(rootNode.get("followupData"),
		                      new TypeReference<List<Map<String, Object>>>() {})
		              );
		          } else {
		              response.put("followupData", new ArrayList<>());
		          }

		          return response;

		      } catch (Exception e) {
		          throw new RuntimeException("Invalid JSON stored in lead_followups.notes for leadId=" + leadId, e);
		      }
		  }


		  @Override
		  public void updateFollowup(LeadFollowupRequest request) {

		      String sql =
		          "UPDATE lead_followups " +
		          "SET notes = jsonb_set( " +
		          "        notes, " +
		          "        '{followupData}', " +
		          "        COALESCE(notes->'followupData', '[]'::jsonb) || " +
		          "        jsonb_build_array( " +
		          "            jsonb_build_object( " +
		          "                'remark', ?, " +
		          "                'actionDate', ?, " +
		          "                'followupStatus', ?, " +
		          "                'nextFollowupAt', ?::text " +
		          "            ) " +
		          "        ) " +
		          "    ) " +
		          "WHERE lead_id = ?";

		      // 👇 IMPORTANT: nextFollowupAt handling
		      Object nextFollowupAt =
		              "NEXT_FOLLOWUP".equalsIgnoreCase(request.getFollowupStatus())
		                      ? request.getNextFollowupAt()   // may be null or value
		                      : null;                          // force JSON null

		      int updated = jdbcTemplate.update(
		          sql,
		          request.getRemark(),                              // remark
		          OffsetDateTime.now().toString(),                  // actionDate (ISO)
		          request.getFollowupStatus(),                      // followupStatus
		          nextFollowupAt,                                   // nextFollowupAt (NULL-safe)
		          request.getLeadId()                               // WHERE lead_id
		      );

		      if (updated == 0) {
		          throw new RuntimeException("No record updated for lead_id=" + request.getLeadId());
		      }
		  }




}
