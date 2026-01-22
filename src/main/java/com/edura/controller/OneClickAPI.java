package com.edura.controller;

import java.util.HashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.edura.jwt.AuthRequestContext;
import com.edura.jwt.jwtUtil;
import com.edura.model.JwtRequest;
import com.edura.model.JwtResponse;
import com.edura.service.CourseService;
import com.edura.service.UserDetailsServiceImpl;

import jakarta.servlet.http.HttpServletRequest;

@RestController

public class OneClickAPI {


	@Autowired
	private AuthenticationManager authenticationManager;

	@Autowired
	private jwtUtil jwtTokenUtil;

	@Autowired
	private UserDetailsServiceImpl userDetailService;

	@Autowired
	CourseService courseService;
	
	   @GetMapping("/valid-user/{callFrom}/{userid}") 
       public ResponseEntity<?> generateSaltEfrroanalytics(@PathVariable String callFrom,@PathVariable String userid) {
               HashMap<String, String> resultMap = new HashMap<>();
               try {
            	       String otp = userDetailService.validateUser(callFrom,userid);            	     
                       resultMap.put("emailOtp", otp);
                       return new ResponseEntity<Object>(resultMap, HttpStatus.OK);
               } catch (Exception e) {
            	   e.printStackTrace();
                       resultMap.put("status", HttpStatus.BAD_REQUEST.toString());
                       resultMap.put("message", e.getMessage());
                       return new ResponseEntity<Object>(resultMap, HttpStatus.EXPECTATION_FAILED);
               }

       }
	
	   @GetMapping("/valid-user/verifyotp/{otp}/{userid}") 
       public ResponseEntity<?> verifyOTP(@PathVariable String otp,@PathVariable String userid) {
               HashMap<String, String> resultMap = new HashMap<>();
               try {
            	       String isVerified = userDetailService.verifyOTP(otp,userid);            	     
                       resultMap.put("isVerified", isVerified);
                       resultMap.put("status", "SUCCESS");
                       return new ResponseEntity<Object>(resultMap, HttpStatus.OK);
               } catch (Exception e) {
            	   e.printStackTrace();
                       resultMap.put("status", HttpStatus.BAD_REQUEST.toString());
                       resultMap.put("message", e.getMessage());
                       return new ResponseEntity<Object>(resultMap, HttpStatus.EXPECTATION_FAILED);
               }

       }
	
	
	@RequestMapping(value = "/auth", method = RequestMethod.POST)
	public ResponseEntity<?> createAuthenticationToken(@RequestBody JwtRequest request, HttpServletRequest httpRequest)
			throws Exception {

		String clientIpAddress = getClientIpAddress(httpRequest);
		String userId=request.getEmail();
		
		// 🔹 Set callFrom before authentication
	    AuthRequestContext.setCallFrom(request.getCallFrom());
		try {
			authenticate(request.getEmail(), request.getPassword());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid Credentials");
		}
		try {
			authenticate(userId, request.getPassword());
		}catch(Exception e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid Credentials");
		}
		
		final UserDetails userDetails = userDetailService.loadUserByUsername(userId);
		final String token = jwtTokenUtil.generateToken(userDetails);
		System.out.println("--token----"+token);
		
		//final List<String>  deviceList= validuserservice.getAttachedDevice(userId);
		//final Map<String,List<String>> deviceSensorList=validuserservice.getAttachedSensorWithDevice(deviceList);
		//validuserservice.updatecaptcha(request.getEmail());
		
		final String userType=userDetailService.fetchUserType(userId);
		
		 AuthRequestContext.clear();
		
		return ResponseEntity.ok(new JwtResponse(token,userType));
		

	}

	private String getClientIpAddress(HttpServletRequest request) {
		String xForwardedForHeader = request.getHeader("X-Forwarded-For");
		if (xForwardedForHeader == null) {
			return request.getRemoteAddr();
		}
		return xForwardedForHeader.split(",")[0].trim();
	}
   
	public void authenticate(String username, String password) throws Exception {
		UserDetails userDetails = userDetailService.loadUserByUsername(username);
		UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(
				userDetails, password, userDetails.getAuthorities());

		try {
			authenticationManager.authenticate(usernamePasswordAuthenticationToken);
		} catch (DisabledException e) {
			throw new Exception("USER_DISABLED", e);
		} catch (BadCredentialsException e) {
			throw new Exception("INVALID_CREDENTIALS", e);
		}

	}
	// /fetch-course-module

}
