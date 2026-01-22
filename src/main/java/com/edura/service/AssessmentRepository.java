package com.edura.service;


import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.edura.model.AssessmentRow;

import java.util.List;

@Repository
public class AssessmentRepository {

 private final JdbcTemplate jdbcTemplate;

 public AssessmentRepository(JdbcTemplate jdbcTemplate) {
     this.jdbcTemplate = jdbcTemplate;
 }

 private static final RowMapper<AssessmentRow> ROW_MAPPER = (rs, i) -> {
     AssessmentRow r = new AssessmentRow();
     r.setAssessmentId(rs.getLong("assessment_id"));
     r.setCourseName(rs.getString("coursename"));
     r.setAssessmentNo(rs.getString("assessmentno"));
     r.setTotalScore((Integer) rs.getObject("total_score"));
     r.setObtainedScore((Integer) rs.getObject("obtained_score"));
     r.setAttemptOn(rs.getTimestamp("attempt_on"));
     r.setStatus(rs.getString("status"));
     return r;
 };

 public List<AssessmentRow> findByCourseAndUser(String courseId, String userId) {
     // courseId here is your mcqset_id (e.g., "SE-488548"). If your
     // design uses a different mapping, adjust the WHERE clause.
     String sql =
         "select a.id as assessment_id, " +
         "       (select c.title from courses c where c.id = a.mcqset_id) as coursename, " +
         "       a.course_module_for as assessmentno, " +
         "       a.total_score, a.obtained_score, a.attempt_on, " +
         "       case when a.active = 'N' then 'Done' when a.active = 'Y' then 'Due' end as status " +
         "from user_assessment a " +
         "where a.mcqset_id = ? and a.user_id = ? " +
         "order by a.course_module_for::int nulls last";
     return jdbcTemplate.query(sql, ROW_MAPPER, courseId, userId);
 }

 public String fetchCourseTitle(String courseId) {
     String sql = "select title from courses where id = ?";
     List<String> list = jdbcTemplate.query(sql,
         (rs, i) -> rs.getString(1), courseId);
     return list.isEmpty() ? courseId : list.get(0);
 }
}
