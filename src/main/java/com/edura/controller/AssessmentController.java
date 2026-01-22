package com.edura.controller;

//src/main/java/com/acme/web/AssessmentController.java
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.edura.model.AssessmentRow;
import com.edura.model.AssessmentSummaryResponse;
import com.edura.service.AssessmentRepository;

import java.util.List;

@RestController
@RequestMapping("/assessment")
public class AssessmentController {

 private final AssessmentRepository repo;

 public AssessmentController(AssessmentRepository repo) {
     this.repo = repo;
 }

 @GetMapping("/summary/{courseId}")
 public ResponseEntity<AssessmentSummaryResponse> getSummary(
         @PathVariable String courseId,
         Authentication auth // assumes Spring Security; otherwise pass userId as query param
 ) {
     // Derive the user from the token/principal
     String userId = auth != null ? auth.getName() : null;
     if (userId == null) return ResponseEntity.status(401).build();

     List<AssessmentRow> items = repo.findByCourseAndUser(courseId, userId);
     AssessmentSummaryResponse resp = new AssessmentSummaryResponse();
     resp.setCourseId(courseId);
     resp.setCourseTitle(repo.fetchCourseTitle(courseId));
     resp.setItems(items); // may be empty → frontend shows "No assessment scheduled"
     return ResponseEntity.ok(resp);
 }

 // Optional scorecard endpoint (PDF/HTML)
 @GetMapping("/scorecard/{assessmentId}")
 public ResponseEntity<?> scorecard(@PathVariable Long assessmentId) {
     // Generate/return scorecard (HTML view, PDF stream, or redirect)
     // Placeholder:
     return ResponseEntity.ok("Scorecard for assessmentId=" + assessmentId);
 }
}

