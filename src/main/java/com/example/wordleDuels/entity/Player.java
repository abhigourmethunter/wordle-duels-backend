package com.example.wordleDuels.entity;

import java.time.Instant;
import java.util.UUID;

public class Player {
	private String playerId;
	private String displayName;
	private Integer elo;
	private boolean guest;
	private Instant created_at;
	private Integer shouldStart;

	public Player() {
		super();
	}

	public static Player createGuest(String displayName) {
		Player p = new Player();
		p.guest = true;
		p.displayName = displayName;
		p.playerId = UUID.randomUUID().toString();
		p.elo = 500;
		p.created_at = Instant.now();
		return p;
	}

	public static Player fromUser(User user) {
		Player p = new Player();
		p.guest = false;
		p.playerId = user.getUsername();
		p.displayName = user.getUsername();
		p.elo = user.getElo();
		p.created_at = Instant.now();
		p.shouldStart = user.getShouldStart();
		return p;
	}
	

	public Integer getShouldStart() {
		return shouldStart;
	}

	public void setShouldStart(Integer shouldStart) {
		this.shouldStart = shouldStart;
	}

	public Instant getCreated_at() {
		return created_at;
	}

	public void setCreated_at(Instant created_at) {
		this.created_at = created_at;
	}

	public String getPlayerId() {
		return playerId;
	}

	public void setPlayerId(String playerId) {
		this.playerId = playerId;
	}

	public String getDisplayName() {
		return displayName;
	}

	public void setDisplayName(String displayName) {
		this.displayName = displayName;
	}

	public Integer getElo() {
		return elo;
	}

	public void setElo(Integer elo) {
		this.elo = elo;
	}

	public boolean isGuest() {
		return guest;
	}

	public void setGuest(boolean guest) {
		this.guest = guest;
	}
}
