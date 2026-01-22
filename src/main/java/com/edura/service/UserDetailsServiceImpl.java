package com.edura.service;

import java.util.HashSet;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.edura.jwt.AuthRequestContext;
import com.edura.md5.MD5PasswordEncoder;
import com.edura.sha.SHAPasswordEncoder;

import jakarta.mail.MessagingException;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
	@Autowired
	private UserUtil userUtil;

	@Bean(name = "DBMD5PasswordEncoder")
	public MD5PasswordEncoder MD5PasswordEncoder() {
		return new MD5PasswordEncoder();
	}

	@Bean(name = "DBSHAPasswordEncoder")
	public SHAPasswordEncoder SHAPasswordEncoder() {
		return new SHAPasswordEncoder();
	}

	@Override
	@Transactional(readOnly = true)
	public UserDetails loadUserByUsername(String username) {
		
		 String password =null;
		String callFrom = AuthRequestContext.getCallFrom();

	   
		
       password = userUtil.finduserByUsername(username,callFrom);
        
		  
		
		/*String salt ="xyz";
	    salt = SHAPasswordEncoder().encode(salt);
		password = salt + password;
		password = SHAPasswordEncoder().encode(password); 
		*/
		password = SHAPasswordEncoder().encode(password);
		if (username == null || password == null)
			throw new UsernameNotFoundException(username);

		Set<GrantedAuthority> grantedAuthorities = new HashSet<>();
		/*return new org.springframework.security.core.userdetails.User(username, 
				 SHAPasswordEncoder().encode(password),
				grantedAuthorities);*/
		
		return new org.springframework.security.core.userdetails.User(username, 
				 password,
				grantedAuthorities);
	}

	public String validateUser(String callFrom,String userid) throws Exception {
		
		return userUtil.generateOTP(callFrom,userid);
	}

	public String fetchUserType(String userId) {
		// TODO Auto-generated method stub
		return userUtil.fetchUsertype(userId);
	}

	public String verifyOTP(String otp, String userid) {
		// TODO Auto-generated method stub
		return userUtil.getVerifyOTP(otp,userid);
	}

}
