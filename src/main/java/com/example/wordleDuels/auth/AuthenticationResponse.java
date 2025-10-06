package com.example.wordleDuels.auth;

public class AuthenticationResponse {
	private String token;

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public AuthenticationResponse(String token) {
		super();
		this.token = token;
	}
	
	public static class Builder {
	    private String token;

	    public Builder token(String token) {
	        this.token = token;
	        return this;
	    }

	    public AuthenticationResponse build() {
	        return new AuthenticationResponse(token);
	    }
	}
	
	public static Builder builder() {
	    return new Builder();
	}

}
