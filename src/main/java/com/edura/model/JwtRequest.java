package com.edura.model;

public class JwtRequest {
	
	String email;
	String password;
	String captcha;
	String callFrom;

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}


	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}
	
	public JwtRequest() {
		
	}

	public String getCaptcha() {
		return captcha;
	}

	public void setCaptcha(String captcha) {
		this.captcha = captcha;
	}

	public String getCallFrom() {
		return callFrom;
	}

	public void setCallFrom(String callFrom) {
		this.callFrom = callFrom;
	}

	public JwtRequest(String email, String password,String captcha) {
		super();
		this.email = email;
		this.password = password;
		this.captcha = captcha;
	}

	@Override
	public String toString() {
		return "JwtRequest [email=" + email + ", password=" + password + ", captcha=" + captcha + "]";
	}


}
