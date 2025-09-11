package com.example.demo.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.entities.User;

public interface UserRepo extends JpaRepository<User,Integer>
{
	Optional<User> findByusername(String userName);
	Optional<User> findByemail(String email);
}
