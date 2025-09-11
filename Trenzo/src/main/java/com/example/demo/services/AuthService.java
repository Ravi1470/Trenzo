package com.example.demo.services;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.LocalDateTime;
import java.util.Date;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.example.demo.entities.JWTToken;
import com.example.demo.entities.User;
import com.example.demo.repo.JwtTokenRepo;
import com.example.demo.repo.UserRepo;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Service
public class AuthService {
	
	private final Key SIGHING_KEY;
	private final UserRepo userRepo;
	private final JwtTokenRepo tokenRepo;
	private final BCryptPasswordEncoder passwordEncoder;
	
	public AuthService(UserRepo userRepo, JwtTokenRepo tokenRepo,@Value("${jwt.secret}") String JWTsecret) {
		this.userRepo = userRepo;
		this.tokenRepo = tokenRepo;
		this.passwordEncoder = new BCryptPasswordEncoder();
		
		if(JWTsecret.getBytes(StandardCharsets.UTF_8).length < 64) {
			throw new IllegalArgumentException("Jwtsecret must 64 bytes");
		}
		
		this.SIGHING_KEY = Keys.hmacShaKeyFor(JWTsecret.getBytes( StandardCharsets.UTF_8));
	}
	
	public User authenticate(String username, String password) {
		User user = userRepo.findByusername(username).orElseThrow(()-> new RuntimeException("Username is Invalid"));
		 
		if(!passwordEncoder.matches(password, user.getPassword())) {
			 throw new RuntimeException("Invalid Password");
		}
		
		return user;
	}
	
	public String GenerateToken(User user) {
		String token = null;
		LocalDateTime now = LocalDateTime.now();
		JWTToken excistingToken = tokenRepo.findByUserId(user.getUserId());
		if(excistingToken != null && now.isBefore(excistingToken.getExpiresAt())) {
			token = excistingToken.getToken();
		} else {
			token = generateNewToken(user);
			if(excistingToken != null) {
				tokenRepo.delete(excistingToken);
			}
			saveToken(user,token);
		}
		
		return token;
	}

	private String generateNewToken(User user) {
	String token = Jwts.builder()
				   .setSubject(user.getUsername())
				   .claim("role", user.getRole().name())
				   .setIssuedAt(new Date())
				   .setExpiration(n new Date(System.currentTimeMillis() + 3600000))
				   .signWith(SIGHING_KEY,SignatureAlgorithm.HS512)
				   .compact();
	return token;
	}

	private void saveToken(User user, String token) {
	 JWTToken jwtToken = new JWTToken(user, token, LocalDateTime.now().plusHours(1)); 
	 tokenRepo.save(jwtToken);
	}

	public boolean validtoken(String token) {
		// TODO Auto-generated method stub
		return false;
	}

}
