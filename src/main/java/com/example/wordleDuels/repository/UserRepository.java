package com.example.wordleDuels.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import com.example.wordleDuels.entity.User;

public interface UserRepository extends JpaRepository<User, String>{
	
	Optional<User> findByUserName(String userName);
	
	@Modifying
	@Transactional
	@Query("UPDATE User u SET u.elo = u.elo + :n WHERE u.userName = :userName")
	void increaseEloBy(String userName, int n);
	
	@Modifying
	@Transactional
	@Query("UPDATE User u SET u.elo = u.elo - :n WHERE u.userName = :userName")
	void decreaseEloBy(String userName, int n);
	
	@Modifying
	@Transactional
	@Query("UPDATE User u SET u.shouldStart = u.shouldStart - 1 WHERE u.userName = :userName")
	void updateShouldStartForStarter(String userName);
	
	@Modifying
	@Transactional
	@Query("UPDATE User u SET u.shouldStart = u.shouldStart + 1 WHERE u.userName = :userName")
	void updateShouldStartForNotStarter(String userName);
}
