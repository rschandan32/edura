package com.edura.service;

import java.util.HashMap;
import java.util.List;


import com.edura.model.AnswerData;
import com.edura.model.Course;
import com.edura.model.CourseFormDTO;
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

public interface CourseService {

	public List<Course> courseList();

	public List<CoursePurchaseDTO> fetchAllPurchases(String userId);

	public UserProfileDTO fetchUserProfile(String user);

	public CourseModuleResponse getCourseModules(String courseId);

	public void createCourse(CourseFormDTO dto) throws Exception;

	public List<Organization> fetchAllOrgList();

	public HashMap<String, String> fetchCourseImageList();

	public void saveUser(UserRequestDTO userRequest);

	public void insertUserDetailsCSV(List<UserDTO> users);

	public void updateProfile(UserProfileDTO dto);

	public List<QuestionDTO> fetchQuestionList(String mcqsetId, String courseId);

	public List<AnswerData> fetchAnswerSheet(String mcqsetId,String moduleNo);

	public HashMap<String, String> fetchDashBoardDetails();

	public String buyCourseFromVoucher(String voucherCode, String courseId, String userId) throws Exception;

	public List<Voucher> fetchVoucherList();

	public int saveVoucher(Voucher voucher, String adminUser);

	public CourseProgressDTO fetchCourseProgress(String courseId);

	public int updateMilestone(String courseId, int milestoneCompleted, String isCourseCompleted);

	public List<CourseStatus> fetchActiveCourseDetailsList();

	public void deactivateCourse(String courseId);

	public List<CourseStatus> fetchDeActiveCourseDetailsList();

	public void deleteCourse(String courseId);

	public int saveFromCsvDtos(List<QuestionDTO> rows);

	public List<ModuleRow> fetchModulesByCourseId(String courseId);

	public List<Course> mcqCourseList();

	public List<ModuleRow> fetchAssementModulesByCourseId(String courseId);

	public void assignAssessment(String assCourseId, String assessmentNo);

	public void subminAssignmentScore(String courseId,String  moduleNo, String userId,int total, int correctCount);

	public CourseReadMoreDto findByCourseId(String courseId);

	public List<Course> courseListForUser(String user);

	public void updateModulesJson(String courseId, String modulesJson);
	
	
	
}
