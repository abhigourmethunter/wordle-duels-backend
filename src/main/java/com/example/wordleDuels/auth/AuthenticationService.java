package com.example.wordleDuels.auth;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.wordleDuels.entity.Role;
import com.example.wordleDuels.entity.User;
import com.example.wordleDuels.repository.UserRepository;
import com.example.wordleDuels.service.JwtService;

@Service
public class AuthenticationService {

	private final UserRepository repo;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;
	private final AuthenticationManager authManager;
	

	public AuthenticationService(UserRepository repo, PasswordEncoder passwordEncoder, JwtService jwtService,
			AuthenticationManager authManager) {
		super();
		this.repo = repo;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
		this.authManager = authManager;
	}

	public RegistrationResponse register(RegisterRequest request) {
		if(repo.existsById(request.getUserName())) {
			return new RegistrationResponse(false, "Username already exists");
		}
		
		User user = User.builder()
				.userName(request.getUserName())
				.password(passwordEncoder.encode(request.getPassword()))
				.firstName(request.getFirstName())
				.lastName(request.getLastName())
				.email(request.getEmail())
				.role(Role.USER)
				.elo(500)
				.build();
		
		repo.save(user);
		
		return new RegistrationResponse(true, "Registration Successful !!!");
		/*
		String jwtToken = jwtService.generateToken(user);
		return AuthenticationResponse.builder()
				.token(jwtToken)
				.build();
		*/
	}

	public AuthenticationResponse authenticate(AuthenticationRequest request) {
		authManager.authenticate(
			new UsernamePasswordAuthenticationToken(
				request.getUserName(),
				request.getPassword()
			)
		);
		
		User user = repo.findByUserName(request.getUserName()).orElseThrow();
		String jwtToken = jwtService.generateToken(user);
		return AuthenticationResponse.builder()
				.token(jwtToken)
				.build();
	}
	
	public AuthenticationResponse logout(String userName) {
		
        return AuthenticationResponse.builder()
                .token(userName)
                .build();
	}
}
