package com.edura.model;

public class AnswerData {

	private String questionId;
	private String answer;
	private boolean review; 
	
	public AnswerData() {
		super();
	}
	public String getQuestionId() {
		return questionId;
	}
	public void setQuestionId(String questionId) {
		this.questionId = questionId;
	}
	public String getAnswer() {
		return answer;
	}
	public void setAnswer(String answer) {
		this.answer = answer;
	}
	public boolean isReview() {
		return review;
	}
	public void setReview(boolean review) {
		this.review = review;
	}
	
	
	
}
