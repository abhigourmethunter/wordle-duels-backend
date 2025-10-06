package com.example.wordleDuels.services;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.wordleDuels.entity.User;
import com.example.wordleDuels.entity.UserDto;
import com.example.wordleDuels.repository.UserRepository;

@Service
public class HomeService {
	
	private final UserRepository userRepo;
	
	public HomeService(UserRepository userRepo) {
		super();
		this.userRepo = userRepo;
	}

	public UserDto getUserDetails(String userName) {
		Optional<User> user = userRepo.findById(userName);
		
		if(user.isPresent()) {
			return UserDto.fromUser(user.get());
		}
		
		return null;
	}

}
