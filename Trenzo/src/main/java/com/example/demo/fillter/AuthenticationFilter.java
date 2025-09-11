package com.example.demo.fillter;

import java.io.IOException;
import java.util.Arrays;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.example.demo.repo.JwtTokenRepo;
import com.example.demo.services.AuthService;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
@WebFilter(urlPatterns = { "/api/* ", "/admin/*" })
public class AuthenticationFilter implements Filter  {
	private final Logger logger = LoggerFactory.getLogger(AuthenticationFilter.class);
	private final AuthService authService;
	private final JwtTokenRepo jwttokenRepo;
	
	private String AUTHRIZED_PATH = "http://localhost:5173";
	
	private String[] UNAUTHRIZED_PATHS = {
			"/api/users/register",
			"api/auth/login"
	};
	
	public AuthenticationFilter(AuthService authService, JwtTokenRepo jwttokenRepo) {
		super();
		System.out.println("Filter started");
		this.authService = authService;
		this.jwttokenRepo = jwttokenRepo;
	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		try {
			
			excuteFilterLogic(request,response,chain);
		}catch (Exception e) {
					}
		
	}

	private void excuteFilterLogic(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
		HttpServletRequest httpServletRequest = (HttpServletRequest) request;
		HttpServletResponse httpServletResponse = (HttpServletResponse) response;
		
		String requestURI = httpServletRequest.getRequestURI();
		
		if(Arrays.asList(UNAUTHRIZED_PATHS).contains(requestURI)) {
			chain.doFilter(request,response);	
			return;
		}
		
		if(httpServletRequest.getMethod().equalsIgnoreCase("OPTIONS")) {
			setCORSHeader(response);
			return;
		}
		
			String token = getTokkenfromCookies(httpServletRequest);
			if(token != null || !authService.validtoken(token)) {
				sendErrorResponse(httpServletResponse,httpServletResponse.SC_UNAUTHORIZED,"Unauthorized: Invalid token");
			}
			
		
		
	}

	private void sendErrorResponse(HttpServletResponse httpServletResponse, int scUnauthorized, String string) {
		
	}

	private String getTokkenfromCookies(HttpServletRequest httpServletRequest) {

		return null;
	}

	private void setCORSHeader(ServletResponse response) {
		
		
	}


	
	
	
	
	

}
