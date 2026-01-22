package com.edura.jwt;

import java.io.IOException;
import java.io.Serializable;



import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtUnAuthorizedResponseAuthenticationEntryPoint implements AuthenticationEntryPoint, Serializable {

	private static final long serialVersionUID = -8970718410437077606L;
	@Value("${server.servlet.context-path}")
	private String contextPath;

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException authException) throws IOException {
		response.sendRedirect(contextPath+"/login");
		response.setContentType("application/json");
		response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
		response.getOutputStream()
				.println("{ \"error\": \"" + authException.getMessage() + "\","
						+ "\n \"maessage\": \"You would need to provide the Jwt Token to Access This resource" + "\","
						+ "\n \"status\": " + response.getStatus() + " }");

	}
}
