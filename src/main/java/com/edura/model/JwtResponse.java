package com.edura.model;

public class JwtResponse {
	
	private String token;
	private String roleId;

	
	
	public JwtResponse(String token,String roleId) {
		super();
		this.token = token;
		this.roleId=roleId;
	}
	
	




	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public String getRoleId() {
		return roleId;
	}

	public void setRoleId(String roleId) {
		this.roleId = roleId;
	}

	




	

}
