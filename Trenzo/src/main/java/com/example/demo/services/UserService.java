package com.example.demo.services;

import javax.management.RuntimeErrorException;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.entities.User;
import com.example.demo.repo.UserRepo;

@Service
public class UserService {

	private final UserRepo userRepo;
	private BCryptPasswordEncoder bCryptPasswordEncoder;
	
	public UserService(UserRepo userRepo) {
		this.userRepo = userRepo;
		this.bCryptPasswordEncoder = new BCryptPasswordEncoder();
	}
	
	public User registerUser(User user) {
		if(userRepo.findByusername(user.getUsername()).isPresent()) {
			 throw new RuntimeException("userName is already exist");
		}
		if(userRepo.findByemail(user.getEmail()).isPresent()) {
		  throw new RuntimeException("Email is already Exist");
		}
		user.setPassword(bCryptPasswordEncoder.encode(user.getPassword()));
		return userRepo.save(user);
	}
}
