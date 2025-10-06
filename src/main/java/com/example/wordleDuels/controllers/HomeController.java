package com.example.wordleDuels.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.wordleDuels.entity.UserDto;
import com.example.wordleDuels.services.HomeService;

@RestController
@RequestMapping("/home")
public class HomeController {
	
	private final HomeService homeService;
	
	public HomeController(HomeService homeService) {
		super();
		this.homeService = homeService;
	}

	@GetMapping("/getUserDetails")
	public ResponseEntity<UserDto> getUserDetails() {		
		String userName = SecurityContextHolder.getContext().getAuthentication().getName();
		
		UserDto userDto = homeService.getUserDetails(userName);
		
	    if (userDto != null) {
	    	return ResponseEntity.ok(userDto);
	    }
	    return ResponseEntity.notFound().build();
	}
}
