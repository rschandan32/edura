package com.edura.service;

import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.json.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.edura.model.AnswerData;
import com.edura.model.Course;
import com.edura.model.CourseFormDTO;
import com.edura.model.CourseModule;
import com.edura.model.CourseModuleResponse;
import com.edura.model.CourseProgressDTO;
import com.edura.model.CoursePurchaseDTO;
import com.edura.model.CourseReadMoreDto;
import com.edura.model.CourseStatus;
import com.edura.model.ModuleRow;
import com.edura.model.Organization;
import com.edura.model.QuestionDTO;
import com.edura.model.UserDTO;
import com.edura.model.UserProfileDTO;
import com.edura.model.UserRequestDTO;
import com.edura.model.Voucher;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
@Service
public class CourseServiceImpl implements CourseService {

	@Autowired
    private JdbcTemplate jdbcTemplate;

	 @Autowired
	  private ObjectMapper objectMapper;
	 
    @Override
    public List<Course> courseList() {
        try {
			//String sql = "SELECT id, title, price, image_path, instructor, duration, batch_size FROM courses where (id LIKE 'SE-%'  OR id LIKE 'IT-%') ";
			String sql = "SELECT a.id, a.title, a.price, a.image_path, a.instructor, a.duration, a.batch_size,a.course_type ,to_char(ct.start_date,'dd-mm-yyyy') as startDate FROM courses a left join course_trck ct on a.id=ct.course_id  where a.active='Y' ";
			//String sql = "SELECT a.id, a.title, a.price, a.image_path, a.instructor, a.duration, a.batch_size,ct.milestone_completed  FROM courses a,course_trck ct where a.id=ct.course_id and   (a.id LIKE 'SE-%' OR a.id LIKE 'C%') ";
			return jdbcTemplate.query(sql, new RowMapper<Course>() {
			    @Override
			    public Course mapRow(ResultSet rs, int rowNum) throws SQLException {
			        Course course = new Course();
			        course.setCourseId(rs.getString("id"));
			        course.setTitle(rs.getString("title"));
			        course.setPrice(rs.getBigDecimal("price"));
			        course.setImagePath(rs.getString("image_path"));
			        course.setInstructor(rs.getString("instructor"));
			        course.setDuration(rs.getString("duration"));
			        course.setBatchSize(rs.getString("batch_size"));
			        course.setCourseType(rs.getString("course_type"));
			        course.setStartDate(rs.getString("startDate"));
			        return course;
			    }
			});
		} catch (DataAccessException e) {
			e.printStackTrace();
			return null;
		}
        
    }



	@Override
	public List<CoursePurchaseDTO> fetchAllPurchases(String userId) {

		ObjectMapper mapper = new ObjectMapper();
        try {
			
        /*	String sql="with t1 as ( "
        			+ "SELECT DISTINCT cp.user_id, c.id AS course_id, c.title AS course_title,   "
        			+ " c.image_path, to_char(cp.purchase_date,'DD-MM-YYYY') as purchase_date , cp.price_paid, cp.payment_method,   "
        			+ "  case when ua.active='Y'  then ua.mcqset_id else null end as mcqset_id FROM course_purchases cp   "
        			+ " JOIN courses c ON cp.course_id = c.id   "
        			+ " JOIN users u ON cp.user_id = u.user_id LEFT JOIN user_assessment ua on  ua.user_id = u.user_id and c.id =ua.course_id  "
        			+ " where u.user_id=? and c.active='Y' "
        			+ ") select t1.*, (select ass.course_module_for from user_assessment ass where ass.mcqset_id=t1.mcqset_id and ass.active='Y' and ass.user_id=? "
        			+ " order by assessment_scheduled_on asc limit 1) as course_module_for from t1"; */
        	
        	String sql="select cp.user_id,cp.course_id,c.title AS course_title, c.image_path, "
        			+ "to_char(cp.purchase_date,'DD-MM-YYYY') as purchase_date , cp.price_paid, cp.payment_method , "
        			+ "(select ua.mcqset_id from user_assessment ua where ua.active='Y' and ua.user_id=cp.user_id  and ua.course_id=cp.course_id order by ua.course_module_for::int asc limit 1) as mcqset_id, "
        			+ "(select ua.course_module_for from user_assessment ua where ua.active='Y' and ua.user_id=cp.user_id  and ua.course_id=cp.course_id order by ua.course_module_for::int asc limit 1) as course_module_for,ct.isCourseCopleted "
        			+ "from course_purchases cp left JOIN courses c ON cp.course_id = c.id left join course_trck ct on cp.course_id=ct.course_id  where cp.user_id=?  ";
        	
			return jdbcTemplate.query(sql, new Object[] {userId}, (rs, rowNum) -> {
			    CoursePurchaseDTO dto = new CoursePurchaseDTO();
			    dto.setUserId(rs.getString("user_id"));
			    dto.setCourseId(rs.getString("course_id"));
			    dto.setCourseTitle(rs.getString("course_title"));
			    dto.setImagePath(rs.getString("image_path"));
			    dto.setPurchaseDate(rs.getString("purchase_date"));
			    dto.setPricePaid(rs.getDouble("price_paid"));
			    dto.setPaymentMethod(rs.getString("payment_method"));
			    dto.setMcqsetId(rs.getString("mcqset_id"));
			    dto.setModuleNo(rs.getString("course_module_for"));
			    dto.setIsCourseCompleted(rs.getString("isCourseCopleted"));
			    return dto;
			});
		} catch (DataAccessException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return null;
		}
    
	
	}



	@Override
	public UserProfileDTO fetchUserProfile(String user) {
		UserProfileDTO dto = new UserProfileDTO(); 
		try {
			String sql = "SELECT u.user_id, u.user_name AS name,ui.mobile, ui.user_type, ui.photo, ui.course,ui.stream,ui.sem FROM users u LEFT JOIN user_info ui ON u.user_id = ui.user_id WHERE u.user_id = ? ";
			   
			   
			   return jdbcTemplate.queryForObject(sql, new Object[] {user}, (rs, rowNum) -> {
				   
				   dto.setUserId(rs.getString("user_id"));
			       dto.setName(rs.getString("name"));
			       dto.setEmail(rs.getString("user_id"));
			       dto.setMobile(rs.getString("mobile"));
			       dto.setUserType(rs.getString("user_type"));
			       byte[] photoBytes = rs.getBytes("photo");
		            if (photoBytes != null && photoBytes.length > 0) {
		            	dto.setPhoto(Base64.getEncoder().encodeToString(photoBytes));
		            } else {
		            	dto.setPhoto(null);
		            }
			       dto.setCourse(rs.getString("course"));
			       dto.setStream(rs.getString("stream"));
			       dto.setSemester(rs.getString("sem"));
			        return dto;
			    });
		   } catch (DataAccessException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			  dto.setUserId(user);
			  return dto;
		   }    

  }


	



	@Override
	public CourseModuleResponse getCourseModules(String courseId) {

		 String sql = "SELECT a.title, a.duration, b.modules,c.milestone_completed , to_char(c.start_date,'DD-MM-YYYY') as start_date "
		 		+ " FROM courses a JOIN course_details b ON a.id = b.course_id left join course_trck c  on  a.id = c.course_id  WHERE b.course_id = ?";
		 

		        return jdbcTemplate.queryForObject(sql, new Object[]{courseId}, (rs, rowNum) -> {
		            CourseModuleResponse resp = new CourseModuleResponse();
		            resp.setTitle(rs.getString("title"));       // use column alias 'title'
		            resp.setDuration(rs.getString("duration")); // and 'duration'
		            resp.setModuleCompleted(rs.getString("milestone_completed")) ;
		            resp.setCourseStartDate(rs.getString("start_date"));
		            String modulesJson = rs.getString("modules");
		            List<CourseModule> modules = null;
					try {
						modules = objectMapper.readValue(
						        modulesJson,
						        new TypeReference<List<CourseModule>>() {}
						);
					} catch (JsonMappingException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					} catch (JsonProcessingException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
		            resp.setModules(modules);
		            return resp;
		        });
		    }

	@Override
    @Transactional
	public void createCourse(CourseFormDTO dto) throws Exception {
		
		     String courseId= generateCourseId(dto.getProgramType());
		   // Save course
             saveCourse(dto,courseId);
             // Save course details (JSON modules)
             saveCourseDetails(dto,courseId);
             
             saveCourseTrackDetails(dto,courseId);
		
	}

	private void saveCourseTrackDetails(CourseFormDTO dto, String courseId) throws Exception {
		// TODO Auto-generated method stub
		
		System.out.println(dto.getModulesJson());
		 JSONArray arr = new JSONArray(dto.getModulesJson());
		 int moduleLength=arr.length();
		 
	     System.out.println("✅ Number of modules: " + arr.length());
		
	     SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
	     Date startDate = sdf.parse(dto.getCourse_startdate());
	     
		String query="INSERT INTO public.course_trck( course_id, start_date, total_modules, milestone_completed) VALUES (?, ?, ?, ?)";
		
		jdbcTemplate.update(query,
        		courseId,
        		startDate,
				moduleLength,
                0
        );
		
	}

	private String generateCourseId(String programType) {
		Random rand = new Random();
        int number = 100000 + rand.nextInt(900000); // ensures 6 digits
        System.out.println("Random 6-digit number: " + number);
		return programType+"-"+number;
	}



	private void saveCourseDetails(CourseFormDTO dto,String courseId) {
	       String sql = "INSERT INTO course_details (course_id, modules) VALUES (?, CAST(? AS JSONB))";
	        jdbcTemplate.update(sql,
	        		courseId,
	                dto.getModulesJson()
	        );
	    }


	private void saveCourse(CourseFormDTO dto,String courseId) {
		  String sql = "INSERT INTO courses (id, title, price, image_path, instructor, duration, batch_size) " +
                  "VALUES (?, ?, ?, ?, ?, ?, ?)";
     jdbcTemplate.update(sql,
    		 courseId,
             dto.getTitle(),
             dto.getPrice(),
             "/img/courses/"+dto.getImage_path(),
             dto.getInstructor(),
             dto.getDuration(),
             dto.getBatch_size()
     );
 }



	@Override
	public List<Organization> fetchAllOrgList() {
		String query="select org_code,org_name,org_city,org_type from  organization where active='Y'";
		 return jdbcTemplate.query(query, new RowMapper<Organization>() {
	            @Override
	            public Organization mapRow(ResultSet rs, int rowNum) throws SQLException {
	            	Organization org = new Organization();
	            	 org.setOrgCode(rs.getString("org_code"));
	            	 org.setOrgName(rs.getString("org_name"));
	            	 org.setOrgCity(rs.getString("org_city"));
	            	 org.setOrgType(rs.getString("org_type"));
	                return org;
	            }
	        });
	}



	@Override
	public HashMap<String, String> fetchCourseImageList() {
	    String query = "SELECT image_type, image_name FROM images WHERE active = 'Y'";
	    
	    List<Map<String, Object>> rows = jdbcTemplate.queryForList(query);
	    HashMap<String, String> imageMap = new HashMap<>();

	    if (rows.isEmpty()) {
	        // No data found - return empty map or put a default message
	        System.out.println("⚠️ No active images found in table.");
	        return imageMap;  // empty HashMap
	    }

	    for (Map<String, Object> row : rows) {
	        String type = (String) row.get("image_type");
	        String name = (String) row.get("image_name");
	        imageMap.put(name, type+"->"+name);
	    }
	    
	    return imageMap;
	}



	@Override
	public void saveUser(UserRequestDTO dto) {
		 
		System.out.println("DTO--------"+dto);
		
		if ("TPA".equalsIgnoreCase(dto.getUserType())) {
	            // Save TPA entity
	            // Save associated users also
	        } else if ("RECRUITER".equalsIgnoreCase(dto.getUserType())) {
	            // Save recruiter
	        } else if ("INDIVIDUAL".equalsIgnoreCase(dto.getUserType())) {
	            // Save student
	        }
		
	}



	@Override
	@Transactional
    public void insertUserDetailsCSV(List<UserDTO> users) {

        users.forEach(user -> {
            String userId = user.getEmail();  // ✅ user_id is email
            String mobile = user.getMobileNumber();

            // Check if user already exists
            String checkSql = "SELECT COUNT(*) FROM users u JOIN user_info ui ON u.user_id = ui.user_id " +
                              "WHERE u.user_id = ?";

            Integer count = jdbcTemplate.queryForObject(checkSql, Integer.class, userId);

            if (count != null && count > 0) {
                // ✅ Update existing record
                String updateUserSql = "UPDATE users SET user_name = ? WHERE user_id = ?";
                jdbcTemplate.update(updateUserSql, user.getUserName(), userId);

                String updateInfoSql = "UPDATE user_info SET course = ?, stream = ?, sem = ? WHERE user_id = ?";
                jdbcTemplate.update(updateInfoSql,
                        user.getCourse(),
                        user.getStream(),
                        user.getSemester(),
                        userId
                );

                System.out.println("🔄 Updated existing user: " + userId);

            } else {
                // ✅ Insert new record
                String insertUserSql = "INSERT INTO users(user_id, user_pwd, user_name) VALUES (?, '', ?)";
                jdbcTemplate.update(insertUserSql, userId, user.getUserName());

                String insertInfoSql = "INSERT INTO user_info(user_id, org_code, mobile, user_type, course, stream, sem) " +
                        "VALUES (?, 'OTH', ?, '1', ?, ?, ?)";
                jdbcTemplate.update(insertInfoSql,
                        userId,
                        user.getMobileNumber(),
                        user.getCourse(),
                        user.getStream(),
                        user.getSemester()
                );

                System.out.println("✅ Inserted new user: " + userId);
            }
        });
    }



	@Override
	public void updateProfile(UserProfileDTO dto) {
		
		 byte[] photoBytes =null;
		if (dto.getPhoto() != null && !dto.getPhoto().isEmpty()) {
		    String base64Data = dto.getPhoto();

		    // Strip "data:image/jpeg;base64," prefix if present
		    if (base64Data.contains(",")) {
		        base64Data = base64Data.substring(base64Data.indexOf(",") + 1);
		    }

		    photoBytes = Base64.getDecoder().decode(base64Data);
		    // save photoBytes into DB
		    
		   int b= jdbcTemplate.update(
	                "UPDATE user_info SET org_code = ?, mobile = ?, user_type = ?, course = ?, stream = ?, sem = ?, photo = ? WHERE user_id = ?",
	                
	                "OTH",
	                (dto.getMobile() == null ? "" : dto.getMobile()),
	                (dto.getUserType() == null ? "1" : dto.getUserType()),   
	                (dto.getCourse() == null ? "" : dto.getCourse() ),
	                (dto.getStream() == null ? "" : dto.getStream()),
	                (dto.getSemester() == null ? "0" : dto.getSemester()),
	                photoBytes,
	                dto.getEmail()
	            );  
		    
		    System.out.println("Profile updated with photo."+b);
		    
		} else {
		   int a= jdbcTemplate.update(
	                "UPDATE user_info SET org_code = ?, mobile = ?, user_type = ?, course = ?, stream = ?, sem = ? WHERE user_id = ?",
	                
	                "OTH",
	                (dto.getMobile() == null ? "" : dto.getMobile()),
	                (dto.getUserType() == null ? "1" : dto.getUserType()),  
	                (dto.getCourse() == null ? "" : dto.getCourse() ),
	                (dto.getStream() == null ? "" : dto.getStream()),
	                (dto.getSemester() == null ? "0" : dto.getSemester()),
	                dto.getEmail()
	            ); 
		   
		   System.out.println("Rows updated without photo: "+a);
		}
		    
		    jdbcTemplate.update(
	                "UPDATE users SET user_name = ? WHERE user_id = ?",
	                dto.getName(),dto.getEmail()
	            );
		    
		  
		    
		    
	}



	@Override
	public List<QuestionDTO> fetchQuestionList(String mcqsetId,String courseId) {
		
		String sql = "SELECT id, question_text, option_a, option_b, option_c, option_d " +
                "FROM questions WHERE mcqset_id = ? and modulenumber=?";

   return jdbcTemplate.query(sql,new Object[] {mcqsetId,courseId}, (rs, rowNum) -> {
       QuestionDTO q = new QuestionDTO();
       q.setId(rs.getLong("id"));
       q.setQuestionText(rs.getString("question_text"));
       q.setOptionA(rs.getString("option_a"));
       q.setOptionB(rs.getString("option_b"));
       q.setOptionC(rs.getString("option_c"));
       q.setOptionD(rs.getString("option_d"));
       return q;
       
   });
}



	@Override
	public List<AnswerData> fetchAnswerSheet(String mcqsetId, String moduleNo) {
		
		   String sql = "SELECT id, correct_answer FROM questions WHERE mcqset_id = ? and modulenumber=?";

	        return jdbcTemplate.query(sql, new Object[]{mcqsetId,moduleNo}, new RowMapper<AnswerData>() {
	            @Override
	            public AnswerData mapRow(ResultSet rs, int rowNum) throws SQLException {
	                AnswerData data = new AnswerData();
	                data.setQuestionId(rs.getString("id"));
	                data.setAnswer(rs.getString("correct_answer"));
	                data.setReview(false); // Default false for correct-answer list
	                return data;
	            }
	        });
	}



	@Override
	public HashMap<String, String> fetchDashBoardDetails() {
		
		String query="with t1 as (select (select count(*) from courses where active='Y' ) as totalCourses, case when user_type='USR' then 1 else 0 end as userscount, "
				+ "case when user_type='TPO' then 1 else 0 end as tpocount, "
				+ "case when user_type='RQT' then 1 else 0 end as reqtcount  from users  where active =true) "
				+ "select t1.totalCourses,sum(t1.userscount) as userscount, sum(tpocount) as tpocount , sum(reqtcount) as reqtcount from t1 group by totalCourses";
		
		 return jdbcTemplate.queryForObject(query, (rs, rowNum) -> {
		        HashMap<String, String> result = new HashMap<>();
		        result.put("totalCourses", rs.getString("totalCourses"));
		        result.put("userCount", rs.getString("userscount"));
		        result.put("tpoCount", rs.getString("tpocount"));
		        result.put("recruiterCount", rs.getString("reqtcount"));
		        return result;
		    });
	}



	@Override
	@Transactional
	public String buyCourseFromVoucher(String voucherCode, String courseId, String userId) throws Exception {
		
		int status=0;
		 if (voucherCode == null || voucherCode.equals("") ) {
           throw new Exception( "Invalid voucher code.");
         }
		 if (courseId == null || courseId.equals("") ) {
	           throw new Exception( "Invalid course Id.");
	         }
		 
		boolean isValidVoucher=isValidVoucher(voucherCode,courseId);
		
		if(isValidVoucher) {
			
			String sql = " INSERT INTO course_purchases (  user_id, course_id, purchase_date,  price_paid, payment_method, transaction_id, status ) VALUES (?, ?, now(), ?, ?, ?, ?) ";
			status=jdbcTemplate.update(sql,
				    userId, courseId, 0, "VOUCHER", voucherCode, "SUCCESS"
				);
		} else {
			throw new jakarta.validation.ValidationException("Invalid Voucher! Or Already redeemed!");
		}
		
		if(status>0) {
			
			//UPDATE voucher details after use
			String sql = " UPDATE course_voucher SET is_used = TRUE,  used_by = ?, used_on = current_timestamp WHERE voucher_code = ? ";

				int a=jdbcTemplate.update(sql, userId, voucherCode);

			
			return "Voucher redeemed successfully! You are now enrolled in the course.";
		} else {
			return "Faild to enrolled in the course.";
		}
			
	}
	



	private boolean isValidVoucher(String voucherCode,String courseId) {
	    String sql = "SELECT count(*)  " +
	                 "FROM course_voucher " +
	                 "WHERE voucher_code = ? AND course_id=? AND  is_used = false";

	    try {
	        int isAvailble= jdbcTemplate.queryForObject(sql, new Object[]{voucherCode,courseId},Integer.class );
	        if(isAvailble>0) {
	        	return true;
	        } else return false;
	    } catch (EmptyResultDataAccessException e) {
	        // No valid unused voucher found
	        return false;
	    } catch (Exception e) {
	        e.printStackTrace();
	        return false;
	    }
	
	}



	@Override
	public List<Voucher> fetchVoucherList() {
	    String sql = "SELECT v.voucher_code, v.course_id||'-[ '||c.title||' ]' as course_id, v.amount, v.issued_to, v.payment_mode, to_char(v.created_on,'DD/MM/YYYY') as created_on  "
	    		+ "FROM course_voucher v left join courses c  on v.course_id = c.id where v.is_used = false ORDER BY v.created_on DESC";

   return jdbcTemplate.query(sql, (rs, rowNum) -> {
       Voucher voucher = new Voucher();
       voucher.setVoucherCode(rs.getString("voucher_code"));
       voucher.setCourseId(rs.getString("course_id"));
       voucher.setAmount(rs.getDouble("amount"));
       voucher.setIssuedTo(rs.getString("issued_to"));
       voucher.setPaymentMode(rs.getString("payment_mode"));
       voucher.setIssuedOn(rs.getString("created_on"));
       return voucher;
   });
	}



	@Override
	public int saveVoucher(Voucher voucher, String adminUser) {
        String sql = "INSERT INTO course_voucher (voucher_code, course_id, amount, issued_to, payment_mode, created_on) VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";
   return jdbcTemplate.update(sql,
           voucher.getVoucherCode(),
           voucher.getCourseId(),
           voucher.getAmount(),
           voucher.getIssuedTo(),
           voucher.getPaymentMode());
		
	}






	public int updateMilestone(String courseId, int milestoneCompleted, String isCourseCompleted) {
	    String sql = "UPDATE course_trck SET milestone_completed = ?,  isCourseCopleted =?,  last_updated = CURRENT_TIMESTAMP WHERE course_id = ?";
	    return jdbcTemplate.update(sql, milestoneCompleted,isCourseCompleted, courseId);
	}


	@Override
	public CourseProgressDTO fetchCourseProgress(String courseId) {
	    String sql = "SELECT cd.course_id, cd.modules::text AS modules, ct.start_date, ct.milestone_completed  FROM course_details cd LEFT JOIN course_trck ct ON cd.course_id = ct.course_id WHERE cd.course_id = ? "; //AND ct.start_date <= CURRENT_DATE
    
	    return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {
	        CourseProgressDTO dto = new CourseProgressDTO();
	        dto.setCourseId(rs.getString("course_id"));
	        dto.setModules(rs.getString("modules")); // JSON text
	        dto.setStartDate(rs.getDate("start_date"));
	        dto.setMilestoneCompleted(rs.getInt("milestone_completed"));
	        return dto;
	    }, courseId);
	}



	@Override
	public List<CourseStatus> fetchActiveCourseDetailsList() {

	    String sql = "select c.id,c.title,jsonb_array_length(cd.modules) as total_module, ct.milestone_completed, to_char(ct.start_date,'DD-MM-YYYY') as startDate  "
	    		+ "from courses c left join course_details cd  on c.id = cd.course_id  left join course_trck ct on c.id=ct.course_id where c.active='Y' ";

   return jdbcTemplate.query(sql, (rs, rowNum) -> {
	   CourseStatus activeCourse = new CourseStatus();
	   activeCourse.setCourseId(rs.getString("id"));
	   activeCourse.setTitle(rs.getString("title"));
	   activeCourse.setTotalModule(rs.getString("total_module"));
	   activeCourse.setMileStoneCompleted(rs.getString("milestone_completed"));
	   activeCourse.setStartDate(rs.getString("startDate"));
       return activeCourse;
   });
	
	}



	@Override
	public void deactivateCourse(String courseId) {
		
		  String sql = "UPDATE courses set active='N' where id=?";
		  jdbcTemplate.update(sql, courseId);
	}



	@Override
	public List<CourseStatus> fetchDeActiveCourseDetailsList() {


	    String sql = "select c.id,c.title,ct.total_modules as total_module, ct.milestone_completed, to_char(ct.start_date,'DD-MM-YYYY') as startDate  from courses c left join course_trck ct on c.id=ct.course_id where c.active='N' ";

   return jdbcTemplate.query(sql, (rs, rowNum) -> {
	   CourseStatus activeCourse = new CourseStatus();
	   activeCourse.setCourseId(rs.getString("id"));
	   activeCourse.setTitle(rs.getString("title"));
	   activeCourse.setTotalModule(rs.getString("total_module"));
	   activeCourse.setMileStoneCompleted(rs.getString("milestone_completed"));
	   activeCourse.setStartDate(rs.getString("startDate"));
       return activeCourse;
   });
	
	
	}



	@Override
	public void deleteCourse(String courseId) {
		  String sql = "DELETE from  courses  where id=? and active='N'";
		  jdbcTemplate.update(sql, courseId);
		
	}



	

	    @Override
	    @Transactional
	    public int saveFromCsvDtos(List<QuestionDTO> rows) {
	        int inserted = 0;
	        
	        int skipped  = 0;

	        for (QuestionDTO dto : rows) {
	            // --- normalize & validate (mirror DB constraints) ---
	            String questionText = trimLen(nz(dto.getQuestionText()), 500);
	            String optionA      = trimLen(nz(dto.getOptionA()), 200);
	            String optionB      = trimLen(nz(dto.getOptionB()), 200);
	            String optionC      = trimLen(nz(dto.getOptionC()), 200);
	            String optionD      = trimLen(nz(dto.getOptionD()), 200);
	            String correct      = nz(dto.getCorrectAnswer()).trim().toUpperCase();
	            String mcqsetId     = trimLen(nz(dto.getMcqsetId()), 20); // course_id_serial_no
	            
	            int idx = mcqsetId.lastIndexOf("_");

	            String ide = mcqsetId.substring(0, idx);      // before last _
	            String moduleNo= mcqsetId.substring(idx + 1);

	            // minimal validity checks (same as client)
	            if (questionText.isEmpty()
	                    || optionA.isEmpty() || optionB.isEmpty() || optionC.isEmpty() || optionD.isEmpty()
	                    || !(correct.equals("A") || correct.equals("B") || correct.equals("C") || correct.equals("D"))) {
	                skipped++;
	                continue;
	            }

	          
	                // --- insert new ---
	                String insertSql =
	                        "INSERT INTO questions " +
	                        "(question_text, option_a, option_b, option_c, option_d, correct_answer, mcqset_id, moduleNumber) " +
	                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

	                jdbcTemplate.update(insertSql,
	                        questionText, optionA, optionB, optionC, optionD, correct, ide, moduleNo
	                );
	                inserted++;
	                System.out.println("✅ Inserted MCQ: [" + mcqsetId + "] " + questionText);
	           
	        }

	        System.out.printf("MCQ CSV Result → Inserted: %d,  Skipped: %d%n", inserted, skipped);
	        return inserted; // controller currently returns "inserted"; change if you want full stats
	    }

	    // --- helpers ---
	    private static String nz(String s) {
	        return (s == null) ? "" : s;
	    }

	    private static String trimLen(String s, int max) {
	        String t = nz(s).trim();
	        return (t.length() <= max) ? t : t.substring(0, max);
	    }



		@Override
	    public List<ModuleRow> fetchModulesByCourseId(String courseId) {
	        final String sql =
	            "SELECT elem.ordinality AS module_number, " +
	            "       elem.value->>'moduleName' AS module_name " +
	            "FROM course_details cd, " +
	            "     jsonb_array_elements(cd.modules) WITH ORDINALITY AS elem(value, ordinality) " +
	            "WHERE cd.course_id = ?  AND elem.ordinality NOT IN ( SELECT course_module_for::int   FROM user_assessment     WHERE course_id = ?  ) " +
	            "ORDER BY elem.ordinality";

	        return jdbcTemplate.query(
	            sql,
	            ps ->{ ps.setString(1, courseId);
	            ps.setString(2, courseId);},
	            (rs, i) -> new ModuleRow(rs.getInt("module_number"), rs.getString("module_name"))
	        );
	    }



		@Override
		public List<Course> mcqCourseList() {

	        try {
				String sql = "select id,title from courses where id in (select DISTINCT course_id from course_purchases) and  id in (select DISTINCT mcqset_id from questions)";
				return jdbcTemplate.query(sql, new RowMapper<Course>() {
				    @Override
				    public Course mapRow(ResultSet rs, int rowNum) throws SQLException {
				        Course course = new Course();
				        course.setCourseId(rs.getString("id"));
				        course.setTitle(rs.getString("title"));
				        return course;
				    }
				});
			} catch (DataAccessException e) {
				e.printStackTrace();
				return null;
			}
	        
	    
		}



		@Override
		public List<ModuleRow> fetchAssementModulesByCourseId(String courseId) {
	        final String sql ="SELECT  "
	        		+ "    elem.ordinality AS module_number, "
	        		+ "    elem.value->>'moduleName' AS module_name "
	        		+ "FROM course_details cd, "
	        		+ "     jsonb_array_elements(cd.modules) WITH ORDINALITY AS elem(value, ordinality) "
	        		+ "WHERE cd.course_id = ?"
	        		+ "  AND elem.ordinality::int IN ( "
	        		+ "        SELECT DISTINCT modulenumber::int "
	        		+ "        FROM questions  "
	        		+ "        WHERE mcqset_id = ? "
	        		+ "          AND modulenumber::int NOT IN ( "
	        		+ "                SELECT course_module_for::int "
	        		+ "                FROM user_assessment "
	        		+ "                WHERE course_id = ? "
	        		+ "          ) "
	        		+ "   ) "
	        		+ "ORDER BY elem.ordinality";

	        return jdbcTemplate.query(
	                sql,
	                ps -> {
	                    ps.setString(1, courseId);  // cd.course_id = ?
	                    ps.setString(2, courseId);  // mcqset_id = ?
	                    ps.setString(3, courseId);  // user_assessment.course_id = ?
	                },
	                (rs, i) -> new ModuleRow(
	                    rs.getInt("module_number"),
	                    rs.getString("module_name")
	                )
	            );
		    }



		@Override
		public void assignAssessment(String assCourseId, String assessmentNo) {
			
			List<String> enrollUserList = new ArrayList<>();

			String query = "select user_id from course_purchases where course_id=?";

			enrollUserList = jdbcTemplate.query(
			        query,
			        new Object[] { assCourseId },
			        (rs, i) -> rs.getString("user_id")
			);
			
			
			for (String userId : enrollUserList) {
				
				String qry="INSERT INTO user_assessment( user_id, course_id, mcqset_id, assessment_scheduled_on,  course_module_for) VALUES ( ?, ?, ?, now(), ?)";
				
				 jdbcTemplate.update(qry,userId,assCourseId, assCourseId,assessmentNo);
			}

		}



		@Override
		public void subminAssignmentScore(String courseId, String moduleNo, String userId, int total, int correctCount) {
			
			String sql=" UPDATE  user_assessment set attempt_on=now(), total_score=?,obtained_score=? , active='N' "
					+ "					 where user_id=? and mcqset_id=? and course_module_for=?";
			
			
			
			jdbcTemplate.update(sql,total,correctCount,userId,courseId, moduleNo );
		}



		@SuppressWarnings("deprecation")
		@Override
		public CourseReadMoreDto findByCourseId(String courseId) {
		    final String SQL = """
		            SELECT 
		              b.course_id         AS course_id,
		              a.title             AS title,
		              a.duration          AS duration,
		              a.image_path        AS image_path,
		              a.price             AS price,
		              b.modules::text     AS modules_json
		            FROM courses a
		            JOIN course_details b ON a.id = b.course_id
		            LEFT JOIN course_trck c ON a.id = c.course_id
		            WHERE b.course_id = ?
		            """;

		    final ObjectMapper mapper = new ObjectMapper()
		            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

		    try {
		        return jdbcTemplate.queryForObject(SQL, new Object[]{courseId}, (rs, rowNum) -> {
		            CourseReadMoreDto dto = new CourseReadMoreDto();
		            dto.setCourseId(rs.getString("course_id"));
		            dto.setTitle(rs.getString("title"));
		            dto.setDuration(rs.getString("duration"));
		            dto.setImagePath(rs.getString("image_path"));

		            // price can be INT/DECIMAL/NULL
		            Object priceObj = rs.getObject("price");
		            if (priceObj instanceof Number num) {
		                dto.setPrice(num.intValue());
		            } else {
		                dto.setPrice(null);
		            }

		            String modulesJson = rs.getString("modules_json");
		            if (modulesJson != null && !modulesJson.isBlank()) {
		                try {
		                    List<CourseModule> modules = mapper.readValue(
		                            modulesJson,
		                            new TypeReference<List<CourseModule>>() {}
		                    );
		                    dto.setModules(modules);
		                } catch (IOException ex) {
		                    throw new RuntimeException("Invalid modules JSON for course " + courseId, ex);
		                }
		            } else {
		                dto.setModules(Collections.emptyList());
		            }

		            return dto;
		        });
		    } catch (EmptyResultDataAccessException e) {
		        return null; // no course found
		    }
		}



		@Override
		public List<Course> courseListForUser(String user) {

	        try {
				String sql = "SELECT "
						+ "  a.id, a.title, a.price, a.image_path, a.instructor, a.duration, a.batch_size, "
						+ "  CASE "
						+ "    WHEN EXISTS ( "
						+ "      SELECT 1 "
						+ "      FROM course_purchases cp "
						+ "      WHERE cp.course_id = a.id "
						+ "        AND cp.user_id = ? "
						+ "    ) "
						+ "    THEN 'Y' ELSE 'N' "
						+ "  END AS isCoursePurchased, a.course_type,to_char(ct.start_date,'dd-mm-yyyy') as startDate  "
						+ "FROM courses a left join course_trck ct on a.id=ct.course_id  "
						+ "WHERE a.active = 'Y' ";
				return jdbcTemplate.query(sql,new Object[] {user}, new RowMapper<Course>() {
				    @Override
				    public Course mapRow(ResultSet rs, int rowNum) throws SQLException {
				        Course course = new Course();
				        course.setCourseId(rs.getString("id"));
				        course.setTitle(rs.getString("title"));
				        course.setPrice(rs.getBigDecimal("price"));
				        course.setImagePath(rs.getString("image_path"));
				        course.setInstructor(rs.getString("instructor"));
				        course.setDuration(rs.getString("duration"));
				        course.setBatchSize(rs.getString("batch_size"));
				        course.setIsPurchased(rs.getString("isCoursePurchased"));
				        course.setCourseType(rs.getString("course_type"));
				        course.setStartDate(rs.getString("startDate"));
				        return course;
				    }
				});
			} catch (DataAccessException e) {
				e.printStackTrace();
				return null;
			}
	        
	    
		}



		@Override
		public void updateModulesJson(String courseId, String modulesJson) {
		    String sql =
			        "INSERT INTO public.course_details (course_id, modules) " +
			        "VALUES (?, CAST(? AS jsonb)) " +
			        "ON CONFLICT (course_id) " +
			        "DO UPDATE SET modules = EXCLUDED.modules";

			    jdbcTemplate.update(sql, courseId, modulesJson);
			}

		


		 
	


	
}
