package com.edura.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.edura.model.ChangePassword;

import jakarta.validation.ValidationException;
@Service
public class ChangePasswordServiceImpl implements ChangePasswordService {

	@Autowired
    private JdbcTemplate jdbcTemplate;
	
	@Override
	public String changePasswordEServices(ChangePassword changePassword, String user) {
		
		String sql = " UPDATE users SET user_pwd=?  WHERE user_id=? ";
		int a = jdbcTemplate.update(sql, changePassword.getNewpassword(),user);
		if(a>0)
		   return "Password Updated Successfully!";
		else 
			throw new ValidationException("Somthing went wrong!");
	}

}
