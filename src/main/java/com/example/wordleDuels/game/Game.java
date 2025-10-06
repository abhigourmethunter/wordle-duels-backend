package com.example.wordleDuels.game;

import java.util.UUID;

import com.example.wordleDuels.entity.Player;

public class Game {
	private UUID gameId;
	private String answer;
	private Player player1;
	private Player player2;
	private Player turn;
	private int guessesMade;
	private String guesses[] = new String[6];

	public Game() {
		super();
	}

	public Game(String answer, Player player1, Player player2) {
		super();
		this.gameId = UUID.randomUUID();
		this.answer = answer;
		this.player1 = player1;
		this.player2 = player2;
		this.guessesMade = 0;
		if(player1.getShouldStart() == player2.getShouldStart()) {
			this.turn = Math.random() < 0.5 ? player1 : player2;
		}
		else {
			this.turn = (player1.getShouldStart() > player2.getShouldStart())? player1: player2;
		}
	}

	public UUID getGameId() {
		return gameId;
	}

	public void setGameId(UUID gameId) {
		this.gameId = gameId;
	}

	public String getAnswer() {
		return answer;
	}

	public void setAnswer(String answer) {
		this.answer = answer;
	}

	public Player getPlayer1() {
		return player1;
	}

	public void setPlayer1(Player player1) {
		this.player1 = player1;
	}

	public Player getPlayer2() {
		return player2;
	}

	public void setPlayer2(Player player2) {
		this.player2 = player2;
	}

	public Player getTurn() {
		return turn;
	}

	public void setTurn(Player turn) {
		this.turn = turn;
	}

	public int getGuessesMade() {
		return guessesMade;
	}

	public void setGuessesMade(int guessesMade) {
		this.guessesMade = guessesMade;
	}

	public String[] getGuesses() {
		return guesses;
	}

	public void setGuesses(String[] guesses) {
		this.guesses = guesses;
	}
	
	public boolean guessMadeBefore(String guess) {
		for(String prevGuess : guesses) {
			if(guess.equals(prevGuess)) {
				return true;
			}
		}
		return false;
	}

	public void makeGuess(String guess) {
		this.guesses[guessesMade] = guess;
		guessesMade++;
		turn = (turn == player1) ? player2 : player1;
	}
	
	public Player getOtherPlayer(String playerId) {
		return (player1.getPlayerId().equals(playerId))? player2 : player1;
	}
	
	public String getOtherPlayerId(String playerId) {
		return (player1.getPlayerId().equals(playerId))? player2.getPlayerId() : player1.getPlayerId();
	}

}