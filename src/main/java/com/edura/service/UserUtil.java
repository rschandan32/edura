package com.edura.service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;

@Service
public class UserUtil {

	@Autowired
	@Qualifier("jdbcViis")
	private JdbcTemplate jdbcTemplate;

	@Autowired
	GmailOtpService svc;
	
	public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public String finduserByUsername(String username, String callFrom) {
		String password;
		try {
			
			if(callFrom==null) {
				 String sql="SELECT " 
					+ " CASE   WHEN email_otp IS NOT NULL  AND email_otp_generatedon >= NOW() - INTERVAL '5 minutes' THEN otpaspassword ELSE user_pwd "
				    + "    END AS effective_password " + "FROM users WHERE user_id = ?  ";
						 password = jdbcTemplate.queryForObject(sql,new Object[] {username},
						 String.class);
			}else if(callFrom.equals("3")) {
				String sql = "SELECT user_pwd FROM users where user_id =? ";
				password = jdbcTemplate.queryForObject(sql,new Object[] {username}, String.class);
			} else {
				String sql = "SELECT otpaspassword FROM users where user_id =? ";
				password = jdbcTemplate.queryForObject(sql,new Object[] {username}, String.class);
			}
			
			/*
			 * // String sql = "SELECT user_pwd FROM users where user_id =? ";
			 * 
			 * String sql="SELECT " +
			 * " CASE   WHEN email_otp IS NOT NULL  AND email_otp_generatedon >= NOW() - INTERVAL '5 minutes' THEN otpaspassword ELSE user_pwd "
			 * + "    END AS effective_password " + "FROM users WHERE user_id = ?  ";
			 * password = jdbcTemplate.queryForObject(sql,new Object[] {username},
			 * String.class);
			 */
		} catch (EmptyResultDataAccessException e) {
			return null;
		}
		return password;

	}

	
	@SuppressWarnings("null")
	public String generateOTP(String callFrom,String userId) throws Exception, MessagingException {
		
		String otp=getSaltString(5);
		String otpAsPass = sha256(otp);
		int count =0;
		
		try {
		String sqlcheck = "SELECT count(*) FROM users where user_id =? ";
		count = jdbcTemplate.queryForObject(sqlcheck,new Object[] {userId}, Integer.class);
		
		} catch(Exception e) {
			count=0;
		}
		if (count == 0 && (callFrom.equals("0") || callFrom.equals("1"))) {
			String sql = "INSERT INTO users (user_id,user_pwd, email_otp,otpaspassword,active) VALUES (?, ?, ?, ?,false)";
			int a = jdbcTemplate.update(sql, userId,otp, otp,otpAsPass);
			String sql1="INSERT INTO USER_INFO (user_id,org_code) VALUES (?,'OTH')";
			jdbcTemplate.update(sql1, userId);
		} else {
			String sql="UPDATE users SET  email_otp=?,otpaspassword=?,email_otp_generatedon=now()  WHERE user_id=?";
			jdbcTemplate.update(sql,otp,otpAsPass,userId);
		}
		
		//svc.sendOtp(userId,otp);
		
		return otp;
	}

	
	private String getSaltString(int saltLength) {
		String SALTCHARS = "6745343456677889455412354726784567890";
		StringBuilder salt = new StringBuilder();
		Random rnd = new Random();
		while (salt.length() < (saltLength+1)) { 
			int index = (int) (rnd.nextFloat() * SALTCHARS.length());
			salt.append(SALTCHARS.charAt(index));
		}
		String saltStr = salt.toString();
		return saltStr;
	}
	 public static String sha256(String input) {
	        try {
	            MessageDigest md = MessageDigest.getInstance("SHA-256");
	            byte[] hash = md.digest(input.getBytes());

	            // Convert byte array into hex string
	            StringBuilder hexString = new StringBuilder();
	            for (byte b : hash) {
	                String hex = Integer.toHexString(0xff & b);
	                if (hex.length() == 1) hexString.append('0');
	                hexString.append(hex);
	            }
	            return hexString.toString();

	        } catch (NoSuchAlgorithmException e) {
	            throw new RuntimeException(e);
	        }
	    }

	 public String fetchUsertype(String userId) {
			String sqlcheck = "SELECT user_type FROM users where user_id =? ";
			return jdbcTemplate.queryForObject(sqlcheck,new Object[] {userId}, String.class);
	 }

	 public String getVerifyOTP(String otp, String userid) {
		
		 String query="select count(*) from users where email_otp=? and  user_id=? ";
		 
		 int found=jdbcTemplate.queryForObject(query,new Object[] {otp,userid}, Integer.class);
		 if(found>0) {
			 
			    String sql="UPDATE users SET  active=true  WHERE user_id=?";
				jdbcTemplate.update(sql,userid);
			 
			 return "Y";
		 }else
		    return "N";
	 }
}
