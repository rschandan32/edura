package com.edura.controller;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.edura.jwt.jwtUtil;
import com.edura.model.ChangePassword;
import com.edura.model.Course;
import com.edura.model.CourseModuleResponse;
import com.edura.model.CoursePurchaseDTO;
import com.edura.model.CourseReadMoreDto;
import com.edura.model.CourseStatus;
import com.edura.model.EnquiryFollowup;
import com.edura.model.FollowUpList;
import com.edura.model.InternshipApplyRequest;
import com.edura.model.Organization;
import com.edura.model.QuestionDTO;
import com.edura.model.TeamMember;
import com.edura.model.Testimonial;
import com.edura.model.UserDTO;
import com.edura.model.UserProfileDTO;
import com.edura.model.UserRequestDTO;
import com.edura.model.Voucher;
import com.edura.service.ChangePasswordService;
import com.edura.service.CourseService;
import com.edura.service.LeadModuleServices;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ValidationException;

@Controller
@CrossOrigin(origins = "http://localhost:8085")
public class UserController {

	
	@Autowired
	private jwtUtil util;
	@Autowired
	private jwtUtil jwtTokenUtil;
	@Value("${jwt.http.request.header}")
	private String tokenHeader;
	
	@Autowired
	CourseService courseService;
	
	@Autowired
	ChangePasswordService changepassRepo;
	
	@Autowired
	UserDetailsService userServices;
	
	@Autowired 
	LeadModuleServices leadService;

	@GetMapping("/login")
	public String login(Model model, String error, String logout) {model.addAttribute("pageTitle", "Welcome to Edura Consulting");

    List<Course> courses=courseService.courseList();
    model.addAttribute("courses", courses);

    // Dummy Team
    List<TeamMember> team = Arrays.asList(
            new TeamMember("Alex Johnson", "Senior Instructor", "/img/team-1.jpg"),
            new TeamMember("Sophia Brown", "Design Expert", "/img/team-2.jpg"),
            new TeamMember("Michael Green", "Marketing Coach", "/img/team-3.jpg"),
            new TeamMember("Emily White", "Tech Mentor", "/img/team-4.jpg")
    );
    model.addAttribute("team", team);

    // Dummy Testimonials
    List<Testimonial> testimonials = Arrays.asList(
            new Testimonial("Rahul Mehta", "Student", "Great platform to learn and grow!", "/img/testimonial-1.jpg"),
            new Testimonial("Priya Sharma", "Designer", "The instructors are highly skilled!", "/img/testimonial-2.jpg"),
            new Testimonial("Arjun Patel", "Developer", "Best e-learning experience.", "/img/testimonial-3.jpg")
    );
    model.addAttribute("testimonials", testimonials);

    return "index";
    
	}
	
	  
    @GetMapping("/learn-more")
    public String learnMorePage(Model model) {
        model.addAttribute("pageTitle", "Learn More - Edura Consulting");
        return "paas-learn-more";  // learn-more.html
    }

    
    @GetMapping("/internship")
    public String internship(Model model) {
        model.addAttribute("pageTitle", "Internship Program - Edura Consulting");
        List<Course> courses = courseService.courseList(); // or internshipCourseList() if you have
        model.addAttribute("courses", courses);
        return "internship-program";
    }

    
    
    @GetMapping("/it-consulting")
    public String itConsulting(Model model) {
        model.addAttribute("pageTitle", "IT Consulting - Edura Consulting");
        return "it-consulting"; // renders it-consulting.html
    }

	

    @GetMapping("/training")
    public String training(Model model) {
        model.addAttribute("pageTitle", "Industrial Training Program - Edura Consulting");
        List<Course> coursesIT=courseService.courseList();
         model.addAttribute("courses", coursesIT);
        // model.addAttribute("price6Months", "₹24,999");
        return "training";
    }

    @PostMapping("/training/apply")
    public String applyTraining(@RequestParam Map<String, String> form, RedirectAttributes ra) {
        // TODO: persist + notify (email/slack etc.)
        ra.addFlashAttribute("message", "Thanks! Our team will contact you with batch details.");
        return "redirect:/training";
    }

    @GetMapping("/live-projects")
    public String liveProjects(Model model) {
        model.addAttribute("pageTitle", "Live Projects - Edura Consulting");
        List<Course> coursesIT=courseService.courseList();
        model.addAttribute("courses", coursesIT);
        // Optional: provide a List<Project> to render cards dynamically
        // model.addAttribute("projects", projectService.listActive());
        return "live-projects";
    }

    @PostMapping("/live-projects/apply")
    public String applyLiveProjects(@RequestParam Map<String, String> form,
                                    RedirectAttributes ra) {
        // TODO: persist application + send email/Slack notification
        ra.addFlashAttribute("message", "Thanks! We’ll contact you with project options.");
        return "redirect:/live-projects";
    }

    @GetMapping("/read-more/{courseId}")
    public String readMore(@PathVariable String courseId, Model model) {
	   CourseReadMoreDto vm = courseService.findByCourseId(courseId);
        if (vm == null) {
            model.addAttribute("pageTitle", "Course Not Found - Edura Consulting");
            return "errors/404"; // or a friendly fallback view you already use
        }
        model.addAttribute("pageTitle", vm.getTitle() + " - Read More");
        model.addAttribute("vm", vm);
        return "course-readmore"; // renders templates/read-more.html
    }

	

	@PostMapping("/home")
	public ModelAndView submitForm(@RequestParam("token") String token,@RequestParam("roleId") String roleId) throws Exception {
		// Process the form submission
		System.out.println(token);
		
		ObjectMapper objectMapper = new ObjectMapper();
        String user=jwtTokenUtil.getUsernameFromToken(token);
		ModelAndView modelAndView = new ModelAndView();
		try {
			if (util.validateToken(token)) {
				
			List<Organization>	orgList=courseService.fetchAllOrgList();
			modelAndView.addObject("orgList", orgList);
			modelAndView.addObject("userEmail", user);
			  if(roleId.equals("USR")) {	
			    List<Course> avlCourses=courseService.courseListForUser(user);
			    List<CoursePurchaseDTO> purchases = courseService.fetchAllPurchases(user);
			    UserProfileDTO userProfileDTO = courseService.fetchUserProfile(user);
			    System.out.println("photo :  "+userProfileDTO.getPhoto());
				modelAndView.addObject("token", token);
				modelAndView.addObject("courses", avlCourses);
				modelAndView.addObject("avlCourses", avlCourses);
				modelAndView.addObject("purchases", purchases);
				modelAndView.addObject("profile", userProfileDTO);
				modelAndView.setViewName("userDashboard.html");
			  } else  if(roleId.equals("ADM"))  {
				  List<Course> courses=courseService.courseList();
				  List<Course> mcqCourseList=courseService.mcqCourseList();
				  HashMap<String,String> courseImageList=courseService.fetchCourseImageList();
				  HashMap<String,String> dashboardDetails=courseService.fetchDashBoardDetails();
				  List<Voucher> voucherList=courseService.fetchVoucherList();
				  List<CourseStatus> activeCourseList=courseService.fetchActiveCourseDetailsList();
				  List<CourseStatus> deactiveCourseList=courseService.fetchDeActiveCourseDetailsList();
				  modelAndView.addObject("courseImageList", courseImageList);
				  modelAndView.addObject("token", token);
				  modelAndView.addObject("userCount", dashboardDetails.get("userCount"));
				  modelAndView.addObject("courseCount", dashboardDetails.get("totalCourses"));
				  modelAndView.addObject("tpaCount", dashboardDetails.get("tpoCount"));
				  modelAndView.addObject("recruiterCount",  dashboardDetails.get("recruiterCount"));
				  modelAndView.addObject("notifications", List.of("New Course Added", "System Maintenance Scheduled"));
				  modelAndView.addObject("selloutTotal", 250000);
				  modelAndView.addObject("courses", courses);
				  modelAndView.addObject("mcqCourseList", mcqCourseList);
				  modelAndView.addObject("voucherList", voucherList);
				  modelAndView.addObject("activeCourseList", activeCourseList);
				  modelAndView.addObject("deactiveCourseList", deactiveCourseList);
				  modelAndView.setViewName("adminDashboard.html");
			  } else if (roleId.equals("LME"))  {
				  List<CourseStatus> activeCourseList=courseService.fetchActiveCourseDetailsList();
				  List<Voucher> voucherList=courseService.fetchVoucherList();
				  List<EnquiryFollowup> leadEnqList=leadService.fetchEnqList();
				  List<FollowUpList> followupList=leadService.fetchFollowupList();
				  modelAndView.addObject("token", token);
				  modelAndView.addObject("activeCourseList", activeCourseList);
				  modelAndView.addObject("voucherList", voucherList);
				  modelAndView.addObject("leaddatanew", leadEnqList);
				  modelAndView.addObject("followupList", followupList);
				  modelAndView.setViewName("leadDashboard.html");

			  }
			} else {
				modelAndView.setViewName("redirect:/index.html");
			}
		} catch (Exception e) {
			// Handle the case where the token is not in the expected format
			modelAndView.setViewName("redirect:/index.html"); // Redirect to an error page
		}
		return modelAndView;
	}

	///change-password
	@PostMapping("/change-password")
	public ResponseEntity<?> changePasswordEservices(HttpServletRequest req,@RequestBody ChangePassword changePassword ) throws Throwable{
		HashMap<String, String> resultMap = new HashMap<>();
		try {
		String token = req.getHeader(this.tokenHeader).substring(7);
		String user=jwtTokenUtil.getUsernameFromToken(token);
		
		String res= changepassRepo.changePasswordEServices(changePassword,user) ;
		resultMap.put("result", res);
		return new ResponseEntity<Object>(resultMap, HttpStatus.OK);
		}catch(ValidationException ve) {
			resultMap.put("status", HttpStatus.BAD_REQUEST.toString());
			resultMap.put("message", ve.getMessage());
		return new ResponseEntity<Object>(resultMap, HttpStatus.EXPECTATION_FAILED);
		}catch(Exception e) {
			e.printStackTrace();
			resultMap.put("status", HttpStatus.BAD_REQUEST.toString());
			resultMap.put("message", "Somthing went wrong "+e.getMessage());
		return new ResponseEntity<Object>(resultMap, HttpStatus.EXPECTATION_FAILED);
		}
	}
	

	@PostMapping("/admin/save-user")
    public ResponseEntity<?> saveUser(@RequestBody UserRequestDTO userRequest) {
        try {
        	courseService.saveUser(userRequest);
            return ResponseEntity.ok("User saved successfully!");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error: " + e.getMessage());
        }
    }
	
	@PostMapping("/users/upload-csv")
    public ResponseEntity<String> uploadUsers(@RequestBody List<UserDTO> users) {
		courseService.insertUserDetailsCSV(users);
        users.forEach(user -> {
            System.out.println("User: " + user.getUserName() + " | Email: " + user.getEmail());
        });
        return ResponseEntity.ok("Uploaded " + users.size() + " users successfully!");
    }

	
	@PostMapping(path = "/questions/upload-csv", consumes = "application/json", produces = "application/json")
    public ResponseEntity<Map<String, Object>> upload(@RequestBody List<QuestionDTO> rows) {
        if (rows == null || rows.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "ok", false,
                    "error", "Empty payload"
            ));
        }

        int inserted = courseService.saveFromCsvDtos(rows);

        Map<String, Object> res = new HashMap<>();
        res.put("ok", true);
        res.put("inserted", inserted);
        res.put("received", rows.size());
        return ResponseEntity.ok(res);
    }
	
	
	@PostMapping("/profile/update-json")
	public ResponseEntity<?> updateProfileJson(@RequestBody UserProfileDTO dto) {
		System.out.println( dto.getEmail());
		courseService.updateProfile(dto) ;
	    return ResponseEntity.ok("Profile updated successfully");
	}

	
	@GetMapping("/assessment")
	public String assessment(@RequestParam("mcqId") String mcqId,
	                         @RequestParam("moduleNo") String moduleNo,
	                         HttpServletRequest request,
	                         Model model) {

		String authHeader = request.getHeader("Authorization");

		if (authHeader != null && authHeader.startsWith("Bearer ")) {
		    String token = authHeader.substring(7); // remove "Bearer "
		    String userId = jwtTokenUtil.getUsernameFromToken(token);
		    System.out.println("✅ User ID from token: " + userId);
		    model.addAttribute("userId", userId);
		    model.addAttribute("token", token);
		} else {
		    System.out.println("⚠️ Authorization header missing or invalid");
		    model.addAttribute("userId", "NA");
		}
	    List<QuestionDTO> questions = courseService.fetchQuestionList(mcqId, moduleNo);
	    model.addAttribute("questions", questions);
	    model.addAttribute("testName", "Java Test");
	    model.addAttribute("mcqId", mcqId);
	    model.addAttribute("courseId", mcqId);
	    model.addAttribute("moduleNo",moduleNo);
	    return "assessment"; // returns assessment.html
	}
	
	
	
	@PostMapping("/save-voucher")
	public ResponseEntity<?> saveVoucher(@RequestBody Voucher voucher,
	                                     @RequestHeader("Authorization") String authHeader) {
		HashMap<String, String> resultMap = new HashMap<>();
		try {
	        String token = authHeader.replace("Bearer ", "");
	        String adminUser = jwtTokenUtil.getUsernameFromToken(token);
	        System.out.println("Voucher issued by: " + adminUser);

			 String datePart = new SimpleDateFormat("yyyyMMdd").format(new Date());
		     String randomPart = String.format("%03d", (int) (Math.random() * 999));
		     String voucherCode="VCHR" + datePart + "_" + randomPart;
		     
		     voucher.setVoucherCode(voucherCode);
	        int status= courseService.saveVoucher(voucher,adminUser);
	        
	        if(status==1) {
		        resultMap.put("status", "SUCCESS");
		        resultMap.put("message", voucherCode);
		        return new ResponseEntity<Object>(resultMap, HttpStatus.OK);
	        } else throw new ValidationException("Voucher not Generated Successfully!");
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


}