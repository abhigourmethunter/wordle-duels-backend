package com.example.wordleDuels.entity;

public class GameMessage {
	private GameMessageType type;
	private String message;

	public GameMessage() {
	}
	
	public GameMessage(GameMessageType type, String message) {
		super();
		this.type = type;
		this.message = message;
	}

	public GameMessageType getType() {
		return type;
	}

	public void setType(GameMessageType type) {
		this.type = type;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}
}
