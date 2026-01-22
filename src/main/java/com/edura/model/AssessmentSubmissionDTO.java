package com.edura.model;


import java.util.List;

public class AssessmentSubmissionDTO {
    private List<AnswerDTO> answers;
    private String courseId;
    private String mcqsetId;
    private String moduleNo;
    // Getters & Setters
    public List<AnswerDTO> getAnswers() {
        return answers;
    }
    public void setAnswers(List<AnswerDTO> answers) {
        this.answers = answers;
    }

    public String getCourseId() {
        return courseId;
    }
    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public String getMcqsetId() {
        return mcqsetId;
    }
    public void setMcqsetId(String mcqsetId) {
        this.mcqsetId = mcqsetId;
    }
    

    public String getModuleNo() {
		return moduleNo;
	}
	public void setModuleNo(String moduleNo) {
		this.moduleNo = moduleNo;
	}


	// inner static class for answers
    public static class AnswerDTO {
        private String questionId;
        private String selectedAnswer;
        private boolean review;

        public String getQuestionId() {
            return questionId;
        }
        public void setQuestionId(String questionId) {
            this.questionId = questionId;
        }

        public String getSelectedAnswer() {
            return selectedAnswer;
        }
        public void setSelectedAnswer(String selectedAnswer) {
            this.selectedAnswer = selectedAnswer;
        }

        public boolean isReview() {
            return review;
        }
        public void setReview(boolean review) {
            this.review = review;
        }
        
    }
}

