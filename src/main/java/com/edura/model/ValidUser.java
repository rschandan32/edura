package com.edura.model;

public class ValidUser {

	
	private String user_id;
	private String captcha;
	private String status;
	private String salt;
	
	public ValidUser(String username, String captcha, String status,String salt) {
		// TODO Auto-generated constructor stub
		this.captcha = captcha;
		this.user_id = username;
		this.status = status;
		this.salt=salt;
	}
	public String getSalt() {
		return salt;
	}
	public void setSalt(String salt) {
		this.salt = salt;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}
	public String getCaptcha() {
		return captcha;
	}
	public void setCaptcha(String captcha) {
		this.captcha = captcha;
	}
}
