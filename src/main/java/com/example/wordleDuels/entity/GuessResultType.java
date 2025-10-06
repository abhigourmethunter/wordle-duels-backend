package com.example.wordleDuels.entity;

public enum GuessResultType {
	CORRECT,
	INCORRECT,
	NOT_YOUR_TURN,
	ALREADY_GUESSED,
	NOT_IN_WORD_BANK;
	
	public boolean isInvalidGuessType() {
		return (this == NOT_YOUR_TURN) || (this == NOT_IN_WORD_BANK) || (this == ALREADY_GUESSED);
	}
	
}
