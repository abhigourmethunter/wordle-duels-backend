package com.example.wordleDuels.auth;

public class RegistrationResponse {
	
	private Boolean registered;
	private String response;

	public RegistrationResponse(Boolean registered, String response) {
		super();
		this.registered = registered;
		this.response = response;
	}
	
	public String getresponse() {
		return response;
	}

	public void setresponse(String response) {
		this.response = response;
	}
	
	public Boolean getRegistered() {
		return registered;
	}

	public void setRegistered(Boolean registered) {
		this.registered = registered;
	}
}
