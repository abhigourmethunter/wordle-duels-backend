package com.example.wordleDuels.entity;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "_user")
public class User implements UserDetails{

	public User(String userName, Integer elo, String firstName, String lastName, String email, String password,
			Role role) {
		super();
		this.userName = userName;
		this.elo = elo;
		this.firstName = firstName;
		this.lastName = lastName;
		this.email = email;
		this.password = password;
		this.role = role;
		this.shouldStart = 0;
	}

	public User() {
		super();
	}

	@Id
	private String userName;

	private Integer elo;
	public Integer getElo() {
		return elo;
	}

	public void setElo(Integer elo) {
		this.elo = elo;
	}

	public Role getRole() {
		return role;
	}

	public void setRole(Role role) {
		this.role = role;
	}

	private String firstName;
	private String lastName;
	private String email;
	private String password;
	private Integer shouldStart;
	
	public int getShouldStart() {
		return shouldStart;
	}

	public void setShouldStart(int shouldStart) {
		this.shouldStart = shouldStart;
	}

	@Enumerated(EnumType.STRING)
	private Role role;

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return List.of(new SimpleGrantedAuthority(role.name()));
	}

	@Override
	public String getUsername() {
		return userName;
	}
	
	@Override
	public String getPassword() {
		return password;
	}
	
	public static class Builder {
	    private String userName;
	    private Integer elo;
	    private String firstName;
	    private String lastName;
	    private String email;
	    private String password;
	    private Role role;

	    public Builder userName(String userName) {
	        this.userName = userName;
	        return this;
	    }

	    public Builder elo(Integer elo) {
	        this.elo = elo;
	        return this;
	    }

	    public Builder firstName(String firstName) {
	        this.firstName = firstName;
	        return this;
	    }

	    public Builder lastName(String lastName) {
	        this.lastName = lastName;
	        return this;
	    }

	    public Builder email(String email) {
	        this.email = email;
	        return this;
	    }

	    public Builder password(String password) {
	        this.password = password;
	        return this;
	    }

	    public Builder role(Role role) {
	        this.role = role;
	        return this;
	    }

	    public User build() {
	        return new User(userName, elo, firstName, lastName, email, password, role);
	    }
	}
	
	public static Builder builder() {
	    return new Builder();
	}


}
