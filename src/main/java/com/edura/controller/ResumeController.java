package com.edura.controller;

import org.springframework.web.bind.annotation.*;

import com.edura.service.ResumeBuilderService;

@RestController
public class ResumeController {

    private final ResumeBuilderService resumeBuilderService;

    public ResumeController(ResumeBuilderService resumeBuilderService) {
        this.resumeBuilderService = resumeBuilderService;
    }

    @PostMapping("/resume/build")
    public String buildResume(@RequestParam String name,
                              @RequestParam String education,
                              @RequestParam String experience,
                              @RequestParam String skills) {
        return resumeBuilderService.buildResume(name, education, experience, skills);
    }
}
