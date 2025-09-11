package com.example.demo.Controllers;

import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.LoginRequest;
import com.example.demo.entities.User;
import com.example.demo.services.AuthService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {
		private final AuthService authService;

		public AuthController(AuthService authService) {
			super();
			this.authService = authService;
		}
		
		@PostMapping("/login")
		public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest, HttpServletResponse res){
			try {			User user = authService.authenticate(loginRequest.getUsername(),loginRequest.getPassword());
			String token = authService.GenerateToken(user);			
			Cookie cookie = new Cookie("authToken",token );
			cookie.setHttpOnly(true);
			cookie.setSecure(false);
			cookie.setPath("/");
			cookie.setMaxAge(3600000);
			cookie.setDomain("localhost");
			res.addCookie(cookie);		
			res.addHeader("Set-Cookie",String.format("authToken=%s; HttpOnly; Path=/; Max-age=3600; SameSite=none;",token));
			 
			Map<String, Object> responseBody = new HashMap<>();
			responseBody . put ("message", "Login successful");
			responseBody .put ("role", user.getRole() .name());
			responseBody . put ("username", user.getUsername());
			return ResponseEntity.ok(responseBody);
			
			
		}catch (Exception e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error" ,e.getMessage()));
		}
		}
		
}
