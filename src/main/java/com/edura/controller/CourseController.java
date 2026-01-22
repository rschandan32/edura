package com.edura.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.edura.jwt.jwtUtil;
import com.edura.model.AnswerData;
import com.edura.model.AssessmentSubmissionDTO;
import com.edura.model.AssignAssessmentRequest;
import com.edura.model.CourseFormDTO;
import com.edura.model.CourseModuleResponse;
import com.edura.model.CourseProgressDTO;
import com.edura.model.CourseReadMoreDto;
import com.edura.model.ModuleRow;
import com.edura.model.Voucher;
import com.edura.service.CourseService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.ValidationException;

@RestController
public class CourseController {

	 @Autowired
	 private CourseService courseService;
	 
	 @Autowired
		private jwtUtil util;
		@Autowired
		private jwtUtil jwtTokenUtil;
		@Value("${jwt.http.request.header}")
		private String tokenHeader;
	
	@PostMapping("/save-course-details")
	public ResponseEntity<String> saveCourseAjax(@RequestBody CourseFormDTO dto) {
	    try {
	        courseService.createCourse(dto); 
	        return ResponseEntity.ok("Course created successfully!");
	    } catch (Exception e) {
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                             .body("Error saving course: " + e.getMessage());
	    }
	}

	 @GetMapping("/fetch-course-module/{courseId}")
	    public CourseModuleResponse fetchCourseModule(@PathVariable String courseId) {
	        return courseService.getCourseModules(courseId);
	    }
	
	 
	
	 @PostMapping("/submit-assessment")
	    public ResponseEntity<?> submitAssessment(@RequestBody AssessmentSubmissionDTO submission,
	                                              HttpServletRequest request) {
	        try {
	            // ✅ Extract JWT and userId
	            String authHeader = request.getHeader("Authorization");
	            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
	                return ResponseEntity.status(401).body("Missing or invalid Authorization header");
	            }

	            String token = authHeader.substring(7);
	            String userId = jwtTokenUtil.getUsernameFromToken(token);
	            System.out.println("✅ Received submission from user: " + userId);

	            // ✅ Log / Process the submission
	            System.out.println("Course ID: " + submission.getCourseId());
	            System.out.println("MCQ Set ID: " + submission.getMcqsetId());
	            
	            List<AnswerData> answersheet=courseService.fetchAnswerSheet(submission.getMcqsetId(),submission.getModuleNo());
	            submission.getAnswers().forEach(ans -> {
	                System.out.println("Q" + ans.getQuestionId() + " → " + ans.getSelectedAnswer() + 
	                                   " (review=" + ans.isReview() + ")");
	               
	            });

	            // ✅ Example logic: Evaluate and store results
	           
	           
	            int total = answersheet.size();
	            int correctCount = 0;

	            // ✅ Compare each student answer with DB answer
	            for (AssessmentSubmissionDTO.AnswerDTO studentAns : submission.getAnswers()) {
	                for (AnswerData correctAns : answersheet) {
	                    if (studentAns.getQuestionId().equals(correctAns.getQuestionId())) {
	                        if (studentAns.getSelectedAnswer().equalsIgnoreCase(correctAns.getAnswer())) {
	                            correctCount++;
	                        }
	                        break;
	                    }
	                }
	            }

	            // ✅ Calculate score percentage
	            double scorePercent = (total > 0) ? (correctCount * 100.0 / total) : 0.0;

	            // ✅ Log result
	            System.out.println("Total Questions: " + total);
	            System.out.println("Correct Answers: " + correctCount);
	            System.out.println("Score: " + scorePercent + "%");
	            
	            courseService.subminAssignmentScore(submission.getMcqsetId(),submission.getModuleNo(),userId  ,total,correctCount);
	            
	            Map<String, Object> result = new HashMap<>();
	            result.put("userId", userId);
	            result.put("token", token);
	            result.put("courseId", submission.getCourseId());
	            result.put("totalQuestions", total);
	            result.put("correctCount", correctCount);
	            result.put("attamptCount",submission.getAnswers().size() );
	            result.put("scorePercent", scorePercent);
	            return ResponseEntity.ok(result);

	        } catch (Exception e) {
	            e.printStackTrace();
	            return ResponseEntity.status(500).body("Error while submitting assessment: " + e.getMessage());
	        }
	    }
	 
	    @PostMapping("/voucher-redeem")
	    public ResponseEntity<?> redeemVoucher(@RequestBody Map<String, String> payload,HttpServletRequest request) {
	    	HashMap<String, String> resultMap = new HashMap<>();

	        try {
	            String voucherCode = payload.get("voucherCode");
	            String courseId = payload.get("courseId");
	            String authHeader = request.getHeader("Authorization");
	            String token = authHeader.substring(7);
	            String userId = jwtTokenUtil.getUsernameFromToken(token);
	            
	            String status=courseService.buyCourseFromVoucher(voucherCode,courseId,userId);
	            	resultMap.put("message", "Voucher redeemed successfully.");
	            	resultMap.put("status", "SUCCESS");
	            return new ResponseEntity<Object>(resultMap, HttpStatus.OK);
	    	    } catch (ValidationException ve) {
	    			resultMap.put("status", HttpStatus.BAD_REQUEST.toString());
	    			resultMap.put("message", ve.getMessage());
	    			return new ResponseEntity<Object>(resultMap, HttpStatus.EXPECTATION_FAILED);
	    		}  catch (Exception e) {
	    			resultMap.put("status", HttpStatus.BAD_REQUEST.toString());
	    			resultMap.put("message", "Somthing went wrong!");
	    			return new ResponseEntity<Object>(resultMap, HttpStatus.EXPECTATION_FAILED);
	    	    }
	    	}
	    
	    @GetMapping("/fetch-course-progress/{courseId}")
	    public ResponseEntity<CourseProgressDTO> fetchCourseProgress(@PathVariable String courseId) {
	        CourseProgressDTO data = courseService.fetchCourseProgress(courseId);
	        return ResponseEntity.ok(data);
	    }

	    @PostMapping("/update-course-progress")
	    public ResponseEntity<Map<String, Object>> updateCourseProgress(@RequestBody CourseProgressDTO progress) {
	        int updated = courseService.updateMilestone(progress.getCourseId(), progress.getMilestoneCompleted(),progress.getIsCourseCompleted());
	        Map<String, Object> response = new HashMap<>();
	        response.put("status", updated > 0 ? "SUCCESS" : "FAILED");
	        response.put("updatedModules", progress.getMilestoneCompleted());
	        return ResponseEntity.ok(response);
	    }

	    @PostMapping("/deactivate-course/{courseId}")
	    public ResponseEntity<?> deactivateCourse(
	            @PathVariable("courseId") String courseId) {
	    	HashMap<String, String> resultMap = new HashMap<>();
	    	try {
	    		 courseService.deactivateCourse(courseId); 
	    		 resultMap.put("message", "Course deactivated successfully.");    
		         return new ResponseEntity<Object>(resultMap, HttpStatus.OK);
	    	} catch (ValidationException ve) {
    			resultMap.put("status", HttpStatus.BAD_REQUEST.toString());
    			resultMap.put("message", ve.getMessage());
    			return new ResponseEntity<Object>(resultMap, HttpStatus.EXPECTATION_FAILED);
    		}  catch (Exception e) {
    			resultMap.put("status", HttpStatus.BAD_REQUEST.toString());
    			resultMap.put("message", "Somthing went wrong!");
    			return new ResponseEntity<Object>(resultMap, HttpStatus.EXPECTATION_FAILED);
    	    }
	       
	    }
	    
    
	    @PostMapping("/delete-course/{courseId}")
	    public ResponseEntity<?> deleteCourse(
	            @PathVariable("courseId") String courseId) {
	    	HashMap<String, String> resultMap = new HashMap<>();
	    	try {
	    		 courseService.deleteCourse(courseId); 
	    		 resultMap.put("message", "Course deleted successfully.");    
		         return new ResponseEntity<Object>(resultMap, HttpStatus.OK);
	    	} catch (ValidationException ve) {
    			resultMap.put("status", HttpStatus.BAD_REQUEST.toString());
    			resultMap.put("message", ve.getMessage());
    			return new ResponseEntity<Object>(resultMap, HttpStatus.EXPECTATION_FAILED);
    		}  catch (Exception e) {
    			resultMap.put("status", HttpStatus.BAD_REQUEST.toString());
    			resultMap.put("message", "Somthing went wrong!");
    			return new ResponseEntity<Object>(resultMap, HttpStatus.EXPECTATION_FAILED);
    	    }
	       
	    }
	    
	    @GetMapping("/courses/{courseId}/modules")
	    public List<ModuleRow> getModules(@PathVariable String courseId) {
	        return courseService.fetchModulesByCourseId(courseId);
	    }
	    
	    @GetMapping("/assesment/{courseId}/modules")
	    public List<ModuleRow> getAssessmentModules(@PathVariable String courseId) {
	        return courseService.fetchAssementModulesByCourseId(courseId);
	    }
	    
	    @PostMapping("/assign")
	    public ResponseEntity<?> assignAssessment(@RequestBody AssignAssessmentRequest request) {
	    	HashMap<String, String> resultMap = new HashMap<>();
	        // Validation — safe check
	        if(! (request.getAssCourseId() == null || request.getAssCourseId().isBlank() ||
	            request.getAssessmentNo() == null || request.getAssessmentNo().isBlank())) {
	        	System.out.println("assign----------------"+ request.getAssCourseId());
	        	courseService.assignAssessment(request.getAssCourseId(),request.getAssessmentNo());
	        	resultMap.put("message", "Course ID and Assessment No are required.");
	        	return new ResponseEntity<Object>(resultMap, HttpStatus.OK);
	        } else {
	        	resultMap.put("status", HttpStatus.BAD_REQUEST.toString());
    			resultMap.put("message", "Somthing went wrong!");
    			return new ResponseEntity<Object>(resultMap, HttpStatus.EXPECTATION_FAILED);
	        }

	        
	    }
	    
	    
	    @PostMapping("/courses-modules-update")
	    public ResponseEntity<?> updateCourseModules( @Valid @RequestBody CourseFormDTO dto) {
	    	
	    	HashMap<String, String> resultMap = new HashMap<>();
	    	
	    	try {
	    		
	    		if (dto.getCourseId() == null || dto.getCourseId().isBlank()) {
		             throw new ValidationException( "courseId is required in payload");
		         }
	    		 if (dto.getModulesJson() == null || dto.getModulesJson().isBlank()) {
	    	            throw new ValidationException("modulesJson is required");
	    	        }
	    		 
	    		 courseService.updateModulesJson(dto.getCourseId(), dto.getModulesJson());
	    		 return null;
	    		
	    	}catch (ValidationException ve) {
	    		resultMap.put("status", HttpStatus.BAD_REQUEST.toString());
    			resultMap.put("message", "Somthing went wrong!");
    			return new ResponseEntity<Object>(resultMap, HttpStatus.EXPECTATION_FAILED);
			} catch (Exception e) {
				resultMap.put("status", HttpStatus.BAD_REQUEST.toString());
    			resultMap.put("message", "Somthing went wrong!");
    			return new ResponseEntity<Object>(resultMap, HttpStatus.EXPECTATION_FAILED);
			}
	    	
	    	 
	    	
	    }
	    

	    @PostMapping("/voucher/consume")
	    public ResponseEntity<?> consumeVoucher( @RequestBody Voucher reqObj) {

	    	HashMap<String, String> resultMap = new HashMap<>();
	    	
	    	try {
	    		
	    		String status=courseService.buyCourseFromVoucher(reqObj.getVoucherCode(),reqObj.getCourseId(),reqObj.getIssuedTo());
	            resultMap.put("message", "Voucher redeemed successfully. You can Login with Your Email Id for further Update.");
	         	resultMap.put("status", "SUCCESS");
	         	 return new ResponseEntity<Object>(resultMap, HttpStatus.OK);
	    		
	    	} catch (ValidationException ve) {
	    		resultMap.put("status", HttpStatus.BAD_REQUEST.toString());
    			resultMap.put("message", "Somthing went wrong!");
    			return new ResponseEntity<Object>(resultMap, HttpStatus.EXPECTATION_FAILED);
			} catch (Exception e) {
				resultMap.put("status", HttpStatus.BAD_REQUEST.toString());
    			resultMap.put("message", "Somthing went wrong!");
    			return new ResponseEntity<Object>(resultMap, HttpStatus.EXPECTATION_FAILED);
			}
	    	
	    	 
	    }  
	    
	    
}
